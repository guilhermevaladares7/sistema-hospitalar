const ROTULOS = {
	CLINICO_GERAL: "Clínico geral",
	ESPECIALISTA: "Especialista",
	CIRURGIAO: "Cirurgião",
	CARDIOLOGIA: "Cardiologia",
	PEDIATRIA: "Pediatria",
	ORTOPEDIA: "Ortopedia",
	NEUROLOGIA: "Neurologia",
	DERMATOLOGIA: "Dermatologia",
	ENFERMAGEM: "Enfermagem",
	GERAL: "Geral",
	CARDIOVASCULAR: "Cardiovascular",
	ORTOPEDICA: "Ortopédica",
	NEUROLOGICA: "Neurológica",
	PEDIATRICA: "Pediátrica",
	PLASTICA: "Plástica",
	ROTINA: "Rotina",
	ESPECIALIZADA: "Especializada",
	AGENDADA: "Agendada",
	CONFIRMADA: "Confirmada",
	EM_ATENDIMENTO: "Em atendimento",
	CONCLUIDA: "Concluída",
	CANCELADA: "Cancelada",
	NAO_COMPARECEU: "Não compareceu",
	AGUARDANDO_AVALIACAO: "Aguardando avaliação",
	CONCLUIDO: "Concluído",
	AGENDADO: "Agendado",
	EM_ANDAMENTO: "Em andamento",
	CANCELADO: "Cancelado",
	ATIVA: "Ativa",
	FINALIZADA: "Finalizada",
	DISPONIVEL: "Disponível",
	OCUPADO: "Ocupado",
	BAIXA: "Baixa",
	MODERADA: "Moderada",
	ALTA: "Alta",
	CRITICA: "Crítica",
	ELETIVA: "Eletiva",
	URGENCIA: "Urgência",
	EMERGENCIA: "Emergência",
	ENFERMARIA: "Enfermaria",
	APARTAMENTO: "Apartamento",
	UTI: "UTI",
	PADRAO: "Padrão",
	ELETRICO: "Elétrico",
	CONSULTA_ROTINA: "Consulta de rotina",
	CONSULTA_ESPECIALIZADA: "Consulta especializada",
	PROCEDIMENTO_CIRURGICO: "Procedimento cirúrgico",
	INTERNACAO: "Internação",
	MONDAY: "Segunda-feira",
	TUESDAY: "Terça-feira",
	WEDNESDAY: "Quarta-feira",
	THURSDAY: "Quinta-feira",
	FRIDAY: "Sexta-feira",
	SATURDAY: "Sábado",
	SUNDAY: "Domingo"
};

const CORES_SELO = {
	AGENDADA: "azul",
	AGENDADO: "azul",
	CONFIRMADA: "azul",
	EM_ATENDIMENTO: "amarelo",
	EM_ANDAMENTO: "amarelo",
	AGUARDANDO_AVALIACAO: "amarelo",
	CONCLUIDA: "verde",
	CONCLUIDO: "verde",
	ATIVA: "amarelo",
	FINALIZADA: "cinza",
	CANCELADA: "cinza",
	CANCELADO: "cinza",
	NAO_COMPARECEU: "vermelho",
	DISPONIVEL: "verde",
	OCUPADO: "vermelho",
	BAIXA: "verde",
	MODERADA: "azul",
	ALTA: "amarelo",
	CRITICA: "vermelho"
};

const DIAS_SEMANA = ["SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"];

async function requisitar(metodo, url, corpo) {
	const opcoes = { method: metodo, headers: {} };
	if (corpo !== undefined) {
		opcoes.headers["Content-Type"] = "application/json";
		opcoes.body = JSON.stringify(corpo);
	}
	const resposta = await fetch(url, opcoes);
	const texto = await resposta.text();
	let dados = null;
	if (texto) {
		dados = JSON.parse(texto);
	}
	if (!resposta.ok) {
		let mensagem = "Não foi possível concluir a operação.";
		if (dados && dados.mensagem) {
			mensagem = dados.mensagem;
			const detalhes = (dados.detalhes || []).filter(d => !d.endsWith("Exception"));
			if (detalhes.length > 0) {
				mensagem = mensagem + " " + detalhes.join("; ");
			}
		}
		throw new Error(mensagem);
	}
	return dados;
}

const api = {
	get: url => requisitar("GET", url),
	post: (url, corpo) => requisitar("POST", url, corpo),
	put: (url, corpo) => requisitar("PUT", url, corpo),
	patch: (url, corpo) => requisitar("PATCH", url, corpo)
};

function rotulo(valor) {
	if (valor === null || valor === undefined) {
		return "—";
	}
	if (ROTULOS[valor]) {
		return ROTULOS[valor];
	} else {
		return valor;
	}
}

function selo(valor, texto) {
	const cor = CORES_SELO[valor] || "cinza";
	return `<span class="selo selo-${cor}">${escapar(texto || rotulo(valor))}</span>`;
}

