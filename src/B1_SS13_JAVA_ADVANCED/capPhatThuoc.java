package B1_SS13_JAVA_ADVANCED;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public void capPhatThuoc(int medicineId, int patientId) {
    Connection conn = null;
    PreparedStatement ps1 = null;
    PreparedStatement ps2 = null;

    try {
        // Mở kết nối từ util.DataConnect của bạn
        conn = util.DataConnect.openConnection();

        // 1. TẮT AUTO-COMMIT: Bắt đầu một Transaction thủ công
        conn.setAutoCommit(false);

        // Thao tác 1: Trừ số lượng thuốc trong kho
        String sqlUpdateInventory = "UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ?";
        ps1 = conn.prepareStatement(sqlUpdateInventory);
        ps1.setInt(1, medicineId);
        ps1.executeUpdate();

        // GIẢ LẬP SỰ CỐ: Chia cho 0 gây lỗi Runtime
        int x = 10 / 0;

        // Thao tác 2: Ghi vào lịch sử bệnh án (Chỉ chạy nếu không có lỗi ở trên)
        String sqlInsertHistory = "INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES (?, ?, NOW())";
        ps2 = conn.prepareStatement(sqlInsertHistory);
        ps2.setInt(1, patientId);
        ps2.setInt(2, medicineId);
        ps2.executeUpdate();

        // 2. COMMIT: Nếu mọi thứ suôn sẻ, xác nhận lưu tất cả thay đổi
        conn.commit();
        System.out.println("Cấp phát thuốc thành công và đã lưu lịch sử!");

    } catch (Exception e) {
        // 3. ROLLBACK: Nếu có bất kỳ lỗi nào, hoàn tác toàn bộ các lệnh SQL đã chạy
        if (conn != null) {
            try {
                conn.rollback();
                System.err.println("Giao dịch thất bại. Đã khôi phục (Rollback) dữ liệu kho!");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        System.out.println("Lỗi hệ thống: " + e.getMessage());
    } finally {
        // Giải phóng tài nguyên
        try {
            if (ps1 != null) ps1.close();
            if (ps2 != null) ps2.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
