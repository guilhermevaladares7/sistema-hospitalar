let internacoes = [];

function correspondeBusca(internacao) {
	const termo = document.getElementById("filtro-busca").value.trim().toLowerCase();
	const quartoId = document.getElementById("filtro-quarto").value;
	const nomeConfere = internacao.pacienteNome.toLowerCase().includes(termo);
	const quartoConfere = quartoId === "" || String(internacao.quartoId) === quartoId;
	return nomeConfere && quartoConfere;
}

function observacoesDe(internacao) {
	if (internacao.observacoes) {
		return `<br><small class="texto-suave" style="white-space:pre-line">${escapar(internacao.observacoes)}</small>`;
	} else {
		return "";
	}
}

function mostrarInternacoes() {
	const selecionadas = internacoes.filter(correspondeBusca);
	const ativas = selecionadas.filter(i => i.ativa);
	const finalizadas = selecionadas.filter(i => !i.ativa);
	document.getElementById("titulo-ativas").textContent = `Internações ativas (${ativas.length})`;

	const corpoAtivas = document.getElementById("tabela-ativas");
	if (ativas.length === 0) {
		corpoAtivas.innerHTML = linhaVazia(7, "Nenhuma internação ativa.");
	} else {
		corpoAtivas.innerHTML = ativas.map(i => {
			let acompanhante = "";
			if (i.comAcompanhante) {
				acompanhante = '<br><small class="texto-suave">com acompanhante</small>';
			}
			return `<tr>
				<td><a href="historico.html?id=${i.pacienteId}">${escapar(i.pacienteNome)}</a>${observacoesDe(i)}</td>
				<td>${escapar(i.quartoNumero)}<br><small class="texto-suave">${rotulo(i.tipoQuarto)}</small></td>
				<td>${escapar(i.profissionalNome)}</td>
				<td>${formatarData(i.dataEntrada)}</td>
				<td>${formatarData(i.dataPrevistaAlta)}</td>
				<td>${formatarMoeda(i.valorDiaria)}${acompanhante}</td>
				<td><div class="acoes-linha"><button type="button" class="btn btn-secundario btn-pequeno" data-acao="observacao" data-id="${i.id}">Observação</button><button type="button" class="btn btn-sucesso btn-pequeno" data-acao="alta" data-id="${i.id}">Dar alta</button></div></td>
			</tr>`;
		}).join("");
	}

	const corpoFinalizadas = document.getElementById("tabela-finalizadas");
	if (finalizadas.length === 0) {
		corpoFinalizadas.innerHTML = linhaVazia(8, "Nenhuma internação finalizada.");
	} else {
		corpoFinalizadas.innerHTML = finalizadas.map(i => `<tr>
			<td><a href="historico.html?id=${i.pacienteId}">${escapar(i.pacienteNome)}</a>${observacoesDe(i)}</td>
			<td>${escapar(i.quartoNumero)}</td>
			<td>${escapar(i.profissionalNome)}</td>
			<td>${formatarData(i.dataEntrada)}</td>
			<td>${formatarData(i.dataPrevistaAlta)}</td>
			<td>${formatarData(i.dataEfetivaAlta)}</td>
			<td>${formatarMoeda(i.valorTotal)}<br><small class="texto-suave">${i.diasCobrados} diária(s)</small></td>
			<td>${selo("FINALIZADA")}</td>
		</tr>`).join("");
	}
}

async function carregarInternacoes() {
	try {
		internacoes = await api.get("/internacoes");
		const quartos = [];
		internacoes.forEach(i => {
			if (!quartos.some(q => q.id === i.quartoId)) {
				quartos.push({ id: i.quartoId, numero: i.quartoNumero });
			}
		});
		preencherSelect(document.getElementById("filtro-quarto"), quartos, q => q.id, q => "Quarto " + q.numero, "Todos os quartos");
		mostrarInternacoes();
	} catch (erro) {
		mostrarErro(erro);
	}
}

async function darAlta(id) {
	const data = prompt("Data da alta (AAAA-MM-DD):", hojeIso());
	if (!data) {
		return;
	}
	const observacoes = prompt("Observações da alta (opcional):", "");
	if (observacoes === null) {
		return;
	}
	try {
		const internacao = await api.patch(`/internacoes/${id}/alta`, { dataAlta: data, observacoes: observacoes });
		mostrarMensagem(`Alta registrada. Quarto ${internacao.quartoNumero} liberado. Total: ${formatarMoeda(internacao.valorTotal)}.`, "sucesso");
		carregarInternacoes();
	} catch (erro) {
		mostrarErro(erro);
	}
}

async function registrarObservacao(id) {
	const texto = prompt("Observação sobre a evolução do paciente:", "");
	if (!texto) {
		return;
	}
	try {
		await api.patch(`/internacoes/${id}/observacoes`, { observacoes: texto });
		mostrarMensagem("Observação registrada.", "sucesso");
		carregarInternacoes();
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", () => {
	document.getElementById("filtro-busca").addEventListener("input", mostrarInternacoes);
	document.getElementById("filtro-quarto").addEventListener("change", mostrarInternacoes);
	document.getElementById("tabela-ativas").addEventListener("click", evento => {
		const botao = evento.target.closest("button[data-id]");
		if (!botao) {
			return;
		}
		if (botao.dataset.acao === "observacao") {
			registrarObservacao(botao.dataset.id);
		} else {
			darAlta(botao.dataset.id);
		}
	});
	if (parametro("criada")) {
		mostrarMensagem("Internação registrada com sucesso.", "sucesso");
	}
	carregarInternacoes();
});
