package com.guppyshop.identity.domain.model;

/**
 * Thông tin nhà cung cấp trả về sau khi đã kiểm tra token.
 * maNgoai là id cố định của người dùng phía Google/Facebook, không đổi khi họ đổi email.
 * email null khi nhà cung cấp không chia sẻ email (ví dụ tài khoản Facebook đăng ký bằng số điện thoại):
 * vẫn đăng nhập được vào tài khoản đã liên kết từ trước, nhưng không tạo hoặc gắn tài khoản mới được.
 */
public record HoSoMangXaHoi(NhaCungCapMangXaHoi nhaCungCap, String maNgoai, String email, String hoTen) {
}
