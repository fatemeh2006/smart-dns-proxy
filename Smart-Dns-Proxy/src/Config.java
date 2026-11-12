import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Config {
    private String upstreamIp;
    private int upstreamPort;
    private int upstreamTimeoutSec;
    private String sinkholeIp;
    private String proxyIp;
    private int localTtl;
    private String adListFile;
    private String sanctionListFile;
    private boolean cacheEnabled ;


    public String getUpstreamIp() {
        return upstreamIp;
    }

    public void setUpstreamIp(String upstreamIp) {
        this.upstreamIp = upstreamIp;
    }

    public int getUpstreamPort() {
        return upstreamPort;
    }

    public void setUpstreamPort(int upstreamPort) {
        this.upstreamPort = upstreamPort;
    }

    public int getUpstreamTimeoutSec() {
        return upstreamTimeoutSec;
    }

    public void setUpstreamTimeoutSec(int upstreamTimeoutSec) {
        this.upstreamTimeoutSec = upstreamTimeoutSec;
    }

    public String getSinkholeIp() {
        return sinkholeIp;
    }

    public void setSinkholeIp(String sinkholeIp) {
        this.sinkholeIp = sinkholeIp;
    }

    public String getProxyIp() {
        return proxyIp;
    }

    public void setProxyIp(String proxyIp) {
        this.proxyIp = proxyIp;
    }

    public int getLocalTtl() {
        return localTtl;
    }

    public void setLocalTtl(int localTtl) {
        this.localTtl = localTtl;
    }

    public String getAdListFile() {
        return adListFile;
    }

    public void setAdListFile(String adListFile) {
        this.adListFile = adListFile;
    }

    public String getSanctionListFile() {
        return sanctionListFile;
    }

    public void setSanctionListFile(String sanctionListFile) {
        this.sanctionListFile = sanctionListFile;
    }

    public boolean isCacheEnabled() {
        return cacheEnabled;
    }

    public void setCacheEnabled(boolean cacheEnabled) {
        this.cacheEnabled = cacheEnabled;
    }

    public static Config loadFromFile(String filePath) throws Exception {
        Config config = new Config();
        Map<String, String> map = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                int eqIndex = line.indexOf('=');
                    if (eqIndex == -1) {
                        throw new Exception("invalid line in config: " + line);
                    }
                String key = line.substring(0, eqIndex).trim();
                String value= line.substring(eqIndex + 1).trim();
                map.put(key, value);
            }
        } catch (IOException e) {
            throw new Exception("could not read file " + filePath + ": " + e.getMessage());
        }

        return config;
    }


}