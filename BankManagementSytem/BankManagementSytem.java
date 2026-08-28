import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
 
public class BankManagementSytem {
 
    private static final Scanner sc = new Scanner(System.in);
    private static final TransactionLogger logger = new TransactionLogger();
    private static final Bank bank = new Bank("DIU Student Bank", logger);
 
    private static final double STATEMENT_FEE = 50.0;
 
    public static void main(String[] args) {
 
        boolean running = true;
 
        System.out.println("=====================================");
        System.out.println("   WELCOME TO " + bank.getBankName().toUpperCase());
        System.out.println("=====================================");
 
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
 
            switch (choice) {
                case 1 -> createCustomer();
                case 2 -> createAccount();
                case 3 -> depositMenu();
                case 4 -> withdrawMenu();
                case 5 -> transferMenu();
                case 6 -> interestMenu();
                case 7 -> statementMenu();
                case 8 -> viewAllCustomers();
                case 9 -> checkBalanceMenu();
                case 0 -> {
                    System.out.println("Thank you for banking with us. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
        sc.close();
    }
 
    private static void printMenu() {
        System.out.println("\n--------- MAIN MENU ---------");
        System.out.println("1. Create Customer");
        System.out.println("2. Create Account (Savings / Current)");
        System.out.println("3. Deposit Money");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Transfer Money");
        System.out.println("6. Check Interest");
        System.out.println("7. View Customer Statement (Fee: " + STATEMENT_FEE + " Tk)");
        System.out.println("8. View All Customers");
        System.out.println("9. Check Balance");
        System.out.println("0. Exit");
        System.out.println("------------------------------");
    }
 
 
    private static void createCustomer() {
        System.out.println("\n-- Create Customer --");
        String id = readString("Enter Customer ID: ");
        String name = readString("Enter Customer Name: ");
        bank.addCustomer(new Customer(id, name));
        System.out.println("Customer created successfully.");
    }
 
    private static void createAccount() {
        System.out.println("\n-- Create Account --");
        String customerId = readString("Enter Customer ID: ");
        Customer customer = bank.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("No customer found with ID " + customerId + ". Create the customer first.");
            return;
        }
 
        System.out.println("Select Account Type: 1) Savings (7% interest)  2) Current (5% interest)");
        int type = readInt("Enter choice: ");
        String accNumber = readString("Enter new Account Number: ");
        double initialBalance = readDouble("Enter Initial Deposit Amount: ");
 
        Account account;
        if (type == 1) {
 
            account = new SavingsAccount(accNumber, customer.getName(), initialBalance);
        } else if (type == 2) {
 
            account = new CurrentAccount(accNumber, customer.getName(), initialBalance);
        } else {
            System.out.println("Invalid account type.");
            return;
        }
 
 
        if (initialBalance > 0) {
            account.recordTransaction(TransactionType.DEPOSIT, initialBalance, "Opening balance");
        }
 
        customer.addAccount(account);
        System.out.println("Account created successfully for " + customer.getName());
    }
 
    private static void depositMenu() {
        System.out.println("\n-- Deposit --");
        String accNumber = readString("Enter Account Number: ");
        Account account = bank.findAccountByNumber(accNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readDouble("Enter Deposit Amount: ");
        bank.depositToAccount(account, amount);
    }
 
    private static void withdrawMenu() {
        System.out.println("\n-- Withdraw --");
        String accNumber = readString("Enter Account Number: ");
        Account account = bank.findAccountByNumber(accNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readDouble("Enter Withdrawal Amount: ");
        bank.withdrawFromAccount(account, amount);
    }
 
    private static void transferMenu() {
        System.out.println("\n-- Transfer --");
        String fromNumber = readString("Enter Source Account Number: ");
        String toNumber = readString("Enter Destination Account Number: ");
        Account from = bank.findAccountByNumber(fromNumber);
        Account to = bank.findAccountByNumber(toNumber);
        if (from == null || to == null) {
            System.out.println("One or both accounts were not found.");
            return;
        }
        double amount = readDouble("Enter Transfer Amount: ");
        bank.transfer(from, to, amount);
    }
 
    private static void interestMenu() {
        System.out.println("\n-- Check Interest --");
        String accNumber = readString("Enter Account Number: ");
        Account account = bank.findAccountByNumber(accNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.printf("Interest for %s: %.2f%n", account.getAccountNumber(), account.calculateInterest());
    }
 
 
    private static void statementMenu() {
        System.out.println("\n-- Customer Statement --");
        String customerId = readString("Enter Customer ID: ");
        Customer customer = bank.getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
 
        if (customer.getAccounts().isEmpty()) {
            System.out.println(customer.getName() + " has no accounts yet, so there is no statement to view.");
            return;
        }
 
        System.out.println("A statement fee of " + STATEMENT_FEE + " Tk applies to view your statement.");
        String accNumber = readString("Enter the Account Number to deduct the fee from: ");
 
        Account feeAccount = null;
        for (Account a : customer.getAccounts()) {
            if (a.getAccountNumber().equals(accNumber)) {
                feeAccount = a;
                break;
            }
        }
 
        if (feeAccount == null) {
            System.out.println("That account does not belong to customer " + customer.getName() + ".");
            return;
        }
 
        boolean feeCharged = bank.chargeFee(feeAccount, STATEMENT_FEE, "Statement viewing fee");
        if (!feeCharged) {
            System.out.println("Unable to generate statement: account " + feeAccount.getAccountNumber()
                    + " does not have enough balance to cover the " + STATEMENT_FEE + " Tk fee.");
            return;
        }
 
        System.out.printf("Statement fee of %.2f Tk deducted from %s.%n", STATEMENT_FEE, feeAccount.getAccountNumber());
        customer.printAllStatements();
    }
 
    private static void checkBalanceMenu() {
        System.out.println("\n-- Check Balance --");
        String accNumber = readString("Enter Account Number: ");
        Account account = bank.findAccountByNumber(accNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.printf("Current Balance for %s: %.2f%n", account.getAccountNumber(), account.getBalance());
    }
 
    private static void viewAllCustomers() {
        System.out.println("\n-- All Customers --");
        List<Customer> customers = bank.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers yet.");
            return;
        }
        for (Customer c : customers) {
            System.out.println(c.getCustomerId() + " - " + c.getName() + " (" + c.getAccounts().size() + " account(s))");
        }
    }
 
 
    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
 
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
 
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
 
 
interface Transactable {
    void deposit(double amount) throws InvalidAmountException;
    void withdraw(double amount) throws InsufficientBalanceException, InvalidAmountException;
}
 
interface Auditable {
    void printStatement();
}
 
 
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
 
class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
 
 
 
enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdraw"),
    TRANSFER_IN("Transfer In"),
    TRANSFER_OUT("Transfer Out"),
    FEE("Fee");
 
    private final String label;
 
    TransactionType(String label) {
        this.label = label;
    }
 
    public String getLabel() {
        return label;
    }
}
 
class AccountTransaction {
 
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
 
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final String note;
    private final LocalDateTime timestamp;
 
    public AccountTransaction(TransactionType type, double amount, double balanceAfter, String note) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note;
        this.timestamp = LocalDateTime.now();
    }
 
    public TransactionType getType() {
        return type;
    }
 
    public double getAmount() {
        return amount;
    }
 
    public double getBalanceAfter() {
        return balanceAfter;
    }
 
    public String format() {
        return String.format("%s | %-13s | %10.2f | Balance After: %10.2f%s",
                timestamp.format(FORMATTER), type.getLabel(), amount, balanceAfter,
                (note == null || note.isBlank()) ? "" : " | " + note);
    }
}
 
 
abstract class Account implements Transactable, Auditable {
 
    private final String accountNumber;
    private String accountHolderName;
    private double balance;
    private final List<AccountTransaction> history = new ArrayList<>();
 
    public Account(String accountNumber, String accountHolderName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialBalance;
    }
 
    public String getAccountNumber() {
        return accountNumber;
    }
 
    public String getAccountHolderName() {
        return accountHolderName;
    }
 
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
 
    public double getBalance() {
        return balance;
    }
 
    protected void adjustBalance(double delta) {
        balance += delta;
    }
 
    public abstract double calculateInterest();
 
    @Override
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive.");
        }
        adjustBalance(amount);
    }
 
    @Override
    public void withdraw(double amount) throws InsufficientBalanceException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (amount > balance) {
            throw new InsufficientBalanceException("Insufficient balance in account " + accountNumber);
        }
        adjustBalance(-amount);
    }
 
    public void recordTransaction(TransactionType type, double amount, String note) {
        history.add(new AccountTransaction(type, amount, balance, note));
    }
 
    public void recordTransaction(TransactionType type, double amount) {
        recordTransaction(type, amount, null);
    }
 
    public List<AccountTransaction> getHistory() {
        return Collections.unmodifiableList(history);
    }
 
    @Override
    public void printStatement() {
        System.out.printf("A/C: %-8s | Holder: %-15s | Balance: %10.2f | Type: %s%n",
                accountNumber, accountHolderName, balance, this.getClass().getSimpleName());
    }
 
    public void printTransactionHistory() {
        if (history.isEmpty()) {
            System.out.println("   No transactions yet on this account.");
            return;
        }
 
        System.out.println("   Transaction History:");
        for (AccountTransaction t : history) {
            System.out.println("     " + t.format());
        }
 
        int depositCount = 0, withdrawCount = 0, transferInCount = 0, transferOutCount = 0, feeCount = 0;
        double depositTotal = 0, withdrawTotal = 0, transferInTotal = 0, transferOutTotal = 0, feeTotal = 0;
 
        for (AccountTransaction t : history) {
            switch (t.getType()) {
                case DEPOSIT -> {
                    depositCount++;
                    depositTotal += t.getAmount();
                }
                case WITHDRAW -> {
                    withdrawCount++;
                    withdrawTotal += t.getAmount();
                }
                case TRANSFER_IN -> {
                    transferInCount++;
                    transferInTotal += t.getAmount();
                }
                case TRANSFER_OUT -> {
                    transferOutCount++;
                    transferOutTotal += t.getAmount();
                }
                case FEE -> {
                    feeCount++;
                    feeTotal += t.getAmount();
                }
            }
        }
 
        System.out.println("   Summary:");
        System.out.printf("     Deposits Added   : %d time(s), total %.2f%n", depositCount, depositTotal);
        System.out.printf("     Money Withdrawn  : %d time(s), total %.2f%n", withdrawCount, withdrawTotal);
        System.out.printf("     Money Sent (Out) : %d time(s), total %.2f%n", transferOutCount, transferOutTotal);
        System.out.printf("     Money Received   : %d time(s), total %.2f%n", transferInCount, transferInTotal);
        System.out.printf("     Fees Charged     : %d time(s), total %.2f%n", feeCount, feeTotal);
    }
 
    @Override
    public String toString() {
        return "Account{" + accountNumber + ", holder=" + accountHolderName + ", balance=" + balance + "}";
    }
}
 
 
class SavingsAccount extends Account {
 
