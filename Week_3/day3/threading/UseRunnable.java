
/**
 * Demonstrates how to run work concurrently using the Runnable interface.
 */
public class UseRunnable {

	public static void main(String[] args) {
		// Create two Thread objects with separate MyRunnable tasks.
		Thread t1 = new Thread(new MyRunnable(), "Task 1");
		Thread t2 = new Thread(new MyRunnable(), "Task 2");

		// start() creates and starts a separate thread for each Runnable.
		t1.start();
		t2.start();
	}
}