package model;

/**
 * Representa o proprietário/cliente do veículo.
 * CLASSE COMPOSTA: referenciada em Veiculo e Ticket.
 */
public class Proprietario {

    private String cpf;
    private String nome;
    private String telefone;
    private String email;

    public Proprietario(String cpf, String nome, String telefone, String email) {
        this.cpf      = cpf;
        this.nome     = nome;
        this.telefone = telefone;
        this.email    = email;
    }

    public String getCpf()              { return cpf; }
    public void   setCpf(String v)      { this.cpf = v; }
    public String getNome()             { return nome; }
    public void   setNome(String v)     { this.nome = v; }
    public String getTelefone()         { return telefone; }
    public void   setTelefone(String v) { this.telefone = v; }
    public String getEmail()            { return email; }
    public void   setEmail(String v)    { this.email = v; }

    /** CSV: cpf;nome;telefone;email */
    public String toCsv() {
        return cpf + ";" + nome + ";" + telefone + ";" + email;
    }

    public static Proprietario fromCsv(String linha) {
        String[] p = linha.split(";");
        return new Proprietario(p[0], p[1], p[2], p[3]);
    }

    @Override
    public String toString() {
        return "Proprietario[cpf=" + cpf + ", nome=" + nome
             + ", tel=" + telefone + "]";
    }
}
