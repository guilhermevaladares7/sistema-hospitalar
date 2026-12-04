package br.pucminas.sih.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucminas.sih.dto.ConsultaResponse;
import br.pucminas.sih.dto.ConsultaRotinaRequest;
import br.pucminas.sih.dto.EmergenciaRequest;
import br.pucminas.sih.dto.IndicadoresResponse;
import br.pucminas.sih.dto.InternacaoRequest;
import br.pucminas.sih.dto.ObservacoesRequest;
import br.pucminas.sih.dto.QuartoResponse;
import br.pucminas.sih.exception.RegraNegocioException;
import br.pucminas.sih.model.Prioridade;
import br.pucminas.sih.model.SituacaoQuarto;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.model.TipoLeito;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class IndicadorServiceTest {

	@Autowired
	private IndicadorService indicadorService;

	@Autowired
	private ConsultaService consultaService;

	@Autowired
	private EmergenciaService emergenciaService;

	@Autowired
	private InternacaoService internacaoService;

	@Autowired
	private QuartoService quartoService;

	@Autowired
	private PacienteService pacienteService;

	@Autowired
	private ProfissionalService profissionalService;

	@Autowired
	private EntityManager entityManager;

	@BeforeEach
	void cadastrar() {
		Long anaId = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00")).id();
		Long carlosId = pacienteService.cadastrar(Dados.paciente("Carlos Eduardo Lima", "234.567.890-11")).id();
		Long rafaelId = profissionalService.cadastrarClinicoGeral(Dados.clinico("CRM-MG 38.207")).id();
		Long helenaId = profissionalService.cadastrarEspecialista(Dados.cardiologista("CRM-MG 45.812")).id();

		ConsultaResponse primeira = consultaService.agendarRotina(new ConsultaRotinaRequest(anaId, rafaelId, Dados.PROXIMA_QUARTA, LocalTime.of(9, 0), "Check-up"));
		ConsultaResponse segunda = consultaService.agendarRotina(new ConsultaRotinaRequest(carlosId, rafaelId, Dados.PROXIMA_QUARTA, LocalTime.of(10, 0), "Dor lombar"));
		consultaService.agendarRotina(new ConsultaRotinaRequest(anaId, rafaelId, Dados.PROXIMA_QUARTA, LocalTime.of(11, 0), "Retorno"));
		realizar(primeira.id());
		realizar(segunda.id());

		emergenciaService.abrir(new EmergenciaRequest(anaId, helenaId, Prioridade.ALTA));
		QuartoResponse apartamento = quartoService.cadastrarApartamento(Dados.apartamento("301", TipoLeito.PADRAO, false));
		quartoService.cadastrarEnfermaria(Dados.enfermaria("104", 4));
		internacaoService.registrar(new InternacaoRequest(carlosId, helenaId, apartamento.id(), LocalDate.now(), LocalDate.now().plusDays(2), false));
		entityManager.flush();
		entityManager.clear();
	}

	private void realizar(Long consultaId) {
		consultaService.confirmar(consultaId);
		consultaService.iniciar(consultaId);
		consultaService.concluir(consultaId, new ObservacoesRequest("Sem alterações"));
	}

	@Test
	void contaConsultasRealizadasNoPeriodo() {
		assertEquals(2, indicadorService.contarConsultasRealizadas(Dados.PROXIMA_QUARTA, Dados.PROXIMA_QUARTA));
		assertEquals(0, indicadorService.contarConsultasRealizadas(Dados.PROXIMA_QUARTA.plusDays(1), Dados.PROXIMA_QUARTA.plusDays(7)));
	}

	@Test
	void periodoInvalidoLancaExcecao() {
		assertThrows(RegraNegocioException.class, () -> indicadorService.contarConsultasRealizadas(Dados.PROXIMA_QUARTA, Dados.PROXIMA_QUARTA.minusDays(1)));
		assertThrows(RegraNegocioException.class, () -> indicadorService.contarConsultasRealizadas(null, Dados.PROXIMA_QUARTA));
	}

	@Test
	void contaAtendimentosPorModalidade() {
		Map<TipoAtendimento, Long> porModalidade = indicadorService.contarAtendimentosPorModalidade();

		assertEquals(3L, porModalidade.get(TipoAtendimento.CONSULTA_ROTINA));
		assertEquals(0L, porModalidade.get(TipoAtendimento.CONSULTA_ESPECIALIZADA));
		assertEquals(1L, porModalidade.get(TipoAtendimento.EMERGENCIA));
		assertEquals(1L, porModalidade.get(TipoAtendimento.INTERNACAO));
		assertEquals(0L, porModalidade.get(TipoAtendimento.PROCEDIMENTO_CIRURGICO));
	}

	@Test
	void contaQuartosDisponiveisEOcupados() {
		Map<SituacaoQuarto, Long> quartos = indicadorService.contarQuartosPorSituacao();

		assertEquals(1L, quartos.get(SituacaoQuarto.DISPONIVEL));
		assertEquals(1L, quartos.get(SituacaoQuarto.OCUPADO));
	}

	@Test
	void contaAtendimentosPorProfissional() {
		Map<String, Long> porProfissional = indicadorService.contarAtendimentosPorProfissional();

		assertEquals(3L, porProfissional.get("Dr. Rafael Teixeira"));
		assertEquals(2L, porProfissional.get("Dra. Helena Duarte"));
	}

	@Test
	void geraTodosOsIndicadoresJuntos() {
		IndicadoresResponse indicadores = indicadorService.gerarIndicadores(Dados.PROXIMA_QUARTA, Dados.PROXIMA_QUARTA);

		assertEquals(2, indicadores.consultasRealizadas());
		assertEquals(5L, indicadores.atendimentosPorModalidade().values().stream().mapToLong(Long::longValue).sum());
		assertEquals(2, indicadores.atendimentosPorProfissional().size());
	}

}