    private static final double MIN_BALANCE = 500.0;
    private static final double INTEREST_RATE = 7.0; 
 
    public SavingsAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
    }
 
    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 100.0;
    }
 
    @Override
    public void withdraw(double amount) throws InsufficientBalanceException, InvalidAmountException {
        if (amount > 0 && (getBalance() - amount) < MIN_BALANCE) {
            throw new InsufficientBalanceException(
                    "Savings account " + getAccountNumber() + " must maintain a minimum balance of " + MIN_BALANCE);
        }
        super.withdraw(amount);
    }
}
 
class CurrentAccount extends Account {
 
    private static final double INTEREST_RATE = 5.0; 
 
    public CurrentAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
    }
 
    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 100.0;
    }
 
}
 
 
class Customer {
 
    private final String customerId;
    private final String name;
    private final List<Account> accounts = new ArrayList<>();
 
    public Customer(String customerId, String name) {
        this.customerId = customerId;
        this.name = name;
    }
 
    public String getCustomerId() {
        return customerId;
    }
 
    public String getName() {
        return name;
    }
 
    public List<Account> getAccounts() {
        return accounts;
    }
 
    public void addAccount(Account account) {
        accounts.add(account);
    }
 
    public void printAllStatements() {
        if (accounts.isEmpty()) {
            System.out.println(name + " has no accounts yet.");
            return;
        }
        System.out.println("---- Statements for " + name + " (" + customerId + ") ----");
        for (Account acc : accounts) {
            acc.printStatement();
            acc.printTransactionHistory();
            System.out.println();
        }
    }
}
 
