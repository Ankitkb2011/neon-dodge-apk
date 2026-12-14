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
    private StartAppAd fullScreenAd;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            // Live Ads ON (App ID: 211445048)
            StartAppSDK.init(this, "211445048", true);
            StartAppAd.disableSplash();

            fullScreenAd = new StartAppAd(this);
            preloadNextAd();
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

    private void preloadNextAd() {
        try {
            if (fullScreenAd != null) {
                fullScreenAd.loadAd(StartAppAd.AdMode.AUTOMATIC, new AdEventListener() {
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
                    if (fullScreenAd != null && fullScreenAd.isReady()) {
                        fullScreenAd.showAd();
                        preloadNextAd();
                    } else if (fullScreenAd != null) {
                        fullScreenAd.loadAd(StartAppAd.AdMode.AUTOMATIC, new AdEventListener() {
                            @Override
                            public void onReceiveAd(Ad ad) {
                                fullScreenAd.showAd();
                                preloadNextAd();
                            }

                            @Override
                            public void onFailedToReceiveAd(Ad ad) {
                               // Toast.makeText(MainActivity.this, "Start.io Server: " + (ad != null ? ad.getErrorMessage() : "No Ad Fill"), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            });
        }
    }
}
