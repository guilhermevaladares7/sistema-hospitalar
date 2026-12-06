let quartosLivres = [];

function atualizarAcompanhante() {
	const quartoId = document.getElementById("quarto").value;
	const quarto = quartosLivres.find(q => String(q.id) === quartoId);
	const caixa = document.getElementById("acompanhante");
	if (quarto && quarto.permiteAcompanhante) {
		caixa.disabled = false;
	} else {
		caixa.checked = false;
		caixa.disabled = true;
	}
}

function mostrarQuartosComVaga() {
	const lista = document.getElementById("quartos-com-vaga");
	if (quartosLivres.length === 0) {
		lista.innerHTML = "<li>Nenhum quarto com vaga no momento.</li>";
		return;
	}
	lista.innerHTML = quartosLivres.map(q => `<li><span>Quarto ${escapar(q.numero)} · ${rotulo(q.tipo)} · ${q.andar}º andar</span><strong>${q.vagasDisponiveis} vaga(s)</strong></li>`).join("");
}

document.addEventListener("DOMContentLoaded", async () => {
	const hoje = hojeIso();
	document.getElementById("data-entrada").value = hoje;
	document.getElementById("data-prevista").value = somarDias(hoje, 3);
	try {
		const [pacientes, profissionais, quartos] = await Promise.all([
			api.get("/pacientes"),
			api.get("/profissionais"),
			api.get("/quartos?disponiveis=true")
		]);
		quartosLivres = quartos;
		const semInternacao = pacientes.filter(p => !p.possuiInternacaoAtiva);
		preencherSelect(document.getElementById("paciente"), semInternacao, p => p.id, p => p.nome + " · " + p.cpf, "Selecione o paciente");
		preencherSelect(document.getElementById("profissional"), profissionais, p => p.id, p => p.nome + " · " + rotulo(p.categoria), "Selecione o responsável");
		preencherSelect(document.getElementById("quarto"), quartos, q => q.id, q => `Quarto ${q.numero} · ${rotulo(q.tipo)} · ${formatarMoeda(q.valorDiaria)}/dia · ${q.vagasDisponiveis} vaga(s)`, "Selecione o quarto");
		mostrarQuartosComVaga();
	} catch (erro) {
		mostrarErro(erro);
	}
	const pacienteId = parametro("pacienteId");
	if (pacienteId) {
		document.getElementById("paciente").value = pacienteId;
	}
	document.getElementById("quarto").addEventListener("change", atualizarAcompanhante);
	atualizarAcompanhante();

	const form = document.getElementById("form-internacao");
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		const internacao = {
			pacienteId: Number(dados.pacienteId),
			profissionalId: Number(dados.profissionalId),
			quartoId: Number(dados.quartoId),
			dataEntrada: dados.dataEntrada,
			dataPrevistaAlta: dados.dataPrevistaAlta,
			comAcompanhante: document.getElementById("acompanhante").checked,
			observacoes: dados.observacoes
		};
		try {
			await api.post("/internacoes", internacao);
			window.location.href = "internacoes.html?criada=1";
		} catch (erro) {
			mostrarErro(erro);
		}
	});
});
