package demo.inetum;

final class RiskCalculator {
    private RiskCalculator() {
    }

    static String category(double riskScore) {
        if (riskScore < 30) {
            return "LOW";
        }
        if (riskScore < 60) {
            return "MEDIUM";
        }
        return "HIGH";
    }
}
