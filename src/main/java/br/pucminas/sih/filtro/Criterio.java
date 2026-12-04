package br.pucminas.sih.filtro;

@FunctionalInterface
public interface Criterio<T> {

	boolean atende(T item);

	default Criterio<T> e(Criterio<? super T> outro) {
		return item -> atende(item) && outro.atende(item);
	}

	default Criterio<T> ou(Criterio<? super T> outro) {
		return item -> atende(item) || outro.atende(item);
	}

	default Criterio<T> negar() {
		return item -> !atende(item);
	}

	static <T> Criterio<T> todos() {
		return item -> true;
	}

}
