package com.guppyshop.identity.infrastructure.mangxahoi;

/**
 * Phần cần dùng của một ID token Firebase đã kiểm tra chữ ký.
 *
 * @param nhaCungCap cách khách đã đăng nhập, ví dụ "google.com", "facebook.com" (claim firebase.sign_in_provider)
 * @param maNgoai    id của khách phía nhà cung cấp đó (firebase.identities), giống id Google/Facebook tự cấp
 */
record TokenFirebase(String nhaCungCap, String maNgoai, String email, boolean emailDaXacMinh, String hoTen) {
}
