package br.pucminas.sih.model;

import br.pucminas.sih.exception.ProfissionalIncompativelException;
import br.pucminas.sih.exception.RegraNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categoria", discriminatorType = DiscriminatorType.STRING)
public abstract class ProfissionalSaude extends Pessoa {

	@Column(nullable = false, unique = true)
	private String registroProfissional;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "profissional_id")
	private List<Disponibilidade> disponibilidades = new ArrayList<>();

	@OneToMany(mappedBy = "profissional")
	private List<Consulta> consultas = new ArrayList<>();

	@OneToMany(mappedBy = "profissional")
	private List<Internacao> internacoes = new ArrayList<>();

	protected ProfissionalSaude() {
	}

	protected ProfissionalSaude(String nome, String registroProfissional, String telefone, String email) {
		super(nome, telefone, email);
		this.registroProfissional = registroProfissional;
	}

	public abstract CategoriaProfissional getCategoria();

	public boolean podeEncaminhar() {
		return false;
	}

	public boolean atuaEm(Especialidade especialidade) {
		return false;
	}

	public boolean realizaConsultaDeRotina() {
		return false;
	}

	public boolean realizaProcedimentoCirurgico() {
		return false;
	}

	public boolean habilitadoPara(AreaCirurgica areaCirurgica) {
		return false;
	}

	public boolean possuiOutroProcedimentoNoHorario(ProcedimentoCirurgico procedimento) {
		return false;
	}

	public Encaminhamento encaminhar(ConsultaRotina consulta, Especialidade especialidadeDestino, String motivo, LocalDate data) {
		if (!podeEncaminhar()) {
			throw new RegraNegocioException("Somente um clínico geral pode encaminhar pacientes.");
		}
		if (consulta.getProfissional() != this) {
			throw new RegraNegocioException("O clínico só pode encaminhar a partir das suas próprias consultas.");
		}
		if (consulta.getSituacao() != SituacaoConsulta.CONCLUIDA) {
			throw new RegraNegocioException("Só é possível encaminhar a partir de uma consulta de rotina concluída.");
		}
		return new Encaminhamento(consulta, this, especialidadeDestino, motivo, data);
	}

	public void adicionarDisponibilidade(Disponibilidade disponibilidade) {
		disponibilidades.add(disponibilidade);
	}

	public void adicionarConsulta(Consulta consulta) {
		if (consulta.getProfissional() != this) {
			throw new RegraNegocioException("Essa consulta é de outro profissional.");
		}
		if (consultas.contains(consulta)) {
			throw new RegraNegocioException("Essa consulta já está na agenda do profissional.");
		}
		consulta.validarRealizacao();
		consultas.add(consulta);
	}

	public void adicionarProcedimento(ProcedimentoCirurgico procedimento) {
		throw new ProfissionalIncompativelException("Procedimento cirúrgico só pode ser feito por um cirurgião.");
	}

	public void adicionarInternacao(Internacao internacao) {
		internacoes.add(internacao);
	}

	public boolean atendeNoHorario(LocalDate data, LocalTime horario) {
		for (Disponibilidade disponibilidade : disponibilidades) {
			if (disponibilidade.contem(data, horario)) {
				return true;
			}
		}
		return false;
	}

	public boolean possuiConsultaNoHorario(LocalDate data, LocalTime horario) {
		for (Consulta consulta : consultas) {
			if (consulta.conflitaCom(data, horario)) {
				return true;
			}
		}
		return false;
	}

	public boolean possuiOutraConsultaNoHorario(Consulta consulta) {
		for (Consulta outra : consultas) {
			if (outra != consulta && outra.conflitaCom(consulta.getData(), consulta.getHorario())) {
				return true;
			}
		}
		return false;
	}

	public boolean estaDisponivel(LocalDate data, LocalTime horario) {
		if (!atendeNoHorario(data, horario)) {
			return false;
		}
		if (possuiConsultaNoHorario(data, horario)) {
			return false;
		} else {
			return true;
		}
	}

	public String getRegistroProfissional() {
		return registroProfissional;
	}

	public List<Disponibilidade> getDisponibilidades() {
		return Collections.unmodifiableList(disponibilidades);
	}

	public List<Consulta> getConsultas() {
		return Collections.unmodifiableList(consultas);
	}

	public List<Internacao> getInternacoes() {
		return Collections.unmodifiableList(internacoes);
	}

}
