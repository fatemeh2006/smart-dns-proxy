import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class UpstreamClient {
    public DnsResponse query(String normalizedDomain, Config config) {
        try(DatagramSocket socket = new DatagramSocket()){
            socket.setSoTimeout(config.getUpstreamTimeoutSec()*1000);
            String message = "QUERY "+normalizedDomain;
            byte[] data = message.getBytes(StandardCharsets.UTF_8);
            InetAddress address = InetAddress.getByName(config.getUpstreamIp());
            int port=config.getUpstreamPort();
            DatagramPacket packet = new DatagramPacket(data, data.length, address,port);
            socket.send(packet);
            byte[] buffer = new byte[1024];
            DatagramPacket responsePacket = new DatagramPacket(buffer, buffer.length);
            socket.receive(responsePacket);
            String message2 = new String(
                    responsePacket.getData(),
                    0,
                    responsePacket.getLength(),
                    StandardCharsets.UTF_8
            );

            if(message2.equals("NOT_FOUND")) {
                return new DnsResponse(normalizedDomain, "UPSTREAM", "NOT_FOUND", "-", "-");
            }
            String[] splitMessage = message2.trim().split("\\s+");
            if (splitMessage.length == 3 && splitMessage[0].equals("OK")) {
                return new DnsResponse(
                        normalizedDomain,
                        "UPSTREAM",
                        "OK",
                        splitMessage[1],
                        splitMessage[2]
                );
            }
            return new DnsResponse(normalizedDomain, "UPSTREAM", "SERVER_ERROR", "-", "-");
        }catch (SocketTimeoutException e) {
            return new DnsResponse(normalizedDomain, "UPSTREAM", "SERVER_ERROR", "-", "-");
        } catch (IOException e) {
            return new DnsResponse(normalizedDomain, "UPSTREAM", "SERVER_ERROR", "-", "-");
        }
    }
}