package com.guppyshop.identity.domain.model;

/**
 * Cấu hình web của Firebase mà frontend cần để mở cửa sổ đăng nhập Google/Facebook.
 * Cả ba đều là giá trị công khai (vốn nằm trong mã trang web), không phải bí mật.
 */
public record CauHinhFirebase(String apiKey, String authDomain, String projectId) {
}
