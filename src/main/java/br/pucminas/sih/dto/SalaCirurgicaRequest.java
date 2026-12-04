package br.pucminas.sih.dto;

import jakarta.validation.constraints.NotBlank;

public record SalaCirurgicaRequest(
		@NotBlank String numero,
		int andar) {
}
