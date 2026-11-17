import java.util.ArrayList;
import java.util.List;

public class DomainManager {
    private final List<String> adList = new ArrayList<>();
    private final List<String> sanctionList = new ArrayList<>();


    public void loadLists(String adListFile, String sanctionListFile) throws Exception {

    }


    public boolean isValidDomain(String rawInput) {

        if (rawInput == null || rawInput.isEmpty()) {
            return false;
        }

        String regex = "^[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.?$";

        return rawInput.matches(regex);
    }


    public String normalize(String domain) {

        String normalized = domain.toLowerCase();
        if (normalized.endsWith(".")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        return normalized;
    }


    public DnsResponse checkLists(String normalizedDomain, Config config) {

        return null;
    }
}