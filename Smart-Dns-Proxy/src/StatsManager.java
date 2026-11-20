public class StatsManager {
    private int total = 0;
    private int adBlock = 0;
    private int sanction = 0;
    private int cache = 0;
    private int upstream = 0;
    private int errors = 0;


    public void record(DnsResponse response) {
        if (response == null) {
            return;
        }

        total++;

        if ("INVALID_INPUT".equals(response.getStatus()) || "SERVER_ERROR".equals(response.getStatus())) {
            errors++;
            return;
        }

        if (response.getSource() == null) {
            errors++;
            return;
        }

        switch (response.getSource()) {
            case "AD_BLOCK":
                adBlock++;
                break;
            case "SANCTION":
                sanction++;
                break;
            case "CACHE":
                cache++;
                break;
            case "UPSTREAM":
                upstream++;
                break;
            default:
                errors++;
                break;
        }
    }



    @Override
    public String toString() {
        return "Total: " + total +
                " | AD_BLOCK: " + adBlock +
                " | SANCTION: " + sanction +
                " | CACHE: " + cache +
                " | UPSTREAM: " + upstream +
                " | ERRORS: " + errors;
    }


}