package br.pucminas.sih.dto;

import br.pucminas.sih.model.Atendimento;
import br.pucminas.sih.model.TipoAtendimento;
import java.time.LocalDate;

public record RegistroHistoricoResponse(
		Long id,
		TipoAtendimento tipo,
		LocalDate data,
		String situacao,
		String profissionalNome,
		String resumo,
		String observacoes) {

	public static RegistroHistoricoResponse de(Atendimento atendimento) {
		return new RegistroHistoricoResponse(atendimento.getId(), atendimento.getTipoAtendimento(), atendimento.getDataReferencia(), atendimento.getSituacaoAtual(), atendimento.getProfissional().getNome(), atendimento.getResumo(), atendimento.getObservacoes());
	}

}
