import java.util.Scanner;

public class DnsProxyApp {

    public static void main(String[] args) {
        Config config;
        DomainManager domainManager = new DomainManager();
        StatsManager statsManager = new StatsManager();
        Logger logger = new Logger();

        try {

            config = Config.loadFromFile("smart-dns-proxy/Smart-Dns-Proxy/config.txt");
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
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Bye.");
                break;
            }

            if (input.equalsIgnoreCase("stats")) {
                System.out.println(statsManager);
                continue;
            }

            if (input.equalsIgnoreCase("reload")) {
                try {
                    domainManager.reloadLists(config.getAdListFile(), config.getSanctionListFile());
                    System.out.println("Lists reloaded.");
                } catch (Exception e) {
                    System.out.println("Reload error: " + e.getMessage());
                }
                continue;
            }


            if (input.equalsIgnoreCase("cache")) {
                cacheManager.displayCache();
                System.out.println();
                continue;
            }

            if (input.isEmpty()) {
                DnsResponse invalidResponse = new DnsResponse("(empty)", "NONE", "INVALID_INPUT", "-", "-");
                statsManager.record(invalidResponse);
                logger.log(invalidResponse);
                System.out.println(invalidResponse);
                continue;
            }

            if (!domainManager.isValidDomain(input)) {
                DnsResponse invalidResponse = new DnsResponse(input, "NONE", "INVALID_INPUT", "-", "-");
                statsManager.record(invalidResponse);
                logger.log(invalidResponse);
                System.out.println(invalidResponse);
                continue;
            }

            String normalizedDomain = domainManager.normalize(input);

            DnsResponse listResponse = domainManager.checkLists(normalizedDomain, config);
            if (listResponse != null) {
                statsManager.record(listResponse);
                logger.log(listResponse);
                System.out.println(listResponse);
                continue;
            }

            if (config.isCacheEnabled()) {
                DnsResponse cachedResponse = cacheManager.get(normalizedDomain);
                if (cachedResponse != null) {
                    statsManager.record(cachedResponse);
                    logger.log(cachedResponse);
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

            logger.log(upstreamResponse);
            statsManager.record(upstreamResponse);
            System.out.println(upstreamResponse);
        }

        scanner.close();
    }
}