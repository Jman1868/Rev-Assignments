/**
 * Defines a task that can be run in a separate thread.
 */
public class MyRunnable implements Runnable {

	@Override
	public void run() {
		// Print five values and identify which thread is executing the task.
		for (int i = 0; i < 5; i++) {
			System.out.println(Thread.currentThread().getName() + ": " + i);
		}
	}
}
