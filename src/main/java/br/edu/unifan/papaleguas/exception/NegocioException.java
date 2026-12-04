package br.edu.unifan.papaleguas.exception;

/**
 * Erro de regra de negocio (ex.: livro sem exemplar disponivel, leitor com atraso)
 * ou falha ao acessar o banco, ja traduzida para uma mensagem clara.
 */
public class NegocioException extends Exception {
    public NegocioException(String mensagem) {
        super(mensagem);
    }

    public NegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
