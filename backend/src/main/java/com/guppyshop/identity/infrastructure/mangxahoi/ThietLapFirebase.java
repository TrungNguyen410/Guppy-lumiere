package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.identity.domain.model.CauHinhFirebase;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Cấu hình Firebase Authentication đọc từ biến môi trường. Thiếu project id hoặc API key thì coi như tắt:
 * nút Google/Facebook ở trang đăng nhập hiện "chưa cấu hình".
 */
@Component
class ThietLapFirebase {

    private final String projectId;
    private final String apiKey;
    private final String authDomain;
    private final Set<NhaCungCapMangXaHoi> daBat;

    ThietLapFirebase(@Value("${app.firebase.project-id:}") String projectId,
                     @Value("${app.firebase.api-key:}") String apiKey,
                     @Value("${app.firebase.auth-domain:}") String authDomain,
                     @Value("${app.firebase.nha-cung-cap:GOOGLE}") String nhaCungCap) {
        this.projectId = gon(projectId);
        this.apiKey = gon(apiKey);
        String mien = gon(authDomain);
        this.authDomain = mien.isEmpty() ? this.projectId + ".firebaseapp.com" : mien;
        this.daBat = docNhaCungCap(nhaCungCap);
    }

    boolean daBat(NhaCungCapMangXaHoi nhaCungCap) {
        return !projectId.isEmpty() && !apiKey.isEmpty() && daBat.contains(nhaCungCap);
    }

    Optional<CauHinhFirebase> congKhai(NhaCungCapMangXaHoi nhaCungCap) {
        return daBat(nhaCungCap) ? Optional.of(new CauHinhFirebase(apiKey, authDomain, projectId)) : Optional.empty();
    }

    String projectId() {
        return projectId;
    }

    /** "GOOGLE,FACEBOOK": nhà cung cấp đã bật trong Firebase Console. Gõ sai thì dừng ngay lúc khởi động. */
    private static Set<NhaCungCapMangXaHoi> docNhaCungCap(String danhSach) {
        Set<NhaCungCapMangXaHoi> ketQua = EnumSet.noneOf(NhaCungCapMangXaHoi.class);
        for (String ten : gon(danhSach).split(",")) {
            if (ten.isBlank()) {
                continue;
            }
            try {
                ketQua.add(NhaCungCapMangXaHoi.valueOf(ten.strip().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException("FIREBASE_NHA_CUNG_CAP chỉ nhận GOOGLE, FACEBOOK; gặp: " + ten.strip());
            }
        }
        return ketQua;
    }

    private static String gon(String giaTri) {
        return giaTri == null ? "" : giaTri.strip();
    }
}
