import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public void thanhToanVienPhi(int patientId, int invoiceId, double amount) {
    Connection conn = null;
    PreparedStatement ps1 = null;
    PreparedStatement ps2 = null;

    try {
        // Mở kết nối (Sử dụng util.DataConnect của bạn)
        conn = util.DataConnect.openConnection();

        // 1. Tắt tự động lưu giao dịch
        conn.setAutoCommit(false);

        // Thao tác 1: Trừ tiền trong ví
        String sqlDeductWallet = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
        ps1 = conn.prepareStatement(sqlDeductWallet);
        ps1.setDouble(1, amount);
        ps1.setInt(2, patientId);
        ps1.executeUpdate(); // Chạy thành công

        // Thao tác 2: Cập nhật trạng thái hóa đơn
        // LỖI LOGIC: Cố tình viết sai tên bảng từ Invoices thành Invoicesss
        String sqlUpdateInvoice = "UPDATE Invoicesss SET status = 'PAID' WHERE invoice_id = ?";
        ps2 = conn.prepareStatement(sqlUpdateInvoice);
        ps2.setInt(1, invoiceId);
        ps2.executeUpdate(); // Sẽ ném ra SQLException tại đây

        // Xác nhận giao dịch thành công
        conn.commit();
        System.out.println("Thanh toán hoàn tất!");

    } catch (SQLException e) {
        // PHẦN SỬA LỖI QUAN TRỌNG NHẤT:
        System.err.println("Lỗi hệ thống: Không thể hoàn tất thanh toán. Chi tiết: " + e.getMessage());

        if (conn != null) {
            try {
                // HÀNH ĐỘNG THIẾT YẾU: Hủy bỏ toàn bộ các thay đổi tạm thời
                System.out.println("Đang thực hiện Rollback dữ liệu...");
                conn.rollback();
                System.out.println("Đã khôi phục trạng thái an toàn cho ví bệnh nhân.");
            } catch (SQLException ex) {
                System.err.println("Lỗi nghiêm trọng: Không thể rollback! " + ex.getMessage());
            }
        }
    } finally {
        // Đóng kết nối để giải phóng tài nguyên
        try {
            if (ps1 != null) ps1.close();
            if (ps2 != null) ps2.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

void main() {
}