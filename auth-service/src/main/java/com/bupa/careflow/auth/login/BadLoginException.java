package com.bupa.careflow.auth.login;

/** One message for a wrong email and a wrong password, so nobody can find out which emails exist. */
public class BadLoginException extends RuntimeException {

    public BadLoginException() {
        super("Wrong email or password");
    }
}
