public class TotalIndex {

    public static final int TOTAL_SIZE = calculateTotalSize();

    private static int calculateTotalSize() {
        int total = 0;
        for (int i = 1; i <= 5; i++) {
            total += Math.pow(26, i);
        }
        return total;
    }

    public static int getIndex(String code) {
        int len = code.length();

        int offset = 0;
        for (int i = 1; i < len; i++) {
            offset += Math.pow(26, i);
        }

        int value = 0;
        for (char c : code.toCharArray()) {
            value = value * 26 + (c - 'a');
        }

        return offset + value;
    }
}
