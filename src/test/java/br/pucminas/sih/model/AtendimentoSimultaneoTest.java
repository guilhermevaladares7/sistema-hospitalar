package br.pucminas.sih.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.sih.exception.AtendimentoIndisponivelException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AtendimentoSimultaneoTest {

	private static final LocalDateTime CATORZE_HORAS = Fixtures.QUARTA.atTime(14, 0);

	private Paciente ana;
	private Paciente carlos;
	private ClinicoGeral rafael;
	private Especialista helena;
	private Cirurgiao marcos;
	private SalaCirurgica sala;

	@BeforeEach
	void preparar() {
		ana = Fixtures.paciente("Ana Beatriz Moreira", "123.456.789-00");
		carlos = Fixtures.paciente("Carlos Eduardo Lima", "234.567.890-11");
		rafael = Fixtures.clinicoDeQuarta();
		helena = Fixtures.cardiologistaDeQuarta();
		marcos = Fixtures.cirurgiaoDeQuarta();
		sala = Fixtures.salaCirurgica("SC-01");
	}

	private void agendar(Consulta consulta) {
		consulta.getProfissional().adicionarConsulta(consulta);
		consulta.getPaciente().adicionarConsulta(consulta);
	}

	private ProcedimentoCirurgico agendarProcedimento(Paciente paciente, Cirurgiao cirurgiao, SalaCirurgica salaCirurgica, LocalDateTime previsto, int duracao) {
		ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico(paciente, cirurgiao, salaCirurgica, "Artroscopia de joelho", TipoCirurgia.ELETIVA, AreaCirurgica.ORTOPEDICA, previsto, duracao, null);
		cirurgiao.adicionarProcedimento(procedimento);
		salaCirurgica.reservar(procedimento);
		paciente.adicionarProcedimento(procedimento);
		return procedimento;
	}

	@Test
	void profissionalNaoAtendeForaDaDisponibilidade() {
		ConsultaRotina foraDoExpediente = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(13, 0));
		ConsultaRotina outroDia = Fixtures.rotina(ana, rafael, Fixtures.QUINTA, LocalTime.of(9, 0));

		AtendimentoIndisponivelException erroForaDoExpediente = assertThrows(AtendimentoIndisponivelException.class, () -> rafael.adicionarConsulta(foraDoExpediente));
		AtendimentoIndisponivelException erroOutroDia = assertThrows(AtendimentoIndisponivelException.class, () -> rafael.adicionarConsulta(outroDia));

		assertFalse(rafael.estaDisponivel(Fixtures.QUARTA, LocalTime.of(13, 0)));
		assertEquals("O profissional não atende nesse dia e horário.", erroForaDoExpediente.getMessage());
		assertEquals("O profissional não atende nesse dia e horário.", erroOutroDia.getMessage());
	}

	@Test
	void profissionalNaoTemDuasConsultasNoMesmoHorario() {
		agendar(Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0)));
		ConsultaRotina mesmoHorario = Fixtures.rotina(carlos, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> rafael.adicionarConsulta(mesmoHorario));

		assertEquals("O profissional já tem uma consulta nesse dia e horário.", erro.getMessage());
		assertFalse(rafael.estaDisponivel(Fixtures.QUARTA, LocalTime.of(9, 0)));
		assertTrue(rafael.estaDisponivel(Fixtures.QUARTA, LocalTime.of(10, 0)));
	}

	@Test
	void profissionalNaoTemConsultasComPeriodosSobrepostos() {
		agendar(Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(10, 0)));
		ConsultaRotina sobreposta = Fixtures.rotina(carlos, rafael, Fixtures.QUARTA, LocalTime.of(10, 15));

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> rafael.adicionarConsulta(sobreposta));

		assertEquals("O profissional já tem uma consulta nesse dia e horário.", erro.getMessage());
	}

	@Test
	void pacienteNaoTemDuasConsultasSimultaneasComProfissionaisDiferentes() {
		agendar(Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0)));
		ConsultaEspecializada mesmoHorario = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(9, 0));
		ConsultaEspecializada sobreposta = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(9, 15));
		ConsultaEspecializada depois = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(9, 30));

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> helena.adicionarConsulta(mesmoHorario));
		AtendimentoIndisponivelException erroSobreposta = assertThrows(AtendimentoIndisponivelException.class, () -> helena.adicionarConsulta(sobreposta));

		assertEquals("O paciente já possui outro atendimento nesse dia e horário.", erro.getMessage());
		assertEquals("O paciente já possui outro atendimento nesse dia e horário.", erroSobreposta.getMessage());
		assertDoesNotThrow(() -> helena.adicionarConsulta(depois));
	}

	@Test
	void consultaCanceladaLiberaOHorarioDoPaciente() {
		ConsultaRotina primeira = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));
		agendar(primeira);
		primeira.cancelar();

		assertDoesNotThrow(() -> helena.adicionarConsulta(Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(9, 0))));
	}

	@Test
	void pacienteNaoTemConsultaDuranteProcedimento() {
		agendarProcedimento(ana, marcos, sala, Fixtures.QUARTA.atTime(10, 0), 120);
		ConsultaEspecializada duranteACirurgia = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(11, 0));
		ConsultaEspecializada depoisDaCirurgia = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(12, 0));

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> helena.adicionarConsulta(duranteACirurgia));

		assertEquals("O paciente já possui outro atendimento nesse dia e horário.", erro.getMessage());
		assertDoesNotThrow(() -> helena.adicionarConsulta(depoisDaCirurgia));
	}

	@Test
	void cirurgiaoNaoTemProcedimentosSobrepostos() {
		agendarProcedimento(ana, marcos, sala, CATORZE_HORAS, 120);
		SalaCirurgica outraSala = Fixtures.salaCirurgica("SC-02");

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> agendarProcedimento(carlos, marcos, outraSala, CATORZE_HORAS.plusHours(1), 60));

		assertEquals("O cirurgião já tem um procedimento previsto para esse período.", erro.getMessage());
		assertDoesNotThrow(() -> agendarProcedimento(carlos, marcos, outraSala, CATORZE_HORAS.plusHours(2), 60));
	}

	@Test
	void salaCirurgicaReservadaNaoRecebeOutroProcedimentoNoMesmoPeriodo() {
		Cirurgiao outroCirurgiao = new Cirurgiao("Dra. Paula Mendes", "CRM-MG 60.101", AreaCirurgica.ORTOPEDICA, "(31) 3290-1010", "paula@sih.com.br");
		agendarProcedimento(ana, marcos, sala, CATORZE_HORAS, 120);

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> agendarProcedimento(carlos, outroCirurgiao, sala, CATORZE_HORAS.plusHours(1), 60));

		assertTrue(sala.estaReservadaNoPeriodo(CATORZE_HORAS.plusMinutes(30), CATORZE_HORAS.plusHours(1)));
		assertEquals("A sala cirúrgica SC-01 já está reservada para outro procedimento nesse período.", erro.getMessage());
		assertEquals(1, sala.getQuantidadeReservasAtivas());
	}

	@Test
	void procedimentoCanceladoLiberaASala() {
		ProcedimentoCirurgico primeiro = agendarProcedimento(ana, marcos, sala, CATORZE_HORAS, 120);
		primeiro.cancelar();
		Cirurgiao outroCirurgiao = new Cirurgiao("Dra. Paula Mendes", "CRM-MG 60.101", AreaCirurgica.ORTOPEDICA, "(31) 3290-1010", "paula@sih.com.br");

		assertFalse(sala.estaReservadaNoPeriodo(CATORZE_HORAS, CATORZE_HORAS.plusHours(2)));
		assertDoesNotThrow(() -> agendarProcedimento(carlos, outroCirurgiao, sala, CATORZE_HORAS, 60));
	}

	@Test
	void pacienteNaoTemDoisProcedimentosSimultaneos() {
		Cirurgiao outroCirurgiao = new Cirurgiao("Dra. Paula Mendes", "CRM-MG 60.101", AreaCirurgica.ORTOPEDICA, "(31) 3290-1010", "paula@sih.com.br");
		agendarProcedimento(ana, marcos, sala, CATORZE_HORAS, 120);

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, () -> agendarProcedimento(ana, outroCirurgiao, Fixtures.salaCirurgica("SC-02"), CATORZE_HORAS.plusMinutes(30), 60));

		assertEquals("O paciente já possui outro atendimento nesse período.", erro.getMessage());
	}

}
