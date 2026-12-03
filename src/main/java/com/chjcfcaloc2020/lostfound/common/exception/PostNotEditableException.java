package com.chjcfcaloc2020.lostfound.common.exception;

public class PostNotEditableException extends RuntimeException {
    public PostNotEditableException() {
        super("Không thể cập nhật bài đăng không còn hoạt động");
    }
}
