const ROTAS_CATEGORIA = {
	CLINICO_GERAL: "/profissionais/clinicos-gerais",
	ESPECIALISTA: "/profissionais/especialistas",
	CIRURGIAO: "/profissionais/cirurgioes"
};

const DIAS_ORDENADOS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

function adicionarLinhaDisponibilidade(dia, inicio, fim) {
	const linha = document.createElement("div");
	linha.className = "disp-linha";
	const opcoes = DIAS_ORDENADOS.map(d => `<option value="${d}">${rotulo(d)}</option>`).join("");
	linha.innerHTML = `<div class="campo"><label>Dia da semana</label><select class="dia">${opcoes}</select></div>
		<div class="campo"><label>Início</label><input type="time" class="inicio" value="${inicio}" required></div>
		<div class="campo"><label>Fim</label><input type="time" class="fim" value="${fim}" required></div>
		<button type="button" class="icone-btn" style="height:40px;width:40px" title="Remover">✕</button>`;
	linha.querySelector(".dia").value = dia;
	linha.querySelector("button").addEventListener("click", () => linha.remove());
	document.getElementById("disponibilidades").appendChild(linha);
}

function atualizarCamposDaCategoria() {
	const categoria = document.getElementById("categoria").value;
	document.getElementById("campo-especialidade").classList.toggle("oculto", categoria !== "ESPECIALISTA");
	document.getElementById("campo-area").classList.toggle("oculto", categoria !== "CIRURGIAO");
}

function lerDisponibilidades() {
	return Array.from(document.querySelectorAll("#disponibilidades .disp-linha")).map(linha => ({
		diaSemana: linha.querySelector(".dia").value,
		horaInicio: linha.querySelector(".inicio").value,
		horaFim: linha.querySelector(".fim").value
	}));
}

function prepararEdicao(form, profissional) {
	document.title = "Editar profissional | SIH";
	document.querySelector(".migalha").innerHTML = '<a href="profissionais.html">Profissionais</a> / Editar profissional';
	document.querySelector(".cabecalho-pagina h1").textContent = "Editar profissional da saúde";
	document.querySelector(".cabecalho-pagina p").textContent = "Atualize o nome e os dados de contato. Categoria, especialidade, área cirúrgica e registro profissional não podem ser alterados.";
	form.querySelector("button[type=submit]").textContent = "Salvar alterações";
	form.elements.categoria.value = profissional.categoria;
	if (profissional.especialidade) {
		form.elements.especialidade.value = profissional.especialidade;
	}
	if (profissional.areaCirurgica) {
		form.elements.areaCirurgica.value = profissional.areaCirurgica;
	}
	atualizarCamposDaCategoria();
	form.elements.nome.value = profissional.nome;
	form.elements.registroProfissional.value = profissional.registroProfissional;
	form.elements.telefone.value = profissional.telefone;
	form.elements.email.value = profissional.email;
	["categoria", "especialidade", "areaCirurgica", "registroProfissional"].forEach(campo => {
		form.elements[campo].disabled = true;
	});
	document.getElementById("disponibilidades").closest(".form-secao").classList.add("oculto");
}

document.addEventListener("DOMContentLoaded", async () => {
	opcoesDeEnum(document.getElementById("categoria"), ["CLINICO_GERAL", "ESPECIALISTA", "CIRURGIAO"]);
	opcoesDeEnum(document.getElementById("especialidade"), ["CARDIOLOGIA", "PEDIATRIA", "ORTOPEDIA", "NEUROLOGIA", "DERMATOLOGIA", "ENFERMAGEM"]);
	opcoesDeEnum(document.getElementById("area-cirurgica"), ["GERAL", "CARDIOVASCULAR", "ORTOPEDICA", "NEUROLOGICA", "PEDIATRICA", "PLASTICA"]);
	document.getElementById("categoria").addEventListener("change", atualizarCamposDaCategoria);
	document.getElementById("adicionar-horario").addEventListener("click", () => adicionarLinhaDisponibilidade("MONDAY", "08:00", "12:00"));
	atualizarCamposDaCategoria();

	const form = document.getElementById("form-profissional");
	const profissionalId = parametro("id");
	if (profissionalId) {
		try {
			prepararEdicao(form, await api.get(`/profissionais/${profissionalId}`));
		} catch (erro) {
			mostrarErro(erro);
		}
	} else {
		adicionarLinhaDisponibilidade("MONDAY", "08:00", "14:00");
		adicionarLinhaDisponibilidade("WEDNESDAY", "08:00", "14:00");
	}
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		if (profissionalId) {
			try {
				await api.put(`/profissionais/${profissionalId}`, { nome: dados.nome, telefone: dados.telefone, email: dados.email });
				window.location.href = "profissionais.html?atualizado=1";
			} catch (erro) {
				mostrarErro(erro);
			}
			return;
		}
		const profissional = {
			nome: dados.nome,
			registroProfissional: dados.registroProfissional,
			telefone: dados.telefone,
			email: dados.email,
			disponibilidades: lerDisponibilidades()
		};
		if (dados.categoria === "ESPECIALISTA") {
			profissional.especialidade = dados.especialidade;
		} else if (dados.categoria === "CIRURGIAO") {
			profissional.areaCirurgica = dados.areaCirurgica;
		}
		try {
			await api.post(ROTAS_CATEGORIA[dados.categoria], profissional);
			window.location.href = "profissionais.html?criado=1";
		} catch (erro) {
			mostrarErro(erro);
		}
	});
});
