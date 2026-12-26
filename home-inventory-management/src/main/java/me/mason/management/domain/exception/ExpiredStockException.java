package me.mason.management.domain.exception;

public class ExpiredStockException extends RuntimeException {
    public ExpiredStockException() {
        super("유통기한이 지난 재고는 사용할 수 없습니다");
    }
}
