package repository;

import model.Proprietario;
import java.io.*;
import java.util.*;

public class ProprietarioRepository implements Repositorio<Proprietario> {

    private static final String ARQUIVO = "data/proprietarios.csv";

    @Override
    public void salvar(Proprietario p) {
        List<Proprietario> lista = listarTodos();
        lista.add(p);
        salvarTodos(lista);
    }

    @Override
    public void atualizar(Proprietario novo) {
        List<Proprietario> lista = listarTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getCpf().equals(novo.getCpf())) {
                lista.set(i, novo);
                break;
            }
        }
        salvarTodos(lista);
    }

    @Override
    public void excluir(String cpf) {
        List<Proprietario> lista = listarTodos();
        lista.removeIf(p -> p.getCpf().equals(cpf));
        salvarTodos(lista);
    }

    @Override
    public Proprietario buscarPorId(String cpf) {
        return listarTodos().stream()
                .filter(p -> p.getCpf().equals(cpf))
                .findFirst().orElse(null);
    }

    @Override
    public List<Proprietario> listarTodos() {
        List<Proprietario> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (!linha.isBlank()) lista.add(Proprietario.fromCsv(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler proprietarios.csv: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void salvarTodos(List<Proprietario> lista) {
        new File("data").mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO))) {
            for (Proprietario p : lista) pw.println(p.toCsv());
        } catch (IOException e) {
            System.err.println("Erro ao salvar proprietarios.csv: " + e.getMessage());
        }
    }
}
