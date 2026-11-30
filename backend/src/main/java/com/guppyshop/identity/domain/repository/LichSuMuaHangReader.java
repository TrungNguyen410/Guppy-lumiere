package com.guppyshop.identity.domain.repository;

import com.guppyshop.identity.domain.model.ThongKeMuaHang;
import java.util.Collection;
import java.util.Map;

/** Identity chỉ đọc số liệu đơn để hiển thị cho admin; đơn hàng thuộc về module ordering. */
public interface LichSuMuaHangReader {

    /** Khách chưa có đơn nào sẽ không có trong kết quả. */
    Map<Long, ThongKeMuaHang> thongKe(Collection<Long> khachHangIds);
}
