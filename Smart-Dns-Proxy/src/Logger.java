import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {

    private final String logFile = "log.txt";

    public void log(DnsResponse response) {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String timestamp = LocalDateTime.now().format(formatter);

        String logEntry =
                timestamp + " | " +
                        response.getDomain() + " | " +
                        response.getSource() + " | " +
                        response.getStatus() + " | " +
                        response.getIp() + " | " +
                        response.getTtl();

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(logFile, true))) {

            writer.write(logEntry);
            writer.newLine();

        } catch (IOException e) {
            System.out.println("Error while writing log: " + e.getMessage());
        }
    }
}