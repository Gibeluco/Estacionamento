import ui.Menu;

/**
 * Ponto de entrada do Sistema de Estacionamento.
 *
 * Para compilar (dentro da pasta estacionamento/):
 *   javac -d out model/*.java repository/*.java service/*.java ui/*.java Main.java
 *
 * Para executar:
 *   cd out && java Main
 */
public class Main {
    public static void main(String[] args) {
        new Menu().iniciar();
    }
}
