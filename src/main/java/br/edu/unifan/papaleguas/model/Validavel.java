package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;

/**
 * Interface implementada por TODAS as entidades.
 * Cada classe valida seus proprios dados de um jeito diferente (polimorfismo):
 * o DAO generico chama validar() sem saber qual entidade esta salvando.
 */
public interface Validavel {
    void validar() throws ValidacaoException;
}
