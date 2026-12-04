package br.pucminas.sih.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.sih.dto.AtendimentoResponse;
import br.pucminas.sih.dto.ConsultaResponse;
import br.pucminas.sih.dto.ConsultaRotinaRequest;
import br.pucminas.sih.dto.EmergenciaRequest;
import br.pucminas.sih.dto.EmergenciaResponse;
import br.pucminas.sih.dto.InternacaoRequest;
import br.pucminas.sih.dto.ObservacoesRequest;
import br.pucminas.sih.dto.QuartoResponse;
import br.pucminas.sih.filtro.OrdenacaoAtendimento;
import br.pucminas.sih.filtro.OrdenacaoEmergencia;
import br.pucminas.sih.model.Prioridade;
import br.pucminas.sih.model.SituacaoConsulta;
import br.pucminas.sih.model.SituacaoEmergencia;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.model.TipoLeito;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AtendimentoServiceTest {

	@Autowired
	private AtendimentoService atendimentoService;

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

	private Long anaId;
	private Long carlosId;
	private Long rafaelId;
	private Long helenaId;

	@BeforeEach
	void cadastrar() {
		anaId = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00")).id();
		carlosId = pacienteService.cadastrar(Dados.paciente("Carlos Eduardo Lima", "234.567.890-11")).id();
		rafaelId = profissionalService.cadastrarClinicoGeral(Dados.clinico("CRM-MG 38.207")).id();
		helenaId = profissionalService.cadastrarEspecialista(Dados.cardiologista("CRM-MG 45.812")).id();

		consultaService.agendarRotina(new ConsultaRotinaRequest(anaId, rafaelId, Dados.PROXIMA_QUARTA, LocalTime.of(9, 0), "Check-up"));
		ConsultaResponse concluida = consultaService.agendarRotina(new ConsultaRotinaRequest(carlosId, rafaelId, Dados.PROXIMA_QUARTA, LocalTime.of(10, 0), "Dor lombar"));
		consultaService.confirmar(concluida.id());
		consultaService.iniciar(concluida.id());
		consultaService.concluir(concluida.id(), new ObservacoesRequest("Repouso"));

		emergenciaService.abrir(new EmergenciaRequest(anaId, helenaId, Prioridade.ALTA));
		QuartoResponse quarto = quartoService.cadastrarApartamento(Dados.apartamento("301", TipoLeito.PADRAO, false));
		internacaoService.registrar(new InternacaoRequest(carlosId, helenaId, quarto.id(), LocalDate.now(), LocalDate.now().plusDays(2), false));
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void consultaOsAtendimentosDeUmPaciente() {
		List<AtendimentoResponse> daAna = atendimentoService.listarDoPaciente(anaId);

		assertEquals(2, daAna.size());
		for (AtendimentoResponse atendimento : daAna) {
			assertEquals(anaId, atendimento.pacienteId());
		}
	}

	@Test
	void filtraConsultasPorProfissional() {
		assertEquals(2, consultaService.listarPorProfissional(rafaelId).size());
		assertEquals(0, consultaService.listarPorProfissional(helenaId).size());
		assertEquals(1, consultaService.listar(consultaService.montarCriterio(null, rafaelId, anaId, null)).size());
	}

	@Test
	void filtraAtendimentosPorSituacaoEModalidade() {
		List<AtendimentoResponse> concluidas = atendimentoService.buscar(atendimentoService.montarCriterio(null, null, null, "CONCLUIDA", null, null), OrdenacaoAtendimento.MAIS_RECENTES);
		List<AtendimentoResponse> internacoesAtivas = atendimentoService.buscar(atendimentoService.montarCriterio(null, null, TipoAtendimento.INTERNACAO, "ATIVA", null, null), OrdenacaoAtendimento.MAIS_RECENTES);

		assertEquals(1, concluidas.size());
		assertEquals(TipoAtendimento.CONSULTA_ROTINA, concluidas.get(0).tipo());
		assertEquals(1, internacoesAtivas.size());
		assertEquals(carlosId, internacoesAtivas.get(0).pacienteId());
		assertEquals(1, consultaService.listar(consultaService.montarCriterio(null, null, null, SituacaoConsulta.AGENDADA)).size());
	}

	@Test
	void combinaCriteriosDePacienteProfissionalEPeriodo() {
		List<AtendimentoResponse> resultado = atendimentoService.buscar(atendimentoService.montarCriterio(carlosId, helenaId, null, null, LocalDate.now(), LocalDate.now()), OrdenacaoAtendimento.PACIENTE);

		assertEquals(1, resultado.size());
		assertEquals(TipoAtendimento.INTERNACAO, resultado.get(0).tipo());
	}

	@Test
	void ordenaPorCriteriosDiferentesSemMetodosDuplicados() {
		List<AtendimentoResponse> recentes = atendimentoService.buscar(atendimentoService.montarCriterio(null, null, null, null, null, null), OrdenacaoAtendimento.MAIS_RECENTES);
		List<AtendimentoResponse> antigos = atendimentoService.buscar(atendimentoService.montarCriterio(null, null, null, null, null, null), OrdenacaoAtendimento.MAIS_ANTIGOS);

		assertEquals(4, recentes.size());
		assertTrue(!recentes.get(0).data().isBefore(recentes.get(3).data()));
		assertTrue(!antigos.get(0).data().isAfter(antigos.get(3).data()));
	}

	@Test
	void ordenaEmergenciasPorPrioridade() {
		emergenciaService.abrir(new EmergenciaRequest(carlosId, helenaId, Prioridade.CRITICA));
		emergenciaService.abrir(new EmergenciaRequest(anaId, rafaelId, Prioridade.BAIXA));

		List<EmergenciaResponse> fila = emergenciaService.listar(SituacaoEmergencia.AGUARDANDO_AVALIACAO, OrdenacaoEmergencia.PRIORIDADE);
		List<EmergenciaResponse> porChegada = emergenciaService.listar(null, OrdenacaoEmergencia.CHEGADA);

		assertEquals(Prioridade.CRITICA, fila.get(0).prioridade());
		assertEquals(Prioridade.ALTA, fila.get(1).prioridade());
		assertEquals(Prioridade.BAIXA, fila.get(2).prioridade());
		assertEquals(Prioridade.ALTA, porChegada.get(0).prioridade());
	}

	@Test
	void consultaQuartosDisponiveisParaInternacao() {
		quartoService.cadastrarEnfermaria(Dados.enfermaria("104", 4));

		List<QuartoResponse> disponiveis = quartoService.listarDisponiveis();

		assertEquals(1, disponiveis.size());
		assertEquals("104", disponiveis.get(0).numero());
		assertEquals(4, disponiveis.get(0).vagasDisponiveis());
	}

}
