package com.rservasroma.admin;

import android.os.Bundle;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;

// «Atrás» de Android: dentro del panel cierra la ventana abierta o vuelve a la pantalla anterior
// (utils/atras-ventanas.js); en «Hoy» y en las pantallas de entrada sale de la app, como siempre.
public class MainActivity extends BridgeActivity {
    // En la entrada, la configuración inicial y «sin conexión» no se retrocede: la página anterior volvería a
    // mandar aquí y no se podría salir. tests/apk-atras.test.js ejecuta esta regla.
    private static final String HAY_ATRAS = "(function(){"
        + "var p=location.pathname,f=p.split('/').pop();"
        + "if(p.indexOf('/finanzas/')<0&&/^(|index\\.html|admin-login\\.html|setup-wizard\\.html|offline-panel\\.html)$/.test(f))return false;"
        + "if(f==='admin.html')return !!((window.ventanasAbiertas&&ventanasAbiertas().length)||(history.state&&history.state.adminHondo));"
        + "return true;})()";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView web = getBridge().getWebView();
                web.evaluateJavascript(HAY_ATRAS, hay -> {
                    if ("true".equals(hay) && web.canGoBack()) {
                        web.goBack();
                        return;
                    }
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                });
            }
        });
    }
}
