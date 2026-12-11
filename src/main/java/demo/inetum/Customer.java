package demo.inetum;

public class Customer {
    public String number;
    public String name;
    public String status;
    public int age;
    public double annualIncome;
    public double savings;
    public int paymentIncidents;
    public boolean identityChecked;
    public int score;
    public String address;
    public String postalCode;
    public String city;

    public Customer(String number, String name, String status, int age,
                    double annualIncome, double savings, int paymentIncidents,
                    boolean identityChecked, String address, String postalCode, String city) {
        this.number = number;
        this.name = name;
        this.status = status;
        this.age = age;
        this.annualIncome = annualIncome;
        this.savings = savings;
        this.paymentIncidents = paymentIncidents;
        this.identityChecked = identityChecked;
        this.address = address;
        this.postalCode = postalCode;
        this.city = city;
    }
}
