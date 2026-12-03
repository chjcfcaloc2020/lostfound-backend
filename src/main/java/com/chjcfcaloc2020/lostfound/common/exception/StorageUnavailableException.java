package com.chjcfcaloc2020.lostfound.common.exception;

public class StorageUnavailableException extends RuntimeException {
    public StorageUnavailableException(Throwable cause) {
        super("Dịch vụ lưu trữ tạm thời không khả dụng", cause);
    }
}
