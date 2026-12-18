package org.example.model.entity.exceptions;

public class ValidationException extends RuntimeException{
    private Field field;

    public ValidationException(Field field, String message){
        this.field = field;
        super(message);
    }

    public enum Field{
        X,Y,R
    }
}