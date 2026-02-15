package Services.User;

import Entities.User;
import Services.User.UserService;
import config.DBConnectionTest;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserServiceTest {

    static UserService service;
    static Connection conn;

    static String testEmail;
    static String testPhone;
    static String testFullName;
    static Integer testUserId;

    @BeforeAll
    static void setup() throws SQLException {
        conn = DBConnectionTest.getConnection();
        assertNotNull(conn);
        service = new UserService(conn);

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        testEmail = "junit_" + token + "@mail.com";
        testPhone = "9" + token.substring(0, 7);
        testFullName = "JUnit User " + token;
        testUserId = null;
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (conn == null) return;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM user WHERE email LIKE 'junit_%@mail.com'")) {
            ps.executeUpdate();
        }
        testUserId = null;
    }

    @Test
    @Order(1)
    void testAjouterUser() {
        User u = new User(
                testFullName,
                testEmail,
                testPhone,
                null,
                "Aa1!aaaa",
                "CANDIDAT"
        );

        boolean ok = service.addUser(u);
        assertTrue(ok);

        List<User> users = service.getAllUsers();
        assertNotNull(users);
        assertTrue(users.stream().anyMatch(x -> testEmail.equals(x.getEmail())));

        testUserId = findUserIdByEmail(testEmail);
        assertNotNull(testUserId);
    }

    @Test
    @Order(2)
    void testModifierUser() {
        createTestUserIfNeeded();

        User updated = new User(
                testUserId,
                testFullName + " Updated",
                testEmail,
                testPhone,
                null,
                "does-not-matter",
                "CANDIDAT"
        );

        boolean ok = service.updateUser(updated);
        assertTrue(ok);

        List<User> users = service.getAllUsers();
        boolean found = users.stream().anyMatch(x -> (testEmail.equals(x.getEmail()) && (testFullName + " Updated").equals(x.getFullName())));
        assertTrue(found);
    }

    @Test
    @Order(3)
    void testSupprimerUser() {
        createTestUserIfNeeded();

        boolean ok = service.deleteUser(testUserId);
        assertTrue(ok);

        List<User> users = service.getAllUsers();
        assertFalse(users.stream().anyMatch(x -> testEmail.equals(x.getEmail())));
    }

    private static Integer findUserIdByEmail(String email) {
        if (conn == null) return null;

        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM user WHERE email=? LIMIT 1")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            return null;
        }
        return null;
    }

    private static void createTestUserIfNeeded() {
        if (testUserId != null) return;

        User u = new User(
                testFullName,
                testEmail,
                testPhone,
                null,
                "Aa1!aaaa",
                "CANDIDAT"
        );

        boolean ok = service.addUser(u);
        assertTrue(ok);

        testUserId = findUserIdByEmail(testEmail);
        assertNotNull(testUserId);
    }
}
