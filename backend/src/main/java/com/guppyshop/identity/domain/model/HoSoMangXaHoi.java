package com.guppyshop.identity.domain.model;

/**
 * Thông tin nhà cung cấp trả về sau khi đã kiểm tra token.
 * maNgoai là id cố định của người dùng phía Google/Facebook, không đổi khi họ đổi email.
 */
public record HoSoMangXaHoi(NhaCungCapMangXaHoi nhaCungCap, String maNgoai, String email, String hoTen) {
}
