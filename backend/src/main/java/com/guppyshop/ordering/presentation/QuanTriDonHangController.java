package com.guppyshop.ordering.presentation;

import com.guppyshop.ordering.application.usecase.XuatDonHangCsvUseCase;
import com.guppyshop.ordering.presentation.request.BoLocDonHangRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Quản trị đơn hàng", description = "Chỉ ADMIN")
@RestController
@RequestMapping("/api/admin/don-hang")
public class QuanTriDonHangController {

    private final XuatDonHangCsvUseCase xuatCsv;

    public QuanTriDonHangController(XuatDonHangCsvUseCase xuatCsv) {
        this.xuatCsv = xuatCsv;
    }

    @Operation(summary = "Xuất đơn ra CSV", description = "Cùng bộ lọc với danh sách đơn, bỏ qua phân trang; tối đa 5000 đơn mỗi lần")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tệp CSV UTF-8")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Quá 5000 đơn hoặc khoảng ngày sai")
    @GetMapping("/xuat-csv")
    public ResponseEntity<byte[]> xuat(@ParameterObject BoLocDonHangRequest boLoc) {
        String tenTep = "don-hang-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(tenTep).build().toString())
                .body(xuatCsv.xuat(boLoc.sangBoLoc()));
    }
}
