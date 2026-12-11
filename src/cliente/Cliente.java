package cliente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.Socket;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "localhost";
    private static final int PORTA = 5000;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("===== CÁLCULO DE FRETES =====");

        try (Socket socket = new Socket(HOST, PORTA);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter saida = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            System.out.println("Conectado ao servidor!");

            String opcao;
            do {
                System.out.println();
                System.out.println("1 - Calcular frete");
                System.out.println("2 - Consultar cotação");
                System.out.println("0 - Desconectar");
                System.out.print("Escolha: ");
                opcao = sc.nextLine().trim();

                switch (opcao) {
                    case "1":
                        System.out.print("Cliente: ");
                        String nome = sc.nextLine().replace(";", " ");
                        System.out.print("Peso: ");
                        String peso = sc.nextLine();
                        System.out.print("Modalidade: ");
                        String modalidade = sc.nextLine();
                        saida.println("CALCULAR;" + nome + ";" + peso + ";" + modalidade);
                        exibirResposta(entrada.readLine(), true);
                        break;
                    case "2":
                        System.out.print("Informe o ID: ");
                        String id = sc.nextLine();
                        saida.println("CONSULTAR;" + id);
                        exibirResposta(entrada.readLine(), false);
                        break;
                    case "0":
                        saida.println("SAIR");
                        System.out.println("Desconectado.");
                        break;
                    default:
                        System.out.println("ERRO: Opção inválida.");
                }
            } while (!opcao.equals("0"));

        } catch (IOException e) {
            System.out.println("ERRO: Falha na comunicação com o servidor (" + e.getMessage() + ").");
        } finally {
            sc.close();
        }
    }

    private static void exibirResposta(String resposta, boolean novoRegistro) throws IOException {
        if (resposta == null) {
            throw new IOException("servidor encerrou a conexão");
        }

        String[] partes = resposta.split(";", -1);

        if (partes[0].equals("OK") && partes.length == 6) {
            if (novoRegistro) {
                System.out.println("Registro efetuado. ID: " + partes[1]);
            } else {
                System.out.println("Cliente: " + partes[2]);
                System.out.println("Peso: " + formatarPeso(partes[3]));
                System.out.println("Modalidade: " + partes[4]);
            }
            NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
            System.out.println(moeda.format(new BigDecimal(partes[5])).replace(' ', ' '));
        } else if (partes[0].equals("ERRO") && partes.length >= 2) {
            System.out.println("ERRO: " + partes[1]);
        } else {
            System.out.println("ERRO: Resposta inválida do servidor.");
        }
    }

    // Mostra "3" em vez de "3.0"
    private static String formatarPeso(String peso) {
        double p = Double.parseDouble(peso);
        return (p == Math.floor(p)) ? String.valueOf((long) p) : String.valueOf(p).replace('.', ',');
    }
}
