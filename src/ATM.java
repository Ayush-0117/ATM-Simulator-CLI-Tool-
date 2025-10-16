import java.util.InputMismatchException;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

public class ATM {
    private Map<Integer, Account> accounts;
    private Scanner sc;
    private static final String[] SECURITY_QUESTIONS = {
        "What was your first pet\'s name?",
        "What is your mother\'s maiden name?",
        "What was the name of your elementary school?",
        "In what city were you born?"
    };

    public ATM() {
        accounts = AccountStorage.loadAccounts();
        sc = new Scanner(System.in);

        // If no accounts are loaded, add some non-deletable sample accounts with recovery info.
        if (accounts.isEmpty()) {
            accounts.put(12345, new Account(12345, "Ayush", 1111, 5000.0, false, "ayush@example.com", SECURITY_QUESTIONS[0], "Tommy"));
            accounts.put(67890, new Account(67890, "Shu", 2222, 10000.0, false, "shu@example.com", SECURITY_QUESTIONS[1], "Maa"));
            AccountStorage.saveAccounts(accounts);
        }
    }

    public void start() {
        System.out.println("============Welcome to the ATM Simulator=============");
        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Create New Account");
            System.out.println("3. Forgot PIN / Account Number");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    Account currentAccount = login();
                    if (currentAccount != null) {
                        showUserMenu(currentAccount);
                    }
                    break;
                case 2:
                    createAccount();
                    break;
                case 3:
                    forgotCredentials();
                    break;
                case 4:
                    System.out.println("Thank you for using the ATM. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private Account login() {
        System.out.print("\nEnter Account Number: ");
        int accNo = getIntInput();
        System.out.print("Enter PIN: ");
        int pin = getIntInput();

        Account account = accounts.get(accNo);
        if (account != null && account.checkPin(pin)) {
            System.out.println("\nLogin successful! Welcome " + account.getAccountHolder());
            return account;
        }

        System.out.println("\nInvalid account number or PIN!");
        return null;
    }

    private void createAccount() {
        System.out.println("\n---- Create New Account ----");
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        String email;
        while (true) {
            System.out.print("Enter your email address: ");
            email = sc.nextLine();
            final String finalEmail = email;
            // Safely check for existing email, ignoring accounts with null emails
            boolean emailExists = accounts.values().stream()
                    .anyMatch(acc -> acc.getEmail() != null && acc.getEmail().equalsIgnoreCase(finalEmail));
            if (!emailExists) {
                break;
            }
            System.out.println("This email is already associated with another account. Please use a different email.");
        }

        int pin;
        while (true) {
            System.out.print("Enter a 5-digit PIN: ");
            pin = getIntInput();
            if (String.valueOf(pin).length() == 5) {
                break;
            }
            System.out.println("Invalid PIN. Please enter exactly 5 digits.");
        }

        System.out.println("\nSelect a security question:");
        for (int i = 0; i < SECURITY_QUESTIONS.length; i++) {
            System.out.println((i + 1) + ". " + SECURITY_QUESTIONS[i]);
        }
        int questionChoice = 0;
        while (questionChoice < 1 || questionChoice > SECURITY_QUESTIONS.length) {
            System.out.print("Enter your choice (1-" + SECURITY_QUESTIONS.length + "): ");
            questionChoice = getIntInput();
        }
        String securityQuestion = SECURITY_QUESTIONS[questionChoice - 1];

        System.out.print("Enter your answer for the security question: ");
        String securityAnswer = sc.nextLine();

        System.out.print("Enter initial deposit amount: Rs");
        double initialDeposit = getDoubleInput();

        int newAccountNumber;
        Random rand = new Random();
        do {
            newAccountNumber = 1_000_000_000 + rand.nextInt(900_000_000);
        } while (accounts.containsKey(newAccountNumber));

        Account newAccount = new Account(newAccountNumber, name, pin, initialDeposit, true, email, securityQuestion, securityAnswer);
        accounts.put(newAccountNumber, newAccount);
        AccountStorage.saveAccounts(accounts);

        System.out.println("\nAccount created successfully!");
        System.out.println("Your new account number is: " + newAccountNumber);
        System.out.println("Please keep it safe.");
    }

    private void forgotCredentials() {
        System.out.println("\n---- Credential Recovery ----");
        System.out.println("1. I forgot my PIN.");
        System.out.println("2. I forgot my Account Number.");
        System.out.println("3. Return to main menu.");
        System.out.print("Enter your choice: ");
        int choice = getIntInput();

        switch (choice) {
            case 1:
                recoverPin();
                break;
            case 2:
                recoverAccountNumber();
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void recoverPin() {
        System.out.print("\nEnter your account number: ");
        int accNo = getIntInput();
        Account account = accounts.get(accNo);

        if (account == null) {
            System.out.println("No account found with this number.");
            return;
        }

        System.out.println("\nSecurity Question: " + account.getSecurityQuestion());
        System.out.print("Your answer: ");
        String answer = sc.nextLine();

        if (account.checkSecurityAnswer(answer)) {
            int newPin;
            while (true) {
                System.out.print("Enter your new 5-digit PIN: ");
                newPin = getIntInput();
                if (String.valueOf(newPin).length() == 5) {
                    break;
                }
                System.out.println("Invalid PIN. Please enter exactly 5 digits.");
            }
            account.setPin(newPin);
            AccountStorage.saveAccounts(accounts);
            System.out.println("PIN has been reset successfully.");
        } else {
            System.out.println("Incorrect answer. PIN reset failed.");
        }
    }

    private void recoverAccountNumber() {
        System.out.print("\nEnter your email address: ");
        String email = sc.nextLine();

        Optional<Account> foundAccount = accounts.values().stream()
                .filter(acc -> acc.getEmail() != null && acc.getEmail().equalsIgnoreCase(email))
                .findFirst();

        if (foundAccount.isPresent()) {
            Account account = foundAccount.get();
            System.out.println("\nSecurity Question: " + account.getSecurityQuestion());
            System.out.print("Your answer: ");
            String answer = sc.nextLine();

            if (account.checkSecurityAnswer(answer)) {
                System.out.println("\nAccount recovery successful.");
                System.out.println("Your account number is: " + account.getAccountNumber());
            } else {
                System.out.println("Incorrect answer. Account recovery failed.");
            }
        } else {
            System.out.println("No account found with this email address.");
        }
    }

    private void deleteAccount(Account account) {
        System.out.println("\n---- Delete Account ----");
        if (!account.isDeletable()) {
            System.out.println("This account cannot be deleted.");
            return;
        }

        System.out.print("To confirm, please enter your PIN: ");
        int inputPin = getIntInput();

        if (account.checkPin(inputPin)) {
            accounts.remove(account.getAccountNumber());
            AccountStorage.saveAccounts(accounts);
            System.out.println("Account deleted successfully.");
        } else {
            System.out.println("Incorrect PIN. Account deletion failed.");
        }
    }

    private void showUserMenu(Account account) {
        int choice = 0;

        do {
            System.out.println("\n1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Mini Statement");
            System.out.println("5. Delete Account");
            System.out.println("6. Logout");
            System.out.print("Enter your choice: ");

            choice = getIntInput();

            switch (choice) {
                case 1:
                    System.out.println("Current Balance: Rs" + account.getBalance());
                    break;
                case 2:
                    System.out.print("Enter deposit amount: Rs");
                    double depositAmount = getDoubleInput();
                    account.deposit(depositAmount);
                    AccountStorage.saveAccounts(accounts);
                    System.out.println("Deposited: Rs" + depositAmount);
                    break;
                case 3:
                    System.out.print("Enter withdrawal amount: Rs");
                    double withdrawAmount = getDoubleInput();
                    System.out.print("Enter PIN: ");
                    int inputPin = getIntInput();

                    if (account.withdraw(withdrawAmount, inputPin)) {
                        AccountStorage.saveAccounts(accounts);
                        System.out.println("Withdrew: Rs" + withdrawAmount);
                    }
                    break;
                case 4:
                    System.out.println("\nMini Statement:");
                    for (Transaction t : account.getTransactions()) {
                        System.out.println(t);
                    }
                    break;
                case 5:
                    deleteAccount(account);
                    if (!accounts.containsKey(account.getAccountNumber())) {
                        return; // Exit menu if account was deleted
                    }
                    break;
                case 6:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
            if (choice != 6) {
                System.out.println("\nPress Enter to continue...");
                sc.nextLine();
            }

        } while (choice != 6);
    }

    private int getIntInput() {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                sc.nextLine();
            }
        }
    }

    private double getDoubleInput() {
        while (true) {
            try {
                double value = sc.nextDouble();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
        }
    }
}
