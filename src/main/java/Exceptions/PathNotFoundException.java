package Exceptions;

public class PathNotFoundException extends RuntimeException{
    public PathNotFoundException(String message) {
        super(message);
    }
}
