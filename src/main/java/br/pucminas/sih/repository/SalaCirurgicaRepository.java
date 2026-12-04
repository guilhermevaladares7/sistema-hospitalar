package br.pucminas.sih.repository;

import br.pucminas.sih.exception.RecursoNaoEncontradoException;
import br.pucminas.sih.model.SalaCirurgica;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica, Long> {

	boolean existsByNumero(String numero);

	default SalaCirurgica buscarPorId(Long id) {
		Optional<SalaCirurgica> encontrada = findById(id);
		if (encontrada.isEmpty()) {
			throw new RecursoNaoEncontradoException("A sala cirúrgica " + id + " não foi encontrada.");
		}
		return encontrada.get();
	}

}
