document.addEventListener("DOMContentLoaded", () => {
	const form = document.getElementById("form-paciente");
	form.addEventListener("submit", async evento => {
		evento.preventDefault();
		const dados = lerFormulario(form);
		const paciente = {
			nome: dados.nome,
			cpf: dados.cpf,
			dataNascimento: dados.dataNascimento,
			telefone: dados.telefone,
			email: dados.email,
			endereco: {
				logradouro: dados.logradouro,
				numero: dados.numero,
				complemento: dados.complemento,
				bairro: dados.bairro,
				cidade: dados.cidade,
				uf: dados.uf,
				cep: dados.cep
			}
		};
		try {
			await api.post("/pacientes", paciente);
			window.location.href = "pacientes.html?criado=1";
		} catch (erro) {
			mostrarErro(erro);
		}
	});
});
