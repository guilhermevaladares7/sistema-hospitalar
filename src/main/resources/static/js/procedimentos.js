let cirurgioes = [];

function botoesDoProcedimento(procedimento) {
	if (procedimento.situacao === "AGENDADO") {
		return `<button type="button" class="btn btn-secundario btn-pequeno" data-id="${procedimento.id}" data-acao="iniciar">Iniciar</button><button type="button" class="btn btn-secundario btn-pequeno" data-id="${procedimento.id}" data-acao="cancelar">Cancelar</button>`;
	} else if (procedimento.situacao === "EM_ANDAMENTO") {
		return `<button type="button" class="btn btn-secundario btn-pequeno" data-id="${procedimento.id}" data-acao="concluir">Concluir</button>`;
	} else {
		return "";
	}
}

async function carregarProcedimentos() {
	const situacao = document.getElementById("filtro-situacao").value;
	try {
		const procedimentos = await api.get(montarUrl("/procedimentos", { situacao: situacao }));
		const corpo = document.getElementById("tabela-procedimentos");
		if (procedimentos.length === 0) {
			corpo.innerHTML = linhaVazia(7, "Nenhum procedimento encontrado.");
			return;
		}
		corpo.innerHTML = procedimentos.map(p => `<tr>
			<td><strong>${formatarDataHora(p.dataHoraPrevista)}</strong><br><small class="texto-suave">até ${formatarHora(p.fimPrevisto)} (${p.duracaoPrevistaMinutos} min)</small></td>
			<td><a href="historico.html?id=${p.pacienteId}">${escapar(p.pacienteNome)}</a></td>
			<td>${escapar(p.cirurgiaoNome)}<br><small class="texto-suave">${rotulo(p.areaCirurgica)}</small></td>
			<td>${escapar(p.salaCirurgicaNumero)}</td>
			<td>${escapar(p.descricao)}<br><small class="texto-suave">${rotulo(p.tipoCirurgia)}</small></td>
			<td>${selo(p.situacao)}</td>
			<td><div class="acoes-linha">${botoesDoProcedimento(p)}</div></td>
		</tr>`).join("");
	} catch (erro) {
		mostrarErro(erro);
	}
}

async function carregarSalas() {
	try {
		const salas = await api.get("/salas-cirurgicas");
		const corpo = document.getElementById("tabela-salas");
		if (salas.length === 0) {
			corpo.innerHTML = linhaVazia(3, "Nenhuma sala cadastrada.");
		} else {
			corpo.innerHTML = salas.map(s => `<tr><td><strong>${escapar(s.numero)}</strong></td><td>${s.andar}º</td><td>${s.reservasAtivas}</td></tr>`).join("");
		}
	} catch (erro) {
		mostrarErro(erro);
	}
	atualizarSalasLivres();
}

async function atualizarSalasLivres() {
	const dataHora = document.getElementById("data-hora").value;
	const duracao = document.getElementById("duracao").value;
	const ajuda = document.getElementById("ajuda-sala");
	try {
		if (dataHora && duracao) {
			const livres = await api.get(montarUrl("/salas-cirurgicas", { livresEm: dataHora, duracaoMinutos: duracao }));
			preencherSelect(document.getElementById("sala"), livres, s => s.id, s => s.numero + " · " + s.andar + "º andar", "Selecione a sala");
			ajuda.textContent = `${livres.length} sala(s) livre(s) nesse período.`;
		} else {
			const salas = await api.get("/salas-cirurgicas");
			preencherSelect(document.getElementById("sala"), salas, s => s.id, s => s.numero + " · " + s.andar + "º andar", "Selecione a sala");
			ajuda.textContent = "Informe data e duração para ver só as salas livres.";
		}
	} catch (erro) {
		mostrarErro(erro);
	}
}

