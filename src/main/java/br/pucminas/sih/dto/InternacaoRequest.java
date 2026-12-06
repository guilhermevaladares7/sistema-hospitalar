package br.pucminas.sih.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record InternacaoRequest(
		@NotNull Long pacienteId,
		@NotNull Long profissionalId,
		@NotNull Long quartoId,
		@NotNull LocalDate dataEntrada,
		@NotNull LocalDate dataPrevistaAlta,
		boolean comAcompanhante,
		@Size(max = 2000) String observacoes) {

	public InternacaoRequest(Long pacienteId, Long profissionalId, Long quartoId, LocalDate dataEntrada, LocalDate dataPrevistaAlta, boolean comAcompanhante) {
		this(pacienteId, profissionalId, quartoId, dataEntrada, dataPrevistaAlta, comAcompanhante, null);
	}

}
