package br.pucminas.sih.service;

import br.pucminas.sih.dto.AtendimentoResponse;
import br.pucminas.sih.filtro.Criterio;
import br.pucminas.sih.filtro.CriteriosAtendimento;
import br.pucminas.sih.filtro.OrdenacaoAtendimento;
import br.pucminas.sih.filtro.Selecao;
import br.pucminas.sih.model.Atendimento;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.repository.AtendimentoEmergenciaRepository;
import br.pucminas.sih.repository.ConsultaRepository;
import br.pucminas.sih.repository.InternacaoRepository;
import br.pucminas.sih.repository.PacienteRepository;
import br.pucminas.sih.repository.ProcedimentoCirurgicoRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AtendimentoService {

	private final ConsultaRepository consultaRepository;
	private final AtendimentoEmergenciaRepository atendimentoEmergenciaRepository;
	private final ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;
	private final InternacaoRepository internacaoRepository;
	private final PacienteRepository pacienteRepository;

	public AtendimentoService(ConsultaRepository consultaRepository, AtendimentoEmergenciaRepository atendimentoEmergenciaRepository, ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository, InternacaoRepository internacaoRepository, PacienteRepository pacienteRepository) {
		this.consultaRepository = consultaRepository;
		this.atendimentoEmergenciaRepository = atendimentoEmergenciaRepository;
		this.procedimentoCirurgicoRepository = procedimentoCirurgicoRepository;
		this.internacaoRepository = internacaoRepository;
		this.pacienteRepository = pacienteRepository;
	}

	public List<Atendimento> listarTodos() {
		List<Atendimento> atendimentos = new ArrayList<>();
		atendimentos.addAll(consultaRepository.findAll());
		atendimentos.addAll(atendimentoEmergenciaRepository.findAll());
		atendimentos.addAll(procedimentoCirurgicoRepository.findAll());
		atendimentos.addAll(internacaoRepository.findAll());
		return atendimentos;
	}

	public List<AtendimentoResponse> buscar(Criterio<Atendimento> criterio, OrdenacaoAtendimento ordenacao) {
		List<Atendimento> selecionados = Selecao.filtrarEOrdenar(listarTodos(), criterio, ordenacao.getComparador());
		return Selecao.converter(selecionados, AtendimentoResponse::de);
	}

	public List<AtendimentoResponse> listarDoPaciente(Long pacienteId) {
		pacienteRepository.buscarPorId(pacienteId);
		return buscar(CriteriosAtendimento.doPaciente(pacienteId), OrdenacaoAtendimento.MAIS_RECENTES);
	}

	public Criterio<Atendimento> montarCriterio(Long pacienteId, Long profissionalId, TipoAtendimento modalidade, String situacao, LocalDate inicio, LocalDate fim) {
		Criterio<Atendimento> criterio = Criterio.todos();
		if (pacienteId != null) {
			criterio = criterio.e(CriteriosAtendimento.doPaciente(pacienteId));
		}
		if (profissionalId != null) {
			criterio = criterio.e(CriteriosAtendimento.doProfissional(profissionalId));
		}
		if (modalidade != null) {
			criterio = criterio.e(CriteriosAtendimento.daModalidade(modalidade));
		}
		if (situacao != null && !situacao.isBlank()) {
			criterio = criterio.e(CriteriosAtendimento.naSituacao(situacao));
		}
		if (inicio != null) {
			criterio = criterio.e(atendimento -> !atendimento.getDataReferencia().isBefore(inicio));
		}
		if (fim != null) {
			criterio = criterio.e(atendimento -> !atendimento.getDataReferencia().isAfter(fim));
		}
		return criterio;
	}

}
