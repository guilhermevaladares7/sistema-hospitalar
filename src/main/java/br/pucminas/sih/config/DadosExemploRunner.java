package br.pucminas.sih.config;

import br.pucminas.sih.dto.ApartamentoRequest;
import br.pucminas.sih.dto.CirurgiaoRequest;
import br.pucminas.sih.dto.ClinicoGeralRequest;
import br.pucminas.sih.dto.ConsultaEspecializadaRequest;
import br.pucminas.sih.dto.ConsultaResponse;
import br.pucminas.sih.dto.ConsultaRotinaRequest;
import br.pucminas.sih.dto.DisponibilidadeRequest;
import br.pucminas.sih.dto.EmergenciaRequest;
import br.pucminas.sih.dto.EnderecoRequest;
import br.pucminas.sih.dto.EnfermariaRequest;
import br.pucminas.sih.dto.EspecialistaRequest;
import br.pucminas.sih.dto.InternacaoRequest;
import br.pucminas.sih.dto.ObservacoesRequest;
import br.pucminas.sih.dto.PacienteRequest;
import br.pucminas.sih.dto.PacienteResponse;
import br.pucminas.sih.dto.ProcedimentoRequest;
import br.pucminas.sih.dto.ProfissionalResponse;
import br.pucminas.sih.dto.QuartoResponse;
import br.pucminas.sih.dto.SalaCirurgicaRequest;
import br.pucminas.sih.dto.SalaCirurgicaResponse;
import br.pucminas.sih.dto.UtiRequest;
import br.pucminas.sih.model.AreaCirurgica;
import br.pucminas.sih.model.Especialidade;
import br.pucminas.sih.model.Prioridade;
import br.pucminas.sih.model.TipoCirurgia;
import br.pucminas.sih.model.TipoLeito;
import br.pucminas.sih.service.ConsultaService;
import br.pucminas.sih.service.EmergenciaService;
import br.pucminas.sih.service.InternacaoService;
import br.pucminas.sih.service.PacienteService;
import br.pucminas.sih.service.ProcedimentoService;
import br.pucminas.sih.service.ProfissionalService;
import br.pucminas.sih.service.QuartoService;
import br.pucminas.sih.service.SalaCirurgicaService;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("h2")
public class DadosExemploRunner implements CommandLineRunner {

	private final PacienteService pacienteService;
	private final ProfissionalService profissionalService;
	private final QuartoService quartoService;
	private final ConsultaService consultaService;
	private final InternacaoService internacaoService;
	private final EmergenciaService emergenciaService;
	private final SalaCirurgicaService salaCirurgicaService;
	private final ProcedimentoService procedimentoService;

	public DadosExemploRunner(PacienteService pacienteService, ProfissionalService profissionalService, QuartoService quartoService, ConsultaService consultaService, InternacaoService internacaoService, EmergenciaService emergenciaService, SalaCirurgicaService salaCirurgicaService, ProcedimentoService procedimentoService) {
		this.pacienteService = pacienteService;
		this.profissionalService = profissionalService;
		this.quartoService = quartoService;
		this.consultaService = consultaService;
		this.internacaoService = internacaoService;
		this.emergenciaService = emergenciaService;
		this.salaCirurgicaService = salaCirurgicaService;
		this.procedimentoService = procedimentoService;
	}

