package br.pucminas.sih.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDate;
import java.time.LocalDateTime;

@MappedSuperclass
public abstract class Atendimento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "paciente_id")
	protected Paciente paciente;

	@ManyToOne(optional = false)
	@JoinColumn(name = "profissional_id")
	protected ProfissionalSaude profissional;

	@Column(length = 2000)
	protected String observacoes;

	protected Atendimento() {
	}

	protected Atendimento(Paciente paciente, ProfissionalSaude profissional) {
		this.paciente = paciente;
		this.profissional = profissional;
	}

	public void registrarObservacao(String texto) {
		if (texto == null || texto.isBlank()) {
			return;
		}
		if (observacoes == null || observacoes.isBlank()) {
			observacoes = texto;
		} else {
			observacoes = observacoes + "\n" + texto;
		}
	}

	public abstract void validarRealizacao();

	public abstract LocalDate getDataReferencia();

	public abstract String getResumo();

	public abstract TipoAtendimento getTipoAtendimento();

	public abstract String getSituacaoAtual();

	public boolean ocupaPeriodo(LocalDateTime inicio, LocalDateTime fim) {
		return false;
	}

	protected static boolean periodosSeSobrepoem(LocalDateTime inicio, LocalDateTime fim, LocalDateTime outroInicio, LocalDateTime outroFim) {
		if (inicio.isBefore(outroFim) && outroInicio.isBefore(fim)) {
			return true;
		} else {
			return false;
		}
	}

	public Long getId() {
		return id;
	}

	public Paciente getPaciente() {
		return paciente;
	}

	public ProfissionalSaude getProfissional() {
		return profissional;
	}

	public String getObservacoes() {
		return observacoes;
	}

}
