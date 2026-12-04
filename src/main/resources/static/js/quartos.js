const ROTAS_QUARTO = {
	ENFERMARIA: "/quartos/enfermarias",
	APARTAMENTO: "/quartos/apartamentos",
	UTI: "/quartos/utis"
};

let todosQuartos = [];

function cartaoQuarto(quarto) {
	const percentual = Math.round(quarto.ocupacaoAtual * 100 / quarto.capacidadeMaxima);
	let classeBarra = "";
	if (percentual >= 100) {
		classeBarra = "cheia";
	} else if (percentual >= 50) {
		classeBarra = "media";
	}
	let leitos = "";
	for (let i = 0; i < quarto.capacidadeMaxima; i++) {
		if (i < quarto.ocupacaoAtual) {
			leitos += '<div class="leito ocupado">ocupado</div>';
		} else {
			leitos += '<div class="leito">livre</div>';
		}
	}
	let extras = rotulo(quarto.tipo);
	if (quarto.tipoLeito) {
		extras += " · leito " + rotulo(quarto.tipoLeito).toLowerCase();
	}
	if (quarto.possuiIsolamento) {
		extras += " · isolamento";
	}
	if (quarto.permiteAcompanhante) {
		extras += " · aceita acompanhante";
	}
	return `<div class="card quarto">
		<div class="quarto-topo"><div><div class="quarto-numero">${escapar(quarto.numero)}</div><div class="quarto-andar">${quarto.andar}º andar</div></div>${selo(quarto.situacao)}</div>
		<small class="texto-suave">${escapar(extras)}</small>
		<div class="quarto-info"><span>Ocupação</span><strong>${quarto.ocupacaoAtual} / ${quarto.capacidadeMaxima}</strong></div>
		<div class="barra ${classeBarra}"><span style="width:${percentual}%"></span></div>
		<div class="leitos">${leitos}</div>
		<div class="quarto-info"><span>Diária</span><strong>${formatarMoeda(quarto.valorDiaria)}</strong></div>
	</div>`;
}

async function carregarQuartos() {
	const filtros = {
		andar: document.getElementById("filtro-andar").value,
		tipo: document.getElementById("filtro-tipo").value,
		disponiveis: document.getElementById("filtro-vaga").value
	};
	if (document.getElementById("filtro-acompanhante").checked) {
		filtros.comAcompanhante = true;
	}
	try {
		const [quartos, todos] = await Promise.all([api.get(montarUrl("/quartos", filtros)), api.get("/quartos")]);
		todosQuartos = todos;
		const andares = [...new Set(todos.map(q => q.andar))].sort((a, b) => a - b);
		preencherSelect(document.getElementById("filtro-andar"), andares, a => a, a => a + "º andar", "Todos os andares");
		document.getElementById("total-disponiveis").textContent = todos.filter(q => q.situacao === "DISPONIVEL").length;
		document.getElementById("total-ocupados").textContent = todos.filter(q => q.situacao === "OCUPADO").length;
		const grade = document.getElementById("grade-quartos");
		if (quartos.length === 0) {
			grade.innerHTML = '<div class="card vazio">Nenhum quarto encontrado com esses filtros.</div>';
		} else {
			grade.innerHTML = quartos.map(cartaoQuarto).join("");
		}
	} catch (erro) {
		mostrarErro(erro);
	}
}

function atualizarCamposDoTipo() {
	const tipo = document.getElementById("tipo-quarto").value;
	document.querySelectorAll(".tipo-com-leitos").forEach(el => el.classList.toggle("oculto", tipo === "APARTAMENTO"));
	document.querySelectorAll(".tipo-apartamento").forEach(el => el.classList.toggle("oculto", tipo !== "APARTAMENTO"));
	document.querySelectorAll(".tipo-uti").forEach(el => el.classList.toggle("oculto", tipo !== "UTI"));
}

function montarQuarto(dados) {
	const quarto = {
		numero: dados.numero,
		andar: Number(dados.andar),
		valorBaseDiaria: Number(dados.valorBaseDiaria),
		possuiArCondicionado: dados.possuiArCondicionado,
		possuiBanheiroPrivativo: dados.possuiBanheiroPrivativo
	};
	if (dados.tipo === "APARTAMENTO") {
		quarto.tipoLeito = dados.tipoLeito;
		quarto.possuiLeitoAcompanhante = dados.possuiLeitoAcompanhante;
	} else {
		quarto.quantidadeLeitos = Number(dados.quantidadeLeitos);
	}
	if (dados.tipo === "UTI") {
		quarto.possuiIsolamento = dados.possuiIsolamento;
	}
	return quarto;
}

document.addEventListener("DOMContentLoaded", () => {
	opcoesDeEnum(document.getElementById("filtro-tipo"), ["ENFERMARIA", "APARTAMENTO", "UTI"], "Todos os tipos");
	opcoesDeEnum(document.getElementById("tipo-quarto"), ["ENFERMARIA", "APARTAMENTO", "UTI"]);
	opcoesDeEnum(document.getElementById("tipo-leito"), ["PADRAO", "ELETRICO"]);
	["filtro-andar", "filtro-tipo", "filtro-vaga", "filtro-acompanhante"].forEach(id => {
		document.getElementById(id).addEventListener("change", carregarQuartos);
	});
	document.getElementById("tipo-quarto").addEventListener("change", atualizarCamposDoTipo);
	atualizarCamposDoTipo();

	const form = document.getElementById("form-quarto");
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		try {
			const criado = await api.post(ROTAS_QUARTO[dados.tipo], montarQuarto(dados));
			form.reset();
			atualizarCamposDoTipo();
			mostrarMensagem("Quarto " + criado.numero + " cadastrado com sucesso.", "sucesso");
			carregarQuartos();
		} catch (erro) {
			mostrarErro(erro);
		}
	});
	carregarQuartos();
});
