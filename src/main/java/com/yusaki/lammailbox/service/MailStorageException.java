package com.yusaki.lammailbox.service;

/**
 * The mail could not be stored; nothing was saved and the sender still holds the draft.
 */
public class MailStorageException extends RuntimeException {
    public MailStorageException(String message) {
        super(message);
    }
}
