package br.pucminas.sih.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.sih.exception.AtendimentoIndisponivelException;
import br.pucminas.sih.exception.QuartoSemVagasException;
import br.pucminas.sih.exception.RegraNegocioException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OcupacaoQuartoTest {

	private static final LocalDate ENTRADA = LocalDate.of(2026, 10, 14);

	private Especialista helena;
	private Paciente ana;
	private Paciente carlos;
	private Paciente marina;

	@BeforeEach
	void preparar() {
		helena = Fixtures.cardiologistaDeQuarta();
		ana = Fixtures.paciente("Ana Beatriz Moreira", "123.456.789-00");
		carlos = Fixtures.paciente("Carlos Eduardo Lima", "234.567.890-11");
		marina = Fixtures.paciente("Marina Costa Ribeiro", "567.890.123-44");
	}

	private Internacao internar(Paciente paciente, Quarto quarto) {
		Internacao internacao = new Internacao(paciente, helena, quarto, ENTRADA, ENTRADA.plusDays(3), false);
		internacao.validarRealizacao();
		quarto.ocupar(internacao);
		paciente.adicionarInternacao(internacao);
		return internacao;
	}

	@Test
	void controlaVagasAteACapacidadeMaxima() {
		Enfermaria enfermaria = Fixtures.enfermaria("101", 2);

		assertEquals(2, enfermaria.getVagasDisponiveis());
		internar(ana, enfermaria);
		assertEquals(1, enfermaria.getVagasDisponiveis());
		assertTrue(enfermaria.temVaga());
		assertEquals(SituacaoQuarto.DISPONIVEL, enfermaria.getSituacao());

		internar(carlos, enfermaria);
		assertEquals(0, enfermaria.getVagasDisponiveis());
		assertFalse(enfermaria.temVaga());
		assertEquals(SituacaoQuarto.OCUPADO, enfermaria.getSituacao());
	}

	@Test
	void naoInternaEmQuartoSemVagas() {
		Apartamento apartamento = Fixtures.apartamento("301", TipoLeito.PADRAO, false);
		internar(ana, apartamento);
		Internacao semVaga = new Internacao(carlos, helena, apartamento, ENTRADA, ENTRADA.plusDays(2), false);

		QuartoSemVagasException erro = assertThrows(QuartoSemVagasException.class, semVaga::validarRealizacao);
		QuartoSemVagasException erroAoOcupar = assertThrows(QuartoSemVagasException.class, () -> apartamento.ocupar(semVaga));

		assertEquals("O quarto 301 não possui vagas disponíveis.", erro.getMessage());
		assertEquals("O quarto 301 não possui vagas disponíveis.", erroAoOcupar.getMessage());
		assertEquals(1, apartamento.getOcupacaoAtual());
	}

	@Test
	void ocupacaoNuncaPassaDaCapacidade() {
		Uti uti = Fixtures.uti("401", 2, false);
		internar(ana, uti);
		internar(carlos, uti);

		QuartoSemVagasException erro = assertThrows(QuartoSemVagasException.class, () -> internar(marina, uti));

		assertEquals("O quarto 401 não possui vagas disponíveis.", erro.getMessage());
		assertEquals(uti.getCapacidadeMaxima(), uti.getOcupacaoAtual());
	}

	@Test
	void altaLiberaVagaEAtualizaSituacao() {
		Apartamento apartamento = Fixtures.apartamento("302", TipoLeito.ELETRICO, true);
		Internacao internacao = internar(ana, apartamento);
		assertEquals(SituacaoQuarto.OCUPADO, apartamento.getSituacao());

		internacao.darAlta(ENTRADA.plusDays(2));

		assertEquals(SituacaoQuarto.DISPONIVEL, apartamento.getSituacao());
		assertEquals(1, apartamento.getVagasDisponiveis());
		assertEquals("FINALIZADA", internacao.getSituacaoAtual());
		assertEquals(ENTRADA.plusDays(2), internacao.getDataEfetivaAlta());
		internar(carlos, apartamento);
		assertEquals(SituacaoQuarto.OCUPADO, apartamento.getSituacao());
	}

	@Test
	void historicoGuardaEntradaSaidaEQuarto() {
		Enfermaria enfermaria = Fixtures.enfermaria("103", 4);
		Internacao internacao = internar(ana, enfermaria);
		internacao.darAlta(ENTRADA.plusDays(4));

		Internacao registrada = ana.getHistorico().getInternacoes().get(0);
		assertEquals(ENTRADA, registrada.getDataEntrada());
		assertEquals(ENTRADA.plusDays(4), registrada.getDataEfetivaAlta());
		assertEquals("103", registrada.getQuarto().getNumero());
		assertTrue(registrada.getResumo().contains("quarto 103"));
	}

	@Test
	void pacienteNaoTemDuasInternacoesAtivas() {
		internar(ana, Fixtures.enfermaria("101", 4));
		Internacao segunda = new Internacao(ana, helena, Fixtures.enfermaria("102", 4), ENTRADA.plusDays(1), ENTRADA.plusDays(3), false);

		AtendimentoIndisponivelException erro = assertThrows(AtendimentoIndisponivelException.class, segunda::validarRealizacao);
		AtendimentoIndisponivelException erroAoAdicionar = assertThrows(AtendimentoIndisponivelException.class, () -> ana.adicionarInternacao(segunda));

		assertEquals("O paciente já possui uma internação ativa.", erro.getMessage());
		assertEquals("O paciente já possui uma internação ativa.", erroAoAdicionar.getMessage());
	}

	@Test
	void depoisDaAltaPodeSerInternadoDeNovo() {
		Internacao primeira = internar(ana, Fixtures.enfermaria("101", 4));
		primeira.darAlta(ENTRADA.plusDays(1));

		Internacao segunda = internar(ana, Fixtures.enfermaria("102", 4));

		assertTrue(segunda.estaAtiva());
		assertEquals(2, ana.getInternacoes().size());
	}

	@Test
	void evolucaoDaInternacaoNaoPodeFicarEmBranco() {
		Internacao internacao = internar(ana, Fixtures.enfermaria("101", 4));

		RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> internacao.registrarEvolucao(" "));
		internacao.registrarEvolucao("Paciente estável.");

		assertEquals("A observação não pode ficar em branco.", erro.getMessage());
		assertEquals("Paciente estável.", internacao.getObservacoes());
	}

	@Test
	void naoDaAltaDuasVezes() {
		Internacao internacao = internar(ana, Fixtures.enfermaria("101", 4));
		internacao.darAlta(ENTRADA.plusDays(1));

		assertThrows(RegraNegocioException.class, () -> internacao.darAlta(ENTRADA.plusDays(2)));
	}

}
