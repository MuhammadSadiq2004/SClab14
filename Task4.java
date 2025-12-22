// Lab Task 4: Simulation of Bank Transaction System
// This program simulates a bank account with multiple clients performing
// concurrent deposits and withdrawals using thread synchronization

import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

// Bank Account class with thread-safe operations using AtomicInteger
class BankAccount {
    private AtomicInteger balance;
    private String accountNumber;
    
    public BankAccount(String accountNumber, int initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = new AtomicInteger(initialBalance);
    }
    
    // Thread-safe deposit operation
    public void deposit(int amount, String clientName) {
        int newBalance = balance.addAndGet(amount);
        System.out.println(clientName + " deposited $" + amount + 
            " | New Balance: $" + newBalance);
    }
    
    // Thread-safe withdrawal operation with balance check
    public boolean withdraw(int amount, String clientName) {
        while (true) {
            int currentBalance = balance.get();
            if (currentBalance < amount) {
                System.out.println(clientName + " attempted to withdraw $" + amount + 
                    " | FAILED - Insufficient funds (Balance: $" + currentBalance + ")");
                return false;
            }
            // Atomically update balance only if it hasn't changed
            if (balance.compareAndSet(currentBalance, currentBalance - amount)) {
                System.out.println(clientName + " withdrew $" + amount + 
                    " | New Balance: $" + (currentBalance - amount));
                return true;
            }
            // If compareAndSet failed, another thread modified the balance; retry
        }
    }
    
    public int getBalance() {
        return balance.get();
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
}

// Alternative Bank Account using synchronized methods
class SynchronizedBankAccount {
    private int balance;
    private String accountNumber;
    
    public SynchronizedBankAccount(String accountNumber, int initialBalance) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
    }
    
    // Synchronized deposit operation
    public synchronized void deposit(int amount, String clientName) {
        balance += amount;
        System.out.println(clientName + " deposited $" + amount + 
            " | New Balance: $" + balance);
    }
    
    // Synchronized withdrawal operation
    public synchronized boolean withdraw(int amount, String clientName) {
        if (balance >= amount) {
            balance -= amount;
            System.out.println(clientName + " withdrew $" + amount + 
                " | New Balance: $" + balance);
            return true;
        } else {
            System.out.println(clientName + " attempted to withdraw $" + amount + 
                " | FAILED - Insufficient funds (Balance: $" + balance + ")");
            return false;
        }
    }
    
    public synchronized int getBalance() {
        return balance;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
}

// Client thread that performs random transactions
class BankClient extends Thread {
    private BankAccount account;
    private String clientName;
    private Random random = new Random();
    private int totalDeposits = 0;
    private int totalWithdrawals = 0;
    
    public BankClient(BankAccount account, String clientName) {
        this.account = account;
        this.clientName = clientName;
    }
    
