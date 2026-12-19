package com.guppyshop.identity.application.dto;

import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.VaiTro;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Dữ liệu vào và ra của đăng ký, đăng nhập. */
public final class XacThucDtos {

    private XacThucDtos() {
    }

    public record DangKyCommand(String hoTen, String email, String soDienThoai, String matKhau) {
    }

    public record DangNhapCommand(String tenDangNhap, String matKhau) {
    }

    /** maTruyCap: access token của Google/Facebook Firebase trả kèm, có thể null. */
    public record DangNhapMangXaHoiCommand(NhaCungCapMangXaHoi nhaCungCap, String token, String maTruyCap) {
    }

    @Schema(description = "Cấu hình để hiện nút Google/Facebook; firebase null là cửa hàng chưa bật")
    public record CauHinhMangXaHoiDto(
            CauHinhFirebaseDto firebase,
            @Schema(description = "Nhà cung cấp đã bật, theo thứ tự hiện nút") List<NhaCungCapMangXaHoi> nhaCungCap) {
    }

    @Schema(description = "Cấu hình web của Firebase, đều là giá trị công khai")
    public record CauHinhFirebaseDto(String apiKey, String authDomain, String projectId) {
    }

    @Schema(description = "Phiên đăng nhập")
    public record PhienDangNhapDto(
            @Schema(description = "JWT dùng cho header Authorization") String token,
            String hoTen,
            String email,
            VaiTro vaiTro) {
    }
}
