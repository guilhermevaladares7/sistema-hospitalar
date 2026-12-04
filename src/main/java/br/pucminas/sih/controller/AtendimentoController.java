package br.pucminas.sih.controller;

import br.pucminas.sih.dto.AtendimentoResponse;
import br.pucminas.sih.filtro.OrdenacaoAtendimento;
import br.pucminas.sih.model.TipoAtendimento;
import br.pucminas.sih.service.AtendimentoService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/atendimentos")
public class AtendimentoController {

	private final AtendimentoService atendimentoService;

	public AtendimentoController(AtendimentoService atendimentoService) {
		this.atendimentoService = atendimentoService;
	}

	@GetMapping
	public ResponseEntity<List<AtendimentoResponse>> listar(
			@RequestParam(required = false) Long pacienteId,
			@RequestParam(required = false) Long profissionalId,
			@RequestParam(required = false) TipoAtendimento modalidade,
			@RequestParam(required = false) String situacao,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
			@RequestParam(defaultValue = "MAIS_RECENTES") OrdenacaoAtendimento ordem) {
		return ResponseEntity.ok(atendimentoService.buscar(atendimentoService.montarCriterio(pacienteId, profissionalId, modalidade, situacao, inicio, fim), ordem));
	}

}
