
/**
 * Demonstrates the Producer-Consumer pattern using a shared, single-slot
 * buffer. The producer adds one number at a time, and the consumer removes
 * it only after a number is available.
 */
public class ProducerConsumer {

    // Stores the number currently placed in the shared buffer.
    private int number;

    // Tracks whether the buffer contains a number. false means empty.
    private boolean hasNumber = false;

    /**
     * Adds a value to the buffer.
     *
     * @param value the number that the producer wants to place in the buffer
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public synchronized void produce(int value) throws InterruptedException {
        /*
         * A while loop is used instead of an if statement because the thread
         * may be awakened after another thread changes the buffer state.
         * It must check again before deciding that it is safe to continue.
         */
        while (hasNumber) {
            // Release the lock temporarily and wait until the buffer is empty.
            wait();
        }

        // Store the producer's value in the shared buffer.
        number = value;

        // Mark the buffer as full so the consumer knows a value is available.
        hasNumber = true;

        System.out.println("Producer produced: " + number);

        /*
         * Wake waiting threads so they can re-check whether they can continue.
         * The consumer can now consume the value; other waiting threads also
         * get a chance to re-evaluate their conditions.
         */
        notifyAll();
    }

    /**
     * Removes and displays the number currently stored in the buffer.
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public synchronized void consume() throws InterruptedException {
        /*
         * Keep waiting while the buffer is empty. The loop re-checks the
         * condition after every notification in case another thread changes it.
         */
        while (!hasNumber) {
            // Release the lock temporarily until a value becomes available.
            wait();
        }

        // Display the value stored in the buffer.
        System.out.println("Consumer consumed: " + number);

        // Mark the buffer as empty after the consumer has used the value.
        hasNumber = false;

        /*
         * Wake waiting threads so the producer can place another value in
         * the buffer.
         */
        notifyAll();
    }

    /**
     * Starts one producer thread and one consumer thread, then waits for both
     * to finish before the program exits.
     */
    public static void main(String[] args) throws InterruptedException {
        // Create the shared buffer object used by both threads.
        ProducerConsumer buffer = new ProducerConsumer();

        /*
         * The producer produces five numbers, from 1 through 5. Lambda syntax
         * creates the Runnable body that the Thread will execute.
         */
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.produce(i);
                }
            } catch (InterruptedException e) {
                /*
                 * Restore the thread's interrupted status when waiting is
                 * interrupted, preserving the interrupt for application code.
                 */
                Thread.currentThread().interrupt();
            }
        });

        /*
         * The consumer consumes five numbers, matching the producer's five
         * iterations so that one value is consumed for each produced value.
         */
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.consume();
                }
            } catch (InterruptedException e) {
                // Preserve the interrupt status for the consumer thread.
                Thread.currentThread().interrupt();
            }
        });

        // Start both threads; their actual execution order is not guaranteed.
        producer.start();
        consumer.start();

        /*
         * join() waits in the main thread until each worker thread finishes.
         * This keeps main() alive until both loops complete.
         */
        producer.join();
        consumer.join();
    }
}
