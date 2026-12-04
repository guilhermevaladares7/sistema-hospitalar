package br.pucminas.sih.filtro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CriterioTest {

	private final Criterio<Integer> par = numero -> numero % 2 == 0;
	private final Criterio<Integer> maiorQueDez = numero -> numero > 10;

	@Test
	void combinaCriteriosComEOuENegacao() {
		assertTrue(par.e(maiorQueDez).atende(12));
		assertFalse(par.e(maiorQueDez).atende(8));
		assertTrue(par.ou(maiorQueDez).atende(11));
		assertFalse(par.ou(maiorQueDez).atende(7));
		assertTrue(par.negar().atende(3));
		assertTrue(Criterio.<Integer>todos().atende(-1));
	}

	@Test
	void selecaoFiltraOrdenaEContaUsandoOsComportamentosRecebidos() {
		List<Integer> numeros = List.of(15, 4, 22, 9, 8);

		assertEquals(List.of(4, 22, 8), Selecao.filtrar(numeros, par));
		assertEquals(List.of(4, 8, 22), Selecao.filtrarEOrdenar(numeros, par, Integer::compare));
		assertEquals(List.of(22, 15, 9, 8, 4), Selecao.ordenar(numeros, (a, b) -> Integer.compare(b, a)));
		assertEquals(2, Selecao.contar(numeros, maiorQueDez));
		assertEquals(List.of("15", "4", "22", "9", "8"), Selecao.converter(numeros, String::valueOf));
	}

	@Test
	void contaPorClassificacao() {
		List<String> nomes = List.of("Ana", "Carlos", "Amanda", "Bruno", "Alice");

		Map<Character, Long> porInicial = Selecao.contarPor(nomes, nome -> nome.charAt(0));

		assertEquals(3L, porInicial.get('A'));
		assertEquals(1L, porInicial.get('B'));
		assertEquals(1L, porInicial.get('C'));
	}

}
