package com.mollapara.masjid;


import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.widget.Toast;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(android.webkit.WebView view, WebResourceRequest request) {
                return mjmHandleExternalUrl(request.getUrl().toString());
            }
            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(android.webkit.WebView view, String url) {
                return mjmHandleExternalUrl(url);
            }
        });
        webView.loadUrl("https://mollapara-jumma-masjid.pages.dev");
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private static final String MJM_WA_NUMBER = "919854158804";
    private static final String MJM_MAIL_TO = "noorcommunityservice1@gmail.com";

    private boolean mjmHandleExternalUrl(String url) {
        if (url == null || url.isEmpty()) return false;

        if (url.startsWith("whatsapp://") || url.contains("wa.me") || url.contains("api.whatsapp.com")) {
            Uri uri = Uri.parse(url);
            String phone = uri.getQueryParameter("phone");
            if (phone == null || phone.isEmpty()) {
                String[] parts = url.split("wa\\.me/");
                if (parts.length > 1) phone = parts[1].split("[?&]")[0];
            }
            String digits = (phone != null) ? phone.replaceAll("[^0-9]", "") : "";
            if (digits.isEmpty()) digits = MJM_WA_NUMBER;
            String waUrl = "https://wa.me/" + digits;
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(waUrl));
                intent.setPackage("com.whatsapp");
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)));
                } catch (ActivityNotFoundException ex) {
                    Toast.makeText(this, "WhatsApp available nahi hai", Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        }

        if (url.startsWith("mailto:")) {
            String email = url.replaceFirst("(?i)^mailto:", "").split("\\?")[0]
                    .replace("gmai.com", "gmail.com").trim();
            if (email.isEmpty()) email = MJM_MAIL_TO;
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Email", email));
            }
            try {
                startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email)));
            } catch (ActivityNotFoundException e) {
                String gmailUrl = "https://mail.google.com/mail/?view=cm&fs=1&to=" + Uri.encode(email);
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(gmailUrl)));
                } catch (ActivityNotFoundException ex) {
                    Toast.makeText(this, "Email copied: " + email, Toast.LENGTH_LONG).show();
                }
            }
            return true;
        }

        if (url.startsWith("tel:")) {
            try {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Dialer available nahi hai", Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        if (url.startsWith("http://") || url.startsWith("https://")) {
            return false;
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Link open nahi ho saka", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

}
