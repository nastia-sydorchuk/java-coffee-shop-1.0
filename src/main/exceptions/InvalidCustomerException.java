package main.exceptions;

public class InvalidCustomerException extends IllegalArgumentException {
    
    //constructor with error message
    public InvalidCustomerException(String message) {
        super(message);
    }
}
