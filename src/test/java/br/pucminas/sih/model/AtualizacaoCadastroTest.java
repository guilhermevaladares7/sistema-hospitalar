package br.pucminas.sih.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.pucminas.sih.exception.RegraNegocioException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AtualizacaoCadastroTest {

	private Paciente ana;
	private Endereco endereco;

	@BeforeEach
	void preparar() {
		ana = Fixtures.paciente("Ana Beatriz Moreira", "123.456.789-00");
		endereco = new Endereco("Avenida Afonso Pena", "3000", null, "Centro", "Belo Horizonte", "MG", "30130-000");
	}

	@Test
	void pacienteAtualizaContatoEEndereco() {
		ana.atualizarDados("Ana Beatriz Lima", LocalDate.of(1991, 3, 14), "(31) 97777-0000", "ana.lima@email.com", endereco);

		assertEquals("Ana Beatriz Lima", ana.getNome());
		assertEquals("(31) 97777-0000", ana.getTelefone());
		assertEquals("ana.lima@email.com", ana.getEmail());
		assertEquals("Avenida Afonso Pena", ana.getEndereco().getLogradouro());
		assertEquals("123.456.789-00", ana.getCpf());
	}

	@Test
	void dataDeNascimentoNoFuturoNaoEhAceita() {
		LocalDate amanha = LocalDate.now().plusDays(1);

		RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> ana.atualizarDados("Ana", amanha, "(31) 97777-0000", "ana@email.com", endereco));

		assertEquals("A data de nascimento não pode ser no futuro.", erro.getMessage());
		assertEquals("Ana Beatriz Moreira", ana.getNome());
	}

	@Test
	void profissionalNaoFicaComNomeEmBranco() {
		ClinicoGeral rafael = Fixtures.clinicoDeQuarta();

		RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> rafael.atualizarContato(" ", "(31) 3290-1002", "rafael@sih.com.br"));

		assertEquals("O nome não pode ficar em branco.", erro.getMessage());
		assertEquals("Dr. Rafael Teixeira", rafael.getNome());
	}

}
