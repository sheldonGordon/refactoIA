package demo.inetum;

public class TradeProcessor {
    public int acceptedTrades;
    public int rejectedTrades;
    public String lastError = "";
    public String lastConfirmation = "";

    // Settlement, sales remuneration and suitability were added to the order handler in 2016.
    public boolean processTrade(Portfolio portfolio, String reference, String productType,
                                double quantity, double price, String country,
                                String channel, String advisorCode, String advisorGrade,
                                String address, String postalCode, String city) {
        System.out.println("ORDER " + reference + " advisor=" + advisorCode);
        lastError = "";
        lastError = validateTrade(portfolio, quantity, price, country);
        if (lastError.length() > 0) {
            return rejectTrade(reference);
        }
        double amount = quantity * price;
        int score = CustomerScoreCalculator.calculate(portfolio.customer, amount);
        portfolio.customer.score = score;
        TradeChargeCalculator.Charges charges = TradeChargeCalculator.calculate(
                portfolio, productType, country, channel, advisorGrade, amount);
        double fee = charges.fee();
        double tax = charges.tax();
        double commission = charges.commission();
        if (score < 45 || portfolio.cashBalance < amount + fee + tax) {
            lastError = score < 45 ? "Customer score too low" : "Insufficient cash";
            return rejectTrade(reference);
        }
        recordTrade(portfolio, reference, productType, amount, fee, tax, commission);
        updatePortfolioRisk(portfolio);
        if ("CONSERVATIVE".equals(portfolio.mandate) && portfolio.riskScore > 35) {
            System.out.println("WARNING mandate review required");
        }
        acceptedTrades++;
        lastConfirmation = "CONFIRMATION " + reference + "\n";
        lastConfirmation = lastConfirmation + portfolio.customer.name + "\n";
        lastConfirmation = lastConfirmation + address + " " + postalCode + " " + city + "\n";
        lastConfirmation = lastConfirmation + "Amount=" + amount + ";Fee=" + fee + ";Tax=" + tax + "\n";
        lastConfirmation = lastConfirmation + "Advisor=" + advisorCode + ";Commission=" + commission + "\n";
        lastConfirmation = lastConfirmation + "Score=" + score + ";Risk=" + portfolio.riskCategory;
        System.out.println(lastConfirmation);
        return true;
    }

    private String validateTrade(Portfolio portfolio, double quantity, double price, String country) {
        if (!portfolio.customer.identityChecked) {
            return "Identity documents missing";
        }
        if (quantity <= 0 || price <= 0) {
            return "Invalid quantity or price";
        }
        if (!portfolio.country.equals(country)) {
            return "Booking country mismatch";
        }
        if (portfolio.customer.age < 18) {
            return "Customer must be an adult";
        }
        return "";
    }

    private boolean rejectTrade(String reference) {
        rejectedTrades++;
        System.out.println("REJECTED " + reference + ": " + lastError);
        return false;
    }

    private void recordTrade(Portfolio portfolio, String reference, String productType,
                             double amount, double fee, double tax, double commission) {
        portfolio.cashBalance = portfolio.cashBalance - amount - fee - tax;
        portfolio.productTypes.add(productType);
        portfolio.investedAmounts.add(amount);
        portfolio.totalFees = portfolio.totalFees + fee;
        portfolio.advisorCommission = portfolio.advisorCommission + commission;
        portfolio.journal.add(reference + ";" + productType + ";" + amount + ";" + fee + ";" + tax);
    }

    private void updatePortfolioRisk(Portfolio portfolio) {
        double total = portfolio.cashBalance;
        double weightedRisk = 0;
        for (int i = 0; i < portfolio.productTypes.size(); i++) {
            String type = portfolio.productTypes.get(i);
            double value = portfolio.investedAmounts.get(i);
            double risk = ProductType.forPosition(type).risk();
            total = total + value;
            weightedRisk = weightedRisk + value * risk;
        }
        portfolio.riskScore = weightedRisk / total;
        portfolio.riskCategory = RiskCalculator.category(portfolio.riskScore);
    }

    public String generateMonthlyReport(Portfolio portfolio, int month, int year,
                                        String address, String postalCode, String city) {
        return MonthlyReportGenerator.generate(portfolio, month, year, address, postalCode, city);
    }
}
