package br.pucminas.sih.dto;

import br.pucminas.sih.model.AreaCirurgica;
import br.pucminas.sih.model.TipoCirurgia;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ProcedimentoRequest(
		@NotNull Long pacienteId,
		@NotNull Long cirurgiaoId,
		@NotNull Long salaCirurgicaId,
		@NotBlank String descricao,
		@NotNull TipoCirurgia tipoCirurgia,
		@NotNull AreaCirurgica areaCirurgica,
		@NotNull @FutureOrPresent LocalDateTime dataHoraPrevista,
		@Positive int duracaoPrevistaMinutos,
		@Size(max = 2000) String observacoesPreOperatorias) {
}
