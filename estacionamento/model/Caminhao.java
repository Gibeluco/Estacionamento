package model;

/**
 * HERANÇA: Caminhao extends Veiculo
 */
public class Caminhao extends Veiculo {

    private double capacidadeToneladas;

    public Caminhao(String placa, String modelo, String cor,
                    String proprietarioCpf, double capacidadeToneladas) {
        super(placa, modelo, cor, proprietarioCpf);
        this.capacidadeToneladas = capacidadeToneladas;
    }

    public double getCapacidadeToneladas()       { return capacidadeToneladas; }
    public void   setCapacidadeToneladas(double v){ this.capacidadeToneladas = v; }

    @Override public String getTipo()       { return "Caminhao"; }
    @Override public double getTarifaHora() { return 15.00; }

    /** CSV: tipo;placa;modelo;cor;cpf;capacidade */
    public String toCsv() {
        return "caminhao;" + toCsvBase() + ";" + capacidadeToneladas;
    }

    public static Caminhao fromCsv(String linha) {
        String[] p = linha.split(";");
        return new Caminhao(p[1], p[2], p[3], p[4], Double.parseDouble(p[5]));
    }

    @Override
    public String toString() {
        return "Caminhao[placa=" + getPlaca() + ", modelo=" + getModelo()
             + ", cap=" + capacidadeToneladas + "t, tarifa=R$15,00/h]";
    }
}
