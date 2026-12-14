package com.ankitshukla.neondodge;

import android.os.Bundle;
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
        try {
            StartAppSDK.init(this, "211445048", false);
            StartAppAd.disableSplash();
            rewardedAd = new StartAppAd(this);
            loadRewardedVideo();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!isBridgeAttached && this.bridge != null && this.bridge.getWebView() != null) {
            WebView webView = this.bridge.getWebView();
            webView.addJavascriptInterface(new WebAppInterface(), "AndroidAds");
            isBridgeAttached = true;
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
        } catch (Exception e) {
            e.printStackTrace();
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
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
}
