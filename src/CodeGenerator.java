import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class CodeGenerator {

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyz";
    private static final int TARGET_SIZE = 1_000_000;
    private static final Random RANDOM = new Random();

    public static void main(String[] args) throws IOException {
        generateUniqueFile("campaign_codes.txt");
        generateUniqueFile("membership_codes.txt");
        System.out.println("Done generating UNIQUE files!");
    }

    private static void generateUniqueFile(String fileName) throws IOException {
        Set<String> codes = new HashSet<>(TARGET_SIZE * 2);

        while (codes.size() < TARGET_SIZE) {
            codes.add(randomCode());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String code : codes) {
                writer.write(code);
                writer.newLine();
            }
        }

        System.out.println(fileName + " generated with " + codes.size() + " unique codes.");
    }

    private static String randomCode() {
        int length = RANDOM.nextInt(5) + 1; // 1–5 ký tự
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(26)));
        }
        return sb.toString();
    }
}
