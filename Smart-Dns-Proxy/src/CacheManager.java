import java.util.HashMap;
import java.util.Map;
import java.util.LinkedList;
import java.util.Iterator;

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

        int remainTime(long currentTime) {
            return (int) (initialTtl - ((currentTime - timeOfSaving) / 1000));
        }

        public String getIp() {
            return ip;
        }
    }

    private final Map<String, CacheEntry> cache = new HashMap<>();
    private final LinkedList<String> order = new LinkedList<>(); 
    private boolean cacheEnabled;
    private int maxCapacity; 

    public CacheManager(boolean cacheEnabled, int maxCapacity) {
        this.cacheEnabled = cacheEnabled;
        this.maxCapacity = maxCapacity;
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
            return new DnsResponse(normalizedDomain, "CACHE", "OK", cacheEntry.getIp(), remainingTtl);
        } else {
            cache.remove(normalizedDomain);
            order.remove(normalizedDomain);
            return null;
        }
    }

    public void put(String normalizedDomain, String ip, int ttl) {
        if (ttl > 0 && cacheEnabled) {
            
            if (!cache.containsKey(normalizedDomain)) {
                if (cache.size() >= maxCapacity) {
                    String oldest = order.removeFirst();
                    cache.remove(oldest);
                }
                order.addLast(normalizedDomain);
            }
            CacheEntry cacheEntry = new CacheEntry(ip, ttl);
            cache.put(normalizedDomain, cacheEntry);
        }
    }

    // (Task B3)
    public void displayCache() {
    if (cache.isEmpty()) {
        System.out.println("Cache is empty");
        return;
    }

    System.out.println("--- Current Cache Contents ---");
    long now = System.currentTimeMillis();
    Iterator<Map.Entry<String, CacheEntry>> iterator = cache.entrySet().iterator();
    boolean hasValidEntry = false;

    while (iterator.hasNext()) {
        Map.Entry<String, CacheEntry> entry = iterator.next();
        CacheEntry cacheEntry = entry.getValue();

       
        int remaining = cacheEntry.remainTime(now);

        if (remaining <= 0) {
            iterator.remove(); 
            order.remove(entry.getKey()); 
        } else {
            System.out.println("Domain: " + entry.getKey() + 
                               " | IP: " + cacheEntry.ip + 
                               " | TTL: " + remaining + "s");
            hasValidEntry = true;
        }
    }

    if (!hasValidEntry) {
        System.out.println("Cache is empty (all entries were expired)");
    }
    System.out.println("------------------------------");
}

}
