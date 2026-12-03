package com.chjcfcaloc2020.lostfound.common.exception;

public class PostNotFoundException extends RuntimeException {
    public PostNotFoundException() {
        super("Không tìm thấy bài đăng");
    }
}
