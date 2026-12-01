# Travel Planner · Orbit

Travel Planner là ứng dụng khám phá và lập kế hoạch du lịch offline cho Android và iOS. Mốc 1 tập trung vào việc tìm địa điểm, xem thông tin và lưu các điểm muốn quay lại trong phiên sử dụng. Hai ứng dụng dùng chung giao diện, dữ liệu và điều hướng bằng Kotlin Multiplatform.

<p>
  <img src="docs/screenshots/android-home.png" width="270" alt="Màn hình khám phá Travel Planner trên Android với thanh tìm kiếm và danh sách địa điểm">
  <img src="docs/screenshots/android-place-details.png" width="270" alt="Màn hình chi tiết địa điểm Travel Planner trên Android với ảnh, thông tin và nút lưu">
</p>

*Ảnh chụp từ ứng dụng đang chạy trên trình giả lập Android 16 và Android 17.*

## Tính năng hiện có

- Màn hình khởi động và danh sách điểm đến với hai chế độ xem, băng chuyền và danh sách.
- Tìm kiếm điểm đến theo tên hoặc khu vực và sắp xếp bằng **Most Viewed**, **Nearby** và **Latest**. Thứ hạng và vị trí dùng dữ liệu mẫu đi kèm ứng dụng.
- Trang chi tiết có hai tab **Overview** và **Details**. Giá, thời tiết và xếp hạng hiển thị từ danh mục offline.
- Đánh dấu, bỏ đánh dấu và mở lại địa điểm từ **Saved places** trong phiên sử dụng.

Lập chuyến đi, lưu lịch trình lâu dài và hồ sơ người dùng thuộc các mốc tiếp theo.

## Chạy dự án

Clone repo bằng tài khoản có quyền truy cập rồi mở terminal tại thư mục gốc.

```sh
git clone https://github.com/DragYin/travel-planner.git
cd travel-planner
```

### Android

1. Cài Android Studio và Android SDK 37. Chọn JDK 21 cho Gradle trong **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
2. Mở thư mục chứa `settings.gradle.kts` và chờ Gradle Sync.
3. Chọn cấu hình `androidApp`, kết nối thiết bị hoặc khởi động trình giả lập, rồi chọn **Run**.

Để tạo APK debug bằng PowerShell trên Windows, chạy lệnh sau.

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

Trên macOS hoặc Linux, dùng `./gradlew :androidApp:assembleDebug`. APK được tạo tại `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Android SDK Platform-Tools có thể cài APK này khi đã kết nối thiết bị.

### iOS

1. Dùng máy Mac Apple Silicon có JDK 21, Xcode và iOS Simulator. JetBrains liệt kê Xcode 26.4 trong bảng tương thích cho Kotlin 2.4.21. [Bảng tương thích Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)
2. Mở `iosApp/iosApp.xcodeproj`, chọn scheme **TravelPlanner**, rồi chọn một trình giả lập iPhone và nhấn **Run**.
3. Xcode gọi Gradle để build và nhúng framework `ComposeApp`. Khi chạy trên iPhone thật, chọn Development Team trong **Signing & Capabilities** và dùng bundle identifier phù hợp với team.

Có thể build cho trình giả lập từ terminal trên macOS.

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
xcodebuild -project iosApp/iosApp.xcodeproj -scheme TravelPlanner \
  -configuration Debug -destination 'generic/platform=iOS Simulator' \
  ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build
```

## Công nghệ và cấu hình

| Thành phần | Phiên bản hoặc cấu hình |
| --- | --- |
| Công cụ build | Gradle Wrapper 9.6.1, Android Gradle Plugin 9.3.1 |
| Kotlin và giao diện | Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3 Multiplatform 1.9.0 |
| Điều hướng | Navigation 3 Multiplatform 1.2.0 |
| Tích hợp Android | AndroidX Activity Compose 1.13.0, `minSdk 26`, `compileSdk 37`, `targetSdk 37` |
| Tích hợp iOS | SwiftUI host, deployment target iOS 16, `iosArm64` và `iosSimulatorArm64` |
| JDK của CI iOS | Temurin 21 |

Gradle 9.6.1 là bản vá của nhánh 9.6. AGP 9.3.1 và Gradle Wrapper 9.6.1 nằm trong dải tương thích JetBrains công bố cho Kotlin 2.4.21. [Ghi chú phát hành Gradle](https://docs.gradle.org/9.6.1/release-notes.html) · [Bảng tương thích Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)

## Cấu trúc mã nguồn

| Thư mục | Vai trò |
| --- | --- |
| `composeApp/src/commonMain` | Màn hình Compose, điều hướng theo ID điểm đến, danh mục mẫu và tài nguyên đi kèm. |
| `composeApp/src/iosMain` | Tạo `ComposeUIViewController` để kết nối giao diện Kotlin với SwiftUI. |
| `androidApp` | Điểm khởi chạy Android, tài nguyên nền tảng và cấu hình APK. |
| `iosApp` | Điểm khởi chạy SwiftUI, Xcode project và cấu hình ký ứng dụng. |

## Kiểm thử

- **Android** đã qua build, lint và kiểm tra luồng tìm kiếm, xem chi tiết, đánh dấu địa điểm trên trình giả lập Android 16 và Android 17.
- **iOS** đã build, cài và mở màn Home trên Simulator iOS 26.4 và 27.2 sau khi thêm cấu hình tần số quét cần thiết vào `Info.plist`. Phạm vi xác minh là trình giả lập. [Kết quả và ảnh chụp trên GitHub Actions](https://github.com/DragYin/travel-planner/actions/runs/46563251009)

Để chạy smoke test iOS, vào **Actions → iOS Simulator smoke test → Run workflow**. Workflow build, cài và mở app trên Simulator iOS 26.4 và 27.2. Khi Vision OCR gặp lỗi hạ tầng, workflow xác minh app còn chạy trong simulator và lưu ảnh màn hình để đối chiếu. Artifact của từng job cũng lưu log khởi chạy và báo cáo crash nếu có. [Workflow iOS Simulator](.github/workflows/ios-smoke.yml)

## Nguồn thiết kế và giấy phép

Giao diện chuyển thể từ **Orbit: Your Ultimate Travel Companion!** của Rohan (@patilrohan) theo giấy phép CC BY 4.0. [Thiết kế gốc trên Figma Community](https://www.figma.com/community/file/1448038428005819520/orbit-your-ultimate-travel-companion) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

Font Inter và Montserrat được phân phối theo giấy phép SIL Open Font License. [Giấy phép Inter](licenses/inter-OFL.txt) · [Giấy phép Montserrat](licenses/montserrat-OFL.txt)
