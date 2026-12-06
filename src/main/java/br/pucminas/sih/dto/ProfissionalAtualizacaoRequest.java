package br.pucminas.sih.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfissionalAtualizacaoRequest(
		@NotBlank String nome,
		@NotBlank String telefone,
		@NotBlank @Email String email) {
}
