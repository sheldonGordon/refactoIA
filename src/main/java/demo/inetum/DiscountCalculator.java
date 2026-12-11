package demo.inetum;

final class DiscountCalculator {
    private DiscountCalculator() {
    }

    static double apply(double amount, String status) {
        if ("VIP".equals(status)) {
            return amount * 0.65;
        }
        if ("PREMIUM".equals(status)) {
            return amount * 0.85;
        }
        return amount;
    }
}
