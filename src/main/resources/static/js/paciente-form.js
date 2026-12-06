const CAMPOS_ENDERECO = ["logradouro", "numero", "complemento", "bairro", "cidade", "uf", "cep"];

function lerEndereco(dados) {
	const endereco = {};
	CAMPOS_ENDERECO.forEach(campo => {
		endereco[campo] = dados[campo];
	});
	return endereco;
}

function prepararEdicao(form, paciente) {
	document.title = "Editar paciente | SIH";
	document.querySelector(".migalha").innerHTML = '<a href="pacientes.html">Pacientes</a> / Editar paciente';
	document.querySelector(".cabecalho-pagina h1").textContent = "Editar paciente";
	document.querySelector(".cabecalho-pagina p").textContent = "Atualize os dados de contato e o endereço. O CPF não pode ser alterado.";
	form.querySelector("button[type=submit]").textContent = "Salvar alterações";
	form.elements.nome.value = paciente.nome;
	form.elements.cpf.value = paciente.cpf;
	form.elements.cpf.disabled = true;
	form.elements.dataNascimento.value = paciente.dataNascimento;
	form.elements.telefone.value = paciente.telefone;
	form.elements.email.value = paciente.email;
	CAMPOS_ENDERECO.forEach(campo => {
		let valor = paciente.endereco[campo];
		if (valor === null || valor === undefined) {
			valor = "";
		}
		form.elements[campo].value = valor;
	});
}

document.addEventListener("DOMContentLoaded", async () => {
	const form = document.getElementById("form-paciente");
	const pacienteId = parametro("id");
	if (pacienteId) {
		try {
			prepararEdicao(form, await api.get(`/pacientes/${pacienteId}`));
		} catch (erro) {
			mostrarErro(erro);
		}
	}
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		try {
			if (pacienteId) {
				await api.put(`/pacientes/${pacienteId}`, {
					nome: dados.nome,
					dataNascimento: dados.dataNascimento,
					telefone: dados.telefone,
					email: dados.email,
					endereco: lerEndereco(dados)
				});
				window.location.href = "pacientes.html?atualizado=1";
			} else {
				await api.post("/pacientes", {
					nome: dados.nome,
					cpf: dados.cpf,
					dataNascimento: dados.dataNascimento,
					telefone: dados.telefone,
					email: dados.email,
					endereco: lerEndereco(dados)
				});
				window.location.href = "pacientes.html?criado=1";
			}
		} catch (erro) {
			mostrarErro(erro);
		}
	});
});
