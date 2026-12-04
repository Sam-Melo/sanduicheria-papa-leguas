package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.Cliente;

public class ClienteDAO extends GenericDAO<Cliente> {
    public ClienteDAO() {
        super(Cliente.class, "nome");
    }
}
