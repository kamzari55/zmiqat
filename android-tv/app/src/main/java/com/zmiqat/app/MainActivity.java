package com.zmiqat.app;

import android.Manifest;
import android.app.Activity;
import android.app.UiModeManager;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends Activity {
    private WebView web;
    private GeolocationPermissions.Callback geo;
    private String origin;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return loader.shouldInterceptRequest(r.getUrl());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String o, GeolocationPermissions.Callback c) {
                if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    c.invoke(o, true, false);
                } else {
                    geo = c; origin = o;
                    requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
                }
            }
        });
        UiModeManager ui = (UiModeManager) getSystemService(UI_MODE_SERVICE);
        String q = ui.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION ? "?tv" : "";
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html" + q);
        web.requestFocus();
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (geo == null) return;
        boolean ok = false;
        for (int x : r) ok |= x == PackageManager.PERMISSION_GRANTED;
        geo.invoke(origin, ok, false);
        geo = null;
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(function(){var o=document.querySelector('.over.open');if(!o)return false;(o.id==='display'?document.getElementById('dexit'):document.getElementById('pclose')).click();return true})()",
            v -> { if (!"true".equals(v)) finish(); });
    }
}