    @Override
    public void run() {
        System.out.println(clientName + " started banking session");
        
        // Perform 5 random transactions
        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(random.nextInt(100) + 50); // Random delay
                
                // Randomly choose deposit or withdrawal
                if (random.nextBoolean()) {
                    // Deposit
                    int amount = (random.nextInt(5) + 1) * 100; // $100 to $500
                    account.deposit(amount, clientName);
                    totalDeposits += amount;
                } else {
                    // Withdrawal
                    int amount = (random.nextInt(3) + 1) * 100; // $100 to $300
                    if (account.withdraw(amount, clientName)) {
                        totalWithdrawals += amount;
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println(clientName + " completed session | " +
            "Total Deposits: $" + totalDeposits + 
            ", Total Withdrawals: $" + totalWithdrawals);
    }
    
    public int getTotalDeposits() {
        return totalDeposits;
    }
    
    public int getTotalWithdrawals() {
        return totalWithdrawals;
    }
}

// Client thread for synchronized bank account
class SyncBankClient extends Thread {
    private SynchronizedBankAccount account;
    private String clientName;
    private Random random = new Random();
    private int totalDeposits = 0;
    private int totalWithdrawals = 0;
    
    public SyncBankClient(SynchronizedBankAccount account, String clientName) {
        this.account = account;
        this.clientName = clientName;
    }
    
    @Override
    public void run() {
        System.out.println(clientName + " started banking session");
        
        // Perform 5 random transactions
        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(random.nextInt(100) + 50);
                
                if (random.nextBoolean()) {
                    int amount = (random.nextInt(5) + 1) * 100;
                    account.deposit(amount, clientName);
                    totalDeposits += amount;
                } else {
                    int amount = (random.nextInt(3) + 1) * 100;
                    if (account.withdraw(amount, clientName)) {
                        totalWithdrawals += amount;
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println(clientName + " completed session | " +
            "Total Deposits: $" + totalDeposits + 
            ", Total Withdrawals: $" + totalWithdrawals);
    }
    
    public int getTotalDeposits() {
        return totalDeposits;
    }
    
    public int getTotalWithdrawals() {
        return totalWithdrawals;
    }
}

public class Task4 {
    public static void main(String[] args) {
        System.out.println("=== Lab Task 4: Bank Transaction System Simulation ===\n");
        
        // ===== Part 1: Using AtomicInteger =====
        System.out.println("--- Part 1: Using AtomicInteger for Thread Safety ---\n");
        
        int initialBalance = 1000;
        BankAccount account = new BankAccount("ACC-001", initialBalance);
        System.out.println("Initial Balance: $" + account.getBalance() + "\n");
        
        // Create multiple client threads
        BankClient client1 = new BankClient(account, "Client-1");
        BankClient client2 = new BankClient(account, "Client-2");
        BankClient client3 = new BankClient(account, "Client-3");
        
        // Start all client threads
        client1.start();
        client2.start();
        client3.start();
        
        // Wait for all clients to complete
        try {
            client1.join();
            client2.join();
            client3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Calculate and verify results
        int totalDeposits = client1.getTotalDeposits() + client2.getTotalDeposits() + client3.getTotalDeposits();
        int totalWithdrawals = client1.getTotalWithdrawals() + client2.getTotalWithdrawals() + client3.getTotalWithdrawals();
        int expectedBalance = initialBalance + totalDeposits - totalWithdrawals;
        
        System.out.println("\n--- Part 1 Summary ---");
        System.out.println("Initial Balance: $" + initialBalance);
        System.out.println("Total Deposits: $" + totalDeposits);
        System.out.println("Total Withdrawals: $" + totalWithdrawals);
        System.out.println("Expected Final Balance: $" + expectedBalance);
        System.out.println("Actual Final Balance: $" + account.getBalance());
        System.out.println("Balance Verification: " + 
            (expectedBalance == account.getBalance() ? "PASSED ✓" : "FAILED ✗"));
        
        // ===== Part 2: Using Synchronized Methods =====
        System.out.println("\n--- Part 2: Using Synchronized Methods ---\n");
        
        SynchronizedBankAccount syncAccount = new SynchronizedBankAccount("ACC-002", initialBalance);
        System.out.println("Initial Balance: $" + syncAccount.getBalance() + "\n");
        
        // Create multiple client threads
        SyncBankClient syncClient1 = new SyncBankClient(syncAccount, "SyncClient-1");
        SyncBankClient syncClient2 = new SyncBankClient(syncAccount, "SyncClient-2");
        SyncBankClient syncClient3 = new SyncBankClient(syncAccount, "SyncClient-3");
        
        // Start all client threads
        syncClient1.start();
        syncClient2.start();
        syncClient3.start();
        
        // Wait for all clients to complete
        try {
            syncClient1.join();
            syncClient2.join();
            syncClient3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Calculate and verify results
        int syncTotalDeposits = syncClient1.getTotalDeposits() + syncClient2.getTotalDeposits() + syncClient3.getTotalDeposits();
        int syncTotalWithdrawals = syncClient1.getTotalWithdrawals() + syncClient2.getTotalWithdrawals() + syncClient3.getTotalWithdrawals();
        int syncExpectedBalance = initialBalance + syncTotalDeposits - syncTotalWithdrawals;
        
        System.out.println("\n--- Part 2 Summary ---");
        System.out.println("Initial Balance: $" + initialBalance);
        System.out.println("Total Deposits: $" + syncTotalDeposits);
        System.out.println("Total Withdrawals: $" + syncTotalWithdrawals);
        System.out.println("Expected Final Balance: $" + syncExpectedBalance);
        System.out.println("Actual Final Balance: $" + syncAccount.getBalance());
        System.out.println("Balance Verification: " + 
            (syncExpectedBalance == syncAccount.getBalance() ? "PASSED ✓" : "FAILED ✗"));
        
        System.out.println("\n=== Program completed successfully ===");
    }
}
