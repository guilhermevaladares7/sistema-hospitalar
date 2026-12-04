package br.pucminas.sih.model;

public enum TipoAtendimento {

	CONSULTA_ROTINA("Consulta de rotina"),
	CONSULTA_ESPECIALIZADA("Consulta especializada"),
	EMERGENCIA("Emergência"),
	PROCEDIMENTO_CIRURGICO("Procedimento cirúrgico"),
	INTERNACAO("Internação");

	private final String descricao;

	TipoAtendimento(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
