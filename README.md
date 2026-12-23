# FormatConvertor

原生双端格式转换 App：

- **Android**：Kotlin + Jetpack Compose + Material 3，支持动态取色。
- **iOS**：SwiftUI + iOS 18 原生 `NavigationSplitView`、`Form`、Sheet 与系统分享能力。
- **布局**：左侧可展开/收起的分类边栏；顶部为“源格式 — 交换 — 目标格式”；下方为 **导入 / 转换 / 导出 / 分享** 四个操作。
- **格式选择**：点击源或目标格式按钮，弹出可搜索的格式选择表。

> 当前版本是可继续扩展的 v0.1 工程。图片转换已在本地实现；视频、音频、文档、电子书和压缩包分类已内置格式表与转换器注册接口，可接入 FFmpeg、Media3、AVFoundation 或服务端转换 API。

## 已内置分类

- 图片：PNG、JPG、JPEG、WEBP、BMP、GIF、TIFF、HEIC、AVIF
- 视频：MP4、MOV、MKV、AVI、FLV、WEBM、M4V、WMV、3GP
- 音频：MP3、WAV、FLAC、AAC、OGG、M4A、WMA、AIFF
- 文档：PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX、TXT、MD、HTML、CSV
- 电子书：EPUB、MOBI、AZW3、PDF、TXT、FB2
- 压缩包：ZIP、RAR、7Z、TAR、GZ、BZ2、XZ

格式表是选择器目录，不代表所有编码均已在当前开源版本中完成。不同平台的系统编码器、FFmpeg 授权和文档解析依赖差异较大，因此转换引擎按适配器拆分，避免用“修改扩展名”的方式伪造转换结果。

## 本地图片转换能力

| 平台 | 已支持导出 |
| --- | --- |
| Android | JPG、PNG、WEBP、BMP |
| iOS | JPG、PNG、HEIC |

Android 还处理了 EXIF 方向与 JPG 透明通道白底合成。转换结果写入应用缓存，可通过系统文件选择器导出，或通过 FileProvider / 系统分享面板分享。

## Android 运行

环境要求：Android Studio Ladybug 或更新版本、JDK 17、Android SDK 35、Gradle 8.9。

```bash
cd android
gradle assembleDebug
```

用 Android Studio 打开 `android/` 目录并同步 Gradle 即可运行。若缺少 Wrapper Jar，Android Studio 同步时可自动补全。

## iOS 运行

环境要求：macOS、Xcode 16 或更新版本、iOS 18 SDK、[XcodeGen](https://github.com/yonaskolb/XcodeGen)。

```bash
cd ios
brew install xcodegen
xcodegen generate
open FormatConvertor.xcodeproj
```

真机运行需要在 Xcode 的 Signing & Capabilities 中选择自己的开发团队。

## 项目结构

```text
FormatConvertor/
├── android/
│   └── app/src/main/java/com/kmh/formatconvertor/
│       ├── model/             # 分类与格式目录
│       ├── data/              # SAF 文件名等工具
│       ├── convert/           # 转换接口、注册表、图片转换器
│       └── ui/                # Material 3 界面与主题
└── ios/FormatConvertor/
    ├── Models/                # 分类与格式目录
    ├── Services/              # 转换管理、图片转换器、文件文档
    └── Views/                 # SwiftUI 原生界面
```

## 接入更多转换引擎

Android 实现 `FormatConverter` 后注册到 `ConverterRegistry`：

```kotlin
class VideoConverter : FormatConverter {
    override val categoryId = "video"

    override fun supports(categoryId: String, source: String, target: String): Boolean {
        return categoryId == "video"
    }

    override suspend fun convert(
        context: Context,
        input: Uri,
        source: String,
        target: String
    ): ConversionOutput {
        // 复制 content:// 到缓存，调用 Media3 / FFmpeg / 服务端 API
        TODO()
    }
}
```

iOS 在 `ConverterRegistry.convert` 中增加分类分支，或新增独立转换器。

## License

MIT
