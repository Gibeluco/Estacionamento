package model;

/**
 * HERANÇA: Carro extends Veiculo
 */
public class Carro extends Veiculo {

    private int quantidadePortas;

    public Carro(String placa, String modelo, String cor,
                 String proprietarioCpf, int quantidadePortas) {
        super(placa, modelo, cor, proprietarioCpf);
        this.quantidadePortas = quantidadePortas;
    }

    public int  getQuantidadePortas()      { return quantidadePortas; }
    public void setQuantidadePortas(int v) { this.quantidadePortas = v; }

    @Override public String getTipo()          { return "Carro"; }
    @Override public double getTarifaHora()    { return 8.00; }

    /** CSV: tipo;placa;modelo;cor;cpf;portas */
    public String toCsv() {
        return "carro;" + toCsvBase() + ";" + quantidadePortas;
    }

    public static Carro fromCsv(String linha) {
        String[] p = linha.split(";");
        return new Carro(p[1], p[2], p[3], p[4], Integer.parseInt(p[5]));
    }

    @Override
    public String toString() {
        return "Carro[placa=" + getPlaca() + ", modelo=" + getModelo()
             + ", portas=" + quantidadePortas + ", tarifa=R$8,00/h]";
    }
}
