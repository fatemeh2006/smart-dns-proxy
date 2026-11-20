import java.util.Scanner;

public class DnsProxyApp {

    public static void main(String[] args) {
        Config config;
        DomainManager domainManager = new DomainManager();
        CacheManager cacheManager;

        try {
            config = Config.loadFromFile("config.txt");
            domainManager.loadLists(config.getAdListFile(), config.getSanctionListFile());
            cacheManager = new CacheManager(config.isCacheEnabled(), config.getMaxCacheEntries());
        } catch (Exception e) {
            System.out.println("Config error: " + e.getMessage());
            return;
        }

        UpstreamClient upstreamClient = new UpstreamClient();

        System.out.println("DNS Proxy ready.");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Enter domain (or exit): ");
            if (!scanner.hasNextLine()) break;
            
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Bye.");
                break;
            }

            if (input.equalsIgnoreCase("cache")) {
                cacheManager.displayCache();
                System.out.println();
                continue;
            }

            DnsResponse response = null;

            if (input.isEmpty()) {
                response = new DnsResponse("(empty)", "NONE", "INVALID_INPUT", "-", "-");
            } 
            else if (!domainManager.isValidDomain(input)) {
                response = new DnsResponse(input, "NONE", "INVALID_INPUT", "-", "-");
            } 
            else {
                String normalizedDomain = domainManager.normalize(input);

               
                response = cacheManager.get(normalizedDomain);
                
                if (response == null) {
                   
                    response = domainManager.checkLists(normalizedDomain, config);
                    
                    if (response == null) {
                       
                        response = upstreamClient.query(normalizedDomain, config);
                        
                        
                        if (response != null && "RESOLVED".equals(response.getStatus())) {
                            try {
                                int ttl = Integer.parseInt(response.getTtl());
                                cacheManager.put(normalizedDomain, response.getIp(), ttl);
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
            }

            if (response != null) {
                System.out.print(response);
                System.out.println();
            }
        }
        scanner.close();
    }
}