class TransactionLogger {
 
    private final List<String> logs = new ArrayList<>();
 
    public void log(String message) {
        logs.add(message);
        System.out.println(message);
    }
 
    public List<String> getLogs() {
        return logs;
    }
}
 
 
class Bank {
 
    private final String bankName;
    private final List<Customer> customers = new ArrayList<>();
    private final TransactionLogger logger; 
 
    public Bank(String bankName, TransactionLogger logger) {
        this.bankName = bankName;
        this.logger = logger;
    }
 
    public String getBankName() {
        return bankName;
    }
 
    public void addCustomer(Customer customer) {
        customers.add(customer);
        logger.log("New customer registered: " + customer.getName());
    }
 
    public Customer getCustomerById(String customerId) {
        for (Customer c : customers) {
            if (c.getCustomerId().equals(customerId)) {
                return c;
            }
        }
        return null;
    }
 
    public Account findAccountByNumber(String accountNumber) {
        for (Customer c : customers) {
            for (Account a : c.getAccounts()) {
                if (a.getAccountNumber().equals(accountNumber)) {
                    return a;
                }
            }
        }
        return null;
    }
 
    public List<Customer> getAllCustomers() {
        return customers;
    }
 
    public void depositToAccount(Account account, double amount) {
        try {
            account.deposit(amount);
            account.recordTransaction(TransactionType.DEPOSIT, amount);
            logger.log(String.format("Deposited %.2f to %s", amount, account.getAccountNumber()));
        } catch (InvalidAmountException e) {
            logger.log("Deposit FAILED on " + account.getAccountNumber() + ": " + e.getMessage());
        }
    }
 
