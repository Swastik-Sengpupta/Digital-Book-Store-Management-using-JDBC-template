package com.cts.demo.service.impl;

import com.cts.demo.dao.UserDao;
import com.cts.demo.exception.user.InvalidPasswordException;
import com.cts.demo.exception.user.PasswordHashingException;
import com.cts.demo.exception.user.UserAlreadyExistsException;
import com.cts.demo.exception.user.UserNotFoundException;
import com.cts.demo.model.User;
import com.cts.demo.service.UserService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;


/**
 * Service implementation for managing user-related operations.
 * Provides functionality for user registration, retrieval, update, and authentication.
 */

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    /**
     * Constructs a UserServiceImpl with the given UserDao dependency.
     *
     * @param userDao the DAO used for user persistence operations
     */
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Hashes a plain text password using SHA-256 algorithm.
     *
     * @param password the plain text password
     * @return the hashed password in hexadecimal format
     * @throws PasswordHashingException if hashing algorithm is unavailable
     */
    private String hashPassword(String password) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes =
                    messageDigest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashedBytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new PasswordHashingException("System failure: Password hashing failed");
        }
    }

    /**
     * Registers a new user in the system.
     *
     * @param user the user object containing user details
     * @throws UserAlreadyExistsException if a user with the given email already exists
     */
    @Override
    public void registerUser(User user) {
        if (userDao.findByEmail(user.getEmail()) != null) {
            throw new UserAlreadyExistsException("User with email already exists: " + user.getEmail());
        }

        user.setPassword(hashPassword(user.getPassword()));
        userDao.save(user);
    }

    /**
     * Retrieves all users from the database.
     *
     * @return list of all users
     */
    public List<User> getAllUser() {
        return userDao.findAllUser();
    }

    /**
     * Retrieves a user by their email.
     *
     * @param email the email of the user
     * @return the user associated with the given email
     * @throws UserNotFoundException if no user is found with the given email
     */
    @Override
    public User getUserByEmail(String email) {
        User user = userDao.findByEmail(email);

        if (user == null) {
            throw new UserNotFoundException("User not found with email: " + email);
        }

        return user;
    }

    /**
     * Retrieves a user by their unique ID.
     *
     * @param userId the ID of the user
     * @return the user object corresponding to the given ID
     */
    @Override
    public User getUserById(int userId) {
        return userDao.findById(userId);
    }

    /**
     * Updates the user's name based on email and password verification.
     *
     * @param name     the new name to update
     * @param email    the email of the user
     * @param password the current password of the user
     * @return number of rows affected (update status)
     */
    @Override
    public int updateUserName(String name, String email, String password) {
        return userDao.updateUserName(name, email, hashPassword(password));
    }

    /**
     * Authenticates a user based on email and password.
     *
     * @param email    the user's email
     * @param password the plain text password
     * @param role     the role of the user (currently unused)
     * @return true if authentication is successful
     * @throws UserNotFoundException    if the user does not exist
     * @throws InvalidPasswordException if the password is incorrect
     */
    @Override
    public boolean login(String email, String password, String role) {

        User user = userDao.findByEmail(email);

        if (user == null) {
            throw new UserNotFoundException(email);
        }

        String hashedInput = hashPassword(password);

        if (!hashedInput.equals(user.getPassword())) {
            throw new InvalidPasswordException("Invalid password");
        }

        return true;
    }
}