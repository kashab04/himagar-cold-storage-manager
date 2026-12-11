package com.himagar.exception;

/** Thrown when a lot ID is not in storage. */
public class LotNotFoundException extends StorageException {

    public LotNotFoundException(String lotId) {
        super("Lot " + lotId + " was not found.");
    }
}
