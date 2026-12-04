function listaComBarras(elemento, contagem, rotuloDe) {
	const entradas = Object.entries(contagem).sort((a, b) => b[1] - a[1]);
	const maior = Math.max(1, ...entradas.map(entrada => entrada[1]));
	if (entradas.length === 0) {
		elemento.innerHTML = "<li>Nenhum atendimento registrado.</li>";
		return;
	}
	elemento.innerHTML = entradas.map(([chave, quantidade]) => {
		const percentual = Math.round(quantidade * 100 / maior);
		return `<li style="display:block"><div style="display:flex;justify-content:space-between"><span>${escapar(rotuloDe(chave))}</span><strong>${quantidade}</strong></div><div class="barra"><span style="width:${percentual}%"></span></div></li>`;
	}).join("");
}

async function carregarIndicadores(inicio, fim) {
	try {
		const indicadores = await api.get(montarUrl("/indicadores", { inicio: inicio, fim: fim }));
		const totalAtendimentos = Object.values(indicadores.atendimentosPorModalidade).reduce((soma, valor) => soma + valor, 0);
		document.getElementById("ind-consultas").textContent = indicadores.consultasRealizadas;
		document.getElementById("ind-atendimentos").textContent = totalAtendimentos;
		document.getElementById("ind-quartos-disponiveis").textContent = indicadores.quartosPorSituacao.DISPONIVEL || 0;
		document.getElementById("ind-quartos-ocupados").textContent = indicadores.quartosPorSituacao.OCUPADO || 0;
		listaComBarras(document.getElementById("por-modalidade"), indicadores.atendimentosPorModalidade, rotulo);
		listaComBarras(document.getElementById("por-profissional"), indicadores.atendimentosPorProfissional, nome => nome);
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", () => {
	const form = document.getElementById("form-periodo");
	const hoje = hojeIso();
	form.inicio.value = hoje.substring(0, 8) + "01";
	form.fim.value = hoje;
	form.addEventListener("submit", evento => {
		evento.preventDefault();
		carregarIndicadores(form.inicio.value, form.fim.value);
	});
	carregarIndicadores(form.inicio.value, form.fim.value);
});
