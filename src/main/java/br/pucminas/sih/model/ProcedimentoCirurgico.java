package br.pucminas.sih.model;

import br.pucminas.sih.exception.AtendimentoIndisponivelException;
import br.pucminas.sih.exception.ProfissionalIncompativelException;
import br.pucminas.sih.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class ProcedimentoCirurgico extends Atendimento {

	private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	@Column(nullable = false)
	private String descricao;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TipoCirurgia tipoCirurgia;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AreaCirurgica areaCirurgica;

	@ManyToOne(optional = false)
	@JoinColumn(name = "sala_cirurgica_id")
	private SalaCirurgica salaCirurgica;

	@Column(nullable = false)
	private int duracaoPrevistaMinutos;

	@Column(length = 2000)
	private String observacoesPreOperatorias;

	@Column(length = 2000)
	private String observacoesPosOperatorias;

	@Column(nullable = false)
	private LocalDateTime dataHoraPrevista;

	private LocalDateTime dataHoraInicio;

	private LocalDateTime dataHoraFim;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private SituacaoProcedimento situacao;

	protected ProcedimentoCirurgico() {
	}

	public ProcedimentoCirurgico(Paciente paciente, ProfissionalSaude profissional, SalaCirurgica salaCirurgica, String descricao, TipoCirurgia tipoCirurgia, AreaCirurgica areaCirurgica, LocalDateTime dataHoraPrevista, int duracaoPrevistaMinutos, String observacoesPreOperatorias) {
		super(paciente, profissional);
		if (salaCirurgica == null) {
			throw new RegraNegocioException("O procedimento precisa de uma sala cirúrgica.");
		}
		if (areaCirurgica == null) {
			throw new RegraNegocioException("O procedimento precisa ter uma área cirúrgica.");
		}
		if (duracaoPrevistaMinutos <= 0) {
			throw new RegraNegocioException("A duração prevista do procedimento precisa ser maior que zero.");
		}
		if (descricao == null || descricao.isBlank()) {
			throw new RegraNegocioException("O procedimento precisa ter uma descrição.");
		}
		if (tipoCirurgia == null) {
			throw new RegraNegocioException("O procedimento precisa ter um tipo de cirurgia.");
		}
		if (dataHoraPrevista == null) {
			throw new RegraNegocioException("O procedimento precisa ter data e hora previstas.");
		}
		this.descricao = descricao;
		this.tipoCirurgia = tipoCirurgia;
		this.areaCirurgica = areaCirurgica;
		this.salaCirurgica = salaCirurgica;
		this.dataHoraPrevista = dataHoraPrevista;
		this.duracaoPrevistaMinutos = duracaoPrevistaMinutos;
		this.observacoesPreOperatorias = observacoesPreOperatorias;
		this.situacao = SituacaoProcedimento.AGENDADO;
	}

	@Override
	public void validarRealizacao() {
		if (!profissional.realizaProcedimentoCirurgico()) {
			throw new ProfissionalIncompativelException("Procedimento cirúrgico só pode ser feito por um cirurgião.");
		}
		if (!profissional.habilitadoPara(areaCirurgica)) {
			throw new ProfissionalIncompativelException("O cirurgião " + profissional.getNome() + " não é habilitado para procedimentos da área " + areaCirurgica + ".");
		}
		if (profissional.possuiOutroProcedimentoNoHorario(this)) {
			throw new AtendimentoIndisponivelException("O cirurgião já tem um procedimento previsto para esse período.");
		}
		if (salaCirurgica.possuiOutraReservaNoPeriodo(this)) {
			throw new AtendimentoIndisponivelException("A sala cirúrgica " + salaCirurgica.getNumero() + " já está reservada para outro procedimento nesse período.");
		}
		if (paciente.possuiOutroAtendimentoNoPeriodo(this, dataHoraPrevista, getFimPrevisto())) {
			throw new AtendimentoIndisponivelException("O paciente já possui outro atendimento nesse período.");
		}
	}

	public LocalDateTime getFimPrevisto() {
		return dataHoraPrevista.plusMinutes(duracaoPrevistaMinutos);
	}

	@Override
	public boolean ocupaPeriodo(LocalDateTime inicio, LocalDateTime fim) {
		if (!situacao.ocupaHorario()) {
			return false;
		}
		return periodosSeSobrepoem(dataHoraPrevista, getFimPrevisto(), inicio, fim);
	}

	@Override
	public TipoAtendimento getTipoAtendimento() {
		return TipoAtendimento.PROCEDIMENTO_CIRURGICO;
	}

	@Override
	public String getSituacaoAtual() {
		return situacao.name();
	}

	public void registrarObservacoesPreOperatorias(String observacoes) {
		if (situacao != SituacaoProcedimento.AGENDADO) {
			throw new RegraNegocioException("As observações pré-operatórias só podem ser registradas antes de iniciar o procedimento.");
		}
		observacoesPreOperatorias = observacoes;
	}

	public void iniciar(LocalDateTime inicio) {
		situacao.validarMudancaPara(SituacaoProcedimento.EM_ANDAMENTO);
		if (inicio == null) {
			throw new RegraNegocioException("Informe a data e hora de início do procedimento.");
		}
		validarRealizacao();
		dataHoraInicio = inicio;
		situacao = SituacaoProcedimento.EM_ANDAMENTO;
	}

	public void concluir(LocalDateTime fim, String observacoesPosOperatorias) {
		situacao.validarMudancaPara(SituacaoProcedimento.CONCLUIDO);
		if (fim == null) {
			throw new RegraNegocioException("Informe a data e hora de término do procedimento.");
		}
		if (fim.isBefore(dataHoraInicio)) {
			throw new RegraNegocioException("O término do procedimento não pode ser antes do início.");
		}
		dataHoraFim = fim;
		this.observacoesPosOperatorias = observacoesPosOperatorias;
		situacao = SituacaoProcedimento.CONCLUIDO;
	}

	public void cancelar() {
		situacao.validarMudancaPara(SituacaoProcedimento.CANCELADO);
		situacao = SituacaoProcedimento.CANCELADO;
	}

	public boolean foiRealizado() {
		if (situacao == SituacaoProcedimento.CONCLUIDO) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public LocalDate getDataReferencia() {
		return dataHoraPrevista.toLocalDate();
	}

	@Override
	public String getResumo() {
		return "Procedimento cirúrgico (" + tipoCirurgia + ") previsto para " + dataHoraPrevista.format(FORMATO_DATA_HORA) + " na sala " + salaCirurgica.getNumero() + " com " + profissional.getNome() + " - " + descricao;
	}

	public String getDescricao() {
		return descricao;
	}

	public TipoCirurgia getTipoCirurgia() {
		return tipoCirurgia;
	}

	public AreaCirurgica getAreaCirurgica() {
		return areaCirurgica;
	}

	public SalaCirurgica getSalaCirurgica() {
		return salaCirurgica;
	}

	public int getDuracaoPrevistaMinutos() {
		return duracaoPrevistaMinutos;
	}

	public String getObservacoesPreOperatorias() {
		return observacoesPreOperatorias;
	}

	public String getObservacoesPosOperatorias() {
		return observacoesPosOperatorias;
	}

	public LocalDateTime getDataHoraPrevista() {
		return dataHoraPrevista;
	}

	public LocalDateTime getDataHoraInicio() {
		return dataHoraInicio;
	}

	public LocalDateTime getDataHoraFim() {
		return dataHoraFim;
	}

	public SituacaoProcedimento getSituacao() {
		return situacao;
	}

}
