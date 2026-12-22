# Lịch Âm Việt (Android)

Ứng dụng Android native (Kotlin + Jetpack Compose + Material 3) hỗ trợ xem lịch âm/dương Việt Nam (múi giờ GMT+7), xem ngày tốt/xấu, nhắc sự kiện cá nhân và **2 widget màn hình chính**.

## Tính năng chính

1. **Lịch Ngày (tờ lịch bloc)**
   - Hiển thị Dương lịch cỡ lớn, Âm lịch (có đánh dấu tháng nhuận), Can Chi (ngày / tháng / năm / giờ đầu ngày).
   - Đánh giá **Hoàng Đạo / Hắc Đạo**, chấm điểm tổng hợp (1–5 sao), **12 Trực**, **Nhị thập bát tú (28 sao)**, **24 Tiết khí**, cảnh báo **Tam Nương / Nguyệt Kỵ**.
   - Danh sách **Giờ Hoàng Đạo**, hướng xuất hành (**Hỷ thần**, **Tài thần**), việc **Nên làm / Kiêng kỵ**.
   - Ngày lễ Dương lịch & Âm lịch Việt Nam.

2. **Lịch Tháng**
   - Xem cả ngày Dương & Âm trong từng ô, nổi bật ngày mùng 1 & Rằm.
   - Chấm màu đánh dấu **Hoàng đạo**, **Hắc đạo**, và ngày có **sự kiện cá nhân**.

3. **Sự Kiện & Nhắc Lịch**
   - Thêm/xóa ghi chú theo cả **Âm lịch** và **Dương lịch** (hỗ trợ lặp lại hàng năm cho ngày giỗ, sinh nhật).
   - Tự động gửi thông báo nhắc lúc **07:30 sáng** khi đến ngày sự kiện hoặc ngày lễ.

4. **Widget màn hình chính**
   - **Lịch Âm (Nhỏ 2x2)**: Thứ, ngày dương, ngày âm, Can Chi, Hoàng đạo/Hắc đạo.
   - **Lịch Âm & Giờ Tốt (Vừa 4x2)**: Đầy đủ ngày âm/dương, Can Chi, Trực, Tiết khí, Giờ hoàng đạo, hướng xuất hành/ngày lễ.
   - Tự động cập nhật lúc nửa đêm, khi đổi ngày/giờ/múi giờ, hoặc khi khởi động lại máy.

## Cách build file APK bằng GitHub Actions (không cần cài Android Studio)

1. Tạo một repository mới trên GitHub (ví dụ: `LichAmViet`).
2. Đẩy toàn bộ thư mục này lên branch `main` của repository đó:
   ```powershell
   git init
   git add .
   git commit -m "Initial commit: Lich Am Viet"
   git branch -M main
   git remote add origin https://github.com/<ten-cua-ban>/LichAmViet.git
   git push -u origin main
   ```
3. Mở repository trên GitHub → vào tab **Actions** → chọn workflow **Build Android APK** vừa chạy.
4. Sau khi build xong (khoảng 2–4 phút), tải file **`LichAmViet-debug-apk`** ở mục **Artifacts**, giải nén lấy `app-debug.apk` và cài lên điện thoại Android.

> Ngoài ra, bạn vẫn có thể mở trực tiếp thư mục này bằng **Android Studio** để chạy trên máy ảo hoặc build bản release ký keystore.
