package main.exceptions;

public class InvalidOrderException extends Exception {
    
    //constructor with error message
    public InvalidOrderException(String message) {
        super(message);
    }
}
