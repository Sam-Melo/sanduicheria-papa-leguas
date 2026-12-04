package br.edu.unifan.papaleguas.exception;

/**
 * Erro de preenchimento: a mensagem e mostrada ao usuario exatamente como esta.
 * Checked exception: quem chama e obrigado a tratar.
 */
public class ValidacaoException extends Exception {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
