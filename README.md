# 灯语 · Morse Torch

把手电筒变成摩斯电码发报机。输入中文/英文，自动转成点划，用闪光灯打出去。

## 这是什么

一个极薄的 Android 壳：

- 界面 100% 复用网页版 `index.html`（同一个文件，不是另写一套）
- 唯一用到的原生能力是点灯：`CameraManager.setTorchMode()`
- 零第三方依赖，不引 AndroidX，构建产物 ~2 MB

## 为什么不用网页版

浏览器的 `applyConstraints({advanced:[{torch:true}]})` 是「可选约束」——浏览器可以完全无视它而**不报错**，
于是会出现「授权了、但灯不亮、也没有任何异常」。

底层 `setTorchMode()` 不一样：失败会抛异常，成不成功一目了然。

## 目录

```
app/src/main/assets/index.html   界面 + 摩斯编码 + 播放引擎（和网页版同一份）
app/src/main/java/.../MainActivity.java   WebView 壳 + 手电桥
.github/workflows/build.yml      云端构建
```

## 自己构建

推到 GitHub 上，Actions 会自动跑，产物在运行页面的 **Artifacts → dengyu-apk**。

本地构建（需自备 JDK 17 + Android SDK）：

```bash
gradle :app:assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## 安装

1. 下载 `dengyu.apk`
2. 手机上允许「安装未知来源应用」
3. 点开安装

装好后就是一个正常 App：桌面有图标，全屏，离线可用。

## 改界面

界面源码在 `app/src/main/assets/index.html`，改完直接提交，Actions 重新打包。
它和网页版是同一个文件，两边不会分裂。

## 关于闪光灯

- 多数机型不需要任何权限，`setTorchMode` 直接生效
- 个别 ROM 要求 CAMERA 权限，代码里捕获 `SecurityException` 后会自动申请一次
- 拿不到灯时自动降级为「整屏白闪」，iPhone 也能用
