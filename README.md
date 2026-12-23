# FormatConvertor

原生双端格式转换 App 工程：Android 使用 Kotlin/Jetpack Compose/Material 3，iOS 使用 SwiftUI 与 iOS 18 原生导航和表单样式。

## 功能

- 可展开、收起的左侧分类边栏。
- 图片、视频、音频、文档、电子书、压缩包六类格式目录。
- 源格式/目标格式选择表、格式交换按钮。
- 导入、转换、导出、分享四个操作。
- Android 已实现 JPG/PNG/WEBP/BMP 本地图片导出；iOS 已实现 JPG/PNG/HEIC 本地图片导出。
- 其他格式通过 `FormatConverter` / `ConverterRegistry` 适配器接入 FFmpeg、Media3、AVFoundation 或服务端转换引擎。

## Android

使用 Android Studio Ladybug+、JDK 17、Android SDK 35 打开 `android/` 后同步运行。

```bash
cd android
gradle assembleDebug
```

## iOS

使用 Xcode 16+ 和 iOS 18 SDK：

```bash
cd ios
brew install xcodegen
xcodegen generate
open FormatConvertor.xcodeproj
```

## 说明

格式选择器包含各分类常见格式；格式目录不等于所有编码器均已内置。视频、音频、文档等转换引擎可按 README 中的适配器接口继续扩展。

## License

MIT
