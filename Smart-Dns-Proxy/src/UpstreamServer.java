import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UpstreamServer {
    public static void main(String[] args) {
        try {
            int number=0;
            DatagramSocket socket = new DatagramSocket(5354);
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                number++;
                String message = new String(packet.getData(),0,packet.getLength(), StandardCharsets.UTF_8);
                String[] part=message.trim().split("\\s+");
                String command=part[0];
                String domain=part[1];
                String message2 = "";
                if(domain.equals("missing.example.net"))
                {
                    message2="NOT_FOUND";
                    byte[] data = message2.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket packet2 = new DatagramPacket(data, data.length,
                            packet.getAddress(),packet.getPort());
                    socket.send(packet2);
                    System.out.println("Request #"+number+": "+domain+" -> "+message2);

                }
                else {
                    message2="OK 198.51.100.7 5";
                    byte[] data = message2.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket packet2 = new DatagramPacket(data, data.length,
                            packet.getAddress(),packet.getPort());
                    socket.send(packet2);
                    System.out.println("Request #"+number+": "+domain+" -> "+message2);

                }
            }
        } catch (SocketException e) {
            System.out.println("Could not create UDP socket.");
            e.printStackTrace();

        } catch (IOException e) {
            System.out.println("Error while receiving message.");
            e.printStackTrace();
        }


    }
}