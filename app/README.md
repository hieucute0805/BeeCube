# Beecube Remote - Android

Ứng dụng Android native (Kotlin + XML), dùng mã lệnh NEC lấy từ file CSV đã gửi.

## Mở project
1. Giải nén `BeecubeRemoteAndroid.zip`.
2. Mở Android Studio.
3. Chọn **Open** và chọn thư mục `BeecubeRemoteAndroid`.
4. Chờ Gradle Sync.
5. Kết nối điện thoại Android, bật USB debugging và nhấn Run.

## Thiết bị
- Android 6.0 trở lên (minSdk 23).
- Điện thoại phải có IR blaster để phát trực tiếp.
- App kiểm tra `ConsumerIrManager.hasIrEmitter()` trước khi gửi.
- Tần số phát đặt ở 38 kHz; giao thức NEC.

## Mã từ CSV
| Chức năng | Mã |
|---|---|
| Cài đặt | `807F30CF` |
| Tắt nguồn | `807F00FF` |
| Zoom - | `807F807F` |
| Lên | `807FA05F` |
| Zoom + | `807F906F` |
| Trái | `807F40BF` |
| OK | `807F609F` |
| Phải | `807F50AF` |
| Lệnh khác (`-`) | `807F02FD` |
| Xuống | `807F20DF` |
| Thoát | `807FC03F` |

CSV còn 3 dòng có `EMPTY_COMMAND_LABEL_FLAG` và không có mã IR; ứng dụng không tạo nút gửi cho các dòng đó.

## Lưu ý quan trọng về IR
CSV xác định protocol NEC và chuỗi mã hex, nhưng không mô tả rõ cách diễn giải thứ tự bit/byte. Code hiện phát 32 bit theo thứ tự LSB-first chuẩn NEC. Nếu remote thực tế không phản hồi, cần xác minh cách mã hex được đóng gói bởi phần mềm đã xuất CSV và kiểm tra tần số/định dạng repeat của remote gốc.

`ConsumerIrManager` chỉ hoạt động trên thiết bị Android có phần cứng phát hồng ngoại và firmware hỗ trợ API này. Một số máy có IR blaster nhưng ROM không expose API; khi đó cần bridge/phần cứng IR ngoài và cách kết nối riêng.


## Build APK không cần Android Studio (GitHub Actions)

1. Tạo repository GitHub mới và upload toàn bộ nội dung project này lên repository.
2. Mở tab **Actions** của repository.
3. Chọn workflow **Build Beecube Remote APK**.
4. Nhấn **Run workflow** (hoặc push code lên nhánh `main` để tự build).
5. Khi workflow chạy xong, mở lần chạy thành công ở phần **Artifacts**.
6. Tải artifact `BeecubeRemote-debug-apk.zip`, giải nén để lấy `app-debug.apk`.
7. Chép APK sang điện thoại Android và cài đặt. Có thể cần cho phép cài ứng dụng từ nguồn này.

Đây là APK debug để cài thử, chưa phải bản release đã ký để phát hành rộng rãi.
