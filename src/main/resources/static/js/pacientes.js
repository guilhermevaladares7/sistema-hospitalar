let pacientes = [];

const ORDENACOES_PACIENTE = {
	nome: (a, b) => a.nome.localeCompare(b.nome),
	recentes: (a, b) => b.id - a.id,
	idade: (a, b) => b.idade - a.idade
};

function criterioDeBusca(texto) {
	const termo = texto.trim().toLowerCase();
	return paciente => paciente.nome.toLowerCase().includes(termo) || paciente.cpf.includes(termo);
}

function criterioDeSituacao(situacao) {
	if (situacao === "internado") {
		return paciente => paciente.possuiInternacaoAtiva;
	} else if (situacao === "ativo") {
		return paciente => !paciente.possuiInternacaoAtiva;
	} else {
		return () => true;
	}
}

function mostrarPacientes() {
	const busca = criterioDeBusca(document.getElementById("filtro-busca").value);
	const situacao = criterioDeSituacao(document.getElementById("filtro-situacao").value);
	const ordem = ORDENACOES_PACIENTE[document.getElementById("filtro-ordem").value];
	const selecionados = pacientes.filter(p => busca(p) && situacao(p)).sort(ordem);
	const corpo = document.getElementById("tabela-pacientes");
	document.getElementById("total-pacientes").textContent = `Mostrando ${selecionados.length} de ${pacientes.length} pacientes`;
	if (selecionados.length === 0) {
		corpo.innerHTML = linhaVazia(7, "Nenhum paciente encontrado.");
		return;
	}
	corpo.innerHTML = selecionados.map(paciente => {
		let situacaoSelo = '<span class="selo selo-verde">Ativo</span>';
		if (paciente.possuiInternacaoAtiva) {
			situacaoSelo = '<span class="selo selo-amarelo">Internado</span>';
		}
		let cidade = "—";
		if (paciente.endereco) {
			cidade = paciente.endereco.cidade + " - " + paciente.endereco.uf;
		}
		return `<tr>
			<td><div class="pessoa"><div class="avatar">${iniciais(paciente.nome)}</div><div><a href="historico.html?id=${paciente.id}"><strong>${escapar(paciente.nome)}</strong></a><small>${escapar(paciente.email)}</small></div></div></td>
			<td>${escapar(paciente.cpf)}</td>
			<td>${formatarData(paciente.dataNascimento)}<br><small class="texto-suave">${paciente.idade} anos</small></td>
			<td>${escapar(paciente.telefone)}</td>
			<td>${escapar(cidade)}</td>
			<td>${situacaoSelo}</td>
			<td><div class="acoes-linha"><a class="btn btn-secundario btn-pequeno" href="historico.html?id=${paciente.id}">Histórico</a><a class="btn btn-secundario btn-pequeno" href="paciente-form.html?id=${paciente.id}">Editar</a><a class="btn btn-secundario btn-pequeno" href="consulta-form.html?pacienteId=${paciente.id}">Agendar</a></div></td>
		</tr>`;
	}).join("");
}

document.addEventListener("DOMContentLoaded", async () => {
	const busca = parametro("busca");
	if (busca) {
		document.getElementById("filtro-busca").value = busca;
	}
	if (parametro("criado")) {
		mostrarMensagem("Paciente cadastrado com sucesso.", "sucesso");
	}
	if (parametro("atualizado")) {
		mostrarMensagem("Dados do paciente atualizados.", "sucesso");
	}
	["filtro-busca", "filtro-situacao", "filtro-ordem"].forEach(id => {
		document.getElementById(id).addEventListener("input", mostrarPacientes);
	});
	try {
		pacientes = await api.get("/pacientes");
		mostrarPacientes();
	} catch (erro) {
		mostrarErro(erro);
	}
});
