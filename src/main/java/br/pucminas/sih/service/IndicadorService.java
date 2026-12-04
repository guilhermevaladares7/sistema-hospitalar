package br.pucminas.sih.service;

import br.pucminas.sih.dto.IndicadoresResponse;
import br.pucminas.sih.exception.RegraNegocioException;
import br.pucminas.sih.filtro.Classificador;
import br.pucminas.sih.filtro.Criterio;
import br.pucminas.sih.filtro.CriteriosAtendimento;
import br.pucminas.sih.filtro.Selecao;
import br.pucminas.sih.model.Atendimento;
import br.pucminas.sih.model.Consulta;
import br.pucminas.sih.model.Quarto;
import br.pucminas.sih.model.SituacaoConsulta;
import br.pucminas.sih.model.SituacaoQuarto;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.repository.ConsultaRepository;
import br.pucminas.sih.repository.QuartoRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class IndicadorService {

	private final AtendimentoService atendimentoService;
	private final ConsultaRepository consultaRepository;
	private final QuartoRepository quartoRepository;

	public IndicadorService(AtendimentoService atendimentoService, ConsultaRepository consultaRepository, QuartoRepository quartoRepository) {
		this.atendimentoService = atendimentoService;
		this.consultaRepository = consultaRepository;
		this.quartoRepository = quartoRepository;
	}

	public long contarConsultasRealizadas(LocalDate inicio, LocalDate fim) {
		validarPeriodo(inicio, fim);
		Criterio<Consulta> realizadaNoPeriodo = CriteriosAtendimento.<Consulta>naSituacao(SituacaoConsulta.CONCLUIDA.name()).e(CriteriosAtendimento.noPeriodo(inicio, fim));
		return Selecao.contar(consultaRepository.findAll(), realizadaNoPeriodo);
	}

	public Map<TipoAtendimento, Long> contarAtendimentosPorModalidade() {
		Map<TipoAtendimento, Long> contagem = new LinkedHashMap<>();
		for (TipoAtendimento tipo : TipoAtendimento.values()) {
			contagem.put(tipo, 0L);
		}
		contagem.putAll(contarAtendimentosPor(Atendimento::getTipoAtendimento));
		return contagem;
	}

	public Map<SituacaoQuarto, Long> contarQuartosPorSituacao() {
		Map<SituacaoQuarto, Long> contagem = new LinkedHashMap<>();
		for (SituacaoQuarto situacao : SituacaoQuarto.values()) {
			contagem.put(situacao, 0L);
		}
		List<Quarto> quartos = quartoRepository.findAll();
		contagem.putAll(Selecao.contarPor(quartos, Quarto::getSituacao));
		return contagem;
	}

	public Map<String, Long> contarAtendimentosPorProfissional() {
		return contarAtendimentosPor(atendimento -> atendimento.getProfissional().getNome());
	}

	public <K> Map<K, Long> contarAtendimentosPor(Classificador<Atendimento, K> classificador) {
		return Selecao.contarPor(atendimentoService.listarTodos(), classificador);
	}

	public IndicadoresResponse gerarIndicadores(LocalDate inicio, LocalDate fim) {
		return new IndicadoresResponse(inicio, fim, contarConsultasRealizadas(inicio, fim), contarAtendimentosPorModalidade(), contarQuartosPorSituacao(), contarAtendimentosPorProfissional());
	}

	private void validarPeriodo(LocalDate inicio, LocalDate fim) {
		if (inicio == null || fim == null) {
			throw new RegraNegocioException("Informe o início e o fim do período.");
		}
		if (fim.isBefore(inicio)) {
			throw new RegraNegocioException("O fim do período não pode ser antes do início.");
		}
	}

}
