// Lab Task 2: Thread Synchronization
// This program demonstrates thread synchronization to prevent race conditions

// Shared counter class with synchronized increment method
class SharedCounter {
    private int counter = 0;
    
    // Synchronized method to ensure thread-safe increment
    public synchronized void increment() {
        counter++;
    }
    
    // Method to get current counter value
    public int getCounter() {
        return counter;
    }
}

// Worker thread that increments the shared counter 100 times
class CounterThread extends Thread {
    private SharedCounter sharedCounter;
    private String threadName;
    
    public CounterThread(SharedCounter counter, String name) {
        this.sharedCounter = counter;
        this.threadName = name;
    }
    
    @Override
    public void run() {
        System.out.println(threadName + " started");
        
        // Increment counter 100 times
        for (int i = 0; i < 100; i++) {
            sharedCounter.increment();
        }
        
        System.out.println(threadName + " completed 100 increments");
    }
}

public class Task2 {
    public static void main(String[] args) {
        System.out.println("=== Lab Task 2: Thread Synchronization ===\n");
        
        // Create shared counter object
        SharedCounter counter = new SharedCounter();
        
        // Create three threads that will access the shared counter
        CounterThread thread1 = new CounterThread(counter, "Thread 1");
        CounterThread thread2 = new CounterThread(counter, "Thread 2");
        CounterThread thread3 = new CounterThread(counter, "Thread 3");
        
        System.out.println("Initial counter value: " + counter.getCounter());
        System.out.println("\nStarting three threads...\n");
        
        // Start all three threads
        thread1.start();
        thread2.start();
        thread3.start();
        
        // Wait for all threads to complete
        try {
            thread1.join();
            thread2.join();
            thread3.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted: " + e.getMessage());
        }
        
        // Display final counter value
        System.out.println("\n=== Results ===");
        System.out.println("Final counter value: " + counter.getCounter());
        System.out.println("Expected value: 300 (100 increments × 3 threads)");
        
        // Verify correctness
        if (counter.getCounter() == 300) {
            System.out.println("✓ SUCCESS: Synchronization worked correctly!");
        } else {
            System.out.println("✗ ERROR: Race condition occurred!");
        }
    }
}

