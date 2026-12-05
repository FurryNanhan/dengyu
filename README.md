# 灯语 · Morse Torch

把手电筒变成摩斯电码发报机 —— 输入中文、英文或数字，自动转成点划，用闪光灯打出去。

[![下载 APK](https://img.shields.io/github/v/release/FurryNanhan/dengyu?label=%E4%B8%8B%E8%BD%BD%20APK&color=ff9a3c&style=flat-square)](https://github.com/FurryNanhan/dengyu/releases/latest)

| 文字转摩斯 | 自定义摩斯 |
|---|---|
| ![文字转摩斯](docs/preview-text.png) | ![自定义摩斯](docs/preview-code.png) |

---

## ⚠️ 本项目的生成方式

**代码、界面、图标与文档全部由 AI 生成。**

- 由 AI 编码智能体（DeepSeek Harness）根据人工需求完成，人工负责提出需求、做方向决策、在真机上验证
- 覆盖范围：`index.html` 的界面与摩斯编解码、`MainActivity.java` 的原生手电桥、图标绘制脚本、Gradle 构建配置、GitHub Actions 工作流、本 README
- 代码配有内嵌自测（访问 `index.html?selftest=1` 可运行 18 项用例，验证拼音转换、摩斯编码、时序单位），构建产物也做过解包核验
- 但**没有经过详尽的人工代码审查**，请自行评估风险后再使用

---

## 功能

- **中文转摩斯**：内置 6763 个常用汉字的拼音表，`你好` → `NI / HAO` → `-. .. / .... .- ---`，每字之间插长间隔方便对方断字
- **自定义摩斯**：直接输入 `.` 和 `-`，配了点、划、空格、`/`、删除、清空六个大按钮
- **速查表**：A–Z 与 0–9 的摩斯码对照
- **速度可调**：5–20 WPM，遵循标准 PARIS 计时（点=1，划=3，字内隔 1，字间 3，词间 7）
- **双模式**：手电筒 / 整屏闪光，拿不到灯时自动降级

## 为什么需要 App

浏览器的 `applyConstraints({advanced:[{torch:true}]})` 属于**可选约束**——浏览器可以完全无视它而不报错。实际表现就是「权限授权了、灯不亮、也没有任何异常」。

原生 `CameraManager.setTorchMode()` 不一样：失败会抛异常，成不成功一目了然。

## 安装

1. 到 [Releases](https://github.com/FurryNanhan/dengyu/releases/latest) 下载 `dengyu.apk`
2. 手机上允许「安装未知来源应用」
3. 装完桌面会出现「灯语」图标

最低支持 **Android 6.0**（minSdk 23）。

### 关于手电权限

- 多数机型不需要任何权限，`setTorchMode` 直接生效
- 个别 ROM 要求 CAMERA 权限，代码会捕获 `SecurityException` 后自动申请一次
- 拿不到灯时自动切换为屏幕闪光，iPhone 也能用网页版

## 网页版

仓库里的 `app/src/main/assets/index.html` 是一个**完全独立的单文件网页**，也可以直接在浏览器打开使用（拖到浏览器窗口即可）。

带参数可以预填内容：

```
index.html?text=你好&wpm=8
index.html?tab=code&code=...%20---%20...
```

## 自己构建

推到 GitHub 上，Actions 自动构建，产物在运行页面的 **Artifacts** 里。

**打 tag 会自动发版**（构建 + 创建 Release + 挂上 APK）：

```bash
git tag v1.1
git push origin v1.1
```

本地构建（需自备 JDK 17 + Android SDK 34）：

```bash
gradle :app:assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## 目录

```
app/src/main/assets/index.html              界面 + 摩斯编码 + 播放引擎（与网页版同一份）
app/src/main/java/.../MainActivity.java     WebView 壳 + 手电桥
app/src/main/res/mipmap-*/                  启动图标
.github/workflows/build.yml                 云端构建与自动发版
make_icons.py                               图标生成脚本
```

## 技术要点

| 项 | 做法 |
|---|---|
| 手电控制 | `CameraManager.setTorchMode()`，API 23+ |
| 界面 | WebView 加载 `file:///android_asset/index.html` |
| 依赖 | 零第三方库，不引 AndroidX，APK 仅 76 KB |
| 计时 | `setTimeout` 绝对时间表，不累积漂移 |
| 屏幕常亮 | `FLAG_KEEP_SCREEN_ON` + Wake Lock |
| 切后台 | 自动停发并关灯 |
