package model;

/**
 * CLASSE ABSTRATA - representa um veículo genérico.
 * Subclasses: Carro, Moto, Caminhao
 */
public abstract class Veiculo {

    private String placa;
    private String modelo;
    private String cor;
    private String proprietarioCpf;

    public Veiculo(String placa, String modelo, String cor, String proprietarioCpf) {
        this.placa            = placa.toUpperCase();
        this.modelo           = modelo;
        this.cor              = cor;
        this.proprietarioCpf  = proprietarioCpf;
    }

    public String getPlaca()                    { return placa; }
    public void   setPlaca(String v)            { this.placa = v.toUpperCase(); }
    public String getModelo()                   { return modelo; }
    public void   setModelo(String v)           { this.modelo = v; }
    public String getCor()                      { return cor; }
    public void   setCor(String v)              { this.cor = v; }
    public String getProprietarioCpf()          { return proprietarioCpf; }
    public void   setProprietarioCpf(String v)  { this.proprietarioCpf = v; }

    /** POLIMORFISMO - cada tipo retorna seu nome */
    public abstract String getTipo();

    /** POLIMORFISMO - cada tipo tem tarifa por hora diferente */
    public abstract double getTarifaHora();

    /** Linha CSV base */
    public String toCsvBase() {
        return placa + ";" + modelo + ";" + cor + ";" + proprietarioCpf;
    }

    @Override
    public String toString() {
        return getTipo() + "[placa=" + placa + ", modelo=" + modelo
             + ", cor=" + cor + ", tarifa=R$" + String.format("%.2f", getTarifaHora()) + "/h]";
    }
}
