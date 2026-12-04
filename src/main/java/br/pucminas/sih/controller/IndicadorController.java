package br.pucminas.sih.controller;

import br.pucminas.sih.dto.IndicadoresResponse;
import br.pucminas.sih.model.SituacaoQuarto;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.service.IndicadorService;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/indicadores")
public class IndicadorController {

	private final IndicadorService indicadorService;

	public IndicadorController(IndicadorService indicadorService) {
		this.indicadorService = indicadorService;
	}

	@GetMapping
	public ResponseEntity<IndicadoresResponse> gerar(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		LocalDate inicioPeriodo = inicio;
		LocalDate fimPeriodo = fim;
		if (inicioPeriodo == null) {
			inicioPeriodo = LocalDate.now().withDayOfMonth(1);
		}
		if (fimPeriodo == null) {
			fimPeriodo = inicioPeriodo.withDayOfMonth(inicioPeriodo.lengthOfMonth());
		}
		return ResponseEntity.ok(indicadorService.gerarIndicadores(inicioPeriodo, fimPeriodo));
	}

	@GetMapping("/consultas-realizadas")
	public ResponseEntity<Map<String, Object>> consultasRealizadas(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		long quantidade = indicadorService.contarConsultasRealizadas(inicio, fim);
		return ResponseEntity.ok(Map.of("inicio", inicio, "fim", fim, "quantidade", quantidade));
	}

	@GetMapping("/atendimentos-por-modalidade")
	public ResponseEntity<Map<TipoAtendimento, Long>> atendimentosPorModalidade() {
		return ResponseEntity.ok(indicadorService.contarAtendimentosPorModalidade());
	}

	@GetMapping("/quartos")
	public ResponseEntity<Map<SituacaoQuarto, Long>> quartosPorSituacao() {
		return ResponseEntity.ok(indicadorService.contarQuartosPorSituacao());
	}

	@GetMapping("/atendimentos-por-profissional")
	public ResponseEntity<Map<String, Long>> atendimentosPorProfissional() {
		return ResponseEntity.ok(indicadorService.contarAtendimentosPorProfissional());
	}

}
