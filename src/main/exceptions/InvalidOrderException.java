package main.exceptions;

public class InvalidOrderException extends IllegalArgumentException {
    
    //constructor with error message
    public InvalidOrderException(String message) {
        super(message);
    }
}
