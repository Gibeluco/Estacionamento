package repository;

import model.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class TicketRepository implements Repositorio<Ticket> {

    private static final String ARQUIVO = "data/tickets.csv";

    private VeiculoRepository     veiculoRepo;
    private VagaRepository        vagaRepo;
    private ProprietarioRepository propRepo;

    public TicketRepository(VeiculoRepository vr, VagaRepository vagr,
                            ProprietarioRepository pr) {
        this.veiculoRepo = vr;
        this.vagaRepo    = vagr;
        this.propRepo    = pr;
    }

    @Override
    public void salvar(Ticket t) {
        List<Ticket> lista = listarTodos();
        lista.add(t);
        salvarTodos(lista);
    }

    @Override
    public void atualizar(Ticket novo) {
        List<Ticket> lista = listarTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(novo.getId())) {
                lista.set(i, novo);
                break;
            }
        }
        salvarTodos(lista);
    }

    @Override
    public void excluir(String id) {
        List<Ticket> lista = listarTodos();
        lista.removeIf(t -> t.getId().equals(id));
        salvarTodos(lista);
    }

    @Override
    public Ticket buscarPorId(String id) {
        return listarTodos().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst().orElse(null);
    }

    public List<Ticket> listarAbertos() {
        List<Ticket> abertos = new ArrayList<>();
        for (Ticket t : listarTodos())
            if (!t.isFinalizado()) abertos.add(t);
        return abertos;
    }

    public List<Ticket> listarFinalizados() {
        List<Ticket> fin = new ArrayList<>();
        for (Ticket t : listarTodos())
            if (t.isFinalizado()) fin.add(t);
        return fin;
    }

    @Override
    public List<Ticket> listarTodos() {
        List<Ticket> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank()) continue;
                // CSV: id;placa;vagaNum;cpf;entrada;saida;valorPago;finalizado
                String[] p = linha.split(";");
                Veiculo v      = veiculoRepo.buscarPorId(p[1]);
                Vaga vaga      = vagaRepo.buscarPorId(p[2]);
                Proprietario pr = propRepo.buscarPorId(p[3]);
                if (v == null || vaga == null || pr == null) continue;
                LocalDateTime entrada = LocalDateTime.parse(p[4]);
                LocalDateTime saida   = p[5].equals("null") ? null : LocalDateTime.parse(p[5]);
                double valor          = Double.parseDouble(p[6]);
                boolean fin           = Boolean.parseBoolean(p[7]);
                lista.add(new Ticket(p[0], v, vaga, pr, entrada, saida, valor, fin));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler tickets.csv: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void salvarTodos(List<Ticket> lista) {
        new File("data").mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO))) {
            for (Ticket t : lista) pw.println(t.toCsv());
        } catch (IOException e) {
            System.err.println("Erro ao salvar tickets.csv: " + e.getMessage());
        }
    }
}
