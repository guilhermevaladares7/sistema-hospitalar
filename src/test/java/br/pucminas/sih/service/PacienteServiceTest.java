package br.pucminas.sih.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.pucminas.sih.dto.EnderecoRequest;
import br.pucminas.sih.dto.HistoricoResponse;
import br.pucminas.sih.dto.PacienteAtualizacaoRequest;
import br.pucminas.sih.dto.PacienteResponse;
import br.pucminas.sih.exception.RecursoNaoEncontradoException;
import br.pucminas.sih.exception.RegraNegocioException;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PacienteServiceTest {

	@Autowired
	private PacienteService pacienteService;

	@Autowired
	private EntityManager entityManager;

	@Test
	void cadastraEBuscaPaciente() {
		PacienteResponse cadastrado = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00"));
		entityManager.flush();
		entityManager.clear();

		PacienteResponse encontrado = pacienteService.buscar(cadastrado.id());

		assertEquals("Ana Beatriz Moreira", encontrado.nome());
		assertEquals("123.456.789-00", encontrado.cpf());
		assertEquals("Belo Horizonte", encontrado.endereco().cidade());
		assertFalse(encontrado.possuiInternacaoAtiva());
		assertEquals(cadastrado.id(), pacienteService.buscarPorCpf("123.456.789-00").id());
		assertEquals(1, pacienteService.listar().size());
	}

	@Test
	void atualizaDadosDoPacienteMantendoOCpf() {
		PacienteResponse cadastrado = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00"));
		EnderecoRequest novoEndereco = new EnderecoRequest("Avenida Afonso Pena", "3000", null, "Centro", "Contagem", "MG", "32010-000");
		PacienteAtualizacaoRequest dados = new PacienteAtualizacaoRequest("Ana Beatriz Moreira Lima", LocalDate.of(1991, 3, 15), "(31) 97777-0000", "ana.lima@email.com", novoEndereco);

		pacienteService.atualizar(cadastrado.id(), dados);
		entityManager.flush();
		entityManager.clear();
		PacienteResponse atualizado = pacienteService.buscar(cadastrado.id());

		assertEquals("Ana Beatriz Moreira Lima", atualizado.nome());
		assertEquals("123.456.789-00", atualizado.cpf());
		assertEquals(LocalDate.of(1991, 3, 15), atualizado.dataNascimento());
		assertEquals("(31) 97777-0000", atualizado.telefone());
		assertEquals("ana.lima@email.com", atualizado.email());
		assertEquals("Contagem", atualizado.endereco().cidade());
	}

	@Test
	void naoAtualizaPacienteInexistente() {
		EnderecoRequest endereco = new EnderecoRequest("Rua dos Timbiras", "1200", null, "Funcionários", "Belo Horizonte", "MG", "30140-060");
		PacienteAtualizacaoRequest dados = new PacienteAtualizacaoRequest("Ana", LocalDate.of(1991, 3, 14), "(31) 98812-3401", "ana@email.com", endereco);

		RecursoNaoEncontradoException erro = assertThrows(RecursoNaoEncontradoException.class, () -> pacienteService.atualizar(9999L, dados));

		assertTrue(erro.getMessage().contains("9999"));
	}

	@Test
	void naoCadastraCpfRepetido() {
		pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00"));

		assertThrows(RegraNegocioException.class, () -> pacienteService.cadastrar(Dados.paciente("Outra Ana", "123.456.789-00")));
	}

	@Test
	void pacienteInexistenteLancaNaoEncontrado() {
		assertThrows(RecursoNaoEncontradoException.class, () -> pacienteService.buscar(9999L));
		assertThrows(RecursoNaoEncontradoException.class, () -> pacienteService.buscarPorCpf("000.000.000-00"));
		assertThrows(RecursoNaoEncontradoException.class, () -> pacienteService.buscarHistorico(9999L));
	}

	@Test
	void historicoDePacienteNovoVemVazio() {
		PacienteResponse paciente = pacienteService.cadastrar(Dados.paciente("Ana Beatriz Moreira", "123.456.789-00"));

		HistoricoResponse historico = pacienteService.buscarHistorico(paciente.id());

		assertEquals(paciente.id(), historico.paciente().id());
		assertTrue(historico.atendimentos().isEmpty());
		assertTrue(historico.encaminhamentos().isEmpty());
	}

}
