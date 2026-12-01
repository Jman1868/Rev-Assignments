import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import com.banking.model.SavingsAccount;

class SavingsAccountTest {

    @Test
    void createsAccountWithGivenValues() {
        LocalDate date = LocalDate.of(2025, 1, 15);
        SavingsAccount account = new SavingsAccount(12345L, 7, 800.00, date);
        
        assertEquals(12345L, account.getAccountNumber());
        assertEquals(7, account.getCustomerId());
        assertEquals(800.00, account.getAccountBalance(), 0.001);
        assertEquals(date, account.getCreatedDate());
    } 

    @Test
    void rejectsBalanceBelowMinimum() {
        assertThrows(IllegalArgumentException.class, () -> new SavingsAccount(12345L, 7, 499.99, LocalDate.of(2025, 1, 15)));
    }
}
