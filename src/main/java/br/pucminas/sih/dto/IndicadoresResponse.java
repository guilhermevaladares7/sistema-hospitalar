package br.pucminas.sih.dto;

import br.pucminas.sih.model.SituacaoQuarto;
import br.pucminas.sih.model.TipoAtendimento;
import java.time.LocalDate;
import java.util.Map;

public record IndicadoresResponse(
		LocalDate inicio,
		LocalDate fim,
		long consultasRealizadas,
		Map<TipoAtendimento, Long> atendimentosPorModalidade,
		Map<SituacaoQuarto, Long> quartosPorSituacao,
		Map<String, Long> atendimentosPorProfissional) {
}
