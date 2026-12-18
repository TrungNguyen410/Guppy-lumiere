package com.guppyshop.identity.presentation;

import com.guppyshop.common.domain.DiaGioiHanhChinh;
import com.guppyshop.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Địa giới hành chính", description = "Phường, xã theo địa giới mới từ 01/07/2025")
@RestController
@RequestMapping("/api/dia-gioi")
public class DiaGioiController {

    @Operation(summary = "Phường, xã của 3 thành phố giao cá", description = "Khóa là tên thành phố, giá trị là tên phường/xã. Địa chỉ mới không còn cấp quận/huyện")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @SecurityRequirements
    @GetMapping("/phuong-xa")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> phuongXa() {
        // Danh mục chỉ đổi khi có nghị quyết mới, cho trình duyệt giữ một ngày
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .body(ApiResponse.ok(DiaGioiHanhChinh.tatCa()));
    }
}
