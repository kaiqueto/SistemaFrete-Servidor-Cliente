package servidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManager;

import modelo.Frete;
import util.JPAUtil;


public class AtendimentoCliente implements Runnable {

    private static final double PESO_MAXIMO = 30.0;

    private static final Map<String, BigDecimal> TARIFAS = new HashMap<>();
    static {
        TARIFAS.put("NORMAL", new BigDecimal("5.00"));
        TARIFAS.put("EXPRESSO", new BigDecimal("10.00"));
    }

    private final Socket socket;
    private final int numeroCliente;

    public AtendimentoCliente(Socket socket, int numeroCliente) {
        this.socket = socket;
        this.numeroCliente = numeroCliente;
    }

    @Override
    public void run() {

        EntityManager em = JPAUtil.getEntityManager();

        try (BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter saida = new PrintWriter(
                     new java.io.OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            String linha;
            while ((linha = entrada.readLine()) != null) {
                String[] partes = linha.split(";", -1);
                String comando = partes[0].trim().toUpperCase();

                if (comando.equals("SAIR")) {
                    break;
                }

                String resposta;
                try {
                    if (comando.equals("CALCULAR")) {
                        resposta = calcular(em, partes);
                    } else if (comando.equals("CONSULTAR")) {
                        resposta = consultar(em, partes);
                    } else {
                        throw new FreteInvalidoException("Comando desconhecido.");
                    }
                } catch (FreteInvalidoException e) {
                    resposta = "ERRO;" + e.getMessage();
                    System.out.println("Cliente " + numeroCliente + ": " + e.getMessage());
                    System.out.println("Servidor continua aguardando solicitações.");
                } catch (NumberFormatException e) {
                    resposta = "ERRO;Valor numérico inválido.";
                    System.out.println("Cliente " + numeroCliente + ": entrada incompatível (" + e.getMessage() + ").");
                    System.out.println("Servidor continua aguardando solicitações.");
                } catch (Exception e) {
                    resposta = "ERRO;Falha ao acessar o banco de dados.";
                    System.out.println("Cliente " + numeroCliente + ": erro inesperado - " + e.getMessage());
                    System.out.println("Servidor continua aguardando solicitações.");
                }
                saida.println(resposta);
            }
        } catch (IOException e) {
            System.out.println("Falha de comunicação com o cliente " + numeroCliente + ": " + e.getMessage());
        } finally {
            if (em.isOpen()) {
                em.close();
            }
            try {
                socket.close();
            } catch (IOException e) {

            }
            System.out.println("Cliente " + numeroCliente + " desconectado.");
        }
    }

    private String calcular(EntityManager em, String[] partes) throws FreteInvalidoException {
        if (partes.length != 4) {
            throw new FreteInvalidoException("Dados incompletos.");
        }

        String cliente = partes[1].trim();
        String modalidade = partes[3].trim().toUpperCase();

        if (cliente.isEmpty()) {
            throw new FreteInvalidoException("Nome do cliente não informado.");
        }

        // Pode lancar NumberFormatException (tratada em run)
        double peso = Double.parseDouble(partes[2].trim().replace(',', '.'));

        if (peso <= 0 || peso > PESO_MAXIMO) {
            throw new FreteInvalidoException("Peso deve ser maior que zero e até 30 kg.");
        }
        if (!TARIFAS.containsKey(modalidade)) {
            throw new FreteInvalidoException("Modalidade inválida. Use NORMAL ou EXPRESSO.");
        }

        BigDecimal valor = TARIFAS.get(modalidade)
                .multiply(BigDecimal.valueOf(peso))
                .setScale(2, RoundingMode.HALF_UP);

        Frete frete = new Frete(cliente, peso, modalidade, valor);

        try {
            em.getTransaction().begin();
            em.persist(frete);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }

        System.out.println("Registro " + frete.getId() + " persistido.");
        return montarResposta(frete);
    }

    private String consultar(EntityManager em, String[] partes) throws FreteInvalidoException {
        if (partes.length != 2) {
            throw new FreteInvalidoException("ID não informado.");
        }

        Long id = Long.parseLong(partes[1].trim());

        em.clear();
        Frete frete = em.find(Frete.class, id);

        if (frete == null) {
            System.out.println("Registro " + id + " não encontrado.");
            throw new FreteInvalidoException("Registro não encontrado.");
        }

        System.out.println("Cliente " + numeroCliente + " consultou registro " + id + ".");
        return montarResposta(frete);
    }

    private String montarResposta(Frete f) {
        return "OK;" + f.getId() + ";" + f.getCliente() + ";" + f.getPeso() + ";"
                + f.getModalidade() + ";" + f.getValor().toPlainString();
    }
}
