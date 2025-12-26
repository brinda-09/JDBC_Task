package com.parking.util;

public class ActivePermitOrFineExistsException extends Exception{
	private String message;
    public ActivePermitOrFineExistsException(String message) {
    	this.message=message;
    }
    public String toString() {
    	return "ActivePermitOrFineExists error" +message;
    }
}
