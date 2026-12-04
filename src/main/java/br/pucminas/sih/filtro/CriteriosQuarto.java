package br.pucminas.sih.filtro;

import br.pucminas.sih.model.Quarto;
import br.pucminas.sih.model.SituacaoQuarto;
import br.pucminas.sih.model.TipoQuarto;

public final class CriteriosQuarto {

	private CriteriosQuarto() {
	}

	public static Criterio<Quarto> comVaga() {
		return Quarto::temVaga;
	}

	public static Criterio<Quarto> naSituacao(SituacaoQuarto situacao) {
		return quarto -> quarto.getSituacao() == situacao;
	}

	public static Criterio<Quarto> doTipo(TipoQuarto tipo) {
		return quarto -> quarto.getTipo() == tipo;
	}

	public static Criterio<Quarto> noAndar(int andar) {
		return quarto -> quarto.getAndar() == andar;
	}

	public static Criterio<Quarto> aceitaAcompanhante() {
		return Quarto::permiteAcompanhante;
	}

}
