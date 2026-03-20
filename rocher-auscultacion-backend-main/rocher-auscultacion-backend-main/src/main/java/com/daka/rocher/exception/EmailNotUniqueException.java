package com.daka.rocher.exception;

public class EmailNotUniqueException extends IllegalArgumentException{
    public EmailNotUniqueException(String s) {
        super(s);
    }
}
