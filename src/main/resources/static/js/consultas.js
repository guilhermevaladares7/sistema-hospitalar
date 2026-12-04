const ACOES_CONSULTA = {
	AGENDADA: ["confirmar", "cancelar"],
	CONFIRMADA: ["iniciar", "nao-compareceu", "cancelar"],
	EM_ATENDIMENTO: ["concluir"]
};

const TEXTO_ACAO_CONSULTA = {
	confirmar: "Confirmar",
	iniciar: "Iniciar",
	concluir: "Concluir",
	cancelar: "Cancelar",
	"nao-compareceu": "Faltou"
};

let abaAtual = "hoje";

async function carregarConsultas() {
	const filtroData = document.getElementById("filtro-data");
	let data = filtroData.value;
	if (abaAtual === "hoje") {
		data = hojeIso();
		filtroData.value = data;
	}
	const filtros = {
		data: data,
		profissionalId: document.getElementById("filtro-profissional").value,
		situacao: document.getElementById("filtro-situacao").value
	};
	try {
		const consultas = await api.get(montarUrl("/consultas", filtros));
		mostrarConsultas(consultas);
	} catch (erro) {
		mostrarErro(erro);
	}
}

function botoesDaConsulta(consulta) {
	const acoes = ACOES_CONSULTA[consulta.situacao] || [];
	return acoes.map(acao => `<button type="button" class="btn btn-secundario btn-pequeno" data-id="${consulta.id}" data-acao="${acao}">${TEXTO_ACAO_CONSULTA[acao]}</button>`).join("");
}

function mostrarConsultas(consultas) {
	const corpo = document.getElementById("tabela-consultas");
	document.getElementById("total-consultas").textContent = `${consultas.length} consultas`;
	if (consultas.length === 0) {
		corpo.innerHTML = linhaVazia(6, "Nenhuma consulta encontrada.");
		return;
	}
	corpo.innerHTML = consultas.map(c => `<tr>
		<td><strong>${formatarData(c.data)}</strong><br><small class="texto-suave">${formatarHora(c.horario)}</small></td>
		<td><a href="historico.html?id=${c.pacienteId}">${escapar(c.pacienteNome)}</a></td>
		<td>${escapar(c.profissionalNome)}<br><small class="texto-suave">${rotulo(c.especialidade || c.modalidade)}</small></td>
		<td>${escapar(c.motivo)}</td>
		<td>${selo(c.situacao)}</td>
		<td><div class="acoes-linha">${botoesDaConsulta(c)}</div></td>
	</tr>`).join("");
}

async function executarAcao(id, acao) {
	let corpo = undefined;
	if (acao === "concluir") {
		const observacoes = prompt("Observações do atendimento:");
		if (!observacoes) {
			return;
		}
		corpo = { observacoes: observacoes };
	} else if (acao === "cancelar") {
		if (!confirm("Cancelar esta consulta?")) {
			return;
		}
	}
	try {
		await api.patch(`/consultas/${id}/${acao}`, corpo);
		mostrarMensagem("Consulta atualizada.", "sucesso");
		carregarConsultas();
	} catch (erro) {
		mostrarErro(erro);
	}
}

function trocarAba(aba) {
	abaAtual = aba;
	document.querySelectorAll("#abas a").forEach(link => link.classList.toggle("ativo", link.dataset.aba === aba));
	if (aba === "todas") {
		document.getElementById("filtro-data").value = "";
	}
	carregarConsultas();
}

document.addEventListener("DOMContentLoaded", async () => {
	opcoesDeEnum(document.getElementById("filtro-situacao"), ["AGENDADA", "CONFIRMADA", "EM_ATENDIMENTO", "CONCLUIDA", "CANCELADA", "NAO_COMPARECEU"], "Todas as situações");
	try {
		const profissionais = await api.get("/profissionais");
		const atendem = profissionais.filter(p => p.categoria !== "CIRURGIAO");
		preencherSelect(document.getElementById("filtro-profissional"), atendem, p => p.id, p => p.nome, "Todos os profissionais");
	} catch (erro) {
		mostrarErro(erro);
	}
	const profissionalId = parametro("profissionalId");
	if (profissionalId) {
		document.getElementById("filtro-profissional").value = profissionalId;
		abaAtual = "todas";
	}
	if (parametro("criada")) {
		mostrarMensagem("Consulta agendada com sucesso.", "sucesso");
		abaAtual = "todas";
	}
	document.querySelectorAll("#abas a").forEach(link => {
		link.addEventListener("click", evento => {
			evento.preventDefault();
			trocarAba(link.dataset.aba);
		});
	});
	document.getElementById("filtro-data").addEventListener("change", () => {
		abaAtual = "todas";
		document.querySelectorAll("#abas a").forEach(link => link.classList.toggle("ativo", link.dataset.aba === "todas"));
		carregarConsultas();
	});
	document.getElementById("filtro-profissional").addEventListener("change", carregarConsultas);
	document.getElementById("filtro-situacao").addEventListener("change", carregarConsultas);
	document.getElementById("tabela-consultas").addEventListener("click", evento => {
		const botao = evento.target.closest("button[data-acao]");
		if (botao) {
			executarAcao(botao.dataset.id, botao.dataset.acao);
		}
	});
	trocarAba(abaAtual);
});
