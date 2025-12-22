// Lab Task 3: Thread-Safe Data Structures
// This program demonstrates concurrent access to shared data structures using
// CopyOnWriteArrayList and ConcurrentHashMap

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Random;

// Writer thread that adds elements to the shared list
class ListWriter extends Thread {
    private CopyOnWriteArrayList<String> sharedList;
    private String threadName;
    
    public ListWriter(CopyOnWriteArrayList<String> list, String name) {
        this.sharedList = list;
        this.threadName = name;
    }
    
    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            String item = threadName + "-Item" + i;
            sharedList.add(item);
            System.out.println(threadName + " added: " + item);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

// Reader thread that reads elements from the shared list
class ListReader extends Thread {
    private CopyOnWriteArrayList<String> sharedList;
    private String threadName;
    
    public ListReader(CopyOnWriteArrayList<String> list, String name) {
        this.sharedList = list;
        this.threadName = name;
    }
    
    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            System.out.println(threadName + " reading list: " + sharedList);
            try {
                Thread.sleep(80);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

// Thread that performs operations on ConcurrentHashMap
class MapWorker extends Thread {
    private ConcurrentHashMap<String, Integer> sharedMap;
    private String threadName;
    private Random random = new Random();
    
    public MapWorker(ConcurrentHashMap<String, Integer> map, String name) {
        this.sharedMap = map;
        this.threadName = name;
    }
    
    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            // Add or update entries
            String key = "Key" + random.nextInt(10);
            int value = random.nextInt(100);
            
            // Using putIfAbsent for thread-safe insertion
            Integer oldValue = sharedMap.putIfAbsent(key, value);
            if (oldValue == null) {
                System.out.println(threadName + " inserted: " + key + " = " + value);
            } else {
                // Using compute for thread-safe update
                sharedMap.compute(key, (k, v) -> v + 1);
                System.out.println(threadName + " updated: " + key + " (incremented)");
            }
            
            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

public class Task3 {
    public static void main(String[] args) {
        System.out.println("=== Lab Task 3: Thread-Safe Data Structures ===\n");
        
        // ===== Part 1: CopyOnWriteArrayList Demo =====
        System.out.println("--- Part 1: CopyOnWriteArrayList Demo ---\n");
        
        // Create a thread-safe list
        CopyOnWriteArrayList<String> sharedList = new CopyOnWriteArrayList<>();
        
        // Create writer threads
        ListWriter writer1 = new ListWriter(sharedList, "Writer1");
        ListWriter writer2 = new ListWriter(sharedList, "Writer2");
        
        // Create reader threads
        ListReader reader1 = new ListReader(sharedList, "Reader1");
        ListReader reader2 = new ListReader(sharedList, "Reader2");
        
        // Start all threads
        writer1.start();
        writer2.start();
        reader1.start();
        reader2.start();
        
        // Wait for all threads to complete
        try {
            writer1.join();
            writer2.join();
            reader1.join();
            reader2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        System.out.println("\nFinal list contents: " + sharedList);
        System.out.println("Total items in list: " + sharedList.size());
        
        // ===== Part 2: ConcurrentHashMap Demo =====
        System.out.println("\n--- Part 2: ConcurrentHashMap Demo ---\n");
        
        // Create a thread-safe map
        ConcurrentHashMap<String, Integer> sharedMap = new ConcurrentHashMap<>();
        
        // Create worker threads
        MapWorker mapWorker1 = new MapWorker(sharedMap, "MapWorker1");
        MapWorker mapWorker2 = new MapWorker(sharedMap, "MapWorker2");
        MapWorker mapWorker3 = new MapWorker(sharedMap, "MapWorker3");
        
        // Start all map worker threads
        mapWorker1.start();
        mapWorker2.start();
        mapWorker3.start();
        
        // Wait for all threads to complete
        try {
            mapWorker1.join();
            mapWorker2.join();
            mapWorker3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        System.out.println("\nFinal map contents: " + sharedMap);
        System.out.println("Total entries in map: " + sharedMap.size());
        
        // Demonstrate thread-safe iteration
        System.out.println("\nIterating over map entries:");
        sharedMap.forEach((key, value) -> 
            System.out.println("  " + key + " -> " + value));
        
        System.out.println("\n=== Program completed successfully ===");
    }
}
