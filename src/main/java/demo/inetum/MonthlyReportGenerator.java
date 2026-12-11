package demo.inetum;

final class MonthlyReportGenerator {
    private MonthlyReportGenerator() {
    }

    static String generate(Portfolio portfolio, int month, int year,
                           String address, String postalCode, String city) {
        System.out.println("REPORT " + portfolio.number);
        if (month < 1 || month > 12 || year < 2010) {
            System.out.println("ERROR invalid reporting period");
            throw new IllegalArgumentException("Invalid reporting period");
        }
        double total = portfolio.cashBalance;
        double weightedRisk = 0;
        String report = "MONTHLY STATEMENT " + month + "/" + year + "\n";
        report = report + portfolio.customer.name + " - " + portfolio.number + "\n";
        report = report + address + " " + postalCode + " " + city + "\n";
        for (int i = 0; i < portfolio.productTypes.size(); i++) {
            String type = portfolio.productTypes.get(i);
            double value = portfolio.investedAmounts.get(i);
            double risk = ProductType.forPosition(type).risk();
            total = total + value;
            weightedRisk = weightedRisk + value * risk;
            report = report + type + ";Value=" + value + " EUR\n";
        }
        if (total <= 0) {
            System.out.println("ERROR portfolio has no assets");
            throw new IllegalStateException("Empty portfolio");
        }
        double riskScore = weightedRisk / total;
        String category = RiskCalculator.category(riskScore);
        double custody = (total - portfolio.cashBalance) * 0.00025;
        custody = DiscountCalculator.apply(custody, portfolio.customer.status);
        for (int i = 0; i < portfolio.journal.size(); i++) {
            report = report + "Order=" + portfolio.journal.get(i) + "\n";
        }
        report = report + "Assets=" + total + ";Cash=" + portfolio.cashBalance + "\n";
        report = report + "Fees=" + portfolio.totalFees + ";Commission=" + portfolio.advisorCommission + "\n";
        report = report + "Risk=" + riskScore + " " + category + "\n";
        report = report + "Indicative custody fee=" + custody + "\n";
        portfolio.lastReport = report;
        System.out.println(report);
        return report;
    }
}
