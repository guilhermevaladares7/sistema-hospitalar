const DURACAO_CONSULTA = 30;

let pacientesForm = [];
let profissionaisForm = [];
let horarioEscolhido = null;
let consultaDaGrade = 0;

function minutosDe(hora) {
	const partes = hora.substring(0, 5).split(":");
	return Number(partes[0]) * 60 + Number(partes[1]);
}

function horaDe(minutos) {
	const horas = String(Math.floor(minutos / 60)).padStart(2, "0");
	const resto = String(minutos % 60).padStart(2, "0");
	return horas + ":" + resto;
}

function profissionaisDaModalidade() {
	const modalidade = document.getElementById("modalidade").value;
	const especialidade = document.getElementById("especialidade").value;
	if (modalidade === "ROTINA") {
		return profissionaisForm.filter(p => p.categoria === "CLINICO_GERAL");
	} else {
		return profissionaisForm.filter(p => p.categoria === "ESPECIALISTA" && p.especialidade === especialidade);
	}
}

function atualizarProfissionais() {
	const modalidade = document.getElementById("modalidade").value;
	document.getElementById("campo-especialidade").classList.toggle("oculto", modalidade !== "ESPECIALIZADA");
	const ajuda = document.getElementById("ajuda-profissional");
	if (modalidade === "ROTINA") {
		ajuda.textContent = "Só aparecem clínicos gerais para consultas de rotina";
	} else {
		ajuda.textContent = "Só aparecem especialistas da especialidade escolhida";
	}
	preencherSelect(document.getElementById("profissional"), profissionaisDaModalidade(), p => p.id, p => p.nome, "Selecione o profissional");
	atualizarHorarios();
}

async function atualizarHorarios() {
	const grade = document.getElementById("horarios");
	const profissionalId = document.getElementById("profissional").value;
	const data = document.getElementById("data").value;
	horarioEscolhido = null;
	atualizarResumo();
	if (!profissionalId || !data) {
		grade.innerHTML = '<small class="texto-suave">Escolha o profissional e a data.</small>';
		return;
	}
	const profissional = profissionaisForm.find(p => String(p.id) === profissionalId);
	const dia = DIAS_SEMANA[new Date(data + "T12:00:00").getDay()];
	const janelas = profissional.disponibilidades.filter(d => d.diaSemana === dia);
	if (janelas.length === 0) {
		grade.innerHTML = `<small class="texto-suave">O profissional não atende em ${rotulo(dia).toLowerCase()}.</small>`;
		return;
	}
	consultaDaGrade += 1;
	const numeroConsulta = consultaDaGrade;
	try {
		const pacienteId = document.getElementById("paciente").value;
		const buscas = [api.get(montarUrl("/consultas", { profissionalId: profissionalId, data: data }))];
		if (pacienteId) {
			buscas.push(api.get(montarUrl("/consultas", { pacienteId: pacienteId, data: data })));
		}
		const respostas = await Promise.all(buscas);
		if (numeroConsulta !== consultaDaGrade) {
			return;
		}
		const ocupados = respostas.flat().filter(c => c.situacao !== "CANCELADA" && c.situacao !== "NAO_COMPARECEU").map(c => formatarHora(c.horario));
		let html = "";
		janelas.forEach(janela => {
			for (let minuto = minutosDe(janela.horaInicio); minuto + DURACAO_CONSULTA <= minutosDe(janela.horaFim); minuto += DURACAO_CONSULTA) {
				const hora = horaDe(minuto);
				if (ocupados.includes(hora)) {
					html += `<div class="horario ocupado">${hora}</div>`;
				} else {
					html += `<div class="horario" data-hora="${hora}">${hora}</div>`;
				}
			}
		});
		grade.innerHTML = html;
	} catch (erro) {
		mostrarErro(erro);
	}
}

function textoSelecionado(id) {
	const select = document.getElementById(id);
	if (select.value && select.selectedIndex >= 0) {
		return select.options[select.selectedIndex].text;
	} else {
		return "—";
	}
}

function atualizarResumo() {
	document.getElementById("resumo-paciente").textContent = textoSelecionado("paciente");
	document.getElementById("resumo-profissional").textContent = textoSelecionado("profissional");
	let modalidade = textoSelecionado("modalidade");
	if (document.getElementById("modalidade").value === "ESPECIALIZADA") {
		modalidade = "Especializada · " + textoSelecionado("especialidade");
	}
	document.getElementById("resumo-modalidade").textContent = modalidade;
	document.getElementById("resumo-data").textContent = formatarData(document.getElementById("data").value);
	document.getElementById("resumo-horario").textContent = horarioEscolhido || "—";
}

document.addEventListener("DOMContentLoaded", async () => {
	const campoData = document.getElementById("data");
	campoData.min = hojeIso();
	campoData.value = hojeIso();
	opcoesDeEnum(document.getElementById("especialidade"), ["CARDIOLOGIA", "PEDIATRIA", "ORTOPEDIA", "NEUROLOGIA", "DERMATOLOGIA", "ENFERMAGEM"]);
	try {
		const [pacientes, profissionais] = await Promise.all([api.get("/pacientes"), api.get("/profissionais")]);
		pacientesForm = pacientes;
		profissionaisForm = profissionais;
		preencherSelect(document.getElementById("paciente"), pacientesForm, p => p.id, p => p.nome + " · " + p.cpf, "Selecione o paciente");
	} catch (erro) {
		mostrarErro(erro);
	}
	const pacienteId = parametro("pacienteId");
	if (pacienteId) {
		document.getElementById("paciente").value = pacienteId;
	}
	document.getElementById("modalidade").addEventListener("change", atualizarProfissionais);
	document.getElementById("especialidade").addEventListener("change", atualizarProfissionais);
	document.getElementById("profissional").addEventListener("change", atualizarHorarios);
	campoData.addEventListener("change", atualizarHorarios);
	document.getElementById("paciente").addEventListener("change", atualizarHorarios);
	document.getElementById("horarios").addEventListener("click", evento => {
		const alvo = evento.target.closest(".horario[data-hora]");
		if (!alvo) {
			return;
		}
		document.querySelectorAll("#horarios .horario").forEach(h => h.classList.remove("selecionado"));
		alvo.classList.add("selecionado");
		horarioEscolhido = alvo.dataset.hora;
		atualizarResumo();
	});
	atualizarProfissionais();

	document.getElementById("form-consulta").addEventListener("submit", async evento => {
		evento.preventDefault();
		if (!horarioEscolhido) {
			mostrarMensagem("Escolha um horário livre na agenda do profissional.", "erro");
			return;
		}
		const dados = lerFormulario(evento.target);
		const consulta = {
			pacienteId: Number(dados.pacienteId),
			profissionalId: Number(dados.profissionalId),
			data: dados.data,
			horario: horarioEscolhido,
			motivo: dados.motivo
		};
		let rota = "/consultas/rotina";
		if (dados.modalidade === "ESPECIALIZADA") {
			rota = "/consultas/especializada";
			consulta.especialidade = dados.especialidade;
		}
		try {
			await api.post(rota, consulta);
			window.location.href = "consultas.html?criada=1";
		} catch (erro) {
			mostrarErro(erro);
			atualizarHorarios();
		}
	});
});
