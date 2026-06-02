package model;

/**
 * HERANÇA: Moto extends Veiculo
 */
public class Moto extends Veiculo {

    private int cilindradas;

    public Moto(String placa, String modelo, String cor,
                String proprietarioCpf, int cilindradas) {
        super(placa, modelo, cor, proprietarioCpf);
        this.cilindradas = cilindradas;
    }

    public int  getCilindradas()      { return cilindradas; }
    public void setCilindradas(int v) { this.cilindradas = v; }

    @Override public String getTipo()       { return "Moto"; }
    @Override public double getTarifaHora() { return 4.00; }

    /** CSV: tipo;placa;modelo;cor;cpf;cilindradas */
    public String toCsv() {
        return "moto;" + toCsvBase() + ";" + cilindradas;
    }

    public static Moto fromCsv(String linha) {
        String[] p = linha.split(";");
        return new Moto(p[1], p[2], p[3], p[4], Integer.parseInt(p[5]));
    }

    @Override
    public String toString() {
        return "Moto[placa=" + getPlaca() + ", modelo=" + getModelo()
             + ", cilindradas=" + cilindradas + "cc, tarifa=R$4,00/h]";
    }
}
