package com.daka.rocher.exception;

public class AccountInactiveOrDeleted extends RuntimeException{
    public AccountInactiveOrDeleted(String message) {
        super(message);
    }
}
