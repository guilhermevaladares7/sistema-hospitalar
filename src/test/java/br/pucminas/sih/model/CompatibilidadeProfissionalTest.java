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

		ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class, comEspecialista::validarRealizacao);

		assertDoesNotThrow(comClinico::validarRealizacao);
		assertEquals("Consulta de rotina só pode ser feita por um clínico geral.", erro.getMessage());
	}

	@Test
	void consultaEspecializadaExigeAMesmaEspecialidade() {
		ConsultaEspecializada cardiologia = Fixtures.cardiologia(ana, helena, Fixtures.QUARTA, LocalTime.of(10, 0));
		ConsultaEspecializada neurologia = new ConsultaEspecializada(ana, helena, Especialidade.NEUROLOGIA, Fixtures.QUARTA, LocalTime.of(10, 0), "Enxaqueca");
		ConsultaEspecializada comClinico = Fixtures.cardiologia(ana, rafael, Fixtures.QUARTA, LocalTime.of(10, 0));

		ProfissionalIncompativelException erroNeurologia = assertThrows(ProfissionalIncompativelException.class, neurologia::validarRealizacao);
		ProfissionalIncompativelException erroComClinico = assertThrows(ProfissionalIncompativelException.class, comClinico::validarRealizacao);
		ProfissionalIncompativelException erroAoAgendar = assertThrows(ProfissionalIncompativelException.class, () -> helena.adicionarConsulta(neurologia));

		assertDoesNotThrow(cardiologia::validarRealizacao);
		assertEquals("O profissional Dra. Helena Duarte não é especialista em NEUROLOGIA.", erroNeurologia.getMessage());
		assertEquals("O profissional Dr. Rafael Teixeira não é especialista em CARDIOLOGIA.", erroComClinico.getMessage());
		assertEquals("O profissional Dra. Helena Duarte não é especialista em NEUROLOGIA.", erroAoAgendar.getMessage());
		assertTrue(helena.getConsultas().isEmpty());
	}

	@Test
	void procedimentoCirurgicoSoComCirurgiao() {
		ProfissionalIncompativelException erroClinico = assertThrows(ProfissionalIncompativelException.class, () -> procedimento(rafael, AreaCirurgica.ORTOPEDICA).validarRealizacao());
		ProfissionalIncompativelException erroEspecialista = assertThrows(ProfissionalIncompativelException.class, () -> procedimento(helena, AreaCirurgica.ORTOPEDICA).validarRealizacao());
		ProfissionalIncompativelException erroAoAgendar = assertThrows(ProfissionalIncompativelException.class, () -> rafael.adicionarProcedimento(procedimento(rafael, AreaCirurgica.ORTOPEDICA)));

		assertEquals("Procedimento cirúrgico só pode ser feito por um cirurgião.", erroClinico.getMessage());
		assertEquals("Procedimento cirúrgico só pode ser feito por um cirurgião.", erroEspecialista.getMessage());
		assertEquals("Procedimento cirúrgico só pode ser feito por um cirurgião.", erroAoAgendar.getMessage());
	}

	@Test
	void cirurgiaoSoRealizaProcedimentoDaSuaArea() {
		ProcedimentoCirurgico ortopedico = procedimento(marcos, AreaCirurgica.ORTOPEDICA);
		ProcedimentoCirurgico cardiaco = procedimento(marcos, AreaCirurgica.CARDIOVASCULAR);

		ProfissionalIncompativelException erro = assertThrows(ProfissionalIncompativelException.class, () -> marcos.adicionarProcedimento(cardiaco));

		assertTrue(marcos.habilitadoPara(AreaCirurgica.ORTOPEDICA));
		assertFalse(marcos.habilitadoPara(AreaCirurgica.CARDIOVASCULAR));
		assertDoesNotThrow(ortopedico::validarRealizacao);
		assertEquals("O cirurgião Dr. Marcos Vinícius Prado não é habilitado para procedimentos da área CARDIOVASCULAR.", erro.getMessage());
		assertFalse(marcos.getProcedimentos().contains(cardiaco));
	}

}
