import java.util.Scanner;

public class DnsProxyApp {

    public static void main(String[] args) {
        Config config;
        DomainManager domainManager = new DomainManager();
        StatsManager statsManager = new StatsManager();



        try {
            config = Config.loadFromFile("config.txt");
            domainManager.loadLists(config.getAdListFile(), config.getSanctionListFile());
        } catch (Exception e) {
            System.out.println("Config error: " + e.getMessage());
            return;
        }

        CacheManager cacheManager = new CacheManager();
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


            if (input.isEmpty()) {
                System.out.println(new DnsResponse("(empty)", "NONE", "INVALID_INPUT", "-", "-"));
                continue;
            }
            if (!domainManager.isValidDomain(input)) {
                System.out.println(new DnsResponse(input, "NONE", "INVALID_INPUT", "-", "-"));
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