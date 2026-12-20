package com.rocky.messengerbg;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final String HOME_URL = "https://www.messenger.com/";
    private static final int PERMISSION_REQUEST_CODE = 101;

    private WebView webView;
    private LinearLayout splashOverlay;

    private static final String CALL_BG_SCRIPT =
        "(() => {" +
        "  if (window.top !== window || window.__rockyCallBackgroundReady) return;" +
        "  window.__rockyCallBackgroundReady = true;" +
        "  const BTN_ID='rocky-call-bg-edit-btn', STYLE_ID='rocky-call-bg-edit-style';" +
        "  const originals=new Map(); let enabled=false, manualOverrideOff=false, scanQueued=false, scanTimer=0;" +
        "  const style=document.createElement('style'); style.id=STYLE_ID;" +
        "  style.textContent=`#${BTN_ID}{position:fixed!important;right:18px!important;bottom:92px!important;z-index:2147483647!important;padding:9px 17px!important;border:1px solid #32e875!important;border-radius:999px!important;background:linear-gradient(135deg,#07130c,#0f2b1b)!important;color:#eafff2!important;font:700 12px/1 Arial,sans-serif!important;letter-spacing:.6px!important;box-shadow:0 0 14px rgba(25,212,90,.65)!important;cursor:pointer!important;backdrop-filter:blur(6px)!important}.rocky-call-bg-active{background-size:cover!important;background-position:center!important;background-repeat:no-repeat!important;transition:background-image .25s ease!important}.rocky-call-bg-active video{opacity:0!important;}`;" +
        "  (document.head||document.documentElement).appendChild(style);" +
        "  const button=document.createElement('button'); button.id=BTN_ID; button.type='button'; button.textContent='AUTO BG ON'; button.style.display='none';" +
        "  const startScan=()=>{clearInterval(scanTimer);let passes=0;scanTimer=setInterval(()=>{if(!enabled||passes++>=30){clearInterval(scanTimer);return;}applyBackgrounds();},650);};" +
        "  const activateBg=()=>{if(enabled)return;enabled=true;applyBackgrounds();startScan();button.textContent='AUTO BG ON';};" +
        "  const deactivateBg=()=>{enabled=false;clearInterval(scanTimer);restoreBackgrounds();button.textContent='BG OFF';};" +
        "  button.addEventListener('click',()=>{ if(enabled){manualOverrideOff=true;deactivateBg();}else{manualOverrideOff=false;activateBg();} });" +
        "  document.documentElement.appendChild(button);" +
        "  const visible=el=>{const r=el.getBoundingClientRect();return r.width>=22&&r.height>=22&&r.bottom>0&&r.right>0&&r.top<innerHeight&&r.left<innerWidth;};" +
        "  const tileSize=el=>{const r=el.getBoundingClientRect();return r.width>=24&&r.height>=24;};" +
        "  function participantTile(media){let node=media&&media.parentElement;for(let i=0;i<14&&node&&node!==document.body&&node!==document.documentElement;i++,node=node.parentElement){if(!tileSize(node))continue;const r=node.getBoundingClientRect();const ratio=r.width/Math.max(1,r.height);if(ratio>.30&&ratio<3.5)return node;}return null;}" +
        "  function mediaURL(el){const candidates=[el.currentSrc,el.src,el.getAttribute('src'),el.getAttribute('data-src'),el.getAttribute('data-original'),el.getAttribute('poster')];for(const raw of candidates){const src=(raw||'').trim();if(!src||/^(data:image\\/svg|blob:)/i.test(src))continue;if(/emoji|blank|placeholder|messenger_logo|favicon|static\\.xx/i.test(src))continue;if(/^(https?:|\\/|data:image\\/)/i.test(src))return src;}return '';}" +
        "  function callActive(){const txt=(document.body?.innerText||'').toLowerCase();const words=/participants|people in call|leave call|end call|call controls|কলের সদস্য/.test(txt);const videos=[...document.querySelectorAll('video')].some(v=>visible(v));const imgs=[...document.querySelectorAll('img')].some(i=>visible(i)&&participantTile(i));return words||videos;}" +
        "  function saveOriginal(tile){if(originals.has(tile))return;originals.set(tile,{backgroundImage:tile.style.backgroundImage,backgroundSize:tile.style.backgroundSize,backgroundPosition:tile.style.backgroundPosition,backgroundRepeat:tile.style.backgroundRepeat,classHad:tile.classList.contains('rocky-call-bg-active')});}" +
        "  function applyBackgrounds(){const bestByTile=new Map();" +
        "    for(const el of document.querySelectorAll('img, video[poster]')){const url=mediaURL(el);if(!url)continue;const tile=participantTile(el);if(!tile)continue;const r=el.getBoundingClientRect();if(r.width<18||r.height<18)continue;const area=r.width*r.height,prev=bestByTile.get(tile);if(!prev||area>prev.area)bestByTile.set(tile,{url,area});}" +
        "    for(const el of document.querySelectorAll('[style*=\"background-image\"]')){if(!tileSize(el)||bestByTile.has(el))continue;const bg=getComputedStyle(el).backgroundImage,m=bg.match(/url\\([\"']?(.*?)[\"']?\\)/);if(m&&m[1])bestByTile.set(el,{url:m[1],area:1});}" +
        "    for(const [tile,item] of bestByTile){if(!tile.isConnected||!item.url)continue;saveOriginal(tile);tile.classList.add('rocky-call-bg-active');tile.style.backgroundImage=`url(\"${item.url.replace(/\"/g,'%22')}\")`;tile.style.backgroundSize='cover';tile.style.backgroundPosition='center';tile.style.backgroundRepeat='no-repeat';}" +
        "  }" +
        "  function restoreBackgrounds(){for(const [tile,old] of originals){if(!tile?.isConnected)continue;tile.style.backgroundImage=old.backgroundImage;tile.style.backgroundSize=old.backgroundSize;tile.style.backgroundPosition=old.backgroundPosition;tile.style.backgroundRepeat=old.backgroundRepeat;if(!old.classHad)tile.classList.remove('rocky-call-bg-active');}originals.clear();}" +
        "  function update(){const active=callActive();button.style.display=active?'block':'none';" +
        "    if(active && !manualOverrideOff){activateBg();}else if(enabled && active){applyBackgrounds();}" +
        "    if(!active){manualOverrideOff=false;if(enabled)deactivateBg();}" +
        "  }" +
        "  function queueUpdate(){if(scanQueued)return;scanQueued=true;requestAnimationFrame(()=>{scanQueued=false;update();});}" +
        "  const observer=new MutationObserver(queueUpdate);observer.observe(document.documentElement,{childList:true,subtree:true,attributes:true,attributeFilter:['src','srcset','poster','class','style','aria-label']});" +
        "  window.addEventListener('resize',queueUpdate,{passive:true});setInterval(update,1500);update();" +
        "})();";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.messengerWebView);
        splashOverlay = findViewById(R.id.splashOverlay);

        requestCallPermissions();

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri == null) return true;
                if (isAllowedMessengerHost(uri.getHost())) {
                    return false; // Stay inside the same app home WebView
                }
                view.loadUrl(HOME_URL);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                view.evaluateJavascript(CALL_BG_SCRIPT, null);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                splashOverlay.setVisibility(View.GONE);
                view.evaluateJavascript(CALL_BG_SCRIPT, null);
            }
        });

        webView.loadUrl(HOME_URL);
    }

    private boolean isAllowedMessengerHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase();
        return h.equals("messenger.com") || h.endsWith(".messenger.com")
            || h.equals("facebook.com") || h.endsWith(".facebook.com")
            || h.equals("fb.com") || h.endsWith(".fb.com")
            || h.equals("fbcdn.net") || h.endsWith(".fbcdn.net");
    }

    private void requestCallPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            String[] perms = {Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO};
            boolean need = false;
            for (String p : perms) {
                if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                    need = true;
                    break;
                }
            }
            if (need) {
                ActivityCompat.requestPermissions(this, perms, PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
