package br.pucminas.sih.dto;

import br.pucminas.sih.model.Atendimento;
import br.pucminas.sih.model.TipoAtendimento;
import java.time.LocalDate;

public record AtendimentoResponse(
		Long id,
		TipoAtendimento tipo,
		String tipoDescricao,
		Long pacienteId,
		String pacienteNome,
		Long profissionalId,
		String profissionalNome,
		LocalDate data,
		String situacao,
		String resumo,
		String observacoes) {

	public static AtendimentoResponse de(Atendimento atendimento) {
		return new AtendimentoResponse(atendimento.getId(), atendimento.getTipoAtendimento(), atendimento.getTipoAtendimento().getDescricao(), atendimento.getPaciente().getId(), atendimento.getPaciente().getNome(), atendimento.getProfissional().getId(), atendimento.getProfissional().getNome(), atendimento.getDataReferencia(), atendimento.getSituacaoAtual(), atendimento.getResumo(), atendimento.getObservacoes());
	}

}
