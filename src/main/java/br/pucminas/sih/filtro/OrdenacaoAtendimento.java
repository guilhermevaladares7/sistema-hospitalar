package br.pucminas.sih.filtro;

import br.pucminas.sih.model.Atendimento;
import java.util.Comparator;

public enum OrdenacaoAtendimento {

	MAIS_RECENTES(Comparator.comparing(Atendimento::getDataReferencia).reversed()),
	MAIS_ANTIGOS(Comparator.comparing(Atendimento::getDataReferencia)),
	PACIENTE(Comparator.comparing(atendimento -> atendimento.getPaciente().getNome())),
	PROFISSIONAL(Comparator.comparing(atendimento -> atendimento.getProfissional().getNome())),
	MODALIDADE(Comparator.comparing(Atendimento::getTipoAtendimento));

	private final Comparator<Atendimento> comparador;

	OrdenacaoAtendimento(Comparator<Atendimento> comparador) {
		this.comparador = comparador;
	}

	public Comparator<Atendimento> getComparador() {
		return comparador;
	}

}
