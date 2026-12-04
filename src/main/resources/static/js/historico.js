let historicoAtual = null;
let abaHistorico = "";

function classeDoEvento(tipo) {
	if (tipo === "INTERNACAO") {
		return "internacao";
	} else {
		return "consulta";
	}
}

function mostrarLinhaDoTempo() {
	const linha = document.getElementById("linha-tempo");
	const registros = historicoAtual.atendimentos
		.filter(r => abaHistorico === "" || r.tipo.startsWith(abaHistorico))
		.sort((a, b) => b.data.localeCompare(a.data));
	if (registros.length === 0) {
		linha.innerHTML = '<div class="card evento-corpo vazio">Nenhum registro nesta categoria.</div>';
		return;
	}
	linha.innerHTML = registros.map(r => {
		let observacoes = "";
		if (r.observacoes) {
			observacoes = `<p>${escapar(r.observacoes)}</p>`;
		}
		return `<div class="evento ${classeDoEvento(r.tipo)}"><div class="card evento-corpo">
			<div class="evento-topo"><div><h4>${rotulo(r.tipo)}</h4><div class="evento-data">${formatarData(r.data)} · ${escapar(r.profissionalNome)}</div></div>${selo(r.situacao)}</div>
			${observacoes}
			<div class="evento-meta"><span>${escapar(r.resumo)}</span></div>
		</div></div>`;
	}).join("");
}

function mostrarEncaminhamentos(encaminhamentos) {
	const lista = document.getElementById("encaminhamentos");
	if (encaminhamentos.length === 0) {
		lista.innerHTML = "<li>Nenhum encaminhamento registrado.</li>";
		return;
	}
	lista.innerHTML = encaminhamentos.map(e => `<li><div>${rotulo(e.especialidadeDestino)}<br><small class="texto-suave">${escapar(e.motivo)} · por ${escapar(e.clinicoNome)}</small></div><span>${formatarData(e.data)}</span></li>`).join("");
}

function mostrarPerfil(paciente) {
	document.getElementById("perfil-avatar").textContent = iniciais(paciente.nome);
	document.getElementById("perfil-nome").textContent = paciente.nome;
	document.getElementById("perfil-cpf").textContent = paciente.cpf;
	document.getElementById("perfil-nascimento").textContent = `${formatarData(paciente.dataNascimento)} (${paciente.idade} anos)`;
	document.getElementById("perfil-telefone").textContent = paciente.telefone;
	document.getElementById("perfil-email").textContent = paciente.email;
	const e = paciente.endereco;
	if (e) {
		document.getElementById("perfil-endereco").textContent = `${e.logradouro}, ${e.numero} - ${e.bairro}, ${e.cidade}/${e.uf}`;
	} else {
		document.getElementById("perfil-endereco").textContent = "—";
	}
	if (paciente.possuiInternacaoAtiva) {
		document.getElementById("perfil-situacao").innerHTML = '<span class="selo selo-amarelo">Internado</span>';
	} else {
		document.getElementById("perfil-situacao").innerHTML = '<span class="selo selo-verde">Ativo</span>';
	}
	document.getElementById("link-agendar").href = "consulta-form.html?pacienteId=" + paciente.id;
}

async function carregarHistorico(pacienteId) {
	const conteudo = document.getElementById("conteudo-historico");
	const aviso = document.getElementById("sem-paciente");
	if (!pacienteId) {
		conteudo.classList.add("oculto");
		aviso.classList.remove("oculto");
		return;
	}
	try {
		historicoAtual = await api.get(`/pacientes/${pacienteId}/historico`);
		const registros = historicoAtual.atendimentos;
		const consultasRealizadas = registros.filter(r => r.tipo.startsWith("CONSULTA") && r.situacao === "CONCLUIDA").length;
		const internacoesTotal = registros.filter(r => r.tipo === "INTERNACAO").length;
		const datas = registros.map(r => r.data).sort();
		mostrarPerfil(historicoAtual.paciente);
		document.getElementById("hist-consultas").textContent = consultasRealizadas;
		document.getElementById("hist-internacoes").textContent = internacoesTotal;
		if (datas.length > 0) {
			document.getElementById("hist-ultimo").textContent = formatarData(datas[datas.length - 1]);
		} else {
			document.getElementById("hist-ultimo").textContent = "—";
		}
		mostrarLinhaDoTempo();
		mostrarEncaminhamentos(historicoAtual.encaminhamentos);
		conteudo.classList.remove("oculto");
		aviso.classList.add("oculto");
		history.replaceState(null, "", "historico.html?id=" + pacienteId);
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", async () => {
	const seletor = document.getElementById("seletor-paciente");
	try {
		const pacientes = await api.get("/pacientes");
		preencherSelect(seletor, pacientes, p => p.id, p => p.nome + " · " + p.cpf, "Selecione o paciente");
	} catch (erro) {
		mostrarErro(erro);
	}
	const id = parametro("id");
	if (id) {
		seletor.value = id;
	}
	seletor.addEventListener("change", () => carregarHistorico(seletor.value));
	document.querySelectorAll("#abas a").forEach(link => {
		link.addEventListener("click", evento => {
			evento.preventDefault();
			abaHistorico = link.dataset.aba;
			document.querySelectorAll("#abas a").forEach(outro => outro.classList.toggle("ativo", outro === link));
			if (historicoAtual) {
				mostrarLinhaDoTempo();
			}
		});
	});
	carregarHistorico(seletor.value);
});
