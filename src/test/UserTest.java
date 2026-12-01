package test;

import main.User;
import org.junit.jupiter.api.Test;

import static org.junit.Assert.*;

public class UserTest {

    @Test
    public void testPasswordVerification() {
        User user = new User("testUser", "testPassword", false);

        assertTrue(user.matchesPassword("testPassword"));
        assertFalse(user.matchesPassword("wrongPassword"));
        assertFalse(user.matchesPassword(null));
    }

    @Test
    public void testPasswordSpacesArePreserved() {
        User user = new User("testUser", " testPassword ", false);

        assertTrue(user.matchesPassword(" testPassword "));
        assertFalse(user.matchesPassword("testPassword"));
    }

    @Test
    public void testUsername() {
        User customer = new User("testCustomer", "customerPassword", false);
        assertEquals("testCustomer", customer.getUsername());
    }

    @Test
    public void testAdminStatus() {
        User admin = new User("adminUser", "adminPassword", true);
        User customer = new User("customerUser", "customerPassword", false);

        assertTrue(admin.isAdmin());
        assertFalse(customer.isAdmin());
    }

    @Test
    public void testInvalidUsernameIsRejected() {
        try {
            new User(null, "password", false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            new User("", "password", false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }

         try {
            new User("    ", "password", false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    @Test
    public void testInvalidPasswordIsRejected() {
        try {
            new User("testUser", null, false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }

        try {
            new User("testUser", "", false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }

         try {
            new User("testUser", "     ", false);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }
}
