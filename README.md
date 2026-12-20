# BankQRWidget

Ứng dụng Android (`com.toanbb.bankqrwidget`) tạo widget mã QR ngân hàng (`1×1`, `1×2`, `1×4`, `2×2`) trên màn hình chính.

## Tính năng chính
- **4 kích thước widget:** `1×1`, `1×2`, `1×4` (hỗ trợ xếp ngang/dọc) và `2×2`.
- **3 cách thêm tài khoản QR:**
  - Nhập tay **STK + Ngân hàng** (tự sinh mã **VietQR / EMVCo NAPAS 24/7** offline 100%).
  - **Quét QR bằng Camera** (CameraX + ZXing offline).
  - **Nhập ảnh có QR** từ thư viện (tự trích mã QR hoặc lưu trực tiếp ảnh QR).
- **Preload sẵn 78 logo ngân hàng Việt Nam** trong `assets/bank_logos/`.
- **Tùy chỉnh toàn diện:** tên widget, tiêu đề, màu sắc, độ đậm nền, bo góc, tên hiển thị riêng cho từng tài khoản trong widget.
- **Cập nhật ứng dụng:** Google Play In-App Updates + tự động kiểm tra/tải APK từ GitHub Releases (`bankqrwidget-vX.Y.Z.apk`).

## Kiểm thử & Coverage
```bash
./gradlew testDebugUnitTest jacocoTestReport jacocoTestCoverageVerification assembleDebug
```
