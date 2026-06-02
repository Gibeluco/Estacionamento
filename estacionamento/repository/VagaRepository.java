package repository;

import model.Vaga;
import java.io.*;
import java.util.*;

public class VagaRepository implements Repositorio<Vaga> {

    private static final String ARQUIVO = "data/vagas.csv";

    @Override
    public void salvar(Vaga v) {
        List<Vaga> lista = listarTodos();
        lista.add(v);
        salvarTodos(lista);
    }

    @Override
    public void atualizar(Vaga nova) {
        List<Vaga> lista = listarTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getNumero().equals(nova.getNumero())) {
                lista.set(i, nova);
                break;
            }
        }
        salvarTodos(lista);
    }

    @Override
    public void excluir(String numero) {
        List<Vaga> lista = listarTodos();
        lista.removeIf(v -> v.getNumero().equals(numero));
        salvarTodos(lista);
    }

    @Override
    public Vaga buscarPorId(String numero) {
        return listarTodos().stream()
                .filter(v -> v.getNumero().equals(numero))
                .findFirst().orElse(null);
    }

    public List<Vaga> listarLivres() {
        List<Vaga> livres = new ArrayList<>();
        for (Vaga v : listarTodos())
            if (!v.isOcupada()) livres.add(v);
        return livres;
    }

    @Override
    public List<Vaga> listarTodos() {
        List<Vaga> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null)
                if (!linha.isBlank()) lista.add(Vaga.fromCsv(linha));
        } catch (IOException e) {
            System.err.println("Erro ao ler vagas.csv: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void salvarTodos(List<Vaga> lista) {
        new File("data").mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO))) {
            for (Vaga v : lista) pw.println(v.toCsv());
        } catch (IOException e) {
            System.err.println("Erro ao salvar vagas.csv: " + e.getMessage());
        }
    }

    /** Cria vagas padrão se arquivo não existir */
    public void inicializarVagasPadrao() {
        if (listarTodos().isEmpty()) {
            List<Vaga> vagas = new ArrayList<>();
            for (int i = 1; i <= 20; i++)
                vagas.add(new Vaga("C" + String.format("%02d", i), Vaga.TipoVaga.COMUM));
            for (int i = 1; i <= 10; i++)
                vagas.add(new Vaga("M" + String.format("%02d", i), Vaga.TipoVaga.MOTO));
            for (int i = 1; i <= 5; i++)
                vagas.add(new Vaga("T" + String.format("%02d", i), Vaga.TipoVaga.CAMINHAO));
            salvarTodos(vagas);
            System.out.println("35 vagas inicializadas (20 comuns, 10 motos, 5 caminhoes).");
        }
    }
}
