package br.pucminas.sih.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucminas.sih.dto.ProcedimentoRequest;
import br.pucminas.sih.dto.SalaCirurgicaResponse;
import br.pucminas.sih.exception.AtendimentoIndisponivelException;
import br.pucminas.sih.exception.ProfissionalIncompativelException;
import br.pucminas.sih.exception.RegraNegocioException;
import br.pucminas.sih.model.AreaCirurgica;
import br.pucminas.sih.model.TipoCirurgia;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class SalaCirurgicaServiceTest {

	private static final LocalDateTime PREVISTO = Dados.PROXIMA_QUARTA.atTime(14, 0);

	@Autowired
	private SalaCirurgicaService salaCirurgicaService;

	@Autowired
	private ProcedimentoService procedimentoService;

	@Autowired
	private PacienteService pacienteService;

	@Autowired
	private ProfissionalService profissionalService;

	@Autowired
	private EntityManager entityManager;

	private Long anaId;
	private Long carlosId;
	private Long marcosId;
	private Long paulaId;
	private Long sala1Id;
	private Long sala2Id;

	@BeforeEach
	void cadastrar() {
		anaId = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00")).id();
		carlosId = pacienteService.cadastrar(Dados.paciente("Carlos Eduardo Lima", "234.567.890-11")).id();
		marcosId = profissionalService.cadastrarCirurgiao(Dados.cirurgiao("CRM-MG 51.334")).id();
		paulaId = profissionalService.cadastrarCirurgiao(Dados.cirurgiao("CRM-MG 60.101")).id();
		sala1Id = salaCirurgicaService.cadastrar(Dados.sala("SC-01")).id();
		sala2Id = salaCirurgicaService.cadastrar(Dados.sala("SC-02")).id();
	}

	private ProcedimentoRequest procedimento(Long pacienteId, Long cirurgiaoId, Long salaId, AreaCirurgica area, LocalDateTime previsto) {
		return new ProcedimentoRequest(pacienteId, cirurgiaoId, salaId, "Artroscopia de joelho", TipoCirurgia.ELETIVA, area, previsto, 120, null);
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void naoCadastraSalaComNumeroRepetido() {
		assertThrows(RegraNegocioException.class, () -> salaCirurgicaService.cadastrar(Dados.sala("SC-01")));
	}

	@Test
	void salaReservadaNaoRecebeOutroProcedimentoNoMesmoPeriodo() {
		procedimentoService.agendar(procedimento(anaId, marcosId, sala1Id, AreaCirurgica.ORTOPEDICA, PREVISTO));
		sincronizar();

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> procedimentoService.agendar(procedimento(carlosId, paulaId, sala1Id, AreaCirurgica.ORTOPEDICA, PREVISTO.plusHours(1))));

		assertEquals("A sala cirúrgica SC-01 já está reservada para outro procedimento nesse período.", erro.getMessage());
		assertEquals(sala2Id, procedimentoService.agendar(procedimento(carlosId, paulaId, sala2Id, AreaCirurgica.ORTOPEDICA, PREVISTO.plusHours(1))).salaCirurgicaId());
	}

	@Test
	void listaSalasLivresNoPeriodo() {
		procedimentoService.agendar(procedimento(anaId, marcosId, sala1Id, AreaCirurgica.ORTOPEDICA, PREVISTO));
		sincronizar();

		List<SalaCirurgicaResponse> livres = salaCirurgicaService.listarLivres(PREVISTO.plusMinutes(30), 60);
		List<SalaCirurgicaResponse> livresDepois = salaCirurgicaService.listarLivres(PREVISTO.plusHours(2), 60);

		assertEquals(1, livres.size());
		assertEquals("SC-02", livres.get(0).numero());
		assertEquals(2, livresDepois.size());
	}

	@Test
	void cirurgiaoDeOutraAreaNaoEhHabilitado() {
		ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class, () -> procedimentoService.agendar(procedimento(anaId, marcosId, sala1Id, AreaCirurgica.NEUROLOGICA, PREVISTO)));

		assertEquals("O cirurgião Dr. Marcos Vinícius Prado não é habilitado para procedimentos da área NEUROLOGICA.", erro.getMessage());
	}

	@Test
	void pacienteNaoTemDoisProcedimentosSimultaneos() {
		procedimentoService.agendar(procedimento(anaId, marcosId, sala1Id, AreaCirurgica.ORTOPEDICA, PREVISTO));
		sincronizar();

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> procedimentoService.agendar(procedimento(anaId, paulaId, sala2Id, AreaCirurgica.ORTOPEDICA, PREVISTO.plusMinutes(30))));

		assertEquals("O paciente já possui outro atendimento nesse período.", erro.getMessage());
	}

}
