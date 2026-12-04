package br.edu.unifan.papaleguas;

/**
 * Classe de partida do .jar executavel.
 * Ela NAO estende Application de proposito: isso permite rodar o JavaFX a partir
 * de um "fat jar" (java -jar PapaLeguas.jar) sem configurar modulos.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
