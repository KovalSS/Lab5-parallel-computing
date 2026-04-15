import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.*;

public class WebServer {
    private static final int PORT = 8080;
    private static final String WEB_ROOT = "./src/www";

    public static void main(String[] args) {
        ThreadPool threadPool = new ThreadPool(10);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Сервер успішно запущено на порту " + PORT + "...");
            System.out.println("Очікування підключень...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                threadPool.submit(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Помилка запуску сервера: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    OutputStream out = socket.getOutputStream()
            ) {
                String requestLine = in.readLine();
                if (requestLine == null || requestLine.isEmpty()) return;

                System.out.println("Отримано запит: " + requestLine);
                String[] parts = requestLine.split(" ");

                if (parts.length >= 2 && parts[0].equals("GET")) {
                    String path = parts[1];

                    if (path.equals("/")) {
                        path = "/index.html";
                    }

                    serveFile(out, path);
                }
            } catch (IOException e) {
                System.err.println("Помилка обробки клієнта: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                }
            }
        }

        private void serveFile(OutputStream out, String path) throws IOException {
            Path filePath = Paths.get(WEB_ROOT + path).normalize();
            PrintWriter writer = new PrintWriter(out, true);

            if (Files.exists(filePath) && !Files.isDirectory(filePath)) {
                byte[] content = Files.readAllBytes(filePath);

                writer.print("HTTP/1.1 200 OK\r\n");
                writer.print("Content-Type: text/html; charset=UTF-8\r\n");
                writer.print("Content-Length: " + content.length + "\r\n");
                writer.print("Connection: close\r\n");
                writer.print("\r\n");
                writer.flush();

                out.write(content);
                out.flush();
            } else {
                String notFoundMsg = "<html><body><h1>404 Not Found</h1><p>На жаль, сторінку не знайдено.</p></body></html>";

                writer.print("HTTP/1.1 404 Not Found\r\n");
                writer.print("Content-Type: text/html; charset=UTF-8\r\n");
                writer.print("Content-Length: " + notFoundMsg.getBytes("UTF-8").length + "\r\n");
                writer.print("Connection: close\r\n");
                writer.print("\r\n");

                writer.print(notFoundMsg);
                writer.flush();
            }
        }
    }
}