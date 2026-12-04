package br.pucminas.sih.filtro;

@FunctionalInterface
public interface Classificador<T, K> {

	K classificar(T item);

}
