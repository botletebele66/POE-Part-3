package PROG_Part_2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegistrationTest {

    @Test
    public void testCheckUserName() {
        assertTrue(Registration.checkUserName("user_"), "Valid username");
        assertFalse(Registration.checkUserName("username"), "Too long");
        assertFalse(Registration.checkUserName("user"), "Missing underscore");
        assertFalse(Registration.checkUserName("_"), "Too short");
    }

    @Test
    public void testCheckPasswordComplexity() {
        // Valid passwords
        assertTrue(Registration.checkPasswordComplexity("Passw0rd!"), "Valid password");
        assertTrue(Registration.checkPasswordComplexity("A1@bcdefg"), "Valid password");
        
        // Invalid passwords
        assertFalse(Registration.checkPasswordComplexity("password"), "Missing uppercase, digit, special");
        assertFalse(Registration.checkPasswordComplexity("PASSWORD1"), "Missing lowercase, special");
        assertFalse(Registration.checkPasswordComplexity("Passw0rd"), "Missing special");
        assertFalse(Registration.checkPasswordComplexity("Pass@word"), "Missing digit");
        assertFalse(Registration.checkPasswordComplexity("P@ss1"), "Too short");
    }

    @Test
    public void testIsCellPhoneValid() {
        Registration registration = new Registration();
        
        // Valid international numbers
        assertTrue(registration.isCellPhoneValid("+27123456789"), "Valid SA number");
        assertTrue(registration.isCellPhoneValid("+12125551234"), "Valid US number");
        
        // Invalid numbers
        assertFalse(registration.isCellPhoneValid("0712345678"), "Missing country code");
        assertFalse(registration.isCellPhoneValid("+271234567"), "Too short");
        assertFalse(registration.isCellPhoneValid("+271234567890123"), "Too long");
        assertFalse(registration.isCellPhoneValid("+abc12345678"), "Invalid characters");
    }
}