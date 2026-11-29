// src/com/emojipet/model/NotEnoughCoinsException.java
package com.emojipet.model;

public class NotEnoughCoinsException extends Exception {
    public NotEnoughCoinsException(String message) {
        super(message);
    }
}