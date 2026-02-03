import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.BitSet;

public class PromoCodeValidator {

    private final BitSet campaignIndex;
    private final BitSet membershipIndex;

    public PromoCodeValidator(String campaignFile, String membershipFile) throws IOException {
        campaignIndex = new BitSet(TotalIndex.TOTAL_SIZE);
        membershipIndex = new BitSet(TotalIndex.TOTAL_SIZE);

        loadFile(campaignFile, campaignIndex);
        loadFile(membershipFile, membershipIndex);
    }

    private void loadFile(String path, BitSet bitSet) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String code = line.trim();
                if (!code.isEmpty()) {
                    int idx = TotalIndex.getIndex(code);
                    bitSet.set(idx);
                }
            }
        }
    }

    /**
     * Validates if the given promotion code format is correct.
     * @param code The promotion code to validate
     * @return true if code is valid (1-5 lowercase letters), false otherwise
     */
    private boolean isValidCode(String code) {
        if (code == null || code.isEmpty() || code.length() > 5) {
            return false;
        }
        for (char c : code.toCharArray()) {
            if (c < 'a' || c > 'z') {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a promotion code is eligible (exists in both data sources).
     * @param code The promotion code to check
     * @return true if eligible, false otherwise (including invalid codes)
     */
    public boolean isEligible(String code) {
        if (!isValidCode(code)) {
            return false;
        }
        int idx = TotalIndex.getIndex(code);
        return campaignIndex.get(idx) && membershipIndex.get(idx);
    }
}
