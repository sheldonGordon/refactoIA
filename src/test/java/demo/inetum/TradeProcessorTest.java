package demo.inetum;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class TradeProcessorTest {
    private PrintStream originalOut;
    private PrintStream capturedOut;
    private ByteArrayOutputStream output;
    private TradeProcessor processor;
    private Customer customer;
    private Portfolio portfolio;

    @Before
    public void setUp() {
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8);
        System.setOut(capturedOut);
        processor = new TradeProcessor();
        customer = new Customer("C10024", "Client Demonstration", "VIP", 58,
                125000, 450000, 0, true, "12 rue de la Banque", "75002", "Paris");
        portfolio = new Portfolio("PF10024", customer, "FR", "CONSERVATIVE", 30000);
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
        capturedOut.close();
    }

    @Test
    public void mainOutputMatchesReference() throws IOException {
        try (InputStream baseline = getClass().getResourceAsStream("/demo/inetum/main-output.txt")) {
            assertNotNull(baseline);
            String expected = new String(baseline.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            Main.main(new String[0]);
            assertEquals(expected, text());
        }
    }

    @Test
    public void acceptedTradeUpdatesPortfolioAndConfirmation() {
        assertTrue(trade("TR001", "EQUITY", 100, 94, "FR", "BRANCH", "SENIOR"));
        assertEquals(85, customer.score);
        assertEquals(20532.915, portfolio.cashBalance, 0.000000001);
        assertEquals(48.285000000000004, portfolio.totalFees, 0);
        assertEquals(11.105550000000001, portfolio.advisorCommission, 0);
        assertEquals(Collections.singletonList("EQUITY"), portfolio.productTypes);
        assertEquals(Collections.singletonList(9400.0), portfolio.investedAmounts);
        assertEquals(Collections.singletonList("TR001;EQUITY;9400.0;48.285000000000004;18.8"), portfolio.journal);
        assertEquals("LOW", portfolio.riskCategory);
        assertEquals(1, processor.acceptedTrades);
        assertEquals(0, processor.rejectedTrades);
        assertEquals("", processor.lastError);
        assertEquals("CONFIRMATION TR001\nClient Demonstration\n12 rue de la Banque 75002 Paris\n"
                + "Amount=9400.0;Fee=48.285000000000004;Tax=18.8\n"
                + "Advisor=A042;Commission=11.105550000000001\nScore=85;Risk=LOW",
                processor.lastConfirmation);
        assertEquals("ORDER TR001 advisor=A042\n" + processor.lastConfirmation + "\n", text());
    }

    @Test
    public void validationOrderAndScoreArePreserved() {
        customer.identityChecked = false;
        customer.age = 17;
        customer.score = 123;
        assertFalse(trade("R", "EQUITY", 0, 0, "BE", "WEB", "SENIOR"));
        assertEquals("Identity documents missing", processor.lastError);
        customer.identityChecked = true;
        assertFalse(trade("R", "EQUITY", 0, 0, "BE", "WEB", "SENIOR"));
        assertEquals("Invalid quantity or price", processor.lastError);
        assertFalse(trade("R", "EQUITY", 1, 1, "BE", "WEB", "SENIOR"));
        assertEquals("Booking country mismatch", processor.lastError);
        assertFalse(trade("R", "EQUITY", 1, 1, "FR", "WEB", "SENIOR"));
        assertEquals("Customer must be an adult", processor.lastError);
        assertEquals(123, customer.score);
        assertEquals(4, processor.rejectedTrades);
        assertEquals(0, processor.acceptedTrades);
        assertEquals(30000, portfolio.cashBalance, 0);
        assertTrue(portfolio.journal.isEmpty());
    }

    @Test
    public void scoreThresholdsAndRefusalPrecedence() {
        customer.status = "STANDARD";
        customer.annualIncome = 30000;
        customer.savings = 0;
        portfolio.cashBalance = 1;
        assertFalse(trade("R", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(40, customer.score);
        assertEquals("Customer score too low", processor.lastError);
        customer.annualIncome = 30001;
        assertFalse(trade("R", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(50, customer.score);
        assertEquals("Insufficient cash", processor.lastError);
        customer.status = "PREMIUM";
        customer.annualIncome = 30000;
        customer.savings = 300;
        portfolio.cashBalance = 30000;
        assertTrue(trade("S1", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(45, customer.score);
        customer.annualIncome = 60000;
        customer.savings = 301;
        assertTrue(trade("S2", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(70, customer.score);
        customer.annualIncome = 60001;
        customer.paymentIncidents = 1;
        assertTrue(trade("S3", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(68, customer.score);
    }

    @Test
    public void eachProductUsesItsOwnFeeAndRisk() {
        String[] types = {"EQUITY", "BOND", "FUND"};
        double[] rates = {0.006, 0.0035, 0.012};
        double[] risks = {70, 20, 45};
        customer.status = "STANDARD";
        for (int i = 0; i < types.length; i++) {
            portfolio = new Portfolio("P" + i, customer, "FR", "BALANCED", 30000);
            assertTrue(trade("T" + i, types[i], 100, 100, "FR", "BRANCH", "JUNIOR"));
            double fee = 10000 * rates[i] + 2.5 + 10;
            double tax = i == 0 ? 20 : 0;
            double riskScore = 10000 * risks[i] / (30000 - 10000 - fee - tax + 10000);
            assertEquals(fee, portfolio.totalFees, 0);
            assertEquals(riskScore, portfolio.riskScore, 0);
            assertTrue(report().contains("Risk=" + riskScore + " "));
        }
    }

    @Test
    public void belgianFeesTaxAndCommission() {
        customer.status = "PREMIUM";
        portfolio.country = "BE";
        assertTrue(trade("BE1", "BOND", 100, 100, "BE", "WEB", "JUNIOR"));
        assertEquals(26.52, portfolio.totalFees, 0.000000001);
        assertEquals(5.304, portfolio.advisorCommission, 0.000000001);
        assertEquals(19946.48, portfolio.cashBalance, 0.000000001);
        assertEquals("BE1;BOND;10000.0;26.52;27.0", portfolio.journal.get(0));
    }

    @Test
    public void minimumFeeAndRejectedTradeKeepConfirmation() {
        customer.status = "STANDARD";
        assertTrue(trade("MIN", "FUND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(9.9, portfolio.totalFees, 0);
        assertEquals(1.98, portfolio.advisorCommission, 0.000000001);
        String confirmation = processor.lastConfirmation;
        assertFalse(trade("R", "EQUITY", 1000, 94, "FR", "WEB", "SENIOR"));
        assertEquals("Insufficient cash", processor.lastError);
        assertEquals(confirmation, processor.lastConfirmation);
        assertEquals(1, processor.acceptedTrades);
        assertEquals(1, processor.rejectedTrades);
    }

    @Test
    public void unknownAndNullProductThrowAfterScoreUpdate() {
        assertEquals("Unknown product UNKNOWN", assertThrows(IllegalArgumentException.class,
                () -> trade("P", "UNKNOWN", 1, 100, "FR", "WEB", "SENIOR")).getMessage());
        assertEquals(85, customer.score);
        assertEquals("ORDER P advisor=A042\nERROR unknown product UNKNOWN\n", text());
        output.reset();
        processor.lastError = "previous";
        assertThrows(NullPointerException.class, () -> trade("N", null, 1, 100, "FR", "WEB", "SENIOR"));
        assertEquals("", processor.lastError);
        assertEquals("ORDER N advisor=A042\n", text());
        assertEquals(0, processor.rejectedTrades);
        assertEquals(0, processor.acceptedTrades);
        assertEquals(30000, portfolio.cashBalance, 0);
        assertTrue(portfolio.journal.isEmpty());
    }

    @Test
    public void unsupportedCountryAndChannelThrowWithoutRejectingTrade() {
        portfolio.country = "XX";
        assertEquals("Unsupported country", assertThrows(IllegalArgumentException.class,
                () -> trade("C", "BOND", 1, 100, "XX", "WEB", "SENIOR")).getMessage());
        portfolio.country = "FR";
        assertEquals("Unknown channel", assertThrows(IllegalArgumentException.class,
                () -> trade("W", "BOND", 1, 100, "FR", "OTHER", "SENIOR")).getMessage());
        assertEquals("Unknown channel", assertThrows(IllegalArgumentException.class,
                () -> trade("N", "BOND", 1, 100, "FR", null, "SENIOR")).getMessage());
        assertEquals(85, customer.score);
        assertEquals(0, processor.rejectedTrades);
        assertTrue(portfolio.journal.isEmpty());
        assertTrue(text().contains("ERROR unsupported country XX\n"));
        assertTrue(text().contains("ERROR unknown channel null\n"));
    }

    @Test
    public void invalidExistingPositionThrowsAfterPortfolioMutations() {
        portfolio.productTypes.add("UNKNOWN");
        portfolio.investedAmounts.add(10.0);
        portfolio.riskScore = 12;
        portfolio.riskCategory = "OLD";
        assertEquals("Unknown position type UNKNOWN", assertThrows(IllegalStateException.class,
                () -> trade("ERR", "BOND", 1, 100, "FR", "WEB", "JUNIOR")).getMessage());
        assertEquals(29890.1, portfolio.cashBalance, 0.000000001);
        assertEquals(Arrays.asList("UNKNOWN", "BOND"), portfolio.productTypes);
        assertEquals(Arrays.asList(10.0, 100.0), portfolio.investedAmounts);
        assertEquals(Collections.singletonList("ERR;BOND;100.0;9.9;0.0"), portfolio.journal);
        assertEquals(9.9, portfolio.totalFees, 0);
        assertEquals(12, portfolio.riskScore, 0);
        assertEquals("OLD", portfolio.riskCategory);
        assertEquals(0, processor.acceptedTrades);
        assertEquals(0, processor.rejectedTrades);
    }

    @Test
    public void nullExistingPositionThrowsAfterPortfolioMutations() {
        portfolio.productTypes.add(null);
        portfolio.investedAmounts.add(10.0);
        assertThrows(NullPointerException.class, () -> trade("ERR", "BOND", 1, 100, "FR", "WEB", "JUNIOR"));
        assertEquals(29890.1, portfolio.cashBalance, 0.000000001);
        assertEquals(Arrays.asList(null, "BOND"), portfolio.productTypes);
        assertEquals(Collections.singletonList("ERR;BOND;100.0;9.9;0.0"), portfolio.journal);
        assertEquals(0, processor.acceptedTrades);
    }

    @Test
    public void reportRiskThresholdsAndCustodyDiscounts() {
        portfolio.productTypes.add("EQUITY");
        portfolio.investedAmounts.add(30.0);
        portfolio.cashBalance = 40;
        assertTrue(report().contains("Risk=30.0 MEDIUM\n"));
        portfolio.investedAmounts.set(0, 60.0);
        portfolio.cashBalance = 10;
        assertTrue(report().contains("Risk=60.0 HIGH\n"));
        portfolio.investedAmounts.set(0, 29.0);
        portfolio.cashBalance = 41;
        assertTrue(report().contains("Risk=29.0 LOW\n"));
        portfolio.productTypes.clear();
        portfolio.investedAmounts.clear();
        portfolio.productTypes.addAll(Arrays.asList("BOND", "FUND"));
        portfolio.investedAmounts.addAll(Arrays.asList(10000.0, 10000.0));
        portfolio.cashBalance = 10000;
        assertTrue(report().contains("Indicative custody fee=3.25\n"));
        customer.status = "PREMIUM";
        assertTrue(report().contains("Indicative custody fee=4.25\n"));
        customer.status = "STANDARD";
        assertTrue(report().contains("Indicative custody fee=5.0\n"));
        assertEquals(10000, portfolio.cashBalance, 0);
    }

    @Test
    public void reportPeriodIsTitleAndRiskFieldsAreUnchanged() {
        portfolio.productTypes.add("BOND");
        portfolio.investedAmounts.add(100.0);
        portfolio.riskScore = 77;
        portfolio.riskCategory = "OLD";
        String result = processor.generateMonthlyReport(portfolio, 6, 2016, "X", "Y", "Z");
        assertTrue(result.startsWith("MONTHLY STATEMENT 6/2016\n"));
        assertTrue(result.contains("X Y Z\nBOND;Value=100.0 EUR\n"));
        assertEquals(result, portfolio.lastReport);
        assertEquals(77, portfolio.riskScore, 0);
        assertEquals("OLD", portfolio.riskCategory);
    }

    @Test
    public void tradeAllowsZeroAssetsWhileReportRejectsThem() {
        customer.status = "STANDARD";
        portfolio.cashBalance = 10092.5;
        portfolio.productTypes.add("EQUITY");
        portfolio.investedAmounts.add(-10000.0);
        assertTrue(trade("ZERO", "EQUITY", 100, 100, "FR", "BRANCH", "JUNIOR"));
        assertEquals(0, portfolio.cashBalance, 0);
        assertTrue(Double.isNaN(portfolio.riskScore));
        assertEquals("HIGH", portfolio.riskCategory);
        assertEquals("Empty portfolio", assertThrows(IllegalStateException.class, this::report).getMessage());
        assertTrue(Double.isNaN(portfolio.riskScore));
        assertEquals("HIGH", portfolio.riskCategory);
    }

    @Test
    public void reportErrorsPreserveLastReport() {
        portfolio.lastReport = "previous";
        assertEquals("Invalid reporting period", assertThrows(IllegalArgumentException.class,
                () -> processor.generateMonthlyReport(portfolio, 0, 2016, "", "", "")).getMessage());
        assertEquals("Invalid reporting period", assertThrows(IllegalArgumentException.class,
                () -> processor.generateMonthlyReport(portfolio, 1, 2009, "", "", "")).getMessage());
        portfolio.cashBalance = 0;
        assertEquals("Empty portfolio", assertThrows(IllegalStateException.class, this::report).getMessage());
        portfolio.productTypes.add("UNKNOWN");
        portfolio.investedAmounts.add(10.0);
        assertEquals("Unknown position type UNKNOWN", assertThrows(IllegalStateException.class, this::report).getMessage());
        portfolio.productTypes.set(0, null);
        assertThrows(NullPointerException.class, this::report);
        portfolio.investedAmounts.clear();
        assertThrows(IndexOutOfBoundsException.class, this::report);
        assertEquals("previous", portfolio.lastReport);
        assertTrue(text().contains("ERROR invalid reporting period\n"));
        assertTrue(text().contains("ERROR portfolio has no assets\n"));
    }

    private boolean trade(String reference, String product, double quantity, double price,
                          String country, String channel, String grade) {
        return processor.processTrade(portfolio, reference, product, quantity, price, country,
                channel, "A042", grade, customer.address, customer.postalCode, customer.city);
    }

    private String report() {
        return processor.generateMonthlyReport(portfolio, 5, 2016, "", "", "");
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
