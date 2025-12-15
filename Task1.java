// Lab Task 1: Introduction to Multithreading
// This program demonstrates basic thread creation and concurrent execution

// Thread 1: Prints numbers from 1 to 10 using Thread class
class NumberPrinter extends Thread {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("Thread 1 - Number: " + i);
            try {
                // Small delay to make concurrent execution visible
                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println("Thread 1 interrupted: " + e.getMessage());
            }
        }
    }
}

// Thread 2: Prints squares from 1 to 10 using Runnable interface
class SquarePrinter implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 10; i++) {
            System.out.println("Thread 2 - Square of " + i + " = " + (i * i));
            try {
                // Small delay to make concurrent execution visible
                Thread.sleep(100);
            } catch (InterruptedException e) {
                System.out.println("Thread 2 interrupted: " + e.getMessage());
            }
        }
    }
}

public class Task1 {
    public static void main(String[] args) {
        System.out.println("=== Lab Task 1: Introduction to Multithreading ===\n");
        
        // Creating Thread 1 using Thread class
        NumberPrinter thread1 = new NumberPrinter();
        
        // Creating Thread 2 using Runnable interface
        Thread thread2 = new Thread(new SquarePrinter());
        
        // Starting both threads
        System.out.println("Starting both threads...\n");
        thread1.start();
        thread2.start();
        
        // Wait for both threads to complete
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted: " + e.getMessage());
        }
        
        System.out.println("\nBoth threads have completed execution.");
        System.out.println("Notice how the outputs are interleaved - this demonstrates concurrent execution!");
    }
}

