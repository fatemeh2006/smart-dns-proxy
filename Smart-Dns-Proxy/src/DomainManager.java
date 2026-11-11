import java.util.ArrayList;
import java.util.List;

public class DomainManager {
    private final List<String> adList = new ArrayList<>();
    private final List<String> sanctionList = new ArrayList<>();


    public void loadLists(String adListFile, String sanctionListFile) throws Exception {

    }


    public boolean isValidDomain(String rawInput) {

        return true;
    }


    public String normalize(String domain) {

        return domain.toLowerCase();
    }


    public DnsResponse checkLists(String normalizedDomain, Config config) {

        return null;
    }
}