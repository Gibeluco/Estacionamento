package model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

/**
 * Representa o ticket de entrada/saída do estacionamento.
 * CLASSE COMPOSTA: contém Veiculo, Vaga e Proprietario.
 */
public class Ticket {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String        id;
    private Veiculo       veiculo;       // COMPOSIÇÃO
    private Vaga          vaga;          // COMPOSIÇÃO
    private Proprietario  proprietario;  // COMPOSIÇÃO
    private LocalDateTime entrada;
    private LocalDateTime saida;
    private double        valorPago;
    private boolean       finalizado;

    /** Construtor para nova entrada */
    public Ticket(String id, Veiculo veiculo, Vaga vaga, Proprietario proprietario) {
        this.id           = id;
        this.veiculo      = veiculo;
        this.vaga         = vaga;
        this.proprietario = proprietario;
        this.entrada      = LocalDateTime.now();
        this.saida        = null;
        this.valorPago    = 0;
        this.finalizado   = false;
    }

    /** Construtor para reconstrução via CSV */
    public Ticket(String id, Veiculo veiculo, Vaga vaga, Proprietario proprietario,
                  LocalDateTime entrada, LocalDateTime saida,
                  double valorPago, boolean finalizado) {
        this.id           = id;
        this.veiculo      = veiculo;
        this.vaga         = vaga;
        this.proprietario = proprietario;
        this.entrada      = entrada;
        this.saida        = saida;
        this.valorPago    = valorPago;
        this.finalizado   = finalizado;
    }

    public String        getId()                    { return id; }
    public Veiculo       getVeiculo()               { return veiculo; }
    public Vaga          getVaga()                  { return vaga; }
    public Proprietario  getProprietario()          { return proprietario; }
    public LocalDateTime getEntrada()               { return entrada; }
    public LocalDateTime getSaida()                 { return saida; }
    public void          setSaida(LocalDateTime v)  { this.saida = v; }
    public double        getValorPago()             { return valorPago; }
    public void          setValorPago(double v)     { this.valorPago = v; }
    public boolean       isFinalizado()             { return finalizado; }
    public void          setFinalizado(boolean v)   { this.finalizado = v; }

    /** Calcula horas (mínimo 1 hora cobrada) */
    public long getHorasEstacionado() {
        LocalDateTime fim = (saida != null) ? saida : LocalDateTime.now();
        long minutos = Duration.between(entrada, fim).toMinutes();
        long horas = (long) Math.ceil(minutos / 60.0);
        return Math.max(1, horas);
    }

    /** Calcula o valor total */
    public double calcularValor() {
        return getHorasEstacionado() * veiculo.getTarifaHora();
    }

    /** CSV: id;placa;vagaNum;cpf;entrada;saida;valorPago;finalizado */
    public String toCsv() {
        return id + ";" + veiculo.getPlaca() + ";" + vaga.getNumero() + ";"
             + proprietario.getCpf() + ";" + entrada + ";"
             + (saida != null ? saida : "null") + ";"
             + valorPago + ";" + finalizado;
    }

    @Override
    public String toString() {
        return "Ticket[id=" + id
             + ", veiculo=" + veiculo.getPlaca()
             + ", vaga=" + vaga.getNumero()
             + ", entrada=" + entrada.format(FMT)
             + ", horas=" + getHorasEstacionado()
             + ", valor=R$" + String.format("%.2f", calcularValor())
             + ", status=" + (finalizado ? "Finalizado" : "Em aberto") + "]";
    }
}
