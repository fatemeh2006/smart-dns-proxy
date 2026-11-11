import java.util.HashMap;
import java.util.Map;

public class CacheManager {

    private static class CacheEntry {
        private String ip;
        private int initialTtl;
        private long savedTimeMillis;

        CacheEntry(String ip, int initialTtl, long savedTimeMillis) {
            this.ip = ip;
            this.initialTtl = initialTtl;
            this.savedTimeMillis = savedTimeMillis;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public int getInitialTtl() {
            return initialTtl;
        }

        public void setInitialTtl(int initialTtl) {
            this.initialTtl = initialTtl;
        }

        public long getSavedTimeMillis() {
            return savedTimeMillis;
        }

        public void setSavedTimeMillis(long savedTimeMillis) {
            this.savedTimeMillis = savedTimeMillis;
        }
    }

    private final Map<String, CacheEntry> cache = new HashMap<>();

    public DnsResponse get(String normalizedDomain) {
        return null;
    }

    public void put(String normalizedDomain, String ip, int ttl) {

    }
}