function escapar(texto) {
	if (texto === null || texto === undefined) {
		return "";
	}
	return String(texto)
		.replaceAll("&", "&amp;")
		.replaceAll("<", "&lt;")
		.replaceAll(">", "&gt;")
		.replaceAll('"', "&quot;");
}

function formatarData(iso) {
	if (!iso) {
		return "—";
	}
	const partes = iso.substring(0, 10).split("-");
	return `${partes[2]}/${partes[1]}/${partes[0]}`;
}

function formatarHora(iso) {
	if (!iso) {
		return "—";
	}
	if (iso.includes("T")) {
		return iso.substring(11, 16);
	} else {
		return iso.substring(0, 5);
	}
}

function formatarDataHora(iso) {
	if (!iso) {
		return "—";
	}
	return formatarData(iso) + " " + formatarHora(iso);
}

function formatarMoeda(valor) {
	if (valor === null || valor === undefined) {
		return "—";
	}
	return Number(valor).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function hojeIso() {
	const agora = new Date();
	const ajustada = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000);
	return ajustada.toISOString().substring(0, 10);
}

function agoraIso() {
	const agora = new Date();
	const ajustada = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000);
	return ajustada.toISOString().substring(0, 16);
}

function somarDias(iso, dias) {
	const data = new Date(iso + "T12:00:00");
	data.setDate(data.getDate() + dias);
	return data.toISOString().substring(0, 10);
}

function iniciais(nome) {
	const palavras = String(nome || "").replace(/^(Dra?\.|Enf\.)\s*/, "").split(" ").filter(p => p.length > 2);
	if (palavras.length === 0) {
		return "?";
	}
	if (palavras.length === 1) {
		return palavras[0].substring(0, 2).toUpperCase();
	} else {
		return (palavras[0][0] + palavras[palavras.length - 1][0]).toUpperCase();
	}
}

function parametro(nome) {
	return new URLSearchParams(window.location.search).get(nome);
}

function montarUrl(base, filtros) {
	const params = new URLSearchParams();
	Object.entries(filtros).forEach(([chave, valor]) => {
		if (valor !== null && valor !== undefined && valor !== "") {
			params.append(chave, valor);
		}
	});
	const consulta = params.toString();
	if (consulta) {
		return base + "?" + consulta;
	} else {
		return base;
	}
}

function preencherSelect(select, itens, valorDe, textoDe, placeholder) {
	const atual = select.value;
	let html = "";
	if (placeholder !== undefined) {
		html = `<option value="">${escapar(placeholder)}</option>`;
	}
	itens.forEach(item => {
		html += `<option value="${escapar(valorDe(item))}">${escapar(textoDe(item))}</option>`;
	});
	select.innerHTML = html;
	if (atual && Array.from(select.options).some(o => o.value === atual)) {
		select.value = atual;
	}
}

function opcoesDeEnum(select, valores, placeholder) {
	preencherSelect(select, valores, v => v, v => rotulo(v), placeholder);
}

function linhaVazia(colunas, texto) {
	return `<tr><td colspan="${colunas}" class="vazio">${escapar(texto)}</td></tr>`;
}

function mostrarMensagem(texto, tipo) {
	let caixa = document.getElementById("mensagem-global");
	if (!caixa) {
		caixa = document.createElement("div");
		caixa.id = "mensagem-global";
		const conteudo = document.querySelector(".conteudo");
		conteudo.insertBefore(caixa, conteudo.children[2] || null);
	}
	let classe = "aviso-info";
	if (tipo === "erro") {
		classe = "aviso-alerta";
	} else if (tipo === "sucesso") {
		classe = "aviso-sucesso";
	}
	caixa.className = "aviso " + classe + " mensagem";
	caixa.innerHTML = `<div>${escapar(texto)}</div>`;
	caixa.scrollIntoView({ behavior: "smooth", block: "center" });
	clearTimeout(caixa.temporizador);
	caixa.temporizador = setTimeout(() => caixa.remove(), 7000);
}

function mostrarErro(erro) {
	mostrarMensagem(erro.message, "erro");
}

function lerFormulario(form) {
	const dados = {};
	new FormData(form).forEach((valor, chave) => {
		dados[chave] = valor;
	});
	form.querySelectorAll("input[type=checkbox]").forEach(caixa => {
		dados[caixa.name] = caixa.checked;
	});
	return dados;
}

function prepararTopo() {
	const data = document.querySelector(".topo-data");
	if (data) {
		const texto = new Date().toLocaleDateString("pt-BR", { weekday: "long", day: "2-digit", month: "long", year: "numeric" });
		data.textContent = texto.charAt(0).toUpperCase() + texto.slice(1);
	}
	const busca = document.querySelector(".busca-global input");
	if (busca) {
		busca.addEventListener("keydown", evento => {
			if (evento.key === "Enter" && busca.value.trim()) {
				window.location.href = "pacientes.html?busca=" + encodeURIComponent(busca.value.trim());
			}
		});
	}
}

document.addEventListener("DOMContentLoaded", prepararTopo);
