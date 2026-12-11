package demo.inetum;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer("C10024", "Client Demonstration", "VIP",
                58, 125000, 450000, 0, true, "12 rue de la Banque", "75002", "Paris");
        Portfolio portfolio = new Portfolio("PF10024", customer, "FR", "CONSERVATIVE", 30000);
        TradeProcessor processor = new TradeProcessor();
        processor.processTrade(portfolio, "TR001", "EQUITY", 100, 94,
                "FR", "BRANCH", "A042", "SENIOR",
                customer.address, customer.postalCode, customer.city);
        processor.processTrade(portfolio, "TR002", "BOND", 100, 100,
                "FR", "WEB", "A042", "SENIOR",
                customer.address, customer.postalCode, customer.city);
        processor.processTrade(portfolio, "TR003", "FUND", 100, 100,
                "FR", "WEB", "A042", "SENIOR",
                customer.address, customer.postalCode, customer.city);
        processor.processTrade(portfolio, "TR004", "EQUITY", 1000, 94,
                "FR", "WEB", "A042", "SENIOR",
                customer.address, customer.postalCode, customer.city);
        processor.generateMonthlyReport(portfolio, 5, 2016,
                customer.address, customer.postalCode, customer.city);
        System.out.println("END OF BATCH accepted=" + processor.acceptedTrades
                + " rejected=" + processor.rejectedTrades);
    }
}
