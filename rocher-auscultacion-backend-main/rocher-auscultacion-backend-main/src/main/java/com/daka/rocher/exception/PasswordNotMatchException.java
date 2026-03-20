package com.daka.rocher.exception;

public class PasswordNotMatchException extends IllegalArgumentException {
    public PasswordNotMatchException(String s) {
        super(s);
    }
}
