package br.com.notapainel;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String PAGE = "file:///android_asset/index.html";
    private static final int OPEN = 100, SAVE = 101;
    private ValueCallback<Uri[]> fileCallback;
    private byte[] exportBytes;
    private WebView web;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(0xff101319);
        getWindow().setNavigationBarColor(0xff101319);
        web = new WebView(this);
        web.setBackgroundColor(0xff101319);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true);
        web.getSettings().setAllowFileAccessFromFileURLs(false);
        web.getSettings().setAllowUniversalAccessFromFileURLs(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.addJavascriptInterface(new ExportBridge(), "AndroidExport");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return !PAGE.equals(r.getUrl().toString()); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return !PAGE.equals(url); }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String url=r.getUrl().toString();
                if (PAGE.equals(url) || "content".equals(r.getUrl().getScheme()) || "blob".equals(r.getUrl().getScheme())) return null;
                return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback=callback;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { startActivityForResult(i,OPEN); } catch (Exception e) { fileCallback.onReceiveValue(null); fileCallback=null; toast("Não foi possível abrir o seletor de arquivos."); }
                return true;
            }
        });
        web.loadUrl(PAGE);
    }
    private void toast(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }
    private final class ExportBridge {
        @JavascriptInterface public void save(String name, String data, String mime) {
            if (data==null || data.length()>10_000_000 || name==null || !name.matches("notapainel-[a-z]+\\.(json|csv)")) return;
            runOnUiThread(() -> {
                if (exportBytes != null) { toast("Já existe uma exportação aberta."); return; }
                exportBytes=data.getBytes(StandardCharsets.UTF_8);
                Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(name.endsWith(".json")?"application/json":"text/csv");
                i.putExtra(Intent.EXTRA_TITLE,name);
                try { startActivityForResult(i,SAVE); } catch (Exception e) { exportBytes=null; toast("Não foi possível salvar o arquivo."); }
            });
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if (request==OPEN && fileCallback!=null) {
            Uri uri=result==RESULT_OK && data!=null?data.getData():null;
            fileCallback.onReceiveValue(uri==null?null:new Uri[]{uri});fileCallback=null;
        } else if (request==SAVE) {
            byte[] bytes=exportBytes; exportBytes=null;
            if (result==RESULT_OK && data!=null && data.getData()!=null && bytes!=null) {
                try (OutputStream out=getContentResolver().openOutputStream(data.getData(),"w")) {
                    if(out==null) throw new IllegalStateException("Saída indisponível");
                    out.write(bytes);toast("Arquivo exportado.");
                } catch(Exception e) { toast("Falha ao exportar o arquivo."); }
            }
        }
    }
    @Override protected void onDestroy() {
        if(fileCallback!=null){fileCallback.onReceiveValue(null);fileCallback=null;}
        if(web!=null){web.removeJavascriptInterface("AndroidExport");web.destroy();}
        super.onDestroy();
    }
}
