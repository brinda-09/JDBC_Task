package com.parking.util;

public class ValidationException extends Exception{
    private String message;
    public ValidationException(String message) {
    	this.message=message;
    }
    public String toString() {
    	return "Validation error" +message;
    }
}
