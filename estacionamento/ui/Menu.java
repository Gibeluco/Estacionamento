package ui;

import model.*;
import service.*;
import java.util.*;

/**
 * Interface de terminal do sistema de estacionamento.
 * Contém: login, menu principal e todos os submenus.
 */
public class Menu {

    private Scanner              sc      = new Scanner(System.in);
    private AuthService          auth    = new AuthService();
    private EstacionamentoService service = new EstacionamentoService();

    // ── INÍCIO ────────────────────────────────────────────────────────
    public void iniciar() {
        limpar();
        cabecalho();
        boolean logado = telaLogin();
        if (logado) menuPrincipal();
        System.out.println("\nSistema encerrado. Ate logo!");
    }

    // ── LOGIN ─────────────────────────────────────────────────────────
    private boolean telaLogin() {
        while (true) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("                   LOGIN");
            System.out.println("-".repeat(50));
            System.out.print("  Usuario : ");
            String usuario = sc.nextLine().trim();
            System.out.print("  Senha   : ");
            String senha = sc.nextLine().trim();

            try {
                auth.autenticar(usuario, senha);
                System.out.println("\n  Bem-vindo, " + usuario + "!");
                pausar();
                return true;
            } catch (Exception e) {
                if (e.getMessage().equals("BLOQUEADO")) {
                    System.out.println("\n  [!] Acesso bloqueado apos 3 tentativas.");
                    System.out.println("  Voce precisa redefinir sua senha.");
                    pausar();
                    telaRedefinirSenha(usuario);
                    // Tenta login novamente após redefinição
                } else {
                    System.out.println("\n  [X] " + e.getMessage());
                }
            }
        }
    }

    private void telaRedefinirSenha(String usuario) {
        System.out.println("\n" + "-".repeat(50));
        System.out.println("            REDEFINIR SENHA");
        System.out.println("  A nova senha deve ser diferente das 3 ultimas.");
        System.out.println("-".repeat(50));
        while (true) {
            System.out.print("  Nova senha         : ");
            String nova = sc.nextLine().trim();
            System.out.print("  Confirme a senha   : ");
            String conf = sc.nextLine().trim();

            if (!nova.equals(conf)) {
                System.out.println("  [X] As senhas nao coincidem. Tente novamente.");
                continue;
            }
            try {
                auth.redefinirSenha(usuario, nova);
                System.out.println("  [OK] Senha redefinida com sucesso!");
                pausar();
                return;
            } catch (Exception e) {
                System.out.println("  [X] " + e.getMessage());
            }
        }
    }

    // ── MENU PRINCIPAL ────────────────────────────────────────────────
    private void menuPrincipal() {
        while (true) {
            limpar();
            cabecalho();
            System.out.println("  1. Proprietarios");
            System.out.println("  2. Veiculos");
            System.out.println("  3. Vagas");
            System.out.println("  4. Entrada de Veiculo");
            System.out.println("  5. Saida de Veiculo");
            System.out.println("  6. Consultar Tickets");
            System.out.println("  7. Relatorio Geral");
            System.out.println("  0. Sair");
            System.out.print("\n  Opcao: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> menuProprietarios();
                case "2" -> menuVeiculos();
                case "3" -> menuVagas();
                case "4" -> menuEntrada();
                case "5" -> menuSaida();
                case "6" -> menuTickets();
                case "7" -> { service.imprimirRelatorio(); pausar(); }
                case "0" -> { return; }
                default  -> { System.out.println("  Opcao invalida."); pausar(); }
            }
        }
    }

    // ── PROPRIETARIOS ─────────────────────────────────────────────────
    private void menuProprietarios() {
        while (true) {
            limpar();
            titulo("PROPRIETARIOS");
            System.out.println("  1. Cadastrar proprietario");
            System.out.println("  2. Listar proprietarios");
            System.out.println("  3. Buscar por CPF");
            System.out.println("  0. Voltar");
            System.out.print("\n  Opcao: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1" -> cadastrarProprietario();
                case "2" -> listarProprietarios();
                case "3" -> buscarProprietario();
                case "0" -> { return; }
            }
        }
    }

    private void cadastrarProprietario() {
        titulo("CADASTRAR PROPRIETARIO");
        System.out.print("  CPF       : "); String cpf = sc.nextLine().trim();
        System.out.print("  Nome      : "); String nome = sc.nextLine().trim();
        System.out.print("  Telefone  : "); String tel = sc.nextLine().trim();
        System.out.print("  Email     : "); String email = sc.nextLine().trim();
        try {
            service.cadastrarProprietario(new Proprietario(cpf, nome, tel, email));
            System.out.println("\n  [OK] Proprietario cadastrado: " + nome);
        } catch (Exception e) {
            System.out.println("\n  [X] " + e.getMessage());
        }
        pausar();
    }

    private void listarProprietarios() {
        titulo("LISTA DE PROPRIETARIOS");
        List<Proprietario> lista = service.listarProprietarios();
        if (lista.isEmpty()) { System.out.println("  Nenhum proprietario cadastrado."); }
        else {
            System.out.printf("  %-15s %-25s %-15s%n", "CPF", "Nome", "Telefone");
            System.out.println("  " + "-".repeat(55));
            for (Proprietario p : lista)
                System.out.printf("  %-15s %-25s %-15s%n",
                        p.getCpf(), p.getNome(), p.getTelefone());
        }
        pausar();
    }

    private void buscarProprietario() {
        titulo("BUSCAR PROPRIETARIO");
        System.out.print("  CPF: "); String cpf = sc.nextLine().trim();
        Proprietario p = service.buscarProprietario(cpf);
        if (p == null) System.out.println("  Proprietario nao encontrado.");
        else {
            System.out.println("\n  " + p);
            List<Veiculo> veiculos = new ArrayList<>();
            for (Veiculo v : service.listarVeiculos())
                if (v.getProprietarioCpf().equals(cpf)) veiculos.add(v);
            System.out.println("  Veiculos: " + veiculos.size());
            for (Veiculo v : veiculos)
                System.out.println("    - " + v);
        }
        pausar();
    }

    // ── VEICULOS ──────────────────────────────────────────────────────
    private void menuVeiculos() {
        while (true) {
            limpar();
            titulo("VEICULOS");
            System.out.println("  1. Cadastrar veiculo");
            System.out.println("  2. Listar veiculos");
            System.out.println("  3. Buscar por placa");
            System.out.println("  0. Voltar");
            System.out.print("\n  Opcao: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1" -> cadastrarVeiculo();
                case "2" -> listarVeiculos();
                case "3" -> buscarVeiculo();
                case "0" -> { return; }
            }
        }
    }

    private void cadastrarVeiculo() {
        titulo("CADASTRAR VEICULO");
        System.out.print("  CPF do proprietario : "); String cpf = sc.nextLine().trim();
        System.out.print("  Placa               : "); String placa = sc.nextLine().trim();
        System.out.print("  Modelo              : "); String modelo = sc.nextLine().trim();
        System.out.print("  Cor                 : "); String cor = sc.nextLine().trim();
        System.out.println("  Tipo: 1-Carro  2-Moto  3-Caminhao");
        System.out.print("  Tipo: "); String tipo = sc.nextLine().trim();

        try {
            Veiculo v = switch (tipo) {
                case "1" -> {
                    System.out.print("  Qtd portas: "); int p = Integer.parseInt(sc.nextLine().trim());
                    yield new Carro(placa, modelo, cor, cpf, p);
                }
                case "2" -> {
                    System.out.print("  Cilindradas: "); int cc = Integer.parseInt(sc.nextLine().trim());
                    yield new Moto(placa, modelo, cor, cpf, cc);
                }
                case "3" -> {
                    System.out.print("  Capacidade (ton): "); double cap = Double.parseDouble(sc.nextLine().trim());
                    yield new Caminhao(placa, modelo, cor, cpf, cap);
                }
                default -> throw new Exception("Tipo invalido.");
            };
            service.cadastrarVeiculo(v);
            System.out.println("\n  [OK] Veiculo cadastrado: " + v);
        } catch (Exception e) {
            System.out.println("\n  [X] " + e.getMessage());
        }
        pausar();
    }

    private void listarVeiculos() {
        titulo("LISTA DE VEICULOS");
        List<Veiculo> lista = service.listarVeiculos();
        if (lista.isEmpty()) { System.out.println("  Nenhum veiculo cadastrado."); }
        else {
            System.out.printf("  %-12s %-10s %-20s %-10s %-10s%n",
                    "Placa", "Tipo", "Modelo", "Cor", "Tarifa/h");
            System.out.println("  " + "-".repeat(65));
            for (Veiculo v : lista)
                System.out.printf("  %-12s %-10s %-20s %-10s R$%.2f%n",
                        v.getPlaca(), v.getTipo(), v.getModelo(),
                        v.getCor(), v.getTarifaHora());
        }
        pausar();
    }

    private void buscarVeiculo() {
        titulo("BUSCAR VEICULO");
        System.out.print("  Placa: "); String placa = sc.nextLine().trim();
        Veiculo v = service.buscarVeiculo(placa);
        if (v == null) System.out.println("  Veiculo nao encontrado.");
        else System.out.println("\n  " + v);
        pausar();
    }

    // ── VAGAS ─────────────────────────────────────────────────────────
    private void menuVagas() {
        titulo("VAGAS DO ESTACIONAMENTO");
        List<Vaga> todas = service.listarVagas();
        System.out.printf("  %-8s %-12s %-10s%n", "Numero", "Tipo", "Status");
        System.out.println("  " + "-".repeat(32));
        for (Vaga v : todas)
            System.out.printf("  %-8s %-12s %-10s%n",
                    v.getNumero(), v.getTipo(),
                    v.isOcupada() ? "OCUPADA" : "LIVRE");
        long livres = todas.stream().filter(v -> !v.isOcupada()).count();
        System.out.println("\n  Total: " + todas.size() + " | Livres: " + livres
                + " | Ocupadas: " + (todas.size() - livres));
        pausar();
    }

    // ── ENTRADA ───────────────────────────────────────────────────────
    private void menuEntrada() {
        titulo("REGISTRAR ENTRADA");
        // Mostra vagas livres
        System.out.println("  Vagas disponiveis:");
        service.listarVagasLivres().forEach(v ->
            System.out.println("    " + v.getNumero() + " [" + v.getTipo() + "]"));
        System.out.println();
        System.out.print("  Placa do veiculo : "); String placa = sc.nextLine().trim();
        System.out.print("  Numero da vaga   : "); String vaga = sc.nextLine().trim();
        try {
            Ticket t = service.registrarEntrada(placa, vaga.toUpperCase());
            System.out.println("\n  [OK] Entrada registrada!");
            System.out.println("  " + t);
        } catch (Exception e) {
            System.out.println("\n  [X] " + e.getMessage());
        }
        pausar();
    }

    // ── SAÍDA ─────────────────────────────────────────────────────────
    private void menuSaida() {
        titulo("REGISTRAR SAIDA");
        List<Ticket> abertos = service.listarTicketsAbertos();
        if (abertos.isEmpty()) {
            System.out.println("  Nenhum veiculo no patio."); pausar(); return;
        }
        System.out.printf("  %-10s %-12s %-20s %-12s%n",
                "Ticket", "Placa", "Proprietario", "Entrada");
        System.out.println("  " + "-".repeat(55));
        for (Ticket t : abertos)
            System.out.printf("  %-10s %-12s %-20s %-12s%n",
                    t.getId(), t.getVeiculo().getPlaca(),
                    t.getProprietario().getNome(),
                    t.getEntrada().toLocalTime().toString().substring(0,5));
        System.out.print("\n  ID do ticket: "); String id = sc.nextLine().trim();
        try {
            Ticket t = service.registrarSaida(id.toUpperCase());
            System.out.println("\n  [OK] Saida registrada!");
            System.out.printf("  Veiculo : %s%n", t.getVeiculo().getPlaca());
            System.out.printf("  Horas   : %d h%n", t.getHorasEstacionado());
            System.out.printf("  Tarifa  : R$ %.2f/h%n", t.getVeiculo().getTarifaHora());
            System.out.printf("  TOTAL   : R$ %.2f%n", t.getValorPago());
        } catch (Exception e) {
            System.out.println("\n  [X] " + e.getMessage());
        }
        pausar();
    }

    // ── TICKETS ───────────────────────────────────────────────────────
    private void menuTickets() {
        while (true) {
            limpar();
            titulo("CONSULTAR TICKETS");
            System.out.println("  1. Tickets em aberto");
            System.out.println("  2. Todos os tickets");
            System.out.println("  0. Voltar");
            System.out.print("\n  Opcao: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1" -> listarTickets(service.listarTicketsAbertos(), "EM ABERTO");
                case "2" -> listarTickets(service.listarTicketsTodos(), "TODOS");
                case "0" -> { return; }
            }
        }
    }

    private void listarTickets(List<Ticket> lista, String titulo) {
        titulo("TICKETS - " + titulo);
        if (lista.isEmpty()) { System.out.println("  Nenhum ticket."); pausar(); return; }
        System.out.printf("  %-10s %-12s %-6s %-20s %-12s %-10s%n",
                "ID", "Placa", "Tipo", "Proprietario", "Entrada", "Status");
        System.out.println("  " + "-".repeat(72));
        for (Ticket t : lista) {
            System.out.printf("  %-10s %-12s %-6s %-20s %-12s %-10s%n",
                    t.getId(), t.getVeiculo().getPlaca(),
                    t.getVeiculo().getTipo(),
                    t.getProprietario().getNome(),
                    t.getEntrada().toLocalDate().toString(),
                    t.isFinalizado() ? "Finalizado" : "Em aberto");
        }
        pausar();
    }

    // ── UTILITÁRIOS ───────────────────────────────────────────────────
    private void limpar() {
        System.out.print("\033[H\033[2J"); System.out.flush();
    }

    private void cabecalho() {
        System.out.println("=".repeat(50));
        System.out.println("        SISTEMA DE ESTACIONAMENTO v1.0");
        System.out.println("=".repeat(50));
    }

    private void titulo(String t) {
        System.out.println("\n  -- " + t + " --\n");
    }

    private void pausar() {
        System.out.print("\n  [Enter para continuar]");
        sc.nextLine();
    }
}
