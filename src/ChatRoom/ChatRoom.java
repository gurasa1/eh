package ChatRoom;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatRoom {

    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        int port = new java.util.Scanner(System.in).nextInt();
        ServerSocket server = new ServerSocket(port);

        while (true) {
            Socket socket = server.accept();
            new ClientHandler(socket).start();
        }
    }

    static class ClientHandler extends Thread {
        private final Socket socket;
        private final DataInputStream in;
        private final DataOutputStream out;
        private String name = "Anonymous";

        ClientHandler(Socket socket) throws Exception {
            this.socket = socket;
            this.in = new DataInputStream(socket.getInputStream());
            this.out = new DataOutputStream(socket.getOutputStream());
        }

        public void run() {
            try {
                clients.put(name, this);

                out.writeUTF("WELCOME TO CHAT");
                out.writeUTF("Online users: " + clients.size());

                broadcast(name + " joined. Online: " + clients.size());

                while (true) {
                    String msg = in.readUTF();

                    if (msg.equals("/leave")) break;

                    if (msg.startsWith("/rename ")) {
                        String newName = msg.substring(8);
                        if (!clients.containsKey(newName)) {
                            clients.remove(name);
                            name = newName;
                            clients.put(name, this);
                            broadcast("User renamed to " + name);
                        }
                        continue;
                    }

                    if (msg.startsWith("/pm ")) {
                        String[] p = msg.split(" ", 3);
                        ClientHandler target = clients.get(p[1]);
                        if (target != null) {
                            target.out.writeUTF("[PM from " + name + "] " + p[2]);
                        } else {
                            out.writeUTF("User not found");
                        }
                        continue;
                    }

                    broadcast(name + ": " + msg);
                }
            } catch (Exception ignored) {
            } finally {
                clients.remove(name);
                broadcast(name + " left. Online: " + clients.size());
                try { socket.close(); } catch (Exception ignored) {}
            }
        }


        private void broadcast(String msg) {
            for (ClientHandler c : clients.values()) {
                try { c.out.writeUTF(msg); } catch (Exception ignored) {}
            }
        }
    }
}
