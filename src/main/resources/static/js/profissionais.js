const CATEGORIAS = ["CLINICO_GERAL", "ESPECIALISTA", "CIRURGIAO"];
const ESPECIALIDADES = ["CARDIOLOGIA", "PEDIATRIA", "ORTOPEDIA", "NEUROLOGIA", "DERMATOLOGIA", "ENFERMAGEM"];

let profissionais = [];

function resumoDisponibilidade(disponibilidades) {
	if (disponibilidades.length === 0) {
		return "Sem horários";
	}
	return disponibilidades.map(d => `${rotulo(d.diaSemana).substring(0, 3)} ${formatarHora(d.horaInicio)}–${formatarHora(d.horaFim)}`).join("<br>");
}

function descricaoCategoria(profissional) {
	if (profissional.especialidade) {
		return rotulo(profissional.especialidade);
	} else if (profissional.areaCirurgica) {
		return "Cirurgia " + rotulo(profissional.areaCirurgica).toLowerCase();
	} else {
		return rotulo(profissional.categoria);
	}
}

function mostrarProfissionais() {
	const termo = document.getElementById("filtro-busca").value.trim().toLowerCase();
	const categoria = document.getElementById("filtro-categoria").value;
	const criterios = [
		p => p.nome.toLowerCase().includes(termo) || p.registroProfissional.toLowerCase().includes(termo),
		p => categoria === "" || p.categoria === categoria
	];
	const selecionados = profissionais.filter(p => criterios.every(criterio => criterio(p)));
	const corpo = document.getElementById("tabela-profissionais");
	document.getElementById("total-profissionais").textContent = `Mostrando ${selecionados.length} profissionais`;
	if (selecionados.length === 0) {
		corpo.innerHTML = linhaVazia(6, "Nenhum profissional encontrado.");
		return;
	}
	corpo.innerHTML = selecionados.map(p => `<tr>
		<td><div class="pessoa"><div class="avatar">${iniciais(p.nome)}</div><div><strong>${escapar(p.nome)}</strong><small>${escapar(p.email)}</small></div></div></td>
		<td>${escapar(p.registroProfissional)}</td>
		<td><span class="selo selo-azul">${escapar(descricaoCategoria(p))}</span><br><small class="texto-suave">${rotulo(p.categoria)}</small></td>
		<td>${escapar(p.telefone)}</td>
		<td><small>${resumoDisponibilidade(p.disponibilidades)}</small></td>
		<td><div class="acoes-linha"><a class="btn btn-secundario btn-pequeno" href="consultas.html?profissionalId=${p.id}">Consultas</a><a class="btn btn-secundario btn-pequeno" href="atendimentos.html?profissionalId=${p.id}">Atendimentos</a><a class="btn btn-secundario btn-pequeno" href="profissional-form.html?id=${p.id}">Editar</a></div></td>
	</tr>`).join("");
}

async function carregarProfissionais() {
	const especialidade = document.getElementById("filtro-especialidade").value;
	try {
		profissionais = await api.get(montarUrl("/profissionais", { especialidade: especialidade }));
		mostrarProfissionais();
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", () => {
	opcoesDeEnum(document.getElementById("filtro-categoria"), CATEGORIAS, "Todas as categorias");
	opcoesDeEnum(document.getElementById("filtro-especialidade"), ESPECIALIDADES, "Todas as especialidades");
	document.getElementById("filtro-busca").addEventListener("input", mostrarProfissionais);
	document.getElementById("filtro-categoria").addEventListener("change", mostrarProfissionais);
	document.getElementById("filtro-especialidade").addEventListener("change", carregarProfissionais);
	if (parametro("criado")) {
		mostrarMensagem("Profissional cadastrado com sucesso.", "sucesso");
	}
	if (parametro("atualizado")) {
		mostrarMensagem("Dados do profissional atualizados.", "sucesso");
	}
	carregarProfissionais();
});
