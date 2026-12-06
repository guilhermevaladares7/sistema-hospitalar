package br.pucminas.sih.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EncapsulamentoListasTest {

	private Paciente ana;
	private ClinicoGeral rafael;
	private Cirurgiao marcos;
	private SalaCirurgica sala;
	private Enfermaria enfermaria;

	@BeforeEach
	void preparar() {
		ana = Fixtures.paciente("Ana Beatriz Moreira", "123.456.789-00");
		rafael = Fixtures.clinicoDeQuarta();
		marcos = Fixtures.cirurgiaoDeQuarta();
		sala = Fixtures.salaCirurgica("SC-01");
		enfermaria = Fixtures.enfermaria("101", 2);
	}

	@Test
	void listaDeConsultasDoPacienteNaoPodeSerAlteradaPorFora() {
		ConsultaRotina consulta = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));

		assertThrows(UnsupportedOperationException.class, () -> ana.getConsultas().add(consulta));

		assertTrue(ana.getConsultas().isEmpty());
	}

	@Test
	void listasDoPacienteSaoSomenteLeitura() {
		Internacao internacao = new Internacao(ana, rafael, enfermaria, LocalDate.of(2026, 10, 14), LocalDate.of(2026, 10, 17), false);

		assertThrows(UnsupportedOperationException.class, () -> ana.getInternacoes().add(internacao));
		assertThrows(UnsupportedOperationException.class, () -> ana.getAtendimentosEmergencia().clear());
		assertThrows(UnsupportedOperationException.class, () -> ana.getProcedimentos().clear());
	}

	@Test
	void listasDoProfissionalSaoSomenteLeitura() {
		ConsultaRotina consulta = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));

		assertThrows(UnsupportedOperationException.class, () -> rafael.getConsultas().add(consulta));
		assertThrows(UnsupportedOperationException.class, () -> rafael.getDisponibilidades().clear());
		assertThrows(UnsupportedOperationException.class, () -> rafael.getInternacoes().clear());

		assertEquals(1, rafael.getDisponibilidades().size());
	}

	@Test
	void listasDeQuartoCirurgiaoESalaSaoSomenteLeitura() {
		assertThrows(UnsupportedOperationException.class, () -> enfermaria.getInternacoes().clear());
		assertThrows(UnsupportedOperationException.class, () -> marcos.getProcedimentos().clear());
		assertThrows(UnsupportedOperationException.class, () -> sala.getProcedimentos().clear());
	}

	@Test
	void consultaAgendadaPeloMetodoDoDominioApareceNaLista() {
		ConsultaRotina consulta = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));

		ana.adicionarConsulta(consulta);

		assertEquals(1, ana.getConsultas().size());
		assertEquals(consulta, ana.getConsultas().get(0));
	}

}
