/**
 * A thread that prints five values when it is started.
 */


public class MyThread extends Thread{

    // Run method contains business logic to be executed by thread
    @Override
    public void run() {
        for(int i = 1; i <= 5; i++) {
            System.out.println(Thread.currentThread().getName() + " : " + i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}