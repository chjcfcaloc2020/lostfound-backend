package com.chjcfcaloc2020.lostfound.post.dto;

import com.chjcfcaloc2020.lostfound.post.entity.ItemCategory;
import com.chjcfcaloc2020.lostfound.post.entity.PostType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record CreatePostRequest(

        @NotNull(message = "Loại tin không được để trống")
        PostType type,

        @NotNull(message = "Nhóm đồ vật không được để trống")
        ItemCategory category,

        @NotBlank(message = "Tiêu đề không được để trống")
        @Size(max = 150, message = "Tiêu đề tối đa 150 ký tự")
        String title,

        @NotBlank(message = "Mô tả không được để trống")
        @Size(min = 10, max = 5000, message = "Mô tả phải từ 10 đến 5000 ký tự")
        String description,

        @Size(max = 50, message = "Màu sắc tối đa 50 ký tự")
        String color,

        @Size(max = 100, message = "Thương hiệu tối đa 100 ký tự")
        String brand,

        @NotBlank(message = "Địa điểm không được để trống")
        @Size(max = 255, message = "Địa điểm tối đa 255 ký tự")
        String locationText,

        @DecimalMin(value = "-90.0", message = "Vĩ độ phải từ -90 đến 90")
        @DecimalMax(value = "90.0", message = "Vĩ độ phải từ -90 đến 90")
        @Digits(integer = 2, fraction = 7, message = "Vĩ độ tối đa 7 chữ số thập phân")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Kinh độ phải từ -180 đến 180")
        @DecimalMax(value = "180.0", message = "Kinh độ phải từ -180 đến 180")
        @Digits(integer = 3, fraction = 7, message = "Kinh độ tối đa 7 chữ số thập phân")
        BigDecimal longitude,

        @NotNull(message = "Thời điểm mất/tìm thấy không được để trống")
        @PastOrPresent(message = "Thời điểm mất/tìm thấy không được ở tương lai")
        Instant eventTime,

        @Future(message = "Thời gian hết hạn phải ở tương lai")
        Instant expiresAt,

        @Size(max = 10, message = "Tối đa 10 chi tiết xác minh")
        Map<@NotBlank @Size(max = 50) String,
                @NotBlank @Size(max = 500) String> hiddenDetails
) {

    @JsonIgnore
    @AssertTrue(message = "Vĩ độ và kinh độ phải được cung cấp cùng nhau")
    public boolean isCoordinatesValid() {
        return (latitude == null) == (longitude == null);
    }

    @JsonIgnore
    @AssertTrue(message = "Thời gian hết hạn phải sau thời điểm mất/tìm thấy")
    public boolean isExpirationValid() {
        return expiresAt == null || eventTime == null || expiresAt.isAfter(eventTime);
    }
}