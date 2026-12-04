
package br.com.danielfelipe.etiquetaspro;

import android.app.Activity;
import android.os.Bundle;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {

    private TextView status;
    private TextView codigo;
    private BroadcastReceiver leitorReceiver;

    private static final String SCAN_ACTION =
            "android.intent.ACTION_DECODE_DATA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        criarInterface();
        configurarLeitor();
        receberLeitura(getIntent());
    }

    private void criarInterface() {

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setGravity(Gravity.CENTER);
        tela.setPadding(32, 48, 32, 32);
        tela.setBackgroundColor(Color.rgb(16, 20, 29));

        TextView titulo = new TextView(this);
        titulo.setText("ETIQUETAS PRO");
        titulo.setTextColor(Color.WHITE);
        titulo.setTextSize(28);
        titulo.setGravity(Gravity.CENTER);
        tela.addView(titulo);

        TextView descricao = new TextView(this);
        descricao.setText("Impressão de etiquetas oficiais");
        descricao.setTextColor(Color.LTGRAY);
        descricao.setTextSize(16);
        descricao.setGravity(Gravity.CENTER);
        tela.addView(descricao);

        Button escanear = new Button(this);
        escanear.setText("USE O LEITOR DO DT50");
        tela.addView(escanear);

        codigo = new TextView(this);
        codigo.setText("Código: aguardando leitura");
        codigo.setTextColor(Color.WHITE);
        codigo.setTextSize(18);
        codigo.setPadding(0, 35, 0, 20);
        tela.addView(codigo);

        status = new TextView(this);
        status.setText("Aguardando leitura do produto...");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(16);
        tela.addView(status);

        Button imprimir = new Button(this);
        imprimir.setText("IMPRIMIR NA ZEBRA ZT411");
        imprimir.setEnabled(false);
        tela.addView(imprimir);

        setContentView(tela);
    }

    private void configurarLeitor() {

        leitorReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                receberLeitura(intent);
            }
        };

        IntentFilter filtro = new IntentFilter(SCAN_ACTION);

        ContextCompat.registerReceiver(
                this,
                leitorReceiver,
                filtro,
                ContextCompat.RECEIVER_EXPORTED
        );
    }

    private void receberLeitura(Intent intent) {

        if (intent == null) return;

        String valor = intent.getStringExtra("barcode_string");

        if (valor == null || valor.trim().isEmpty()) {
            Object bruto = intent.getExtras() != null
                    ? intent.getExtras().get("barcode") : null;

            if (bruto instanceof byte[]) {
                valor = new String((byte[]) bruto);
            } else if (bruto != null) {
                valor = bruto.toString();
            }
        }

        if (valor != null && !valor.trim().isEmpty()) {
            codigo.setText("Código: " + valor.trim());
            status.setText("Código recebido! Aguardando consulta ao sistema Atacadão.");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        receberLeitura(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (leitorReceiver != null) {
            unregisterReceiver(leitorReceiver);
        }
    }
}
