package service;

import java.io.*;
import java.util.*;

/**
 * Gerencia login, bloqueio após 3 erros e histórico das últimas 3 senhas.
 * Persiste em data/usuarios.csv  (usuario;senhaAtual;hist1;hist2;hist3)
 */
public class AuthService {

    private static final String ARQUIVO     = "data/usuarios.csv";
    private static final int    MAX_ERROS   = 3;
    private static final int    MAX_HIST    = 3;

    private Map<String, String>       senhas   = new HashMap<>();
    private Map<String, List<String>> historico = new HashMap<>();
    private Map<String, Integer>      erros    = new HashMap<>();

    public AuthService() {
        carregar();
        // Cria usuário padrão se arquivo vazio
        if (senhas.isEmpty()) {
            senhas.put("admin", "admin123");
            historico.put("admin", new ArrayList<>());
            salvar();
            System.out.println("[INFO] Usuario padrao criado: admin / admin123");
        }
    }

    /** Tenta autenticar. Retorna true se ok, false se erro. Lança exceção se bloqueado. */
    public boolean autenticar(String usuario, String senha) throws Exception {
        if (!senhas.containsKey(usuario))
            throw new Exception("Usuario nao encontrado.");

        int tentativas = erros.getOrDefault(usuario, 0);

        if (tentativas >= MAX_ERROS)
            throw new Exception("BLOQUEADO");

        if (senhas.get(usuario).equals(senha)) {
            erros.put(usuario, 0);
            return true;
        }

        erros.put(usuario, tentativas + 1);
        int restam = MAX_ERROS - erros.get(usuario);

        if (restam <= 0) throw new Exception("BLOQUEADO");

        throw new Exception("Senha incorreta. Tentativas restantes: " + restam);
    }

    /** Redefine senha. Valida diferença das últimas 3. */
    public void redefinirSenha(String usuario, String novaSenha) throws Exception {
        if (novaSenha == null || novaSenha.length() < 6)
            throw new Exception("A senha deve ter pelo menos 6 caracteres.");

        List<String> hist = historico.getOrDefault(usuario, new ArrayList<>());
        String atual = senhas.get(usuario);

        if (novaSenha.equals(atual))
            throw new Exception("A nova senha nao pode ser igual a senha atual.");

        if (hist.contains(novaSenha))
            throw new Exception("A senha nao pode ser igual a uma das ultimas "
                                + MAX_HIST + " senhas usadas.");

        // Rotaciona histórico
        hist.add(0, atual);
        if (hist.size() > MAX_HIST) hist = hist.subList(0, MAX_HIST);

        senhas.put(usuario, novaSenha);
        historico.put(usuario, hist);
        erros.put(usuario, 0);
        salvar();
    }

    public boolean usuarioExiste(String usuario) {
        return senhas.containsKey(usuario);
    }

    public boolean estaBloqueado(String usuario) {
        return erros.getOrDefault(usuario, 0) >= MAX_ERROS;
    }

    // ── CSV ───────────────────────────────────────────────────────────
    // formato: usuario;senhaAtual;hist1;hist2;hist3  (hist podem ser vazios)

    private void carregar() {
        File f = new File(ARQUIVO);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank()) continue;
                String[] p = linha.split(";", -1);
                String user = p[0];
                senhas.put(user, p[1]);
                List<String> hist = new ArrayList<>();
                for (int i = 2; i < p.length && i < 2 + MAX_HIST; i++)
                    if (!p[i].isEmpty()) hist.add(p[i]);
                historico.put(user, hist);
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler usuarios.csv: " + e.getMessage());
        }
    }

    private void salvar() {
        new File("data").mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO))) {
            for (String user : senhas.keySet()) {
                StringBuilder sb = new StringBuilder();
                sb.append(user).append(";").append(senhas.get(user));
                List<String> hist = historico.getOrDefault(user, new ArrayList<>());
                for (int i = 0; i < MAX_HIST; i++)
                    sb.append(";").append(i < hist.size() ? hist.get(i) : "");
                pw.println(sb);
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar usuarios.csv: " + e.getMessage());
        }
    }
}
