package com.cts.demo.exception.user;

public class PasswordHashingException extends RuntimeException{
    public PasswordHashingException(String message) {
        super(message);
    }
}
