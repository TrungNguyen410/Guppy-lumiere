package com.guppyshop.identity.infrastructure.mangxahoi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.infrastructure.mangxahoi.DocHoSoNhaCungCap.HoSoTuNhaCungCap;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

/** Ký token bằng cặp khóa RSA tự tạo, đóng vai khóa Google đang công bố với kid "k1". */
class XacMinhQuaFirebaseTest {

    private static final String PROJECT = "guppy-test";
    private static final KeyPair KHOA_GOOGLE = Jwts.SIG.RS256.keyPair().build();
    private static final KeyPair KHOA_LA = Jwts.SIG.RS256.keyPair().build();

    private final ThietLapFirebase thietLap = new ThietLapFirebase(PROJECT, "api-key", "", "GOOGLE,FACEBOOK");
    private final KiemTraTokenFirebase kiemTra = new KiemTraTokenFirebase(thietLap,
            kid -> "k1".equals(kid) ? Optional.of(KHOA_GOOGLE.getPublic()) : Optional.empty());
    /** Đóng vai Graph API / userinfo: trả hồ sơ đặt sẵn theo mã truy cập. */
    private final Map<String, HoSoTuNhaCungCap> hoSoNgoai = new HashMap<>();
    private final DocHoSoNhaCungCap docHoSo = ma -> Optional.ofNullable(hoSoNgoai.get(ma));
    private final XacMinhGoogle google = new XacMinhGoogle(thietLap, kiemTra, docHoSo);
    private final XacMinhFacebook facebook = new XacMinhFacebook(thietLap, kiemTra, docHoSo);

    @Test
    void tokenGoogleHopLeTraVeIdGoogleVaEmail() {
        HoSoMangXaHoi hoSo = google.xacMinh(token().compact(), null);

        assertThat(hoSo.nhaCungCap()).isEqualTo(NhaCungCapMangXaHoi.GOOGLE);
        assertThat(hoSo.maNgoai()).isEqualTo("google-sub-1");
        assertThat(hoSo.email()).isEqualTo("khach@gmail.com");
        assertThat(hoSo.hoTen()).isEqualTo("Nguyễn Khách");
    }

    @Test
    void cauHinhCongKhaiDungAuthDomainMacDinh() {
        assertThat(google.cauHinhCongKhai()).hasValueSatisfying(c -> {
            assertThat(c.projectId()).isEqualTo(PROJECT);
            assertThat(c.authDomain()).isEqualTo(PROJECT + ".firebaseapp.com");
        });
    }

