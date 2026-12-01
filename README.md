# Travel Planner · Orbit

Ứng dụng lập kế hoạch du lịch offline cho Android và iOS. Giao diện và luồng điều hướng dùng chung với Kotlin Multiplatform, Compose Multiplatform và Navigation 3.

## Mở trên Android

1. Mở thư mục chứa `settings.gradle.kts` bằng Android Studio và để IDE chạy Gradle Sync.
2. Dùng JDK 21 cho Gradle và cài Android SDK 37 nếu IDE yêu cầu. Project cấu hình `minSdk 26` và `targetSdk 37`.
3. Chọn cấu hình `androidApp` rồi chạy trên emulator hoặc điện thoại Android. Để tạo APK bằng terminal trên Windows, chạy `gradlew.bat :androidApp:assembleDebug`.

## Mở trên iOS

1. Trên macOS, cài Xcode, iOS Simulator và JDK 21. Chọn đúng bộ công cụ Xcode bằng `xcode-select` nếu có nhiều bản cài đặt.
2. Mở `iosApp/iosApp.xcodeproj`, chọn scheme **TravelPlanner** và một thiết bị mô phỏng iPhone, rồi chọn **Run**. Mốc triển khai của target là iOS 16. Để chạy trên iPhone thật, chọn Development Team cho target trong Xcode.
3. Xcode gọi Gradle để build và liên kết framework `ComposeApp` từ mã Kotlin dùng chung.

## Cấu trúc

- `composeApp/src/commonMain` chứa điều hướng, giao diện, dữ liệu mẫu và tài nguyên chung.
- `androidApp` chứa điểm khởi chạy Android. `iosApp` chứa điểm khởi chạy SwiftUI, nối với `composeApp/src/iosMain`.
- Màn hình đặt tên theo tính năng, ví dụ `HomeScreen` và `PlaceDetailScreen`. Route mang ID địa điểm để màn chi tiết tra dữ liệu từ danh mục dùng chung.

## Phạm vi mốc 1

Splash, khám phá, tìm/lọc địa điểm, chi tiết và danh sách địa điểm đã đánh dấu trong phiên. Chuyến đi, lịch trình lưu trên thiết bị và hồ sơ nằm ở các mốc sau. Giá, thời tiết, xếp hạng và thứ tự gợi ý là dữ liệu mẫu.

## Nguồn thiết kế và font

Chuyển thể sang giao diện native từ **Orbit: Your Ultimate Travel Companion!** của Rohan (@patilrohan), chia sẻ theo giấy phép CC BY 4.0. [Bản thiết kế gốc trên Figma Community](https://www.figma.com/community/file/1448038428005819520/orbit-your-ultimate-travel-companion) · [Giấy phép CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

Font Inter và Montserrat dùng giấy phép SIL Open Font License. Nội dung giấy phép có trong thư mục `licenses`.
