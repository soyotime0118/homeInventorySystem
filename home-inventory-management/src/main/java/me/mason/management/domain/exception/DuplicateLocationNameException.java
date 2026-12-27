package me.mason.management.domain.exception;

public class DuplicateLocationNameException extends RuntimeException {
    public DuplicateLocationNameException(String name) {
        super("이미 존재하는 위치 이름입니다. : " + name);
    }
}