    @Test
    void tokenCuaProjectKhacThiTuChoi() {
        String sai = token().audience().single("project-khac").compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void noiCapSaiThiTuChoi() {
        String sai = token().issuer("https://accounts.google.com").compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void tokenHetHanThiTuChoi() {
        Instant cu = Instant.now().minus(Duration.ofHours(3));
        String sai = token().issuedAt(Date.from(cu)).expiration(Date.from(cu.plus(Duration.ofHours(1)))).compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void kyBangKhoaKhacDuCungKidThiTuChoi() {
        String sai = token().signWith(KHOA_LA.getPrivate(), Jwts.SIG.RS256).compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void kidKhongThuocFirebaseThiTuChoi() {
        String sai = token().header().keyId("k-la").and().compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void tokenTuKyHs256ThiTuChoi() {
        var khoaChung = new SecretKeySpec("bi-mat-dai-it-nhat-32-byte-cho-hs256!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        String sai = token().signWith(khoaChung, Jwts.SIG.HS256).compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void thoiDiemDangNhapOTuongLaiThiTuChoi() {
        String sai = token().claim("auth_time", Instant.now().plus(Duration.ofHours(1)).getEpochSecond()).compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void tokenGoogleKhongDungDuocChoFacebook() {
        assertThatThrownBy(() -> facebook.xacMinh(token().compact(), null))
                .isInstanceOf(XacThucThatBaiException.class)
                .hasMessageContaining("Facebook");
    }

    @Test
    void tokenKyRs512DuDungKhoaVaKidThiTuChoi() {
        String sai = token().signWith(KHOA_GOOGLE.getPrivate(), Jwts.SIG.RS512).compact();

        assertThatThrownBy(() -> google.xacMinh(sai, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void tokenKhongCoKidThiTuChoiDuNguonKhoaNaoCungTraKhoa() {
        var nhanMoiKid = new XacMinhGoogle(thietLap,
                new KiemTraTokenFirebase(thietLap, kid -> Optional.of(KHOA_GOOGLE.getPublic())), docHoSo);
        String khongKid = token().header().keyId(null).and().compact();

        assertThatThrownBy(() -> nhanMoiKid.xacMinh(khongKid, null)).isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void emailGoogleChuaXacMinhThiKhongDungNhungVanXacMinhDuoc() {
        String chuaXacMinh = token().claim("email_verified", false).compact();

        HoSoMangXaHoi hoSo = google.xacMinh(chuaXacMinh, null);

        assertThat(hoSo.maNgoai()).isEqualTo("google-sub-1");
        assertThat(hoSo.email()).isNull();
    }

    @Test
    void emailGoogleChuaXacMinhThiHoiUserInfo() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("google-sub-1", "that@gmail.com", true, "Nguyễn Khách"));
        String chuaXacMinh = token().claim("email_verified", false).claim("email", "gia@gmail.com").compact();

        assertThat(google.xacMinh(chuaXacMinh, "ma-dung").email()).isEqualTo("that@gmail.com");
    }

    @Test
    void facebookBoQuaEmailTrongTokenViKhachTuDoiDuoc() {
        // Kẻ gian đổi email tài khoản Firebase của mình thành email nạn nhân: token mang email đó
        String tokenFacebook = token("facebook.com", "fb-123").claim("email", "nan-nhan@gmail.com")
                .claim("email_verified", false).compact();

        HoSoMangXaHoi hoSo = facebook.xacMinh(tokenFacebook, null);

        assertThat(hoSo.nhaCungCap()).isEqualTo(NhaCungCapMangXaHoi.FACEBOOK);
        assertThat(hoSo.maNgoai()).isEqualTo("fb-123");
        assertThat(hoSo.email()).isNull();
    }

    @Test
    void facebookChiDungEmailTuGraphApi() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("fb-123", "that@gmail.com", false, "Khách Facebook"));
        String tokenFacebook = token("facebook.com", "fb-123").claim("email", "nan-nhan@gmail.com").compact();

        assertThat(facebook.xacMinh(tokenFacebook, "ma-dung").email()).isEqualTo("that@gmail.com");
    }

    @Test
    void tokenFacebookKhongCoEmailThiHoiGraphApi() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("fb-123", "khach@gmail.com", false, "Khách Facebook"));

        HoSoMangXaHoi hoSo = facebook.xacMinh(khongEmail("facebook.com", "fb-123"), "ma-dung");

        assertThat(hoSo.email()).isEqualTo("khach@gmail.com");
        assertThat(hoSo.hoTen()).isEqualTo("Khách Facebook");
    }

    @Test
    void maTruyCapCuaNguoiKhacThiTuChoi() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("fb-nguoi-khac", "nan-nhan@gmail.com", false, "Người khác"));

        assertThatThrownBy(() -> facebook.xacMinh(khongEmail("facebook.com", "fb-123"), "ma-dung"))
                .isInstanceOf(XacThucThatBaiException.class);
    }

    @Test
    void facebookKhongChiaSeEmailThiHoSoKhongCoEmail() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("fb-123", null, false, "Khách SĐT"));

        HoSoMangXaHoi hoSo = facebook.xacMinh(khongEmail("facebook.com", "fb-123"), "ma-dung");

        assertThat(hoSo.email()).isNull();
        assertThat(hoSo.maNgoai()).isEqualTo("fb-123");
    }

    @Test
    void khongGuiMaTruyCapThiHoSoKhongCoEmail() {
        assertThat(facebook.xacMinh(khongEmail("facebook.com", "fb-123"), null).email()).isNull();
    }

    @Test
    void tokenGoogleKhongCoEmailThiHoiUserInfoVaChiNhanEmailDaXacMinh() {
        hoSoNgoai.put("ma-dung", new HoSoTuNhaCungCap("google-sub-1", "khach@gmail.com", true, "Nguyễn Khách"));
        hoSoNgoai.put("ma-chua-xac-minh", new HoSoTuNhaCungCap("google-sub-1", "khach@gmail.com", false, "Nguyễn Khách"));

        assertThat(google.xacMinh(khongEmail("google.com", "google-sub-1"), "ma-dung").email()).isEqualTo("khach@gmail.com");
        assertThat(google.xacMinh(khongEmail("google.com", "google-sub-1"), "ma-chua-xac-minh").email()).isNull();
    }

    @Test
    void nhaCungCapChuaBatThiTuChoiVaKhongCoCauHinh() {
        ThietLapFirebase chiGoogle = new ThietLapFirebase(PROJECT, "api-key", "", "GOOGLE");
        XacMinhFacebook facebookTat = new XacMinhFacebook(chiGoogle, new KiemTraTokenFirebase(chiGoogle, kid -> Optional.empty()), docHoSo);

        assertThat(facebookTat.cauHinhCongKhai()).isEmpty();
        assertThatThrownBy(() -> facebookTat.xacMinh(token("facebook.com", "fb-123").compact(), null))
                .isInstanceOf(XacThucThatBaiException.class)
                .hasMessageContaining("chưa bật");
    }

    @Test
    void thieuApiKeyThiCoiNhuTat() {
        ThietLapFirebase thieu = new ThietLapFirebase(PROJECT, " ", "", "GOOGLE");

        assertThat(thieu.daBat(NhaCungCapMangXaHoi.GOOGLE)).isFalse();
    }

    @Test
    void goSaiTenNhaCungCapThiDungLucKhoiDong() {
        assertThatThrownBy(() -> new ThietLapFirebase(PROJECT, "api-key", "", "GOOGLE,ZALO"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ZALO");
    }

    /** ID token như khi Firebase bật "nhiều tài khoản cho mỗi nhà cung cấp": không có email, tên. */
    private String khongEmail(String nhaCungCap, String maNgoai) {
        Map<String, Object> claims = new HashMap<>(claimsMau(nhaCungCap, maNgoai));
        claims.remove("email");
        claims.remove("email_verified");
        claims.remove("name");
        return coBan().claims(claims).compact();
    }

    private JwtBuilder token() {
        return token("google.com", "google-sub-1");
    }

    private JwtBuilder token(String nhaCungCap, String maNgoai) {
        return coBan().claims(claimsMau(nhaCungCap, maNgoai));
    }

    private JwtBuilder coBan() {
        Instant bayGio = Instant.now();
        return Jwts.builder()
                .header().keyId("k1").and()
                .issuer("https://securetoken.google.com/" + PROJECT)
                .audience().single(PROJECT)
                .subject("firebase-uid-1")
                .issuedAt(Date.from(bayGio))
                .expiration(Date.from(bayGio.plus(Duration.ofHours(1))))
                .signWith(KHOA_GOOGLE.getPrivate(), Jwts.SIG.RS256);
    }

    private static Map<String, Object> claimsMau(String nhaCungCap, String maNgoai) {
        return Map.of(
                "auth_time", Instant.now().minusSeconds(5).getEpochSecond(),
                "email", "khach@gmail.com",
                "email_verified", true,
                "name", "Nguyễn Khách",
                "firebase", Map.of(
                        "sign_in_provider", nhaCungCap,
                        "identities", Map.of(nhaCungCap, List.of(maNgoai), "email", List.of("khach@gmail.com"))));
    }
}
