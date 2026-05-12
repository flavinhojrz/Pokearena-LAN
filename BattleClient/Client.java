import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5000;

    private Socket socket;
    private BufferedReader serverIn;
    private PrintWriter serverOut;
    private BufferedReader keyboardIn;

    private volatile boolean running;

    public static void main(String[] args) {
        String host = getHostFromArgs(args);
        int port = getPortFromArgs(args);

        Client client = new Client();
        client.start(host, port);
    }

    public void start(String host, int port) {
        try {
            socket = new Socket(host, port);

            serverIn = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            serverOut = new PrintWriter(socket.getOutputStream(), true);

            keyboardIn = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            running = true;

            System.out.println("=================================");
            System.out.println(" PokéArena LAN - Battle Client");
            System.out.println(" Conectado em " + host + ":" + port);
            System.out.println("=================================");
            System.out.println();
            System.out.println("Digite comandos do protocolo, por exemplo:");
            System.out.println("LOGIN seu_nome");
            System.out.println("CHOOSE Pikachu");
            System.out.println("ATTACK Thunderbolt");
            System.out.println("QUIT");
            System.out.println();

            Thread serverReaderThread = new Thread(this::readMessagesFromServer);
            serverReaderThread.start();

            readCommandsFromKeyboard();

        } catch (IOException exception) {
            System.out.println("Erro no cliente: " + exception.getMessage());
        } finally {
            closeConnection();
        }
    }

    private void readMessagesFromServer() {
        try {
            String message;

            while (running && (message = serverIn.readLine()) != null) {
                printServerMessage(message);

                if (message.startsWith("RESULT")) {
                    System.out.println();
                    System.out.println("Partida encerrada. Digite QUIT para sair.");
                }
            }
        } catch (IOException exception) {
            if (running) {
                System.out.println("Conexão com o servidor encerrada.");
            }
        } finally {
            running = false;
        }
    }

    private void readCommandsFromKeyboard() throws IOException {
        String command;

        while (running && (command = keyboardIn.readLine()) != null) {
            if (command.isBlank()) {
                continue;
            }

            serverOut.println(command);

            if (command.equalsIgnoreCase("QUIT")) {
                running = false;
                break;
            }
        }
    }

    private void printServerMessage(String message) {
        if (message.startsWith("WELCOME")) {
            System.out.println("[SERVIDOR] " + message);
        } else if (message.startsWith("OK")) {
            System.out.println("[OK] " + message);
        } else if (message.startsWith("WAIT")) {
            System.out.println("[AGUARDE] " + message);
        } else if (message.startsWith("MATCH_FOUND")) {
            System.out.println("[PARTIDA] " + message);
        } else if (message.startsWith("CREATURES")) {
            printCreatures(message);
        } else if (message.startsWith("BATTLE_START")) {
            System.out.println();
            System.out.println("===== BATALHA INICIADA =====");
            System.out.println(message);
            System.out.println("============================");
            System.out.println();
        } else if (message.startsWith("ATTACKS")) {
            printAttacks(message);
        } else if (message.startsWith("HIT")) {
            System.out.println("[ATAQUE] " + message);
        } else if (message.startsWith("STATE")) {
            System.out.println("[ESTADO] " + message);
        } else if (message.startsWith("RESULT")) {
            System.out.println();
            System.out.println("===== RESULTADO =====");
            System.out.println(message);
            System.out.println("=====================");
        } else if (message.startsWith("ERROR")) {
            System.out.println("[ERRO] " + message);
        } else {
            System.out.println("[SERVIDOR] " + message);
        }
    }

    private void printCreatures(String message) {
        String creatures = message.replaceFirst("CREATURES\\s*", "");

        System.out.println();
        System.out.println("===== MONSTROS DISPONÍVEIS =====");

        if (!creatures.isBlank()) {
            String[] names = creatures.split("\\s+");

            for (int i = 0; i < names.length; i++) {
                System.out.println((i + 1) + " - " + names[i]);
            }
        }

        System.out.println("===============================");
        System.out.println("Escolha com: CHOOSE nome_do_monstro");
        System.out.println();
    }

    private void printAttacks(String message) {
        String attacks = message.replaceFirst("ATTACKS\\s*", "");

        System.out.println();
        System.out.println("===== SEUS ATAQUES =====");

        if (!attacks.isBlank()) {
            String[] moves = attacks.split("\\s+");

            for (int i = 0; i < moves.length; i++) {
                System.out.println((i + 1) + " - " + moves[i]);
            }
        }

        System.out.println("========================");
        System.out.println("Ataque com: ATTACK nome_do_ataque");
        System.out.println();
    }

    private void closeConnection() {
        running = false;

        try {
            if (serverIn != null) {
                serverIn.close();
            }
        } catch (IOException exception) {
            System.out.println("Erro ao fechar entrada do servidor: " + exception.getMessage());
        }

        if (serverOut != null) {
            serverOut.close();
        }

        try {
            if (keyboardIn != null) {
                keyboardIn.close();
            }
        } catch (IOException exception) {
            System.out.println("Erro ao fechar teclado: " + exception.getMessage());
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException exception) {
            System.out.println("Erro ao fechar socket: " + exception.getMessage());
        }
    }

    private static String getHostFromArgs(String[] args) {
        if (args.length >= 1) {
            return args[0];
        }

        return DEFAULT_HOST;
    }

    private static int getPortFromArgs(String[] args) {
        if (args.length >= 2) {
            try {
                int port = Integer.parseInt(args[1]);

                if (port >= 0 && port <= 65535) {
                    return port;
                }

                System.out.println("Porta inválida. Usando porta padrão: " + DEFAULT_PORT);
                return DEFAULT_PORT;

            } catch (NumberFormatException exception) {
                System.out.println("Porta inválida. Usando porta padrão: " + DEFAULT_PORT);
                return DEFAULT_PORT;
            }
        }

        return DEFAULT_PORT;
    }
}
