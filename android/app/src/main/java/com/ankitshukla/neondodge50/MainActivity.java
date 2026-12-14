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

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Start.io SDK Initialization with your App ID
        StartAppSDK.init(this, "211445048", false);
        StartAppAd.disableSplash();

        rewardedAd = new StartAppAd(this);
        loadRewardedVideo();

        WebView webView = this.bridge.getWebView();
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidAds");
    }

    private void loadRewardedVideo() {
        rewardedAd.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, new AdEventListener() {
            @Override
            public void onReceiveAd(Ad ad) {}

            @Override
            public void onFailedToReceiveAd(Ad ad) {}
        });
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void showRewardedAd() {
            runOnUiThread(() -> {
                if (rewardedAd != null && rewardedAd.isReady()) {
                    rewardedAd.showAd();
                    loadRewardedVideo();
                } else {
                    loadRewardedVideo();
                }
            });
        }
    }
}
