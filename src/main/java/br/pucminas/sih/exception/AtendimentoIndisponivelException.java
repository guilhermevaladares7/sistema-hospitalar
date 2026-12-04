package br.pucminas.sih.exception;

public class AtendimentoIndisponivelException extends RegraNegocioException {

	private static final long serialVersionUID = 1L;

	public AtendimentoIndisponivelException(String mensagem) {
		super(mensagem);
	}

}
