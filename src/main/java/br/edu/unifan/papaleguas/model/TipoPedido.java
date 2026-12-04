package br.edu.unifan.papaleguas.model;

public enum TipoPedido {
    BALCAO("Balcão / retirada"),
    ENTREGA("Entrega");

    private final String rotulo;

    TipoPedido(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
