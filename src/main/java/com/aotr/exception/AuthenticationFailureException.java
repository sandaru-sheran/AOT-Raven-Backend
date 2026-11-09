package com.aotr.exception;

public class AuthenticationFailureException extends RuntimeException {

    public AuthenticationFailureException() {
        super("Login incorrect");
    }
}