	@Override
	public void run(String... args) {
		if (!pacienteService.listar().isEmpty()) {
			return;
		}

		PacienteResponse ana = cadastrarPaciente("Ana Beatriz Moreira", "123.456.789-00", LocalDate.of(1991, 3, 14), "(31) 98812-3401", "ana.moreira@email.com");
		PacienteResponse carlos = cadastrarPaciente("Carlos Eduardo Lima", "234.567.890-11", LocalDate.of(1985, 7, 2), "(31) 99741-2250", "carlos.lima@email.com");
		PacienteResponse marina = cadastrarPaciente("Marina Costa Ribeiro", "567.890.123-44", LocalDate.of(1965, 9, 18), "(31) 98701-2233", "marina.ribeiro@email.com");
		PacienteResponse thiago = cadastrarPaciente("Thiago Henrique Gomes", "890.123.456-77", LocalDate.of(1997, 8, 5), "(31) 99876-0034", "thiago.gomes@email.com");

		LocalDate proximaQuarta = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY));

		ProfissionalResponse helena = cadastrarEspecialista("Dra. Helena Duarte", "CRM-MG 45.812", Especialidade.CARDIOLOGIA, "(31) 3290-1001", "helena.duarte@sih.com.br", DayOfWeek.WEDNESDAY);
		ProfissionalResponse joao = cadastrarClinicoGeral("Dr. João Prado", "CRM-MG 38.004", "(31) 3290-1003", "joao.prado@sih.com.br");
		ProfissionalResponse marcos = cadastrarCirurgiao("Dr. Marcos Vinícius Prado", "CRM-MG 51.334", AreaCirurgica.ORTOPEDICA, "(31) 3290-1004", "marcos.prado@sih.com.br");

		QuartoResponse enfermaria = cadastrarEnfermaria("201", 2, new BigDecimal("180.00"), 4);
		cadastrarApartamento("301", 3, new BigDecimal("520.00"), TipoLeito.ELETRICO);
		QuartoResponse apartamento302 = cadastrarApartamento("302", 3, new BigDecimal("480.00"), TipoLeito.PADRAO);
		quartoService.cadastrarUti(new UtiRequest("401", 4, new BigDecimal("1500.00"), true, true, 2, true));

		SalaCirurgicaResponse sala1 = salaCirurgicaService.cadastrar(new SalaCirurgicaRequest("SC-01", 5));
		salaCirurgicaService.cadastrar(new SalaCirurgicaRequest("SC-02", 5));

		agendarConsultaRotina(ana.id(), joao.id(), proximaQuarta, LocalTime.of(9, 0), "Dor de cabeça recorrente");
		agendarConsultaEspecializada(carlos.id(), helena.id(), Especialidade.CARDIOLOGIA, proximaQuarta, LocalTime.of(10, 0), "Avaliação cardiológica");
		agendarConsultaRotina(thiago.id(), joao.id(), proximaQuarta, LocalTime.of(11, 0), "Retorno de exames");
		ConsultaResponse realizada = consultaService.agendarRotina(new ConsultaRotinaRequest(marina.id(), joao.id(), LocalDate.now(), LocalTime.of(8, 0), "Check-up anual"));
		consultaService.confirmar(realizada.id());
		consultaService.iniciar(realizada.id());
		consultaService.concluir(realizada.id(), new ObservacoesRequest("Pressão arterial controlada. Retorno em 6 meses."));

		internar(carlos.id(), helena.id(), enfermaria.id(), LocalDate.now(), LocalDate.now().plusDays(5), false, "Internado para controle de arritmia. Monitorização cardíaca contínua.");
		internar(thiago.id(), joao.id(), apartamento302.id(), LocalDate.now().minusDays(1), LocalDate.now().plusDays(3), false, "Quadro de desidratação. Hidratação venosa e repouso.");

		procedimentoService.agendar(new ProcedimentoRequest(marina.id(), marcos.id(), sala1.id(), "Artroscopia de joelho", TipoCirurgia.ELETIVA, AreaCirurgica.ORTOPEDICA, proximaQuarta.atTime(14, 0), 120, "Jejum de 8 horas"));

		abrirEmergencia(ana.id(), joao.id(), Prioridade.ALTA);
		abrirEmergencia(marina.id(), joao.id(), Prioridade.BAIXA);
		abrirEmergencia(carlos.id(), helena.id(), Prioridade.CRITICA);
	}

	private PacienteResponse cadastrarPaciente(String nome, String cpf, LocalDate nascimento, String telefone, String email) {
		EnderecoRequest endereco = new EnderecoRequest("Rua dos Timbiras", "1200", "apto 302", "Funcionários", "Belo Horizonte", "MG", "30140-060");
		PacienteRequest request = new PacienteRequest(nome, cpf, nascimento, telefone, email, endereco);
		return pacienteService.cadastrar(request);
	}

	private ProfissionalResponse cadastrarEspecialista(String nome, String registro, Especialidade especialidade, String telefone, String email, DayOfWeek diaSemana) {
		List<DisponibilidadeRequest> disponibilidades = List.of(new DisponibilidadeRequest(diaSemana, LocalTime.of(8, 0), LocalTime.of(14, 0)));
		EspecialistaRequest request = new EspecialistaRequest(nome, registro, especialidade, telefone, email, disponibilidades);
		return profissionalService.cadastrarEspecialista(request);
	}

	private ProfissionalResponse cadastrarClinicoGeral(String nome, String registro, String telefone, String email) {
		ClinicoGeralRequest request = new ClinicoGeralRequest(nome, registro, telefone, email, todosOsDias(LocalTime.of(7, 0), LocalTime.of(19, 0)));
		return profissionalService.cadastrarClinicoGeral(request);
	}

	private ProfissionalResponse cadastrarCirurgiao(String nome, String registro, AreaCirurgica area, String telefone, String email) {
		CirurgiaoRequest request = new CirurgiaoRequest(nome, registro, area, telefone, email, todosOsDias(LocalTime.of(7, 0), LocalTime.of(19, 0)));
		return profissionalService.cadastrarCirurgiao(request);
	}

	private List<DisponibilidadeRequest> todosOsDias(LocalTime inicio, LocalTime fim) {
		List<DisponibilidadeRequest> disponibilidades = new ArrayList<>();
		for (DayOfWeek dia : DayOfWeek.values()) {
			disponibilidades.add(new DisponibilidadeRequest(dia, inicio, fim));
		}
		return disponibilidades;
	}

	private QuartoResponse cadastrarEnfermaria(String numero, int andar, BigDecimal valorBaseDiaria, int quantidadeLeitos) {
		EnfermariaRequest request = new EnfermariaRequest(numero, andar, valorBaseDiaria, true, true, quantidadeLeitos);
		return quartoService.cadastrarEnfermaria(request);
	}

	private QuartoResponse cadastrarApartamento(String numero, int andar, BigDecimal valorBaseDiaria, TipoLeito tipoLeito) {
		ApartamentoRequest request = new ApartamentoRequest(numero, andar, valorBaseDiaria, true, true, tipoLeito, true);
		return quartoService.cadastrarApartamento(request);
	}

	private void agendarConsultaRotina(Long pacienteId, Long profissionalId, LocalDate data, LocalTime horario, String motivo) {
		ConsultaRotinaRequest request = new ConsultaRotinaRequest(pacienteId, profissionalId, data, horario, motivo);
		consultaService.agendarRotina(request);
	}

	private void agendarConsultaEspecializada(Long pacienteId, Long profissionalId, Especialidade especialidade, LocalDate data, LocalTime horario, String motivo) {
		ConsultaEspecializadaRequest request = new ConsultaEspecializadaRequest(pacienteId, profissionalId, especialidade, data, horario, motivo);
		consultaService.agendarEspecializada(request);
	}

	private void internar(Long pacienteId, Long profissionalId, Long quartoId, LocalDate entrada, LocalDate previstaAlta, boolean comAcompanhante, String observacoes) {
		InternacaoRequest request = new InternacaoRequest(pacienteId, profissionalId, quartoId, entrada, previstaAlta, comAcompanhante, observacoes);
		internacaoService.registrar(request);
	}

	private void abrirEmergencia(Long pacienteId, Long profissionalId, Prioridade prioridade) {
		EmergenciaRequest request = new EmergenciaRequest(pacienteId, profissionalId, prioridade);
		emergenciaService.abrir(request);
	}

}
