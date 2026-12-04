package br.pucminas.sih.dto;

import br.pucminas.sih.model.AreaCirurgica;
import br.pucminas.sih.model.ProcedimentoCirurgico;
import br.pucminas.sih.model.SituacaoProcedimento;
import br.pucminas.sih.model.TipoCirurgia;
import java.time.LocalDateTime;

public record ProcedimentoResponse(
		Long id,
		Long pacienteId,
		String pacienteNome,
		Long cirurgiaoId,
		String cirurgiaoNome,
		Long salaCirurgicaId,
		String salaCirurgicaNumero,
		String descricao,
		TipoCirurgia tipoCirurgia,
		AreaCirurgica areaCirurgica,
		SituacaoProcedimento situacao,
		LocalDateTime dataHoraPrevista,
		int duracaoPrevistaMinutos,
		LocalDateTime fimPrevisto,
		LocalDateTime dataHoraInicio,
		LocalDateTime dataHoraFim,
		String observacoesPreOperatorias,
		String observacoesPosOperatorias) {

	public static ProcedimentoResponse de(ProcedimentoCirurgico procedimento) {
		return new ProcedimentoResponse(procedimento.getId(), procedimento.getPaciente().getId(), procedimento.getPaciente().getNome(), procedimento.getProfissional().getId(), procedimento.getProfissional().getNome(), procedimento.getSalaCirurgica().getId(), procedimento.getSalaCirurgica().getNumero(), procedimento.getDescricao(), procedimento.getTipoCirurgia(), procedimento.getAreaCirurgica(), procedimento.getSituacao(), procedimento.getDataHoraPrevista(), procedimento.getDuracaoPrevistaMinutos(), procedimento.getFimPrevisto(), procedimento.getDataHoraInicio(), procedimento.getDataHoraFim(), procedimento.getObservacoesPreOperatorias(), procedimento.getObservacoesPosOperatorias());
	}

}
