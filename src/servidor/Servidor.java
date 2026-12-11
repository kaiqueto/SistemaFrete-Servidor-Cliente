package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import util.JPAUtil;

public class Servidor {

    private static final int PORTA = 5000;

    public static void main(String[] args) {
        int contadorClientes = 0;

        try (ServerSocket serverSocket = new ServerSocket(PORTA)) {

            JPAUtil.getEntityManager().close();

            System.out.println("Servidor iniciado na porta " + PORTA + ".");

            while (true) {
                Socket socket = serverSocket.accept();
                contadorClientes++;
                System.out.println("Cliente " + contadorClientes + " conectado.");

                Thread t = new Thread(new AtendimentoCliente(socket, contadorClientes));
                t.start();
            }
        } catch (IOException e) {
            System.out.println("Erro no servidor: " + e.getMessage());
        } catch (ExceptionInInitializerError | RuntimeException e) {
            System.out.println("Não foi possível conectar ao banco de dados. Verifique o persistence.xml e a rede.");
        }
    }
}
