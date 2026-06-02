package model;

/**
 * Representa uma vaga do estacionamento.
 * CLASSE COMPOSTA: referenciada em Ticket.
 */
public class Vaga {

    public enum TipoVaga { COMUM, MOTO, CAMINHAO }

    private String   numero;
    private TipoVaga tipo;
    private boolean  ocupada;

    public Vaga(String numero, TipoVaga tipo) {
        this.numero  = numero;
        this.tipo    = tipo;
        this.ocupada = false;
    }

    public String   getNumero()          { return numero; }
    public void     setNumero(String v)  { this.numero = v; }
    public TipoVaga getTipo()            { return tipo; }
    public void     setTipo(TipoVaga v)  { this.tipo = v; }
    public boolean  isOcupada()          { return ocupada; }
    public void     setOcupada(boolean v){ this.ocupada = v; }

    /** Verifica se o veículo é compatível com a vaga */
    public boolean aceitaVeiculo(Veiculo v) {
        if (v instanceof Moto)     return tipo == TipoVaga.MOTO    || tipo == TipoVaga.COMUM;
        if (v instanceof Caminhao) return tipo == TipoVaga.CAMINHAO;
        return tipo == TipoVaga.COMUM;
    }

    /** CSV: numero;tipo;ocupada */
    public String toCsv() {
        return numero + ";" + tipo.name() + ";" + ocupada;
    }

    public static Vaga fromCsv(String linha) {
        String[] p = linha.split(";");
        Vaga v = new Vaga(p[0], TipoVaga.valueOf(p[1]));
        v.setOcupada(Boolean.parseBoolean(p[2]));
        return v;
    }

    @Override
    public String toString() {
        return "Vaga[" + numero + " | " + tipo + " | "
             + (ocupada ? "OCUPADA" : "LIVRE") + "]";
    }
}
