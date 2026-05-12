import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final GameSession gameSession;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected;

    public ClientHandler(Socket socket, GameSession gameSession) {
        this.socket = socket;
        this.gameSession = gameSession;
        this.connected = true;
    }

    @Override
    public void run() {
        try {
            setupStreams();
            sendMessage("WELCOME PokéArena_LAN");
            readClientCommands();
        } catch (IOException exception) {
            System.out.println("Cliente desconectado: " + exception.getMessage());
        } finally {
            closeConnection();
        }
    }

    private void setupStreams() throws IOException {
        in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        out = new PrintWriter(socket.getOutputStream(), true);
    }

    private void readClientCommands() throws IOException {
        String command;

        while (connected && (command = in.readLine()) != null) {
            System.out.println("Comando recebido: " + command);
            gameSession.handleCommand(this, command);
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void disconnect() {
        connected = false;
        closeConnection();
    }

    private void closeConnection() {
        connected = false;

        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException exception) {
            System.out.println("Erro ao fechar entrada: " + exception.getMessage());
        }

        if (out != null) {
            out.close();
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException exception) {
            System.out.println("Erro ao fechar socket: " + exception.getMessage());
        }
    }
}
