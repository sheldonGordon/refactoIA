package demo.inetum;

enum ProductType {
    EQUITY(0.006, 70),
    BOND(0.0035, 20),
    FUND(0.012, 45);

    private final double feeRate;
    private final double risk;

    ProductType(double feeRate, double risk) {
        this.feeRate = feeRate;
        this.risk = risk;
    }

    double feeFor(double amount) {
        return amount * feeRate;
    }

    double risk() {
        return risk;
    }

    static ProductType forTrade(String type) {
        ProductType product = find(type);
        if (product == null) {
            System.out.println("ERROR unknown product " + type);
            throw new IllegalArgumentException("Unknown product " + type);
        }
        return product;
    }

    static ProductType forPosition(String type) {
        ProductType product = find(type);
        if (product == null) {
            throw new IllegalStateException("Unknown position type " + type);
        }
        return product;
    }

    private static ProductType find(String type) {
        return switch (type) {
            case "EQUITY" -> EQUITY;
            case "BOND" -> BOND;
            case "FUND" -> FUND;
            default -> null;
        };
    }
}
