import java.util.HashMap;
import java.util.Map;

public class CacheManager {
    private static class CacheEntry {
        private String ip;
        private int initialTtl;
        private long timeOfSaving;
        CacheEntry(String ip, int initialTtl) {
            this.ip = ip;
            this.initialTtl = initialTtl;
            this.timeOfSaving = System.currentTimeMillis();
        }
        int remainTime(long currentTime)
        {
            return (int) (initialTtl-((currentTime-timeOfSaving)/1000));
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
        public long getTimeOfSaving() {
            return timeOfSaving;
        }
        public void setTimeOfSaving(long timeOfSaving) {
            this.timeOfSaving = timeOfSaving;
        }
    }
    private final Map<String, CacheEntry> cache = new HashMap<>();
    private boolean cacheEnabled;
    public CacheManager(boolean cacheEnabled) {
        this.cacheEnabled = cacheEnabled;
    }
    public DnsResponse get(String normalizedDomain) {
        if (!cacheEnabled) {
            return null;
        }
        CacheEntry cacheEntry = cache.get(normalizedDomain);
        if (cacheEntry == null) {
            return null;
        }
        int remainingTtl = cacheEntry.remainTime(System.currentTimeMillis());
        if (remainingTtl >= 1) {
            return new DnsResponse(
                    normalizedDomain,
                    "CACHE",
                    "OK",
                    cacheEntry.getIp(),
                    remainingTtl);
        } else {
            cache.remove(normalizedDomain);
            return null;
        }
    }
    public void put(String normalizedDomain, String ip, int ttl) {
        if(ttl>0 && cacheEnabled)
        {
            CacheEntry cacheEntry=new CacheEntry(ip,ttl);
            cache.put(normalizedDomain,cacheEntry);
        }
    }
}