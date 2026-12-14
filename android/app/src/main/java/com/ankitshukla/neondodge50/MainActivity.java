package com.ankitshukla.neondodge50;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;

public class MainActivity extends BridgeActivity {
    private StartAppAd rewardedAd;
    private boolean isBridgeAttached = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                StartAppSDK.init(MainActivity.this, "211445048", false);
                StartAppAd.disableSplash();
                rewardedAd = new StartAppAd(MainActivity.this);
                loadRewardedVideo();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }, 1500);
    }

    @Override
    public void onStart() {
        super.onStart();
        try {
            if (!isBridgeAttached && this.bridge != null && this.bridge.getWebView() != null) {
                WebView webView = this.bridge.getWebView();
                webView.addJavascriptInterface(new WebAppInterface(), "AndroidAds");
                isBridgeAttached = true;
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private void loadRewardedVideo() {
        try {
            if (rewardedAd != null) {
                rewardedAd.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, new AdEventListener() {
                    @Override
                    public void onReceiveAd(Ad ad) {}

                    @Override
                    public void onFailedToReceiveAd(Ad ad) {}
                });
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void showRewardedAd() {
            runOnUiThread(() -> {
                try {
                    if (rewardedAd != null && rewardedAd.isReady()) {
                        rewardedAd.showAd();
                        loadRewardedVideo();
                    } else {
                        loadRewardedVideo();
                    }
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            });
        }
    }
}
