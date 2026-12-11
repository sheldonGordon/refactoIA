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
        if (!portfolio.customer.identityChecked) {
            lastError = "Identity documents missing";
        } else {
            if (quantity <= 0 || price <= 0) {
                lastError = "Invalid quantity or price";
            } else {
                if (!portfolio.country.equals(country)) {
                    lastError = "Booking country mismatch";
                } else {
                    if (portfolio.customer.age < 18) {
                        lastError = "Customer must be an adult";
                    }
                }
            }
        }
        if (lastError.length() > 0) {
            rejectedTrades++;
            System.out.println("REJECTED " + reference + ": " + lastError);
            return false;
        }
        double amount = quantity * price;
        int score = 40;
        if (portfolio.customer.annualIncome > 60000) {
            score = score + 20;
        } else {
            if (portfolio.customer.annualIncome > 30000) {
                score = score + 10;
            }
        }
        if (portfolio.customer.savings > amount * 3) {
            score = score + 15;
        }
        score = score - portfolio.customer.paymentIncidents * 12;
        if ("VIP".equals(portfolio.customer.status)) {
            score = score + 10;
        } else {
            if ("PREMIUM".equals(portfolio.customer.status)) {
                score = score + 5;
            }
        }
        portfolio.customer.score = score;
        double fee = 0;
        switch (productType) {
            case "EQUITY":
                fee = amount * 0.006;
                break;
            case "BOND":
                fee = amount * 0.0035;
                break;
            case "FUND":
                fee = amount * 0.012;
                break;
            default:
                System.out.println("ERROR unknown product " + productType);
                throw new IllegalArgumentException("Unknown product " + productType);
        }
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
        if ("VIP".equals(portfolio.customer.status)) {
            fee = fee * 0.65;
        } else {
            if ("PREMIUM".equals(portfolio.customer.status)) {
                fee = fee * 0.85;
            }
        }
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
        if (score < 45 || portfolio.cashBalance < amount + fee + tax) {
            lastError = score < 45 ? "Customer score too low" : "Insufficient cash";
            rejectedTrades++;
            System.out.println("REJECTED " + reference + ": " + lastError);
            return false;
        }
        portfolio.cashBalance = portfolio.cashBalance - amount - fee - tax;
        portfolio.productTypes.add(productType);
        portfolio.investedAmounts.add(amount);
        portfolio.totalFees = portfolio.totalFees + fee;
        portfolio.advisorCommission = portfolio.advisorCommission + commission;
        portfolio.journal.add(reference + ";" + productType + ";" + amount + ";" + fee + ";" + tax);
        double total = portfolio.cashBalance;
        double weightedRisk = 0;
        for (int i = 0; i < portfolio.productTypes.size(); i++) {
            String type = portfolio.productTypes.get(i);
            double value = portfolio.investedAmounts.get(i);
            double risk = 0;
            switch (type) {
                case "EQUITY": risk = 70; break;
                case "BOND": risk = 20; break;
                case "FUND": risk = 45; break;
                default: throw new IllegalStateException("Unknown position type " + type);
            }
            total = total + value;
            weightedRisk = weightedRisk + value * risk;
        }
        portfolio.riskScore = weightedRisk / total;
        if (portfolio.riskScore < 30) {
            portfolio.riskCategory = "LOW";
        } else {
            if (portfolio.riskScore < 60) {
                portfolio.riskCategory = "MEDIUM";
            } else {
                portfolio.riskCategory = "HIGH";
            }
        }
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

    public String generateMonthlyReport(Portfolio portfolio, int month, int year,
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
        // Copy from the order handler, retained by the back office.
        for (int i = 0; i < portfolio.productTypes.size(); i++) {
            String type = portfolio.productTypes.get(i);
            double value = portfolio.investedAmounts.get(i);
            double risk = 0;
            switch (type) {
                case "EQUITY": risk = 70; break;
                case "BOND": risk = 20; break;
                case "FUND": risk = 45; break;
                default: throw new IllegalStateException("Unknown position type " + type);
            }
            total = total + value;
            weightedRisk = weightedRisk + value * risk;
            report = report + type + ";Value=" + value + " EUR\n";
        }
        if (total <= 0) {
            System.out.println("ERROR portfolio has no assets");
            throw new IllegalStateException("Empty portfolio");
        }
        double riskScore = weightedRisk / total;
        String category = "";
        if (riskScore < 30) {
            category = "LOW";
        } else {
            if (riskScore < 60) {
                category = "MEDIUM";
            } else {
                category = "HIGH";
            }
        }
        double custody = (total - portfolio.cashBalance) * 0.00025;
        if ("VIP".equals(portfolio.customer.status)) {
            custody = custody * 0.65;
        } else {
            if ("PREMIUM".equals(portfolio.customer.status)) {
                custody = custody * 0.85;
            }
        }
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
