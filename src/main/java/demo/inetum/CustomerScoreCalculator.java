package demo.inetum;

final class CustomerScoreCalculator {
    private CustomerScoreCalculator() {
    }

    static int calculate(Customer customer, double amount) {
        int score = 40;
        if (customer.annualIncome > 60000) {
            score = score + 20;
        } else {
            if (customer.annualIncome > 30000) {
                score = score + 10;
            }
        }
        if (customer.savings > amount * 3) {
            score = score + 15;
        }
        score = score - customer.paymentIncidents * 12;
        if ("VIP".equals(customer.status)) {
            score = score + 10;
        } else {
            if ("PREMIUM".equals(customer.status)) {
                score = score + 5;
            }
        }
        return score;
    }
}
