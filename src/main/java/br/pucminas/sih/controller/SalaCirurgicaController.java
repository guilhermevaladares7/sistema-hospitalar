package br.pucminas.sih.controller;

import br.pucminas.sih.dto.SalaCirurgicaRequest;
import br.pucminas.sih.dto.SalaCirurgicaResponse;
import br.pucminas.sih.service.SalaCirurgicaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/salas-cirurgicas")
public class SalaCirurgicaController {

	private final SalaCirurgicaService salaCirurgicaService;

	public SalaCirurgicaController(SalaCirurgicaService salaCirurgicaService) {
		this.salaCirurgicaService = salaCirurgicaService;
	}

	@GetMapping
	public ResponseEntity<List<SalaCirurgicaResponse>> listar(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime livresEm,
			@RequestParam(defaultValue = "60") int duracaoMinutos) {
		if (livresEm == null) {
			return ResponseEntity.ok(salaCirurgicaService.listar());
		} else {
			return ResponseEntity.ok(salaCirurgicaService.listarLivres(livresEm, duracaoMinutos));
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<SalaCirurgicaResponse> buscar(@PathVariable Long id) {
		return ResponseEntity.ok(salaCirurgicaService.buscar(id));
	}

	@PostMapping
	public ResponseEntity<SalaCirurgicaResponse> cadastrar(@RequestBody @Valid SalaCirurgicaRequest request, UriComponentsBuilder uriBuilder) {
		SalaCirurgicaResponse sala = salaCirurgicaService.cadastrar(request);
		URI endereco = uriBuilder.path("/salas-cirurgicas/{id}").buildAndExpand(sala.id()).toUri();
		return ResponseEntity.created(endereco).body(sala);
	}

}
