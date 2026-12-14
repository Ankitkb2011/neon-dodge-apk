package com.ankitshukla.neondodge50;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import com.getcapacitor.BridgeActivity;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;

public class MainActivity extends BridgeActivity {
    private StartAppAd rewardedAd;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            StartAppSDK.init(this, "211445048", false);
            //StartAppSDK.setTestAdsEnabled(true); // Test video ad turant dekhne ke liye
            StartAppAd.disableSplash();

            rewardedAd = new StartAppAd(this);
            loadRewardedVideo();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        try {
            if (this.bridge != null && this.bridge.getWebView() != null) {
                WebView webView = this.bridge.getWebView();
                webView.getSettings().setJavaScriptEnabled(true);
                webView.addJavascriptInterface(new WebAppInterface(), "AndroidAds");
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
                        Toast.makeText(MainActivity.this, "Loading Video Ad, tap again in 2 sec...", Toast.LENGTH_SHORT).show();
                        loadRewardedVideo();
                    }
                } catch (Throwable t) {
                    Toast.makeText(MainActivity.this, "Ad Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
