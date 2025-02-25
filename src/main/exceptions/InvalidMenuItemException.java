package main.exceptions;

public class InvalidMenuItemException extends RuntimeException {
    
    //constructor with error message
    public InvalidMenuItemException(String message) {
        super(message);
        }
}
