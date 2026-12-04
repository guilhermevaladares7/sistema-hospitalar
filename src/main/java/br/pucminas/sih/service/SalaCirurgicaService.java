package br.pucminas.sih.service;

import br.pucminas.sih.dto.SalaCirurgicaRequest;
import br.pucminas.sih.dto.SalaCirurgicaResponse;
import br.pucminas.sih.exception.RegraNegocioException;
import br.pucminas.sih.filtro.Criterio;
import br.pucminas.sih.filtro.Selecao;
import br.pucminas.sih.model.SalaCirurgica;
import br.pucminas.sih.repository.SalaCirurgicaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SalaCirurgicaService {

	private final SalaCirurgicaRepository salaCirurgicaRepository;

	public SalaCirurgicaService(SalaCirurgicaRepository salaCirurgicaRepository) {
		this.salaCirurgicaRepository = salaCirurgicaRepository;
	}

	@Transactional
	public SalaCirurgicaResponse cadastrar(SalaCirurgicaRequest request) {
		if (salaCirurgicaRepository.existsByNumero(request.numero())) {
			throw new RegraNegocioException("Já existe uma sala cirúrgica com o número " + request.numero() + ".");
		}
		SalaCirurgica sala = new SalaCirurgica(request.numero(), request.andar());
		salaCirurgicaRepository.save(sala);
		return SalaCirurgicaResponse.de(sala);
	}

	public SalaCirurgicaResponse buscar(Long id) {
		return SalaCirurgicaResponse.de(salaCirurgicaRepository.buscarPorId(id));
	}

	public List<SalaCirurgicaResponse> listar(Criterio<SalaCirurgica> criterio) {
		List<SalaCirurgica> salas = Selecao.filtrar(salaCirurgicaRepository.findAll(), criterio);
		return Selecao.converter(salas, SalaCirurgicaResponse::de);
	}

	public List<SalaCirurgicaResponse> listar() {
		return listar(Criterio.todos());
	}

	public List<SalaCirurgicaResponse> listarLivres(LocalDateTime inicio, int duracaoMinutos) {
		LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
		Criterio<SalaCirurgica> reservada = sala -> sala.estaReservadaNoPeriodo(inicio, fim);
		return listar(reservada.negar());
	}

}
