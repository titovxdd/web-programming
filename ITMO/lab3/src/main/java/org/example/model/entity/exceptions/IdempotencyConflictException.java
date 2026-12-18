package org.example.model.entity.exceptions;

import org.example.model.entity.IdempotencyRecord;

public class IdempotencyConflictException extends RuntimeException{

    public IdempotencyConflictException(String message){
        super(message);
    }
}
