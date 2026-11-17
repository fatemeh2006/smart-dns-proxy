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

        return domain.toLowerCase();
    }


    public DnsResponse checkLists(String normalizedDomain, Config config) {

        return null;
    }
}