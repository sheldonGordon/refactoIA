package demo.inetum;

final class TradeChargeCalculator {
    private TradeChargeCalculator() {
    }

    static Charges calculate(Portfolio portfolio, String productType, String country,
                             String channel, String advisorGrade, double amount) {
        double fee = ProductType.forTrade(productType).feeFor(amount);
        double tax = 0;
        if ("FR".equals(country)) {
            fee = fee + 2.5;
            if ("EQUITY".equals(productType)) {
                tax = amount * 0.002;
            }
        } else {
            if ("BE".equals(country)) {
                fee = fee + 4;
                tax = amount * 0.0027;
            } else {
                System.out.println("ERROR unsupported country " + country);
                throw new IllegalArgumentException("Unsupported country");
            }
        }
        fee = DiscountCalculator.apply(fee, portfolio.customer.status);
        if ("WEB".equals(channel)) {
            fee = fee * 0.8;
        } else {
            if ("BRANCH".equals(channel)) {
                fee = fee + 10;
            } else {
                System.out.println("ERROR unknown channel " + channel);
                throw new IllegalArgumentException("Unknown channel");
            }
        }
        if (fee < 9.9) {
            fee = 9.9;
        }
        double commission = fee * 0.20;
        if ("SENIOR".equals(advisorGrade)) {
            commission = commission * 1.15;
        }
        return new Charges(fee, tax, commission);
    }

    record Charges(double fee, double tax, double commission) {
    }
}
