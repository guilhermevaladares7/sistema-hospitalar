package br.pucminas.sih.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

public record PacienteAtualizacaoRequest(
		@NotBlank String nome,
		@NotNull @PastOrPresent LocalDate dataNascimento,
		@NotBlank String telefone,
		@NotBlank @Email String email,
		@NotNull @Valid EnderecoRequest endereco) {
}
