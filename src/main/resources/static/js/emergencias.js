const ORDENS_EMERGENCIA = {
	PRIORIDADE: "Prioridade (mais grave primeiro)",
	CHEGADA: "Ordem de chegada",
	PACIENTE: "Paciente (A–Z)"
};

function botoesDaEmergencia(atendimento) {
	if (atendimento.situacao === "AGUARDANDO_AVALIACAO") {
		return `<button type="button" class="btn btn-secundario btn-pequeno" data-id="${atendimento.id}" data-acao="iniciar">Iniciar</button>`;
	} else if (atendimento.situacao === "EM_ATENDIMENTO") {
		return `<button type="button" class="btn btn-secundario btn-pequeno" data-id="${atendimento.id}" data-acao="concluir">Concluir</button>`;
	} else {
		return "";
	}
}

async function carregarEmergencias() {
	const filtros = {
		situacao: document.getElementById("filtro-situacao").value,
		ordem: document.getElementById("filtro-ordem").value
	};
	try {
		const atendimentos = await api.get(montarUrl("/emergencias", filtros));
		const corpo = document.getElementById("tabela-emergencias");
		if (atendimentos.length === 0) {
			corpo.innerHTML = linhaVazia(6, "Nenhum atendimento de emergência.");
			return;
		}
		corpo.innerHTML = atendimentos.map(a => `<tr>
			<td>${formatarDataHora(a.dataHoraChegada)}</td>
			<td><a href="historico.html?id=${a.pacienteId}">${escapar(a.pacienteNome)}</a></td>
			<td>${escapar(a.profissionalNome)}</td>
			<td>${selo(a.prioridade)}</td>
			<td>${selo(a.situacao)}</td>
			<td><div class="acoes-linha">${botoesDaEmergencia(a)}</div></td>
		</tr>`).join("");
	} catch (erro) {
		mostrarErro(erro);
	}
}

async function executarAcaoEmergencia(id, acao) {
	let corpo = undefined;
	if (acao === "concluir") {
		const observacoes = prompt("Conduta e observações do atendimento:");
		if (!observacoes) {
			return;
		}
		corpo = { observacoes: observacoes };
	}
	try {
		await api.patch(`/emergencias/${id}/${acao}`, corpo);
		mostrarMensagem("Atendimento de emergência atualizado.", "sucesso");
		carregarEmergencias();
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", async () => {
	opcoesDeEnum(document.getElementById("filtro-situacao"), ["AGUARDANDO_AVALIACAO", "EM_ATENDIMENTO", "CONCLUIDO"], "Todas as situações");
	preencherSelect(document.getElementById("filtro-ordem"), Object.keys(ORDENS_EMERGENCIA), o => o, o => ORDENS_EMERGENCIA[o]);
	opcoesDeEnum(document.getElementById("prioridade"), ["CRITICA", "ALTA", "MODERADA", "BAIXA"]);
	try {
		const [pacientes, profissionais] = await Promise.all([api.get("/pacientes"), api.get("/profissionais")]);
		preencherSelect(document.getElementById("paciente"), pacientes, p => p.id, p => p.nome + " · " + p.cpf, "Selecione o paciente");
		preencherSelect(document.getElementById("profissional"), profissionais, p => p.id, p => p.nome + " · " + rotulo(p.categoria), "Selecione o profissional");
	} catch (erro) {
		mostrarErro(erro);
	}
	document.getElementById("filtro-situacao").addEventListener("change", carregarEmergencias);
	document.getElementById("filtro-ordem").addEventListener("change", carregarEmergencias);
	document.getElementById("tabela-emergencias").addEventListener("click", evento => {
		const botao = evento.target.closest("button[data-acao]");
		if (botao) {
			executarAcaoEmergencia(botao.dataset.id, botao.dataset.acao);
		}
	});
	const form = document.getElementById("form-emergencia");
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		try {
			await api.post("/emergencias", {
				pacienteId: Number(dados.pacienteId),
				profissionalId: Number(dados.profissionalId),
				prioridade: dados.prioridade
			});
			form.reset();
			mostrarMensagem("Paciente adicionado à fila de emergência.", "sucesso");
			carregarEmergencias();
		} catch (erro) {
			mostrarErro(erro);
		}
	});
	carregarEmergencias();
});
