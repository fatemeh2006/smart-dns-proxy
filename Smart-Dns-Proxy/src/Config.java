import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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
        if ("true".equalsIgnoreCase(val)) return true;
        if ("false".equalsIgnoreCase(val)) return false;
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