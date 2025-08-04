/*
 * ThreadedCounter.java
 * Author: Andrew M
 * Date:08/03/2025
 * Description: This program demonstrates the use of threads in Java to count up from 1 to 20 and then count down from 20 to 0. The counting up must complete before the counting down starts.
 * The program uses a shared control object to manage the synchronization between the two threads.
 * The CountUpThread counts up from 1 to 20, while the CountDownThread waits for the CountUpThread to finish before counting down from 20 to 0.
 * Each thread simulates work by sleeping briefly between counts.
 * The main method starts both threads and waits for them to complete before printing a completion message.
 * This example illustrates basic thread management, synchronization, and inter-thread communication in Java.
 * Pseudocode:
 * 1. Create a SharedControl object to manage synchronization.
 * 2. Create CountUpThread and CountDownThread, passing the SharedControl object.
 * 3. Start both threads.
 * 4. In CountUpThread, count from 1 to 20, printing each number.
 * 5. After counting up, notify the SharedControl that counting is done.
 * 6. In CountDownThread, wait for the notification from SharedControl.
 * 7. Once notified, count down from 20 to 0, printing each number.
 * 8. In the main method, wait for both threads to finish using join().
 * 9. Print a completion message after both threads have finished.
 */

public class ThreadedCounter {


    public static void main(String[] args) {
        SharedControl control = new SharedControl();

        Thread countUp = new CountUpThread(control);
        Thread countDown = new CountDownThread(control);

        countUp.start();
        countDown.start();

    try {
            countUp.join();     // Wait for count-up thread
            countDown.join();   // Wait for count-down thread
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted while waiting.");
            Thread.currentThread().interrupt();
        }

        System.out.println("ThreadedCounter completed");
    }
}

// Shared monitor to control thread order
class SharedControl {
    private boolean countUpFinished = false;

    public synchronized void waitForCountUp() {
        while (!countUpFinished) {
            try {
                wait(); // Wait until count up is done
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted while waiting.");
                Thread.currentThread().interrupt(); // Restore interrupt status
            }
        }
    }

    public synchronized void notifyCountUpDone() {
        countUpFinished = true;
        notifyAll(); // Wake up waiting threads
    }
}

// Thread that counts up from 1 to 20
class CountUpThread extends Thread {
    private final SharedControl control;

    public CountUpThread(SharedControl control) {
        this.control = control;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= 20; i++) {
                System.out.println("Counting Up: " + i);
                sleepBriefly(); // simulate work
            }
        } finally {
            control.notifyCountUpDone(); // Signal that count up is done
        }
    }

    private void sleepBriefly() {
        try {
            Thread.sleep(50); // Simulate time between counts
        } catch (InterruptedException e) {
            System.out.println("CountUpThread interrupted during sleep.");
            Thread.currentThread().interrupt();
        }
    }
}

// Thread that waits, then counts down from 20 to 0
class CountDownThread extends Thread {
    private final SharedControl control;

    public CountDownThread(SharedControl control) {
        this.control = control;
    }

    @Override
    public void run() {
        control.waitForCountUp(); // Wait until count up is done

        for (int i = 20; i >= 0; i--) {
            System.out.println("Counting Down: " + i);
            sleepBriefly(); // simulate work
        }
    }
    private void sleepBriefly() {
        try {
            Thread.sleep(50); // Simulate time between counts
        } catch (InterruptedException e) {
            System.out.println("CountDownThread interrupted during sleep.");
            Thread.currentThread().interrupt();
        }
    }
}
