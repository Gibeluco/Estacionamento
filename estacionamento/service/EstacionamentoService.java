package service;

import model.*;
import repository.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Centraliza as regras de negócio do estacionamento.
 */
public class EstacionamentoService {

    private VeiculoRepository      veiculoRepo;
    private VagaRepository         vagaRepo;
    private ProprietarioRepository propRepo;
    private TicketRepository       ticketRepo;

    private int contadorTicket = 1;

    public EstacionamentoService() {
        this.propRepo    = new ProprietarioRepository();
        this.veiculoRepo = new VeiculoRepository();
        this.vagaRepo    = new VagaRepository();
        this.ticketRepo  = new TicketRepository(veiculoRepo, vagaRepo, propRepo);
        vagaRepo.inicializarVagasPadrao();

        // Ajusta contador de tickets
        List<Ticket> tickets = ticketRepo.listarTodos();
        if (!tickets.isEmpty()) {
            String ultimoId = tickets.get(tickets.size() - 1).getId();
            try { contadorTicket = Integer.parseInt(ultimoId.replace("TK", "")) + 1; }
            catch (NumberFormatException ignored) { contadorTicket = tickets.size() + 1; }
        }
    }

    // ── PROPRIETARIO ──────────────────────────────────────────────────
    public void cadastrarProprietario(Proprietario p) throws Exception {
        if (propRepo.buscarPorId(p.getCpf()) != null)
            throw new Exception("CPF ja cadastrado.");
        propRepo.salvar(p);
    }

    public List<Proprietario> listarProprietarios() {
        return propRepo.listarTodos();
    }

    public Proprietario buscarProprietario(String cpf) {
        return propRepo.buscarPorId(cpf);
    }

    // ── VEICULO ───────────────────────────────────────────────────────
    public void cadastrarVeiculo(Veiculo v) throws Exception {
        if (propRepo.buscarPorId(v.getProprietarioCpf()) == null)
            throw new Exception("Proprietario nao encontrado. Cadastre-o primeiro.");
        if (veiculoRepo.buscarPorId(v.getPlaca()) != null)
            throw new Exception("Placa ja cadastrada.");
        veiculoRepo.salvar(v);
    }

    public List<Veiculo> listarVeiculos() {
        return veiculoRepo.listarTodos();
    }

    public Veiculo buscarVeiculo(String placa) {
        return veiculoRepo.buscarPorId(placa);
    }

    // ── VAGAS ─────────────────────────────────────────────────────────
    public List<Vaga> listarVagas() {
        return vagaRepo.listarTodos();
    }

    public List<Vaga> listarVagasLivres() {
        return vagaRepo.listarLivres();
    }

    // ── ENTRADA ───────────────────────────────────────────────────────
    public Ticket registrarEntrada(String placa, String numeroVaga) throws Exception {
        Veiculo veiculo = veiculoRepo.buscarPorId(placa);
        if (veiculo == null)
            throw new Exception("Veiculo nao encontrado. Placa: " + placa);

        // Verifica se já está no pátio
        for (Ticket t : ticketRepo.listarAbertos())
            if (t.getVeiculo().getPlaca().equals(placa.toUpperCase()))
                throw new Exception("Veiculo ja esta no patio (Ticket: " + t.getId() + ")");

        Vaga vaga = vagaRepo.buscarPorId(numeroVaga);
        if (vaga == null)
            throw new Exception("Vaga nao encontrada: " + numeroVaga);
        if (vaga.isOcupada())
            throw new Exception("Vaga " + numeroVaga + " ja esta ocupada.");
        if (!vaga.aceitaVeiculo(veiculo))
            throw new Exception("Vaga " + numeroVaga + " nao aceita " + veiculo.getTipo());

        Proprietario prop = propRepo.buscarPorId(veiculo.getProprietarioCpf());
        if (prop == null)
            throw new Exception("Proprietario do veiculo nao encontrado.");

        String idTicket = "TK" + String.format("%04d", contadorTicket++);
        Ticket ticket = new Ticket(idTicket, veiculo, vaga, prop);

        vaga.setOcupada(true);
        vagaRepo.atualizar(vaga);
        ticketRepo.salvar(ticket);

        return ticket;
    }

