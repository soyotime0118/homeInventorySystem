package me.mason.management.domain.exception;

public class InvalidExpiryDateException extends RuntimeException {
    public InvalidExpiryDateException() {
        super("유통기한은 오늘 이후여야 합니다");
    }
}
