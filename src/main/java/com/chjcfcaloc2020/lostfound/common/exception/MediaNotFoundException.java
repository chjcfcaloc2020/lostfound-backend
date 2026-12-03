package com.chjcfcaloc2020.lostfound.common.exception;

public class MediaNotFoundException extends RuntimeException {
    public MediaNotFoundException() {
        super("Không tìm thấy ảnh");
    }
}
