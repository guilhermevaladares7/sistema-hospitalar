package br.pucminas.sih.dto;

import br.pucminas.sih.model.SalaCirurgica;

public record SalaCirurgicaResponse(
		Long id,
		String numero,
		int andar,
		int reservasAtivas) {

	public static SalaCirurgicaResponse de(SalaCirurgica sala) {
		return new SalaCirurgicaResponse(sala.getId(), sala.getNumero(), sala.getAndar(), sala.getQuantidadeReservasAtivas());
	}

}
