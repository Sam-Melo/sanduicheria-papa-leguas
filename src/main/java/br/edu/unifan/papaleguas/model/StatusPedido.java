package br.edu.unifan.papaleguas.model;

public enum StatusPedido {
    EM_PREPARO("Em preparo"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String rotulo;

    StatusPedido(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
