package br.com.monteiro.erp;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String APP_URL = "https://appassets.androidplatform.net/assets/index.html";
    private static final int FILE_OPEN = 101;
    private static final int FILE_SAVE = 102;
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private byte[] pendingExport;
    private String pendingName;
    private String pendingMime;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        web = new WebView(this);
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        web.addJavascriptInterface(new ExportBridge(), "AndroidNative");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("appassets.androidplatform.net".equals(uri.getHost())
                    && "https".equals(uri.getScheme())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                catch (Exception e) { Toast.makeText(MainActivity.this, "Não foi possível abrir o link.", Toast.LENGTH_LONG).show(); }
                return true;
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (!url.startsWith("https://appassets.androidplatform.net/assets/")) return;
                // Intercepta downloads locais para abrir o seletor de salvamento do Android.
                String script = "(function(){document.addEventListener('click',function(e){"
                    + "var a=e.target.closest&&e.target.closest('a[download]');"
                    + "if(!a)return;e.preventDefault();e.stopPropagation();"
                    + "fetch(a.href).then(function(r){return r.blob();}).then(function(b){"
                    + "var f=new FileReader();f.onload=function(){AndroidNative.saveData(a.download||'arquivo',f.result);};"
                    + "f.readAsDataURL(b);}).catch(function(){alert('Não foi possível exportar o arquivo.');});"
                    + "},true);})();";
                v.evaluateJavascript(script, null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view,
                ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    Intent intent = params.createIntent();
                    startActivityForResult(intent, FILE_OPEN);
                    return true;
                } catch (ActivityNotFoundException e) {
                    fileCallback = null;
                    Toast.makeText(MainActivity.this, "Nenhum seletor de arquivos disponível.", Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        });
        web.loadUrl(APP_URL);
    }

    private final class ExportBridge {
        @JavascriptInterface public void saveData(String name, String dataUrl) {
            if (dataUrl == null || !dataUrl.startsWith("data:")) return;
            try {
                int comma = dataUrl.indexOf(',');
                if (comma < 0) return;
                String header = dataUrl.substring(5, comma);
                int separator = header.indexOf(';');
                String mime = separator >= 0 ? header.substring(0, separator) : header;
                if (mime.isEmpty()) mime = "application/octet-stream";
                byte[] bytes;
                if (header.contains(";base64")) bytes = Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT);
                else bytes = Uri.decode(dataUrl.substring(comma + 1)).getBytes(StandardCharsets.UTF_8);
                if (bytes.length > 15_000_000) throw new IllegalArgumentException("Arquivo acima de 15 MB.");
                String finalMime = mime;
                runOnUiThread(() -> openSave(name, finalMime, bytes));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Falha ao preparar o arquivo.", Toast.LENGTH_LONG).show());
            }
        }
    }

    private void openSave(String name, String mime, byte[] bytes) {
        pendingExport = bytes;
        pendingMime = mime;
        pendingName = (name == null || name.trim().isEmpty()) ? "backup.json" : name;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(pendingMime);
        intent.putExtra(Intent.EXTRA_TITLE, pendingName);
        try { startActivityForResult(intent, FILE_SAVE); }
        catch (Exception e) { Toast.makeText(this, "Não foi possível selecionar o destino.", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_OPEN) {
            if (fileCallback != null) {
                fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
                fileCallback = null;
            }
        } else if (requestCode == FILE_SAVE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingExport != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    if (out != null) {
                        out.write(pendingExport);
                        Toast.makeText(this, "Arquivo salvo com sucesso.", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Falha ao salvar. Tente novamente.", Toast.LENGTH_LONG).show();
                }
            }
            pendingExport = null;
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
