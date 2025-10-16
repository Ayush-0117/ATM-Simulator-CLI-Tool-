import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

public class Account {
    private int accountNumber;
    private String accountHolder;
    private String pinHash;
    private double balance;
    private boolean isDeletable;
    private String email;
    private String securityQuestion;
    private String securityAnswerHash;

    private ArrayList<Transaction> transactions;

    // No-arg constructor for Gson
    public Account() {
        this.transactions = new ArrayList<>();
    }

    public Account(int accountNumber, String accountHolder, int pin, double initialBalance, boolean isDeletable, String email, String securityQuestion, String securityAnswer) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.pinHash = hashString(Integer.toString(pin));
        this.balance = initialBalance;
        this.isDeletable = isDeletable;
        this.email = email;
        this.securityQuestion = securityQuestion;
        this.securityAnswerHash = hashString(securityAnswer.toLowerCase()); // Store answer hash in lowercase for case-insensitivity
        this.transactions = new ArrayList<>();
    }

    // --- Getters ---
    public int getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isDeletable() {
        return isDeletable;
    }

    public String getEmail() {
        return email;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    // --- Core Methods ---
    public boolean checkPin(int pin) {
        return pinHash.equals(hashString(Integer.toString(pin)));
    }

    public boolean checkSecurityAnswer(String answer) {
        return securityAnswerHash.equals(hashString(answer.toLowerCase()));
    }

    public void setPin(int newPin) {
        this.pinHash = hashString(Integer.toString(newPin));
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            ensureTransactionsInitialized();
            transactions.add(new Transaction("Deposit", amount, balance));
        } else {
            System.out.println("Deposit amount must be positive!");
        }
    }

    public boolean withdraw(double amount, int inputPin) {
        if (!checkPin(inputPin)) {
            System.out.println("Incorrect PIN!");
            return false;
        }
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            ensureTransactionsInitialized();
            transactions.add(new Transaction("Withdraw", amount, balance));
            return true;
        } else {
            System.out.println("Insufficient amount or invalid amount!");
            return false;
        }
    }

    public ArrayList<Transaction> getTransactions() {
        ensureTransactionsInitialized();
        return transactions;
    }

    private void ensureTransactionsInitialized() {
        if (transactions == null) {
            transactions = new ArrayList<>();
        }
    }

    private static String hashString(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            BigInteger number = new BigInteger(1, hash);
            StringBuilder hexString = new StringBuilder(number.toString(16));
            while (hexString.length() < 32) {
                hexString.insert(0, '0');
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Could not hash string", e);
        }
    }
}
