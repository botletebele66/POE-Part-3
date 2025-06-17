package PROG_Part_2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserCredentialsTest {

    @Test
    public void testSingletonInstance() {
        UserCredentials instance1 = UserCredentials.getInstance();
        UserCredentials instance2 = UserCredentials.getInstance();
        assertSame(instance1, instance2, "Should return the same instance");
    }

    @Test
    public void testSetAndCheckCredentials() {
        UserCredentials credentials = UserCredentials.getInstance();
        credentials.setCredentials("user_1", "Passw0rd!");
        
        assertTrue(credentials.checkCredentials("user_1", "Passw0rd!"), 
            "Should return true for correct credentials");
        assertFalse(credentials.checkCredentials("user_1", "wrong"), 
            "Should return false for wrong password");
        assertFalse(credentials.checkCredentials("wrong", "Passw0rd!"), 
            "Should return false for wrong username");
    }

    @Test
    public void testCheckCredentialsWithNull() {
        UserCredentials credentials = UserCredentials.getInstance();
        credentials.setCredentials(null, null);
        
        assertFalse(credentials.checkCredentials("user", "pass"), 
            "Should return false when credentials are null");
    }
}