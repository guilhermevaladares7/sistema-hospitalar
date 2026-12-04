async function carregarDashboard() {
	try {
		const hoje = hojeIso();
		const [pacientes, consultasHoje, internacoes, quartos, fila] = await Promise.all([
			api.get("/pacientes"),
			api.get(montarUrl("/consultas", { data: hoje })),
			api.get("/internacoes?ativas=true"),
			api.get("/quartos"),
			api.get("/emergencias?aguardando=true&ordem=PRIORIDADE")
		]);
		const capacidade = quartos.reduce((soma, quarto) => soma + quarto.capacidadeMaxima, 0);
		const livres = quartos.reduce((soma, quarto) => soma + quarto.vagasDisponiveis, 0);
		document.getElementById("stat-pacientes").textContent = pacientes.length;
		document.getElementById("stat-consultas-hoje").textContent = consultasHoje.length;
		document.getElementById("stat-internacoes").textContent = internacoes.length;
		document.getElementById("stat-leitos").textContent = livres + " / " + capacidade;
		mostrarConsultasHoje(consultasHoje);
		mostrarFila(fila);
		mostrarOcupacao(quartos);
		mostrarAltasPrevistas(internacoes);
	} catch (erro) {
		mostrarErro(erro);
	}
}

function mostrarConsultasHoje(consultas) {
	const corpo = document.getElementById("consultas-hoje");
	if (consultas.length === 0) {
		corpo.innerHTML = linhaVazia(4, "Nenhuma consulta para hoje.");
		return;
	}
	corpo.innerHTML = consultas.map(consulta => `<tr>
		<td><strong>${formatarHora(consulta.horario)}</strong></td>
		<td>${escapar(consulta.pacienteNome)}</td>
		<td>${escapar(consulta.profissionalNome)}<br><small class="texto-suave">${rotulo(consulta.especialidade || consulta.modalidade)}</small></td>
		<td>${selo(consulta.situacao)}</td>
	</tr>`).join("");
}

function mostrarFila(fila) {
	const lista = document.getElementById("fila-emergencia");
	if (fila.length === 0) {
		lista.innerHTML = "<li>Nenhum paciente aguardando avaliação.</li>";
		return;
	}
	lista.innerHTML = fila.slice(0, 5).map(atendimento => `<li>
		<div class="pessoa"><div class="avatar">${iniciais(atendimento.pacienteNome)}</div><div>${escapar(atendimento.pacienteNome)}<small>Chegada ${formatarDataHora(atendimento.dataHoraChegada)} · ${escapar(atendimento.profissionalNome)}</small></div></div>
		${selo(atendimento.prioridade)}
	</li>`).join("");
}

function mostrarOcupacao(quartos) {
	const lista = document.getElementById("ocupacao");
	if (quartos.length === 0) {
		lista.innerHTML = "<li>Nenhum quarto cadastrado.</li>";
		return;
	}
	lista.innerHTML = quartos.map(quarto => {
		const percentual = Math.round(quarto.ocupacaoAtual * 100 / quarto.capacidadeMaxima);
		let classe = "";
		if (percentual >= 100) {
			classe = "cheia";
		} else if (percentual >= 50) {
			classe = "media";
		}
		return `<li style="display:block"><div style="display:flex;justify-content:space-between"><span>Quarto ${escapar(quarto.numero)} · ${quarto.andar}º andar · ${rotulo(quarto.tipo)}</span><strong>${quarto.ocupacaoAtual}/${quarto.capacidadeMaxima}</strong></div><div class="barra ${classe}"><span style="width:${percentual}%"></span></div></li>`;
	}).join("");
}

function mostrarAltasPrevistas(internacoes) {
	const lista = document.getElementById("altas-previstas");
	const ordenadas = [...internacoes].sort((a, b) => a.dataPrevistaAlta.localeCompare(b.dataPrevistaAlta));
	if (ordenadas.length === 0) {
		lista.innerHTML = "<li>Nenhuma internação ativa.</li>";
		return;
	}
	lista.innerHTML = ordenadas.slice(0, 5).map(internacao => `<li>
		<div class="pessoa"><div class="avatar">${iniciais(internacao.pacienteNome)}</div><div>${escapar(internacao.pacienteNome)}<small>Quarto ${escapar(internacao.quartoNumero)} · alta prevista ${formatarData(internacao.dataPrevistaAlta)}</small></div></div>
		<a href="historico.html?id=${internacao.pacienteId}" class="btn btn-secundario btn-pequeno">Ver</a>
	</li>`).join("");
}

document.addEventListener("DOMContentLoaded", carregarDashboard);