    public void withdrawFromAccount(Account account, double amount) {
        try {
            account.withdraw(amount);
            account.recordTransaction(TransactionType.WITHDRAW, amount);
            logger.log(String.format("Withdrew %.2f from %s", amount, account.getAccountNumber()));
        } catch (InsufficientBalanceException | InvalidAmountException e) {
            logger.log("Withdrawal FAILED on " + account.getAccountNumber() + ": " + e.getMessage());
        }
    }
 
    public void transfer(Account from, Account to, double amount) {
        try {
            from.withdraw(amount);
            to.deposit(amount);
            from.recordTransaction(TransactionType.TRANSFER_OUT, amount, "To " + to.getAccountNumber());
            to.recordTransaction(TransactionType.TRANSFER_IN, amount, "From " + from.getAccountNumber());
            logger.log(String.format("Transferred %.2f from %s to %s",
                    amount, from.getAccountNumber(), to.getAccountNumber()));
        } catch (InsufficientBalanceException | InvalidAmountException e) {
            logger.log("Transfer FAILED (" + from.getAccountNumber() + " -> "
                    + to.getAccountNumber() + "): " + e.getMessage());
        }
    }
 
    public boolean chargeFee(Account account, double amount, String reason) {
        try {
            account.withdraw(amount);
            account.recordTransaction(TransactionType.FEE, amount, reason);
            logger.log(String.format("Charged %.2f Tk fee (%s) on %s", amount, reason, account.getAccountNumber()));
            return true;
        } catch (InsufficientBalanceException | InvalidAmountException e) {
            logger.log("Fee charge FAILED on " + account.getAccountNumber() + ": " + e.getMessage());
            return false;
        }
    }
}