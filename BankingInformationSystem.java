import java.util.*;
import java.text.SimpleDateFormat;

/*
 * ==========================================================
 *  BANKING INFORMATION SYSTEM
 *  Core Java Internship Project - UpskillCampus & UCT
 *  Author : Sayyam
 * ==========================================================
 *
 *  A simple console-based Banking application that allows:
 *   - Creating a new bank account
 *   - Depositing money
 *   - Withdrawing money (with balance check)
 *   - Checking account balance
 *   - Viewing mini transaction statement
 *   - Transferring money between two accounts
 *   - Closing an account
 *
 *  Concepts used: OOP (Classes/Objects), Collections (HashMap),
 *  Exception Handling, ArrayList, Scanner, Switch-case menu.
 * ==========================================================
 */

public class BankingInformationSystem {

    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner sc = new Scanner(System.in);
        int choice;

        System.out.println("=================================================");
        System.out.println("       WELCOME TO SAYYAM'S BANKING SYSTEM       ");
        System.out.println("=================================================");

        do {
            printMenu();
            choice = readInt(sc, "Enter your choice: ");

            switch (choice) {
                case 1:
                    bank.createAccount(sc);
                    break;
                case 2:
                    bank.deposit(sc);
                    break;
                case 3:
                    bank.withdraw(sc);
                    break;
                case 4:
                    bank.checkBalance(sc);
                    break;
                case 5:
                    bank.showStatement(sc);
                    break;
                case 6:
                    bank.transferMoney(sc);
                    break;
                case 7:
                    bank.closeAccount(sc);
                    break;
                case 8:
                    bank.showAllAccounts();
                    break;
                case 0:
                    System.out.println("Thank you for using the Banking System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.\n");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. Mini Statement");
        System.out.println("6. Transfer Money");
        System.out.println("7. Close Account");
        System.out.println("8. Show All Accounts (Admin)");
        System.out.println("0. Exit");
        System.out.println("-----------------------------------------------");
    }

    private static int readInt(Scanner sc, String msg) {
        System.out.print(msg);
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        int val = sc.nextInt();
        sc.nextLine();
        return val;
    }

    private static double readDouble(Scanner sc, String msg) {
        System.out.print(msg);
        while (!sc.hasNextDouble()) {
            System.out.print("Please enter a valid amount: ");
            sc.next();
        }
        double val = sc.nextDouble();
        sc.nextLine();
        return val;
    }
}

/* ------------------ Bank class handles all operations ------------------ */
class Bank {
    private Map<String, Account> accounts = new HashMap<>();
    private int accountCounter = 1001;

    public void createAccount(Scanner sc) {
        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();
        double initialDeposit = readAmount(sc, "Enter Initial Deposit Amount (min 500): ");

        if (initialDeposit < 500) {
            System.out.println("Initial deposit must be at least Rs.500. Account not created.");
            return;
        }

        String accNo = "SAYY" + (accountCounter++);
        Account acc = new Account(accNo, name, initialDeposit);
        accounts.put(accNo, acc);

        System.out.println("Account created successfully!");
        System.out.println("Your Account Number is: " + accNo);
    }

    public void deposit(Scanner sc) {
        Account acc = findAccount(sc);
        if (acc == null) return;

        double amount = readAmount(sc, "Enter amount to deposit: ");
        if (amount <= 0) {
            System.out.println("Invalid amount!");
            return;
        }
        acc.deposit(amount);
        System.out.println("Amount deposited successfully. New Balance: Rs." + acc.getBalance());
    }

    public void withdraw(Scanner sc) {
        Account acc = findAccount(sc);
        if (acc == null) return;

        double amount = readAmount(sc, "Enter amount to withdraw: ");
        if (amount <= 0) {
            System.out.println("Invalid amount!");
            return;
        }
        boolean success = acc.withdraw(amount);
        if (success) {
            System.out.println("Withdrawal successful. New Balance: Rs." + acc.getBalance());
        } else {
            System.out.println("Insufficient balance! Current Balance: Rs." + acc.getBalance());
        }
    }

    public void checkBalance(Scanner sc) {
        Account acc = findAccount(sc);
        if (acc == null) return;
        System.out.println("Account Holder: " + acc.getHolderName());
        System.out.println("Current Balance: Rs." + acc.getBalance());
    }

    public void showStatement(Scanner sc) {
        Account acc = findAccount(sc);
        if (acc == null) return;
        acc.printStatement();
    }

    public void transferMoney(Scanner sc) {
        System.out.print("Enter Sender Account Number: ");
        String from = sc.nextLine();
        System.out.print("Enter Receiver Account Number: ");
        String to = sc.nextLine();

        Account sender = accounts.get(from);
        Account receiver = accounts.get(to);

        if (sender == null || receiver == null) {
            System.out.println("Sender or Receiver account not found!");
            return;
        }

        double amount = readAmount(sc, "Enter amount to transfer: ");
        if (sender.withdraw(amount)) {
            receiver.deposit(amount);
            System.out.println("Transfer successful!");
        } else {
            System.out.println("Transfer failed! Insufficient balance in sender's account.");
        }
    }

    public void closeAccount(Scanner sc) {
        Account acc = findAccount(sc);
        if (acc == null) return;
        accounts.remove(acc.getAccountNumber());
        System.out.println("Account closed successfully. Final balance of Rs." + acc.getBalance() + " has been settled.");
    }

    public void showAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.println("\n---- All Accounts ----");
        for (Account acc : accounts.values()) {
            System.out.println(acc.getAccountNumber() + " | " + acc.getHolderName() + " | Rs." + acc.getBalance());
        }
    }

    private Account findAccount(Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.nextLine();
        Account acc = accounts.get(accNo);
        if (acc == null) {
            System.out.println("Account not found!");
        }
        return acc;
    }

    private double readAmount(Scanner sc, String msg) {
        System.out.print(msg);
        while (!sc.hasNextDouble()) {
            System.out.print("Please enter a valid amount: ");
            sc.next();
        }
        double val = sc.nextDouble();
        sc.nextLine();
        return val;
    }
}

/* ------------------ Account class represents a single bank account ------------------ */
class Account {
    private String accountNumber;
    private String holderName;
    private double balance;
    private List<String> transactionHistory = new ArrayList<>();

    public Account(String accountNumber, String holderName, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
        transactionHistory.add(timestamp() + " | Account Opened | Initial Deposit: Rs." + balance);
    }

    public void deposit(double amount) {
        balance += amount;
        transactionHistory.add(timestamp() + " | Deposit | Rs." + amount + " | Balance: Rs." + balance);
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        transactionHistory.add(timestamp() + " | Withdraw | Rs." + amount + " | Balance: Rs." + balance);
        return true;
    }

    public void printStatement() {
        System.out.println("\n---- Mini Statement for " + accountNumber + " (" + holderName + ") ----");
        for (String entry : transactionHistory) {
            System.out.println(entry);
        }
        System.out.println("Current Balance: Rs." + balance);
    }

    private String timestamp() {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
    }

    public double getBalance() {
        return balance;
    }

    public String getHolderName() {
        return holderName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
