package br.pucminas.sih.model;

import br.pucminas.sih.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Pessoa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected Long id;

	@Column(nullable = false)
	protected String nome;

	@Column(nullable = false)
	protected String telefone;

	@Column(nullable = false)
	protected String email;

	protected Pessoa() {
	}

	protected Pessoa(String nome, String telefone, String email) {
		this.nome = nome;
		this.telefone = telefone;
		this.email = email;
	}

	public void atualizarContato(String nome, String telefone, String email) {
		if (nome == null || nome.isBlank()) {
			throw new RegraNegocioException("O nome não pode ficar em branco.");
		}
		if (telefone == null || telefone.isBlank()) {
			throw new RegraNegocioException("O telefone não pode ficar em branco.");
		}
		if (email == null || email.isBlank()) {
			throw new RegraNegocioException("O e-mail não pode ficar em branco.");
		}
		this.nome = nome;
		this.telefone = telefone;
		this.email = email;
	}

	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}
