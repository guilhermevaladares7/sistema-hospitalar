package br.pucminas.sih.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AltaRequest(
		@NotNull LocalDate dataAlta,
		@Size(max = 2000) String observacoes) {

	public AltaRequest(LocalDate dataAlta) {
		this(dataAlta, null);
	}

}
