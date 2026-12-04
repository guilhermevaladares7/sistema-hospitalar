package br.pucminas.sih.filtro;

import br.pucminas.sih.model.AtendimentoEmergencia;
import java.util.Comparator;

public enum OrdenacaoEmergencia {

	PRIORIDADE(AtendimentoEmergencia.ORDEM_DE_ATENDIMENTO),
	CHEGADA(Comparator.comparing(AtendimentoEmergencia::getDataHoraChegada)),
	PACIENTE(Comparator.comparing(atendimento -> atendimento.getPaciente().getNome()));

	private final Comparator<AtendimentoEmergencia> comparador;

	OrdenacaoEmergencia(Comparator<AtendimentoEmergencia> comparador) {
		this.comparador = comparador;
	}

	public Comparator<AtendimentoEmergencia> getComparador() {
		return comparador;
	}

}
