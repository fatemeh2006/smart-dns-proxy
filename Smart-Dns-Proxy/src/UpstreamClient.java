public class UpstreamClient {

    public DnsResponse query(String normalizedDomain, Config config) {

        return new DnsResponse(normalizedDomain, "UPSTREAM", "SERVER_ERROR", "-", "-");
    }
}