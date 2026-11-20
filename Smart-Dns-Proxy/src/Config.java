import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Config {
    private String upstreamIp;
    private int upstreamPort;
    private int upstreamTimeoutSec = 2;
    private String sinkholeIp;
    private String proxyIp;
    private int localTtl = 60;
    private String adListFile;
    private String sanctionListFile;
    private boolean cacheEnabled = true;
    private int maxCacheEntries = 100;//تغییر امتیازی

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

    public int getMaxCacheEntries() {          //تغییر امتیازی
        return maxCacheEntries;
    }

    public static Config loadFromFile(String filePath) throws Exception {

        Config config = new Config();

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
                String value = line.substring(eqIndex + 1).trim();

                switch (key) {
                    case "upstream_ip":
                        validateIpv4(value, key);
                        config.upstreamIp = value;
                        break;
                    case "upstream_port":
                        config.upstreamPort = parseInt(value, key);
                        break;
                    case "upstream_timeout_sec":
                        config.upstreamTimeoutSec = parseInt(value, key);
                        break;
                    case "sinkhole_ip":
                        validateIpv4(value, key);
                        config.sinkholeIp = value;
                        break;
                    case "proxy_ip":
                        validateIpv4(value, key);
                        config.proxyIp = value;
                        break;
                    case "local_ttl":
                        config.localTtl = parseInt(value, key);
                        break;
                    case "ad_list_file":
                        config.adListFile = value;
                        break;
                    case "sanction_list_file":
                        config.sanctionListFile = value;
                        break;
                    case "cache_enabled":
                        config.cacheEnabled = parseBoolean(value, key);
                        break;
                    case "max_cache_entries":
                        config.maxCacheEntries = parseInt(value, key);
                        break;                    //تغییر امتیازی
                    default:

                        break;
                }
            }
        } catch (IOException e) {
            throw new Exception("could not read file " + filePath);
        }

        if (config.upstreamIp == null)
            throw new Exception("missing required key: upstream_ip");
        if (config.upstreamPort == 0)
            throw new Exception("missing required key: upstream_port");
        if (config.sinkholeIp == null)
            throw new Exception("missing required key: sinkhole_ip");
        if (config.proxyIp == null)
            throw new Exception("missing required key: proxy_ip");
        if (config.adListFile == null)
            throw new Exception("missing required key: ad_list_file");
        if (config.sanctionListFile == null)
            throw new Exception("missing required key: sanction_list_file");

        return config;
    }

    private static int parseInt(String val, String keyName) throws Exception {

        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            throw new Exception("invalid integer for " + keyName + ": " + val);
        }
    }

    private static boolean parseBoolean(String val, String keyName) throws Exception {
        if ("true".equalsIgnoreCase(val))
            return true;
        if ("false".equalsIgnoreCase(val))
            return false;
        throw new Exception("invalid boolean for " + keyName + ": " + val);
    }

    private static void validateIpv4(String ip, String keyName) throws Exception {
        String[] parts = ip.split("\\.");

        if (parts.length != 4) {
            throw new Exception("invalid IPv4 address for " + keyName + ": " + ip);
        }

        for (String p : parts) {
            try {
                int octet = Integer.parseInt(p);
                if (octet < 0 || octet > 255) {
                    throw new Exception("octet out of range in " + keyName + ": " + ip);
                }
            } catch (NumberFormatException e) {
                throw new Exception("invalid IPv4 address for " + keyName + ": " + ip);
            }
        }
    }

}
