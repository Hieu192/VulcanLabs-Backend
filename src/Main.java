import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            PromoCodeValidator validator = new PromoCodeValidator(
                    "campaign_codes.txt",
                    "membership_codes.txt"
            );

            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter promotion code: ");
            String code = scanner.nextLine().trim();

            boolean result = validator.isEligible(code);
            System.out.println("Eligible: " + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
