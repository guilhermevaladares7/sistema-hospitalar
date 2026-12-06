package br.pucminas.sih.model;

import br.pucminas.sih.exception.AtendimentoIndisponivelException;
import br.pucminas.sih.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class SalaCirurgica {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String numero;

	@Column(nullable = false)
	private int andar;

	@OneToMany(mappedBy = "salaCirurgica")
	private List<ProcedimentoCirurgico> procedimentos = new ArrayList<>();

	protected SalaCirurgica() {
	}

	public SalaCirurgica(String numero, int andar) {
		if (numero == null || numero.isBlank()) {
			throw new RegraNegocioException("A sala cirúrgica precisa ter um número.");
		}
		this.numero = numero;
		this.andar = andar;
	}

	public boolean estaReservadaNoPeriodo(LocalDateTime inicio, LocalDateTime fim) {
		for (ProcedimentoCirurgico procedimento : procedimentos) {
			if (procedimento.ocupaPeriodo(inicio, fim)) {
				return true;
			}
		}
		return false;
	}

	public boolean possuiOutraReservaNoPeriodo(ProcedimentoCirurgico procedimento) {
		for (ProcedimentoCirurgico outro : procedimentos) {
			if (outro != procedimento && outro.ocupaPeriodo(procedimento.getDataHoraPrevista(), procedimento.getFimPrevisto())) {
				return true;
			}
		}
		return false;
	}

	public void reservar(ProcedimentoCirurgico procedimento) {
		if (procedimento.getSalaCirurgica() != this) {
			throw new RegraNegocioException("Esse procedimento foi marcado para outra sala cirúrgica.");
		}
		if (procedimentos.contains(procedimento)) {
			throw new RegraNegocioException("Esse procedimento já está reservado na sala " + numero + ".");
		}
		if (possuiOutraReservaNoPeriodo(procedimento)) {
			throw new AtendimentoIndisponivelException("A sala cirúrgica " + numero + " já está reservada para outro procedimento nesse período.");
		}
		procedimentos.add(procedimento);
	}

	public int getQuantidadeReservasAtivas() {
		int quantidade = 0;
		for (ProcedimentoCirurgico procedimento : procedimentos) {
			if (procedimento.getSituacao().ocupaHorario()) {
				quantidade++;
			}
		}
		return quantidade;
	}

	public Long getId() {
		return id;
	}

	public String getNumero() {
		return numero;
	}

	public int getAndar() {
		return andar;
	}

	public List<ProcedimentoCirurgico> getProcedimentos() {
		return Collections.unmodifiableList(procedimentos);
	}

}
