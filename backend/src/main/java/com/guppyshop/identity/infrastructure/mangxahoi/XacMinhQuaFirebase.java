package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.domain.model.CauHinhFirebase;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import com.guppyshop.identity.infrastructure.mangxahoi.DocHoSoNhaCungCap.HoSoTuNhaCungCap;
import java.util.Optional;

/**
 * Đăng nhập qua Firebase Authentication: frontend mở cửa sổ đăng nhập của Firebase rồi gửi ID token Firebase lên,
 * ở đây kiểm tra token và lấy id của khách phía nhà cung cấp.
 * TEMPLATE METHOD: các bước chung nằm trong xacMinh, mỗi nhà cung cấp chỉ quyết định tin email đến mức nào.
 */
abstract class XacMinhQuaFirebase implements XacMinhMangXaHoi {

    private final NhaCungCapMangXaHoi nhaCungCap;
    private final String maTrongFirebase;
    private final String tenHienThi;
    private final ThietLapFirebase thietLap;
    private final KiemTraTokenFirebase kiemTra;
    private final DocHoSoNhaCungCap docHoSo;

    protected XacMinhQuaFirebase(NhaCungCapMangXaHoi nhaCungCap, String maTrongFirebase, String tenHienThi,
                                 ThietLapFirebase thietLap, KiemTraTokenFirebase kiemTra, DocHoSoNhaCungCap docHoSo) {
        this.nhaCungCap = nhaCungCap;
        this.maTrongFirebase = maTrongFirebase;
        this.tenHienThi = tenHienThi;
        this.thietLap = thietLap;
        this.kiemTra = kiemTra;
        this.docHoSo = docHoSo;
    }

    @Override
    public final NhaCungCapMangXaHoi nhaCungCap() {
        return nhaCungCap;
    }

    @Override
    public final Optional<CauHinhFirebase> cauHinhCongKhai() {
        return thietLap.congKhai(nhaCungCap);
    }

    @Override
    public final HoSoMangXaHoi xacMinh(String idToken, String maTruyCap) {
        if (!thietLap.daBat(nhaCungCap)) {
            throw new XacThucThatBaiException("Cửa hàng chưa bật đăng nhập bằng " + tenHienThi);
        }
        TokenFirebase token = kiemTra.kiemTra(idToken);
        // Token đăng nhập bằng Google không được dùng cho ô Facebook và ngược lại
        if (!maTrongFirebase.equals(token.nhaCungCap()) || token.maNgoai() == null) {
            throw new XacThucThatBaiException("Token không phải của đăng nhập bằng " + tenHienThi);
        }
        // Email trong token chỉ dùng khi nhà cung cấp cho phép tin và đã được xác minh
        String email = tinEmailTrongToken() && token.emailDaXacMinh() ? token.email() : null;
        boolean emailDaXacMinh = email != null;
        String hoTen = token.hoTen();
        // ID token không có email dùng được (Firebase để "nhiều tài khoản cho mỗi nhà cung cấp", hoặc nhà cung cấp
        // không cho tin email trong token): hỏi thẳng nhà cung cấp bằng access token
        if ((email == null || hoTen == null) && maTruyCap != null && !maTruyCap.isBlank()) {
            Optional<HoSoTuNhaCungCap> them = docHoSo.doc(maTruyCap);
            if (them.isPresent()) {
                if (!token.maNgoai().equals(them.get().maNgoai())) {
                    throw new XacThucThatBaiException("Mã truy cập " + tenHienThi + " không thuộc tài khoản vừa đăng nhập");
                }
                if (email == null) {
                    email = them.get().email();
                    emailDaXacMinh = them.get().emailDaXacMinh();
                }
                hoTen = hoTen == null ? them.get().hoTen() : hoTen;
            }
        }
        return new HoSoMangXaHoi(nhaCungCap, token.maNgoai(), chonEmail(email, emailDaXacMinh), hoTen);
    }

    /**
     * Email trong ID token là email của tài khoản Firebase, khách tự đổi được qua API của Firebase.
     * Chỉ tin khi có cờ email_verified đáng tin; không thì lấy email từ nhà cung cấp.
     */
    protected abstract boolean tinEmailTrongToken();

    /**
     * Bước riêng của từng nhà cung cấp: email nào đủ tin để tạo tài khoản hoặc gắn vào tài khoản cùng email.
     * Không ném lỗi: khách đã liên kết vẫn đăng nhập được khi không có email.
     *
     * @return null khi không có email dùng được
     */
    protected abstract String chonEmail(String email, boolean daXacMinh);
}
