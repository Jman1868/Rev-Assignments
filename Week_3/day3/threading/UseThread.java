/**
 * Demonstrates creating threads by extending the Thread class.
 */

public class UseThread {

    public static void main(String[] args) throws InterruptedException {
        MyThread t1 = new MyThread();
        MyThread t2 = new MyThread();
        t1.setName("Thread 1");
        t2.setName("Thread 2");

        t1.start();

        // Wait until t1 is sleeping, which puts it in TIMED_WAITING.
        while (t1.getState() != Thread.State.TIMED_WAITING) {
            Thread.sleep(10);
        }

        System.out.println("While thread is sleeping: "
                + t1.getState());

        try {
            t1.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        t2.start();
    }
}