# ShiftAI - Ứng Dụng Lập Lịch Ca Làm Việc Tự Động

Ứng dụng kết hợp Java Swing (Giao diện) và Python (Thuật toán Di truyền - Genetic Algorithm) để tối ưu hóa việc phân ca làm việc cho nhân viên.

## Yêu cầu hệ thống

- Java 17+ (Quản lý bằng Maven)
- Python 3.x
- SQL Server

## Hướng dẫn cài đặt & Khởi chạy

1. **Thiết lập Database:** Chạy 2 file script trong SQL Server theo thứ tự:
   - `sql/create_table.sql`
   - `sql/insert_data.sql`

2. **Cấu hình kết nối:**
   Mở file `src/main/java/bt/btl_ttnt_maven/ShiftSchedulerBackend.java`, tìm class `DBConfig` và cập nhật thông tin tài khoản/mật khẩu SQL Server của bạn.

3. **Chạy ứng dụng:**
   - Mở project `ShiftAI` bằng IDE hỗ trợ Maven (IntelliJ, Eclipse, NetBeans,...).
   - Cài đặt các dependencies (Maven tự động tải GSON và mssql-jdbc).
   - Chạy hàm `main` trong file `ShiftSchedulerUI.java`.
