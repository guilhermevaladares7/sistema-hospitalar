package br.pucminas.sih.filtro;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Selecao {

	private Selecao() {
	}

	public static <T> List<T> filtrar(List<? extends T> itens, Criterio<? super T> criterio) {
		List<T> selecionados = new ArrayList<>();
		for (T item : itens) {
			if (criterio.atende(item)) {
				selecionados.add(item);
			}
		}
		return selecionados;
	}

	public static <T> List<T> ordenar(List<? extends T> itens, Comparator<? super T> ordem) {
		List<T> ordenados = new ArrayList<>(itens);
		ordenados.sort(ordem);
		return ordenados;
	}

	public static <T> List<T> filtrarEOrdenar(List<? extends T> itens, Criterio<? super T> criterio, Comparator<? super T> ordem) {
		return ordenar(filtrar(itens, criterio), ordem);
	}

	public static <T> long contar(List<? extends T> itens, Criterio<? super T> criterio) {
		long quantidade = 0;
		for (T item : itens) {
			if (criterio.atende(item)) {
				quantidade++;
			}
		}
		return quantidade;
	}

	public static <T, K> Map<K, Long> contarPor(List<? extends T> itens, Classificador<? super T, ? extends K> classificador) {
		Map<K, Long> contagem = new LinkedHashMap<>();
		for (T item : itens) {
			K chave = classificador.classificar(item);
			if (contagem.containsKey(chave)) {
				contagem.put(chave, contagem.get(chave) + 1);
			} else {
				contagem.put(chave, 1L);
			}
		}
		return contagem;
	}

	public static <T, R> List<R> converter(List<? extends T> itens, Classificador<? super T, ? extends R> conversor) {
		List<R> convertidos = new ArrayList<>();
		for (T item : itens) {
			convertidos.add(conversor.classificar(item));
		}
		return convertidos;
	}

}
