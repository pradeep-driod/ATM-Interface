import java.util.ArrayList;
import java.util.Scanner;

// Class to store and manage transactions
class Transaction {
    private String type;
    private double amount;
    private double balanceAfter;

    public Transaction(String type, double amount, double balanceAfter) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    @Override
    public String toString() {
        return type + ": Rs " + amount + " | Balance after: Rs " + balanceAfter;
    }
}

// Class to represent the bank account
class Account {
    private String userId;
    private String userPin;
    private double balance;
    private ArrayList<Transaction> transactions;

    public Account(String userId, String userPin, double initialBalance) {
        this.userId = userId;
        this.userPin = userPin;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public boolean authenticate(String id, String pin) {
        return userId.equals(id) && userPin.equals(pin);
    }

    public String getUserId() {
        return userId;
    }

    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("Deposit", amount, balance));
        System.out.println("✅ Deposited Rs " + amount);
    }

    public void withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            transactions.add(new Transaction("Withdraw", amount, balance));
            System.out.println("✅ Withdrawn Rs " + amount);
        } else {
            System.out.println("❌ Insufficient balance!");
        }
    }

    public void transfer(Account receiver, double amount) {
        if (amount <= balance) {
            balance -= amount;
            receiver.balance += amount;
            transactions.add(new Transaction("Transfer to " + receiver.userId, amount, balance));
            receiver.transactions.add(new Transaction("Transfer from " + this.userId, amount, receiver.balance));
            System.out.println("✅ Transferred Rs " + amount + " to " + receiver.userId);
        } else {
            System.out.println("❌ Insufficient balance!");
        }
    }

    public void showTransactionHistory() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            System.out.println("\n=== Transaction History ===");
            for (Transaction t : transactions) {
                System.out.println(t);
            }
        }
    }

    public double getBalance() {
        return balance;
    }
}

// Class to manage the ATM operations
class ATM {
    private Account currentAccount;
    private Scanner sc;

    public ATM() {
        sc = new Scanner(System.in);
    }

    public void start(Account[] accounts) {
        System.out.println("=== Welcome to the ATM ===");

        // Login
        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.print("Enter User ID: ");
            String id = sc.nextLine();
            System.out.print("Enter User PIN: ");
            String pin = sc.nextLine();

            for (Account acc : accounts) {
                if (acc.authenticate(id, pin)) {
                    currentAccount = acc;
                    loggedIn = true;
                    break;
                }
            }
            if (!loggedIn) {
                System.out.println("❌ Invalid User ID or PIN. Try again.");
            }
        }

        // Main menu
        int choice;
        do {
            System.out.println("\n=== ATM Menu ===");
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    currentAccount.showTransactionHistory();
                    break;
                case 2:
                    System.out.print("Enter amount to withdraw: Rs ");
                    double wAmt = sc.nextDouble();
                    currentAccount.withdraw(wAmt);
                    break;
                case 3:
                    System.out.print("Enter amount to deposit: Rs ");
                    double dAmt = sc.nextDouble();
                    currentAccount.deposit(dAmt);
                    break;
                case 4:
                    sc.nextLine(); // consume newline
                    System.out.print("Enter receiver User ID: ");
                    String receiverId = sc.nextLine();
                    Account receiverAcc = null;
                    for (Account acc : accounts) {
                        if (acc != currentAccount && acc.getUserId().equals(receiverId)) {
                            receiverAcc = acc;
                            break;
                        }
                    }
                    if (receiverAcc != null) {
                        System.out.print("Enter amount to transfer: Rs ");
                        double tAmt = sc.nextDouble();
                        currentAccount.transfer(receiverAcc, tAmt);
                    } else {
                        System.out.println("❌ Receiver account not found!");
                    }
                    break;
                case 5:
                    System.out.println("💳 Thank you for using the ATM. Goodbye!");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
                    break;
            }
        } while (choice != 5);
    }
}

// Main class (no public keyword so filename can be anything)
class ATMApplication {
    public static void main(String[] args) {
        // Creating some sample accounts
        Account acc1 = new Account("user1", "1234", 5000);
        Account acc2 = new Account("user2", "5678", 3000);

        Account[] accounts = { acc1, acc2 };

        ATM atm = new ATM();
        atm.start(accounts);
    }
}