    // ── SAÍDA ─────────────────────────────────────────────────────────
    public Ticket registrarSaida(String idTicket) throws Exception {
        Ticket ticket = ticketRepo.buscarPorId(idTicket);
        if (ticket == null)
            throw new Exception("Ticket nao encontrado: " + idTicket);
        if (ticket.isFinalizado())
            throw new Exception("Este ticket ja foi finalizado.");

        ticket.setSaida(LocalDateTime.now());
        double valor = ticket.calcularValor();
        ticket.setValorPago(valor);
        ticket.setFinalizado(true);

        Vaga vaga = vagaRepo.buscarPorId(ticket.getVaga().getNumero());
        if (vaga != null) {
            vaga.setOcupada(false);
            vagaRepo.atualizar(vaga);
        }

        ticketRepo.atualizar(ticket);
        return ticket;
    }

    // ── CONSULTAS ─────────────────────────────────────────────────────
    public List<Ticket> listarTicketsAbertos() {
        return ticketRepo.listarAbertos();
    }

    public List<Ticket> listarTicketsTodos() {
        return ticketRepo.listarTodos();
    }

    // ── RELATÓRIO ─────────────────────────────────────────────────────
    public void imprimirRelatorio() {
        List<Ticket> todos       = ticketRepo.listarTodos();
        List<Ticket> abertos     = ticketRepo.listarAbertos();
        List<Ticket> finalizados = ticketRepo.listarFinalizados();
        List<Vaga>   vagas       = vagaRepo.listarTodos();

        double totalArrecadado = finalizados.stream()
                .mapToDouble(Ticket::getValorPago).sum();

        long vagasLivres   = vagas.stream().filter(v -> !v.isOcupada()).count();
        long vagasOcupadas = vagas.stream().filter(Vaga::isOcupada).count();

        // Contagem por tipo de veículo
        Map<String, Long> porTipo = new HashMap<>();
        for (Ticket t : todos) {
            String tipo = t.getVeiculo().getTipo();
            porTipo.put(tipo, porTipo.getOrDefault(tipo, 0L) + 1);
        }

        System.out.println("\n" + "=".repeat(58));
        System.out.println("          RELATORIO GERAL DO ESTACIONAMENTO");
        System.out.println("=".repeat(58));
        System.out.printf("  Total de tickets gerados : %d%n", todos.size());
        System.out.printf("  Tickets em aberto        : %d%n", abertos.size());
        System.out.printf("  Tickets finalizados      : %d%n", finalizados.size());
        System.out.printf("  Total arrecadado         : R$ %.2f%n", totalArrecadado);
        System.out.println("-".repeat(58));
        System.out.printf("  Vagas totais             : %d%n", vagas.size());
        System.out.printf("  Vagas ocupadas           : %d%n", vagasOcupadas);
        System.out.printf("  Vagas livres             : %d%n", vagasLivres);
        System.out.println("-".repeat(58));
        System.out.println("  Entradas por tipo de veiculo:");
        porTipo.forEach((tipo, qtd) ->
            System.out.printf("    %-15s : %d%n", tipo, qtd));
        System.out.println("-".repeat(58));
        System.out.println("  Veiculos atualmente no patio:");
        if (abertos.isEmpty()) {
            System.out.println("    Nenhum veiculo no patio.");
        } else {
            System.out.printf("  %-10s %-12s %-20s %-8s%n",
                    "Ticket", "Placa", "Proprietario", "Horas");
            for (Ticket t : abertos) {
                System.out.printf("  %-10s %-12s %-20s %-8d%n",
                        t.getId(), t.getVeiculo().getPlaca(),
                        t.getProprietario().getNome(),
                        t.getHorasEstacionado());
            }
        }
        System.out.println("=".repeat(58));
    }
}
