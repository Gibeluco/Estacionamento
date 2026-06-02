package repository;

import model.*;
import java.io.*;
import java.util.*;

public class VeiculoRepository implements Repositorio<Veiculo> {

    private static final String ARQUIVO = "data/veiculos.csv";

    @Override
    public void salvar(Veiculo v) {
        List<Veiculo> lista = listarTodos();
        lista.add(v);
        salvarTodos(lista);
    }

    @Override
    public void atualizar(Veiculo novo) {
        List<Veiculo> lista = listarTodos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getPlaca().equals(novo.getPlaca())) {
                lista.set(i, novo);
                break;
            }
        }
        salvarTodos(lista);
    }

    @Override
    public void excluir(String placa) {
        List<Veiculo> lista = listarTodos();
        lista.removeIf(v -> v.getPlaca().equals(placa.toUpperCase()));
        salvarTodos(lista);
    }

    @Override
    public Veiculo buscarPorId(String placa) {
        return listarTodos().stream()
                .filter(v -> v.getPlaca().equals(placa.toUpperCase()))
                .findFirst().orElse(null);
    }

    public List<Veiculo> buscarPorProprietario(String cpf) {
        List<Veiculo> todos = listarTodos();
        List<Veiculo> resultado = new ArrayList<>();
        for (Veiculo v : todos)
            if (v.getProprietarioCpf().equals(cpf)) resultado.add(v);
        return resultado;
    }

    @Override
    public List<Veiculo> listarTodos() {
        List<Veiculo> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return lista;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank()) continue;
                String tipo = linha.split(";")[0];
                // POLIMORFISMO: instancia a subclasse correta
                switch (tipo) {
                    case "carro"    -> lista.add(Carro.fromCsv(linha));
                    case "moto"     -> lista.add(Moto.fromCsv(linha));
                    case "caminhao" -> lista.add(Caminhao.fromCsv(linha));
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler veiculos.csv: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public void salvarTodos(List<Veiculo> lista) {
        new File("data").mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO))) {
            for (Veiculo v : lista) {
                // POLIMORFISMO: chama toCsv() da subclasse correta
                if (v instanceof Carro c)     pw.println(c.toCsv());
                else if (v instanceof Moto m) pw.println(m.toCsv());
                else if (v instanceof Caminhao cam) pw.println(cam.toCsv());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar veiculos.csv: " + e.getMessage());
        }
    }
}
