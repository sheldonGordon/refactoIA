package demo.inetum;

import java.util.ArrayList;
import java.util.List;

public class Portfolio {
    public String number;
    public Customer customer;
    public String country;
    public String mandate;
    public double cashBalance;
    public double totalFees;
    public double advisorCommission;
    public double riskScore;
    public String riskCategory = "UNKNOWN";
    public String lastReport = "";
    public List<String> productTypes = new ArrayList<String>();
    public List<Double> investedAmounts = new ArrayList<Double>();
    public List<String> journal = new ArrayList<String>();

    public Portfolio(String number, Customer customer, String country,
                     String mandate, double cashBalance) {
        this.number = number;
        this.customer = customer;
        this.country = country;
        this.mandate = mandate;
        this.cashBalance = cashBalance;
    }
}
