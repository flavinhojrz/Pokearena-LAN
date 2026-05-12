import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private static final int DEFAULT_PORT = 5000;

    public static void main(String[] args) {
        int port = getPortFromArgs(args);

        System.out.println("=================================");
        System.out.println(" PokéArena LAN - Battle Server");
        System.out.println(" Porta: " + port);
        System.out.println("=================================");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor iniciado.");
            System.out.println("Aguardando Player 1...");

            Socket player1Socket = serverSocket.accept();
            System.out.println("Player 1 conectado: " + player1Socket.getInetAddress());

            System.out.println("Aguardando Player 2...");

            Socket player2Socket = serverSocket.accept();
            System.out.println("Player 2 conectado: " + player2Socket.getInetAddress());

            GameSession gameSession = new GameSession();

            ClientHandler player1Handler = new ClientHandler(player1Socket, gameSession);
            ClientHandler player2Handler = new ClientHandler(player2Socket, gameSession);

            gameSession.setPlayers(player1Handler, player2Handler);

            Thread player1Thread = new Thread(player1Handler, "Player-1-Thread");
            Thread player2Thread = new Thread(player2Handler, "Player-2-Thread");

            player1Thread.start();
            player2Thread.start();

            System.out.println("Sessão iniciada com dois jogadores.");
            System.out.println("Servidor continua ativo enquanto os jogadores estiverem conectados.");

            player1Thread.join();
            player2Thread.join();

            System.out.println("Sessão encerrada.");
        } catch (IOException exception) {
            System.out.println("Erro de rede no servidor: " + exception.getMessage());
        } catch (InterruptedException exception) {
            System.out.println("Servidor interrompido: " + exception.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    private static int getPortFromArgs(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }

        try {
            int port = Integer.parseInt(args[0]);

            if (port < 0 || port > 65535) {
                System.out.println("Porta inválida. Usando porta padrão: " + DEFAULT_PORT);
                return DEFAULT_PORT;
            }

            return port;
        } catch (NumberFormatException exception) {
            System.out.println("Porta inválida. Usando porta padrão: " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
