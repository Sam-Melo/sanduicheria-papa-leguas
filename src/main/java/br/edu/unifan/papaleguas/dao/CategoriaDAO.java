package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.Categoria;

public class CategoriaDAO extends GenericDAO<Categoria> {
    public CategoriaDAO() {
        super(Categoria.class, "nome");
    }
}
