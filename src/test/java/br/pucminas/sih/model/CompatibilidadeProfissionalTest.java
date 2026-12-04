package br.pucminas.sih.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.sih.exception.ProfissionalIncompativelException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompatibilidadeProfissionalTest {

	private static final LocalDateTime PREVISTO = Fixtures.QUARTA.atTime(14, 0);

	private Paciente ana;
	private ClinicoGeral rafael;
	private Especialista helena;
	private Cirurgiao marcos;
	private SalaCirurgica sala;

	@BeforeEach
	void preparar() {
		ana = Fixtures.paciente("Ana Beatriz Moreira", "123.456.789-00");
		rafael = Fixtures.clinicoDeQuarta();
		helena = Fixtures.cardiologistaDeQuarta();
		marcos = Fixtures.cirurgiaoDeQuarta();
		sala = Fixtures.salaCirurgica("SC-01");
	}

	private ProcedimentoCirurgico procedimento(ProfissionalSaude profissional, AreaCirurgica area) {
		return new ProcedimentoCirurgico(ana, profissional, sala, "Artroscopia de joelho", TipoCirurgia.ELETIVA, area, PREVISTO, 90, null);
	}

	@Test
	void consultaDeRotinaSoComClinicoGeral() {
		ConsultaRotina comClinico = Fixtures.rotina(ana, rafael, Fixtures.QUARTA, LocalTime.of(9, 0));
		ConsultaRotina comEspecialista = Fixtures.rotina(ana, helena, Fixtures.QUARTA, LocalTime.of(9, 0));

		assertDoesNotThrow(comClinico::validarRealizacao);
		ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class, comEspecialista::validarRealizacao);
		assertEquals("Consulta de rotina só pode ser feita por um clínico geral.", erro.getMessage());
	}

	@Test
	void consultaEspecializadaExigeAMesmaEspecialidade() {
		ConsultaEspecializada cardiologia = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(10, 0));
		ConsultaEspecializada neurologia = new ConsultaEspecializada(ana, helena, Especialidade.NEUROLOGIA, Fixtures.QUARTA, LocalTime.of(10, 0), "Enxaqueca");
		ConsultaEspecializada comClinico = Fixtures.cardiologia(ana, rafael, Fixtures.QUARTA, LocalTime.of(10, 0));

		assertDoesNotThrow(cardiologia::validarRealizacao);
		assertThrows(ProfissionalIncompativelException.class, neurologia::validarRealizacao);
		assertThrows(ProfissionalIncompativelException.class, comClinico::validarRealizacao);
		assertThrows(ProfissionalIncompativelException.class, () -> helena.adicionarConsulta(neurologia));
		assertTrue(helena.getConsultas().isEmpty());
	}

	@Test
	void procedimentoCirurgicoSoComCirurgiao() {
		assertThrows(ProfissionalIncompativelException.class, () -> procedimento(rafael, AreaCirurgica.ORTOPEDICA).validarRealizacao());
		assertThrows(ProfissionalIncompativelException.class, () -> procedimento(helena, AreaCirurgica.ORTOPEDICA).validarRealizacao());
		assertThrows(ProfissionalIncompativelException.class, () -> rafael.adicionarProcedimento(procedimento(rafael, AreaCirurgica.ORTOPEDICA)));
	}

	@Test
	void cirurgiaoSoRealizaProcedimentoDaSuaArea() {
		ProcedimentoCirurgico ortopedico = procedimento(marcos, AreaCirurgica.ORTOPEDICA);
		ProcedimentoCirurgico cardiaco = procedimento(marcos, AreaCirurgica.CARDIOVASCULAR);

		assertTrue(marcos.habilitadoPara(AreaCirurgica.ORTOPEDICA));
		assertFalse(marcos.habilitadoPara(AreaCirurgica.CARDIOVASCULAR));
		assertDoesNotThrow(ortopedico::validarRealizacao);
		ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class, () -> marcos.adicionarProcedimento(cardiaco));
		assertTrue(erro.getMessage().contains("CARDIOVASCULAR"));
		assertFalse(marcos.getProcedimentos().contains(cardiaco));
	}

}
