
package br.com.danielfelipe.etiquetaspro;

import android.app.Activity;
import android.os.Bundle;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {

    private TextView status;
    private TextView codigo;
    private EditText campoLeitura;
    private Button imprimir;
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

        TextView instrucao = new TextView(this);
        instrucao.setText("USE O LEITOR DO DT50");
        instrucao.setTextColor(Color.WHITE);
        instrucao.setGravity(Gravity.CENTER);
        instrucao.setPadding(12, 25, 12, 25);
        tela.addView(instrucao);

        campoLeitura = new EditText(this);
        campoLeitura.setSingleLine(true);
        campoLeitura.setTextColor(Color.WHITE);
        campoLeitura.setHintTextColor(Color.LTGRAY);
        campoLeitura.setHint("Aguardando código de barras...");
        campoLeitura.setTextSize(18);
        campoLeitura.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        campoLeitura.setShowSoftInputOnFocus(false);

        LinearLayout.LayoutParams campoParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        tela.addView(campoLeitura, campoParams);

        codigo = new TextView(this);
        codigo.setText("Código: aguardando leitura");
        codigo.setTextColor(Color.WHITE);
        codigo.setTextSize(18);
        codigo.setPadding(0, 25, 0, 15);
        tela.addView(codigo);

        status = new TextView(this);
        status.setText("Aguardando leitura do produto...");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(16);
        tela.addView(status);

        imprimir = new Button(this);
        imprimir.setText("IMPRIMIR NA ZEBRA ZT411");
        imprimir.setEnabled(false);
        tela.addView(imprimir);

        setContentView(tela);

        campoLeitura.requestFocus();

        campoLeitura.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                String valor = s.toString().trim();

                if (!valor.isEmpty()) {
                    atualizarCodigo(valor);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        campoLeitura.setOnEditorActionListener((v, actionId, event) -> {

            if (actionId == EditorInfo.IME_ACTION_DONE ||
                    actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null &&
                    event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {

                finalizarLeitura();
                return true;
            }

            return false;
        });

        campoLeitura.setOnKeyListener((v, keyCode, event) -> {

            if (keyCode == KeyEvent.KEYCODE_ENTER &&
                    event.getAction() == KeyEvent.ACTION_UP) {

                finalizarLeitura();
                return true;
            }

            return false;
        });
    }

    private void finalizarLeitura() {

        String valor = campoLeitura.getText().toString().trim();

        if (!valor.isEmpty()) {
            atualizarCodigo(valor);
            status.setText(
                    "Código recebido! Aguardando consulta ao sistema Atacadão."
            );
        }
    }

    private void atualizarCodigo(String valor) {

        codigo.setText("Código: " + valor);

        status.setText(
                "Código recebido! Aguardando consulta ao sistema Atacadão."
        );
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
            valor = intent.getStringExtra("barcode");
        }

        if (valor == null || valor.trim().isEmpty()) {

            Object bruto = intent.getExtras() != null
                    ? intent.getExtras().get("barcode")
                    : null;

            if (bruto instanceof byte[]) {
                valor = new String((byte[]) bruto);
            } else if (bruto != null) {
                valor = bruto.toString();
            }
        }

        if (valor != null && !valor.trim().isEmpty()) {

            String codigoLido = valor.trim();

            runOnUiThread(() -> {
                campoLeitura.setText(codigoLido);
                campoLeitura.setSelection(campoLeitura.length());
                atualizarCodigo(codigoLido);
            });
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
            leitorReceiver = null;
        }
    }
}
