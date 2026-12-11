package com.himagar.exception;

/** Thrown when a lot ID is already in storage. */
public class DuplicateLotException extends StorageException {

    public DuplicateLotException(String lotId) {
        super("Lot ID " + lotId + " is already in storage.");
    }
}
