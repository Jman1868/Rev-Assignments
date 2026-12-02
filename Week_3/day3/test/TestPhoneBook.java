import java.util.HashMap;
import java.util.Map;

public class TestPhoneBook {

	public static void main(String[] args) {
		Map<String, String> phoneBook = new HashMap<>();
		phoneBook.put("Alice", "111-111-1111");
		phoneBook.put("Bob", "222-222-2222");
		phoneBook.put("Charles", "333-333-3333");
		phoneBook.put("Douglas", "444-444-4444");
		
		System.out.println("Bob's number: " + phoneBook.get("Bob"));
		if (phoneBook.containsKey("Charles")) {
			System.out.println("Charles's number: " + phoneBook.get("Charles"));
		} else {
			System.out.println("Entry doesn't exist");
		}
		
		for (String key : phoneBook.keySet()) {
			System.out.println(key);
		}
		for (String val : phoneBook.values()) {
			System.out.println(val);
		}
		for (Map.Entry<String, String> entry : phoneBook.entrySet()) {
			System.out.println(entry.getKey() + ": " + entry.getValue());
		}
	}

}
