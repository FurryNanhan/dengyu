package com.dengyu.morse;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 灯语 · Morse Torch
 *
 * 一个极薄的 WebView 壳：界面完全复用网页版 index.html，
 * 唯一原生能力是「点灯」——走 CameraManager.setTorchMode()，
 * 有明确返回值，不会像 Web 的 torch 约束那样静默失败。
 */
public class MainActivity extends Activity {

    private WebView web;
    private CameraManager cam;
    private String torchId = null;
    private boolean torchOn = false;
    private boolean askedPerm = false;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        // 发报时别让屏幕自己灭掉
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        cam = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        findTorch();

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#08090C"));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);

        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Native");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** 找到带闪光灯的摄像头，优先后置 */
    private void findTorch() {
        torchId = null;
        if (cam == null) return;
        try {
            String back = null, any = null;
            for (String id : cam.getCameraIdList()) {
                CameraCharacteristics c = cam.getCameraCharacteristics(id);
                Boolean has = c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (has == null || !has) continue;
                Integer face = c.get(CameraCharacteristics.LENS_FACING);
                if (face != null && face == CameraCharacteristics.LENS_FACING_BACK) {
                    back = id;
                    break;
                }
                if (any == null) any = id;
            }
            torchId = (back != null) ? back : any;
        } catch (Throwable t) {
            torchId = null;
        }
    }

    private void setTorchSafe(boolean on) {
        if (torchId == null || cam == null) return;
        try {
            cam.setTorchMode(torchId, on);
            torchOn = on;
        } catch (Throwable t) {
            torchOn = false;
        }
    }

    private void askCameraPermission() {
        if (askedPerm) return;
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) return;
        askedPerm = true;
        try {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 7);
        } catch (Throwable t) {
            // ignore
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == 7 && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED && torchOn) {
            setTorchSafe(true);
        }
    }

    /** 暴露给网页的桥 */
    public class Bridge {

        @JavascriptInterface
        public boolean hasTorch() {
            return torchId != null;
        }

        @JavascriptInterface
        public boolean setTorch(boolean on) {
            if (torchId == null || cam == null) return false;
            try {
                cam.setTorchMode(torchId, on);
                torchOn = on;
                return true;
            } catch (SecurityException se) {
                // 个别 ROM 要求 CAMERA 权限，申请一次，下一次调用就会成功
                askCameraPermission();
                return false;
            } catch (Throwable t) {
                return false;
            }
        }

        @JavascriptInterface
        public void vibrate(int ms) {
            try {
                Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (v != null && v.hasVibrator()) v.vibrate((long) ms);
            } catch (Throwable t) {
                // ignore
            }
        }

        @JavascriptInterface
        public String version() {
            return "1.0";
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        setTorchSafe(false);
    }

    @Override
    protected void onDestroy() {
        setTorchSafe(false);
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
