package com.cts.demo.usertests;

import com.cts.demo.dao.UserDao;
import com.cts.demo.exception.user.InvalidPasswordException;
import com.cts.demo.exception.user.UserAlreadyExistsException;
import com.cts.demo.exception.user.UserNotFoundException;
import com.cts.demo.model.User;
import com.cts.demo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


/**
 * Unit tests for {@link UserServiceImpl}.
 * <p>
 * This class verifies the business logic of user-related operations
 * such as registration, login, retrieval, and updates using mocked DAO layer.
 */
@ExtendWith(MockitoExtension.class)
class UserTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    private String hashPassword(String password) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes =
                    messageDigest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashedBytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException();
        }
    }

    /**
     * Sets up a sample user before each test.
     */
    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1);
        user.setName("John");
        user.setEmail("john@example.com");
        user.setPassword("password123");
        user.setRole("USER");
    }

    /**
     * Verifies that a new user is successfully registered
     * when the email does not already exist in the system.
     */
    @Test
    void registerUser_shouldSaveUser() {
        when(userDao.findByEmail(user.getEmail())).thenReturn(null);

        userService.registerUser(user);

        assertEquals(hashPassword("password123"), user.getPassword());
        verify(userDao).save(user);
    }

    /**
     * Verifies that an exception is thrown when attempting
     * to register a user with an email that already exists.
     */
    @Test
    void registerUser_shouldThrowUserAlreadyExists() {
        when(userDao.findByEmail(user.getEmail())).thenReturn(user);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.registerUser(user)
        );
    }


    /**
     * Verifies that all users are retrieved successfully.
     */
    @Test
    void getAllUser_shouldReturnList() {
        when(userDao.findAllUser()).thenReturn(List.of(user));

        List<User> result = userService.getAllUser();

        assertEquals(1, result.size());
    }


    /**
     * Verifies that a user is returned when a valid email is provided.
     */
    @Test
    void getUserByEmail_shouldReturnUser() {
        when(userDao.findByEmail(user.getEmail())).thenReturn(user);

        User result = userService.getUserByEmail(user.getEmail());

        assertNotNull(result);
    }


    /**
     * Verifies that an exception is thrown when the user
     * is not found for the given email.
     */
    @Test
    void getUserByEmail_shouldThrowNotFound() {
        when(userDao.findByEmail("unknown")).thenReturn(null);

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserByEmail("unknown")
        );
    }


    /**
     * Verifies that a user is returned when a valid user ID is provided.
     */
    @Test
    void getUserById_shouldReturnUser() {
        when(userDao.findById(1)).thenReturn(user);

        User result = userService.getUserById(1);

        assertEquals(1, result.getUserId());
    }

    /**
     * Verifies that login succeeds when valid credentials are provided.
     */
    @Test
    void login_shouldReturnTrue() {
        user.setPassword(hashPassword("password123"));

        when(userDao.findByEmail(user.getEmail())).thenReturn(user);

        boolean result =
                userService.login(user.getEmail(), "password123", "USER");

        assertTrue(result);
    }

    /**
     * Verifies that an exception is thrown when trying to login
     * with a non-existent email.
     */
    @Test
    void login_shouldThrowUserNotFound() {
        when(userDao.findByEmail("unknown")).thenReturn(null);

        assertThrows(
                UserNotFoundException.class,
                () -> userService.login("unknown", "pass", "USER")
        );
    }


    /**
     * Verifies that an exception is thrown when the password is incorrect.
     */
    @Test
    void login_shouldThrowInvalidPassword() {
        user.setPassword(hashPassword("correct"));

        when(userDao.findByEmail(user.getEmail())).thenReturn(user);

        assertThrows(
                InvalidPasswordException.class,
                () -> userService.login(user.getEmail(), "wrong", "USER")
        );
    }


    /**
     * Verifies that the username is updated successfully
     * and the number of affected rows is returned.
     */
    @Test
    void updateUserName_shouldReturnRows() {
        when(userDao.updateUserName("NewName",
                user.getEmail(),
                hashPassword("password123")))
                .thenReturn(1);

        int result = userService.updateUserName(
                "NewName",
                user.getEmail(),
                "password123"
        );

        assertEquals(1, result);
    }
}