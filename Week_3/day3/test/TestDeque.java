import java.util.*;

public class TestDeque {

	public static void main(String[] args) {
		Deque<Integer> deque = new ArrayDeque<>();
		deque.addLast(10);
		deque.addLast(20);
		deque.addLast(30);
		deque.addLast(40);
		System.out.println(deque);
		deque.addFirst(5);
		deque.addLast(50);
		System.out.println(deque);
		
		System.out.println("First element: " + deque.peekFirst());
		System.out.println(deque);
		System.out.println("Last element: " + deque.peekLast());
		System.out.println(deque);
		
		System.out.println("Remove First element: " + deque.pollFirst());
		System.out.println(deque);
		System.out.println("Remove Last element: " + deque.pollLast());
		System.out.println(deque);
	}

}
