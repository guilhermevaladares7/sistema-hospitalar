const MODALIDADES_ATENDIMENTO = ["CONSULTA_ROTINA", "CONSULTA_ESPECIALIZADA", "EMERGENCIA", "PROCEDIMENTO_CIRURGICO", "INTERNACAO"];
const SITUACOES_ATENDIMENTO = ["AGENDADA", "CONFIRMADA", "EM_ATENDIMENTO", "CONCLUIDA", "CANCELADA", "NAO_COMPARECEU", "AGUARDANDO_AVALIACAO", "AGENDADO", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO", "ATIVA", "FINALIZADA"];
const ORDENS_ATENDIMENTO = {
	MAIS_RECENTES: "Mais recentes",
	MAIS_ANTIGOS: "Mais antigos",
	PACIENTE: "Paciente (A–Z)",
	PROFISSIONAL: "Profissional (A–Z)",
	MODALIDADE: "Modalidade"
};

async function carregarAtendimentos() {
	const form = document.getElementById("form-filtros");
	const filtros = lerFormulario(form);
	try {
		const atendimentos = await api.get(montarUrl("/atendimentos", filtros));
		const corpo = document.getElementById("tabela-atendimentos");
		document.getElementById("total-atendimentos").textContent = `${atendimentos.length} atendimentos encontrados`;
		if (atendimentos.length === 0) {
			corpo.innerHTML = linhaVazia(6, "Nenhum atendimento atende aos filtros escolhidos.");
			return;
		}
		corpo.innerHTML = atendimentos.map(a => `<tr>
			<td>${formatarData(a.data)}</td>
			<td><span class="selo selo-azul">${escapar(a.tipoDescricao)}</span></td>
			<td><a href="historico.html?id=${a.pacienteId}">${escapar(a.pacienteNome)}</a></td>
			<td>${escapar(a.profissionalNome)}</td>
			<td>${selo(a.situacao)}</td>
			<td><small>${escapar(a.resumo)}</small></td>
		</tr>`).join("");
	} catch (erro) {
		mostrarErro(erro);
	}
}

document.addEventListener("DOMContentLoaded", async () => {
	const form = document.getElementById("form-filtros");
	opcoesDeEnum(document.getElementById("filtro-modalidade"), MODALIDADES_ATENDIMENTO, "Todas as modalidades");
	opcoesDeEnum(document.getElementById("filtro-situacao"), SITUACOES_ATENDIMENTO, "Todas as situações");
	preencherSelect(document.getElementById("filtro-ordem"), Object.keys(ORDENS_ATENDIMENTO), o => o, o => ORDENS_ATENDIMENTO[o]);
	try {
		const [pacientes, profissionais] = await Promise.all([api.get("/pacientes"), api.get("/profissionais")]);
		preencherSelect(document.getElementById("filtro-paciente"), pacientes, p => p.id, p => p.nome, "Todos os pacientes");
		preencherSelect(document.getElementById("filtro-profissional"), profissionais, p => p.id, p => p.nome, "Todos os profissionais");
	} catch (erro) {
		mostrarErro(erro);
	}
	const pacienteId = parametro("pacienteId");
	if (pacienteId) {
		document.getElementById("filtro-paciente").value = pacienteId;
	}
	const profissionalId = parametro("profissionalId");
	if (profissionalId) {
		document.getElementById("filtro-profissional").value = profissionalId;
	}
	form.addEventListener("change", carregarAtendimentos);
	form.addEventListener("submit", evento => {
		evento.preventDefault();
		carregarAtendimentos();
	});
	carregarAtendimentos();
});
