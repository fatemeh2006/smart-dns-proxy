import java.util.HashMap;
import java.util.Map;
import java.util.LinkedList; // [Sahar-Modification]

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
        public String getIp() { return ip; }
    }

    private final Map<String, CacheEntry> cache = new HashMap<>();
    private final LinkedList<String> order = new LinkedList<>(); //  برای FIFO
    private boolean cacheEnabled;
    private int maxCapacity; // برای ذخیره ظرفیت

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
            order.remove(normalizedDomain); // [Sahar-Modification]
            return null;
        }
    }

    public void put(String normalizedDomain, String ip, int ttl) {
        if (ttl > 0 && cacheEnabled) {
            //  پیاده‌سازی سیاست FIFO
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

    //  متد جدید برای نمایش کش (Task B3)
    public void displayCache() {
        if (cache.isEmpty()) {
            System.out.println("Cache is empty");
            return;
        }
        System.out.println("--- Cache Content ---");
        long now = System.currentTimeMillis();
        for (String domain : order) {
            CacheEntry entry = cache.get(domain);
            int remain = entry.remainTime(now);
            if (remain > 0) {
                System.out.println("Domain: " + domain + " | IP: " + entry.getIp() + " | TTL: " + remain);
            }
        }
    }
}