function atualizarCirurgioes() {
	const area = document.getElementById("area").value;
	const habilitados = cirurgioes.filter(c => area === "" || c.areaCirurgica === area);
	preencherSelect(document.getElementById("cirurgiao"), habilitados, c => c.id, c => c.nome + " · " + rotulo(c.areaCirurgica), "Selecione o cirurgião");
}

async function executarAcaoProcedimento(id, acao) {
	let corpo = undefined;
	if (acao === "iniciar") {
		corpo = { dataHoraInicio: agoraIso() };
	} else if (acao === "concluir") {
		const observacoes = prompt("Observações pós-operatórias:");
		if (observacoes === null) {
			return;
		}
		corpo = { dataHoraFim: agoraIso(), observacoesPosOperatorias: observacoes };
	} else if (acao === "cancelar") {
		if (!confirm("Cancelar este procedimento e liberar a sala?")) {
			return;
		}
	}
	try {
		await api.patch(`/procedimentos/${id}/${acao}`, corpo);
		mostrarMensagem("Procedimento atualizado.", "sucesso");
		carregarProcedimentos();
		carregarSalas();
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", async () => {
	opcoesDeEnum(document.getElementById("filtro-situacao"), ["AGENDADO", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO"], "Todas as situações");
	opcoesDeEnum(document.getElementById("area"), ["GERAL", "CARDIOVASCULAR", "ORTOPEDICA", "NEUROLOGICA", "PEDIATRICA", "PLASTICA"], "Selecione a área");
	opcoesDeEnum(document.getElementById("tipo"), ["ELETIVA", "URGENCIA", "EMERGENCIA"]);
	try {
		const [pacientes, profissionais] = await Promise.all([api.get("/pacientes"), api.get("/profissionais")]);
		cirurgioes = profissionais.filter(p => p.categoria === "CIRURGIAO");
		preencherSelect(document.getElementById("paciente"), pacientes, p => p.id, p => p.nome + " · " + p.cpf, "Selecione o paciente");
		atualizarCirurgioes();
	} catch (erro) {
		mostrarErro(erro);
	}
	document.getElementById("area").addEventListener("change", atualizarCirurgioes);
	document.getElementById("filtro-situacao").addEventListener("change", carregarProcedimentos);
	document.getElementById("data-hora").addEventListener("change", atualizarSalasLivres);
	document.getElementById("duracao").addEventListener("change", atualizarSalasLivres);
	document.getElementById("tabela-procedimentos").addEventListener("click", evento => {
		const botao = evento.target.closest("button[data-acao]");
		if (botao) {
			executarAcaoProcedimento(botao.dataset.id, botao.dataset.acao);
		}
	});

	const formSala = document.getElementById("form-sala");
	formSala.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(formSala);
		try {
			await api.post("/salas-cirurgicas", { numero: dados.numero, andar: Number(dados.andar) });
			formSala.reset();
			mostrarMensagem("Sala cirúrgica cadastrada.", "sucesso");
			carregarSalas();
		} catch (erro) {
			mostrarErro(erro);
		}
	});

	const form = document.getElementById("form-procedimento");
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		const procedimento = {
			pacienteId: Number(dados.pacienteId),
			cirurgiaoId: Number(dados.cirurgiaoId),
			salaCirurgicaId: Number(dados.salaCirurgicaId),
			descricao: dados.descricao,
			tipoCirurgia: dados.tipoCirurgia,
			areaCirurgica: dados.areaCirurgica,
			dataHoraPrevista: dados.dataHoraPrevista,
			duracaoPrevistaMinutos: Number(dados.duracaoPrevistaMinutos),
			observacoesPreOperatorias: dados.observacoesPreOperatorias
		};
		try {
			await api.post("/procedimentos", procedimento);
			form.reset();
			atualizarCirurgioes();
			mostrarMensagem("Procedimento agendado e sala reservada.", "sucesso");
			carregarProcedimentos();
			carregarSalas();
		} catch (erro) {
			mostrarErro(erro);
		}
	});
	carregarProcedimentos();
	carregarSalas();
});
