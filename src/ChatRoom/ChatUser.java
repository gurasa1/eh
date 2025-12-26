package ChatRoom;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class ChatUser {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            try {
                String host = sc.nextLine();
                int port = Integer.parseInt(sc.nextLine());

                Socket socket = new Socket(host, port);
                DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());

                new Thread(() -> {
                    try {
                        while (true) {
                            System.out.println(in.readUTF());
                        }
                    } catch (Exception ignored) {}
                }).start();

                while (true) {
                    out.writeUTF(sc.nextLine());
                }

            } catch (Exception e) {
                System.out.println("Reconnect...");
            }
        }
    }
}
