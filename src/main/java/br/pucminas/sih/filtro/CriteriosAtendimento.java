package br.pucminas.sih.filtro;

import br.pucminas.sih.model.Atendimento;
import br.pucminas.sih.model.TipoAtendimento;
import java.time.LocalDate;

public final class CriteriosAtendimento {

	private CriteriosAtendimento() {
	}

	public static <T extends Atendimento> Criterio<T> doPaciente(Long pacienteId) {
		return atendimento -> atendimento.getPaciente().getId().equals(pacienteId);
	}

	public static <T extends Atendimento> Criterio<T> doProfissional(Long profissionalId) {
		return atendimento -> atendimento.getProfissional().getId().equals(profissionalId);
	}

	public static <T extends Atendimento> Criterio<T> naSituacao(String situacao) {
		return atendimento -> atendimento.getSituacaoAtual().equalsIgnoreCase(situacao);
	}

	public static <T extends Atendimento> Criterio<T> daModalidade(TipoAtendimento tipo) {
		return atendimento -> atendimento.getTipoAtendimento() == tipo;
	}

	public static <T extends Atendimento> Criterio<T> naData(LocalDate data) {
		return atendimento -> atendimento.getDataReferencia().equals(data);
	}

	public static <T extends Atendimento> Criterio<T> noPeriodo(LocalDate inicio, LocalDate fim) {
		return atendimento -> !atendimento.getDataReferencia().isBefore(inicio) && !atendimento.getDataReferencia().isAfter(fim);
	}

}
