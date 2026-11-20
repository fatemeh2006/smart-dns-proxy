import java.util.Scanner;

public class DnsProxyApp {

    public static void main(String[] args) {
        Config config;
        DomainManager domainManager = new DomainManager();
        StatsManager statsManager = new StatsManager(); // از شاخه دیگر
        CacheManager cacheManager; // از شاخه شما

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

            // دستورات مدیریتی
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

            // منطق پردازش دامنه
            DnsResponse response = null;

            if (input.isEmpty()) {
                response = new DnsResponse("(empty)", "NONE", "INVALID_INPUT", "-", "-");
            } else if (!domainManager.isValidDomain(input)) {
                response = new DnsResponse(input, "NONE", "INVALID_INPUT", "-", "-");
            } else {
                String normalizedDomain = domainManager.normalize(input);

                // ۱. چک کردن کش
                response = cacheManager.get(normalizedDomain);
                
                // ۲. چک کردن لیست‌ها (اگر در کش نبود)
                if (response == null) {
                    response = domainManager.checkLists(normalizedDomain, config);
                }

                // ۳. کوئری گرفتن از آپ‌استریم (اگر نه در کش بود و نه در لیست‌ها)
                if (response == null) {
                    response = upstreamClient.query(normalizedDomain, config);
                    
                    // ذخیره در کش در صورت موفقیت
                    if (response != null && "RESOLVED".equals(response.getStatus())) {
                        try {
                            int ttl = Integer.parseInt(response.getTtl());
                            if (ttl > 0) {
                                cacheManager.put(normalizedDomain, response.getIp(), ttl);
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            // ثبت آمار و نمایش پاسخ
            if (response != null) {
                statsManager.record(response);
                System.out.println(response);
            }
        }
        scanner.close();
    }
}
