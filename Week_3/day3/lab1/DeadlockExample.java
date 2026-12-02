public class DeadlockExample {
    public static void main(String[] args) {
        // These two Object instances are shared resources. Each can be used
        // as a lock in a synchronized block.
        final Object resourceA = new Object();
        final Object resourceB = new Object();

        // A Thread runs its Runnable's run() method independently of main
        // and of other threads when start() is called.
        Thread thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("Thread 1: Attempting to lock Resource A");

                    // Entering this block acquires Resource A's lock.
                    // Another thread cannot enter a synchronized block using
                    // this same object until the lock is released.
                    synchronized (resourceA) {
                        System.out.println("Thread 1: Locked Resource A");

                        // Sleep briefly while still holding Resource A.
                        // This gives Thread 2 time to lock Resource B.
                        Thread.sleep(500);

                        System.out.println("Thread 1: Attempting to lock Resource B");

                        // Thread 1 waits here if Thread 2 still holds Resource B.
                        synchronized (resourceB) {
                            System.out.println("Thread 1: Locked Resource B");
                        } // Leaving the block releases Resource B's lock.
                    } // Leaving the block releases Resource A's lock.
                } catch (InterruptedException e) {
                    System.out.println("Thread 1 was interrupted.");
                    Thread.currentThread().interrupt();
                }
            }
        }, "Thread 1");

        Thread thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("Thread 2: Attempting to lock Resource B");

                    // Thread 2 takes the locks in the opposite order.
                    synchronized (resourceB) {
                        System.out.println("Thread 2: Locked Resource B");

                        // Sleep while holding Resource B so Thread 1 has time
                        // to lock Resource A.
                        Thread.sleep(500);

                        System.out.println("Thread 2: Attempting to lock Resource A");

                        // Thread 2 waits here if Thread 1 still holds Resource A.
                        synchronized (resourceA) {
                            System.out.println("Thread 2: Locked Resource A");
                        } // Leaving the block releases Resource A's lock.
                    } // Leaving the block releases Resource B's lock.
                } catch (InterruptedException e) {
                    System.out.println("Thread 2 was interrupted.");
                    Thread.currentThread().interrupt();
                }
            }
        }, "Thread 2");

        // start() begins each thread; it does not wait for one to finish
        // before starting the other.
        thread1.start();
        thread2.start();
    }
}