import java.util.Scanner;

public class DnsProxyApp {

    public static void main(String[] args) {
        Config config;
        DomainManager domainManager = new DomainManager();

        try {
            config = Config.loadFromFile("config.txt");
            domainManager.loadLists(config.getAdListFile(), config.getSanctionListFile());
        } catch (Exception e) {
            System.out.println("Config error: " + e.getMessage());
            return;
        }

        CacheManager cacheManager = new CacheManager(config.isCacheEnabled(), config.getMaxCacheEntries());
        UpstreamClient upstreamClient = new UpstreamClient();

        System.out.println("DNS Proxy ready.");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Enter domain (or exit): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit"))
                break;

            // [Sahar-Modification]: نمایش محتویات کش با دستور "cache"
            if (input.equalsIgnoreCase("cache")) {
                cacheManager.displayCache();
                continue;
            }

            if (input.isEmpty()) {
                continue;
            }
            if (!domainManager.isValidDomain(input)) {
                continue;
            }

            String normalizedDomain = domainManager.normalize(input);

            DnsResponse listResponse = domainManager.checkLists(normalizedDomain, config);
            if (listResponse != null) {
                System.out.println(listResponse);
                continue;
            }

            if (config.isCacheEnabled()) {
                DnsResponse cachedResponse = cacheManager.get(normalizedDomain);
                if (cachedResponse != null) {
                    System.out.println(cachedResponse);
                    continue;
                }
            }

            DnsResponse upstreamResponse = upstreamClient.query(normalizedDomain, config);

            if (config.isCacheEnabled() && "OK".equals(upstreamResponse.getStatus())) {
                try {
                    int ttl = Integer.parseInt(upstreamResponse.getTtl());
                    if (ttl > 0) {
                        cacheManager.put(normalizedDomain, upstreamResponse.getIp(), ttl);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            System.out.println(upstreamResponse);
        }

    }

}