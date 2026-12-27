package com.gamesmad96.madgames;

import android.app.Activity;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://www.madgames.fun/";
    private static final int BACKGROUND = Color.rgb(243, 243, 241);
    private static final int SURFACE = Color.WHITE;
    private static final int FOREGROUND = Color.rgb(17, 18, 20);
    private static final int MUTED = Color.rgb(116, 119, 125);
    private static final int ACCENT = Color.rgb(255, 61, 53);

    private WebView webView;
    private ProgressBar progressBar;
    private LinearLayout offlineView;
    private LinearLayout navigation;
    private View[] navItems;
    private FrameLayout appRoot;
    private View fullscreenView;
    private WebChromeClient.CustomViewCallback fullscreenCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildInterface();
        configureWebView();

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, this::handleBack);
        }

        if (state == null) {
            webView.loadUrl(HOME_URL);
        } else {
            webView.restoreState(state);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View navItem(int icon, int label, Runnable action) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setMinimumHeight(dp(60));
        item.setContentDescription(getString(label));
        item.setBackgroundResource(android.R.drawable.list_selector_background);
        item.setOnClickListener(v -> action.run());

        ImageView image = new ImageView(this);
        image.setImageResource(icon);
        image.setImageTintList(android.content.res.ColorStateList.valueOf(MUTED));
        item.addView(image, new LinearLayout.LayoutParams(dp(22), dp(22)));

        TextView caption = new TextView(this);
        caption.setText(label);
        caption.setTextSize(11);
        caption.setTextColor(MUTED);
        caption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(-1, dp(18));
        captionParams.topMargin = dp(3);
        item.addView(caption, captionParams);
        return item;
    }

    private void updateNavigation(String url) {
        if (navItems == null) return;
        String path = Uri.parse(url == null ? HOME_URL : url).getPath();
        int selected = "/".equals(path) ? 1 : "/games".equals(path) ? 2 : "/search".equals(path) ? 3 : -1;
        for (int i = 0; i < navItems.length; i++) {
            LinearLayout item = (LinearLayout) navItems[i];
            int color = i == selected ? ACCENT : MUTED;
            ((ImageView) item.getChildAt(0)).setImageTintList(android.content.res.ColorStateList.valueOf(color));
            ((TextView) item.getChildAt(1)).setTextColor(color);
            item.setSelected(i == selected);
        }
        navItems[0].setEnabled(webView.canGoBack());
        navItems[0].setAlpha(webView.canGoBack() ? 1f : 0.4f);
    }

    private void buildInterface() {
        appRoot = new FrameLayout(this);
        appRoot.setBackgroundColor(BACKGROUND);
        setContentView(appRoot);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        appRoot.addView(column, new FrameLayout.LayoutParams(-1, -1));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(BACKGROUND));
        column.addView(progressBar, new LinearLayout.LayoutParams(-1, dp(2)));

        FrameLayout content = new FrameLayout(this);
        column.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        webView = new WebView(this);
        webView.setBackgroundColor(BACKGROUND);
        content.addView(webView, new FrameLayout.LayoutParams(-1, -1));

        offlineView = new LinearLayout(this);
        offlineView.setOrientation(LinearLayout.VERTICAL);
        offlineView.setGravity(Gravity.CENTER);
        offlineView.setPadding(dp(24), dp(24), dp(24), dp(24));
        offlineView.setBackgroundColor(BACKGROUND);

        TextView offlineIcon = new TextView(this);
        offlineIcon.setText("↻");
        offlineIcon.setTextSize(42);
        offlineIcon.setTextColor(ACCENT);
        offlineIcon.setGravity(Gravity.CENTER);
        offlineView.addView(offlineIcon, new LinearLayout.LayoutParams(dp(72), dp(72)));

        TextView offlineTitle = new TextView(this);
        offlineTitle.setText(R.string.offline_title);
        offlineTitle.setTextColor(FOREGROUND);
        offlineTitle.setTextSize(22);
        offlineTitle.setGravity(Gravity.CENTER);
        offlineView.addView(offlineTitle);

        TextView offlineMessage = new TextView(this);
        offlineMessage.setText(R.string.offline_message);
        offlineMessage.setTextColor(MUTED);
        offlineMessage.setTextSize(15);
        offlineMessage.setGravity(Gravity.CENTER);
        offlineMessage.setPadding(0, dp(12), 0, dp(16));
        offlineView.addView(offlineMessage);

        Button retry = new Button(this);
        retry.setText(R.string.retry);
        retry.setAllCaps(false);
        retry.setTextColor(SURFACE);
        retry.setBackgroundTintList(android.content.res.ColorStateList.valueOf(FOREGROUND));
        retry.setMinHeight(dp(48));
        retry.setOnClickListener(v -> webView.reload());
        offlineView.addView(retry);
        offlineView.setVisibility(View.GONE);
        content.addView(offlineView, new FrameLayout.LayoutParams(-1, -1));

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(229, 229, 225));
        column.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));

        navigation = new LinearLayout(this);
        navigation.setGravity(Gravity.CENTER);
        navigation.setBackgroundColor(SURFACE);
        navigation.setPadding(dp(8), 0, dp(8), 0);
        column.addView(navigation, new LinearLayout.LayoutParams(-1, dp(64)));
        navItems = new View[] {
            navItem(R.drawable.ic_back, R.string.back, this::handleBack),
            navItem(R.drawable.ic_home, R.string.home, () -> webView.loadUrl(HOME_URL)),
            navItem(R.drawable.ic_games, R.string.games, () -> webView.loadUrl(HOME_URL + "games")),
            navItem(R.drawable.ic_search, R.string.search, () -> webView.loadUrl(HOME_URL + "search")),
            navItem(R.drawable.ic_reload, R.string.reload, () -> webView.reload())
        };
        for (View item : navItems) {
            navigation.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
        }
        updateNavigation(HOME_URL);

        if (Build.VERSION.SDK_INT >= 30) {
            appRoot.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets bars = windowInsets.getInsets(WindowInsets.Type.systemBars());
                appRoot.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return windowInsets;
            });
        } else {
            appRoot.setFitsSystemWindows(true);
        }
    }

    private boolean isSiteUrl(Uri uri) {
        String host = uri.getHost();
        return "https".equalsIgnoreCase(uri.getScheme())
            && ("madgames.fun".equalsIgnoreCase(host) || "www.madgames.fun".equalsIgnoreCase(host));
    }

    private void openExternal(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException ignored) {
            // The WebView stays on the current page if no installed app handles the link.
        }
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) return false;
                Uri uri = request.getUrl();
                if (isSiteUrl(uri)) return false;
                String scheme = uri.getScheme();
                if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)
                    || "mailto".equalsIgnoreCase(scheme) || "tel".equalsIgnoreCase(scheme)) {
                    openExternal(uri);
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                offlineView.setVisibility(View.GONE);
                progressBar.setVisibility(View.VISIBLE);
                updateNavigation(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                updateNavigation(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    offlineView.setVisibility(View.VISIBLE);
                    progressBar.setVisibility(View.GONE);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                progressBar.setProgress(progress);
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreenView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                fullscreenView = view;
                fullscreenCallback = callback;
                appRoot.setVisibility(View.GONE);
                ((ViewGroup) getWindow().getDecorView()).addView(view, new ViewGroup.LayoutParams(-1, -1));
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }

            @Override
            public void onHideCustomView() {
                leaveFullscreen();
            }
        });
    }

    private void leaveFullscreen() {
        if (fullscreenView == null) return;
        ((ViewGroup) getWindow().getDecorView()).removeView(fullscreenView);
        fullscreenView = null;
        appRoot.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(0);
        if (fullscreenCallback != null) fullscreenCallback.onCustomViewHidden();
        fullscreenCallback = null;
    }

    private void handleBack() {
        if (fullscreenView != null) {
            leaveFullscreen();
        } else if (webView.canGoBack()) {
            webView.goBack();
        } else {
            finish();
        }
    }

    @Override
    @SuppressLint("GestureBackNavigation") // API 33+ uses OnBackInvokedDispatcher above.
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        handleBack();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        webView.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        leaveFullscreen();
        webView.destroy();
        super.onDestroy();
    }
}
