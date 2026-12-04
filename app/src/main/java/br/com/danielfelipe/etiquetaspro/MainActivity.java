
package br.com.danielfelipe.etiquetaspro;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private TextView status;
    private TextView codigo;
    private EditText campoLeitura;
    private EditText campoIP;
    private EditText campoPorta;
    private EditText campoQuantidade;

    private Button botaoTeste;
    private Button imprimir;

    private BroadcastReceiver leitorReceiver;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String SCAN_ACTION =
            "android.intent.ACTION_DECODE_DATA";

    private boolean impressoraConectada = false;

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
        tela.setPadding(28, 35, 28, 25);
        tela.setBackgroundColor(Color.rgb(16, 20, 29));

        TextView titulo = new TextView(this);
        titulo.setText("ETIQUETAS PRO");
        titulo.setTextColor(Color.WHITE);
        titulo.setTextSize(27);
        titulo.setGravity(Gravity.CENTER);
        tela.addView(titulo);

        TextView descricao = new TextView(this);
        descricao.setText("Impressão de etiquetas oficiais");
        descricao.setTextColor(Color.LTGRAY);
        descricao.setTextSize(16);
        descricao.setGravity(Gravity.CENTER);
        descricao.setPadding(0, 5, 0, 25);
        tela.addView(descricao);

        adicionarTitulo(tela, "LEITURA DO PRODUTO");

        campoLeitura = criarCampo("Aguardando código de barras...");
        campoLeitura.setSingleLine(true);
        campoLeitura.setShowSoftInputOnFocus(false);
        campoLeitura.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        tela.addView(campoLeitura);

        codigo = criarTexto("Código: aguardando leitura", 17);
        codigo.setPadding(0, 12, 0, 5);
        tela.addView(codigo);

        status = criarTexto(
                "Aguardando leitura do produto...", 14);
        status.setTextColor(Color.LTGRAY);
        status.setPadding(0, 5, 0, 20);
        tela.addView(status);

        adicionarTitulo(tela, "CONFIGURAÇÃO DA ZEBRA ZT411");

        campoIP = criarCampo("IP da impressora");
        campoIP.setText("10.120.24.26");
        campoIP.setSingleLine(true);
        campoIP.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT);
        tela.addView(campoIP);

        campoPorta = criarCampo("Porta TCP");
        campoPorta.setText("9100");
        campoPorta.setSingleLine(true);
        campoPorta.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        tela.addView(campoPorta);

        campoQuantidade = criarCampo("Quantidade de cópias");
        campoQuantidade.setText("1");
        campoQuantidade.setSingleLine(true);
        campoQuantidade.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        tela.addView(campoQuantidade);

        botaoTeste = new Button(this);
        botaoTeste.setText("TESTAR CONEXÃO COM A ZEBRA");
        botaoTeste.setOnClickListener(v -> testarConexao());
        tela.addView(botaoTeste);

        imprimir = new Button(this);
        imprimir.setText("IMPRIMIR ETIQUETA OFICIAL");
        imprimir.setEnabled(false);
        tela.addView(imprimir);

        TextView observacao = criarTexto(
                "A impressão será liberada após a integração " +
                "com os dados oficiais da etiqueta do Atacadão.",
                12
        );
        observacao.setTextColor(Color.LTGRAY);
        observacao.setPadding(0, 15, 0, 0);
        tela.addView(observacao);

        setContentView(tela);
        campoLeitura.requestFocus();
    }

    private void adicionarTitulo(
            LinearLayout tela, String texto) {

        TextView titulo = criarTexto(texto, 15);
        titulo.setTextColor(Color.rgb(100, 160, 255));
        titulo.setPadding(0, 15, 0, 10);
        tela.addView(titulo);
    }

    private TextView criarTexto(String texto, int tamanho) {

        TextView view = new TextView(this);
        view.setText(texto);
        view.setTextColor(Color.WHITE);
        view.setTextSize(tamanho);
        return view;
    }

    private EditText criarCampo(String dica) {

        EditText campo = new EditText(this);
        campo.setHint(dica);
        campo.setHintTextColor(Color.LTGRAY);
        campo.setTextColor(Color.WHITE);
        campo.setTextSize(16);
        campo.setPadding(12, 8, 12, 8);
        return campo;
    }

    private void testarConexao() {

        String ip = campoIP.getText().toString().trim();
        String portaTexto =
                campoPorta.getText().toString().trim();

        if (ip.isEmpty() || portaTexto.isEmpty()) {
            status.setText("Informe o IP e a porta da impressora.");
            return;
        }

        final int porta;

        try {
            porta = Integer.parseInt(portaTexto);

            if (porta < 1 || porta > 65535) {
                status.setText("Porta inválida.");
                return;
            }

        } catch (NumberFormatException e) {
            status.setText("Informe uma porta válida.");
            return;
        }

        botaoTeste.setEnabled(false);
        botaoTeste.setText("TESTANDO...");
        status.setText("Tentando conectar à Zebra...");

        impressoraConectada = false;
        imprimir.setEnabled(false);

        executor.execute(() -> {

            boolean conectado = false;
            String mensagem;

            try (Socket socket = new Socket()) {

                socket.connect(
                        new InetSocketAddress(ip, porta),
                        4000
                );

                conectado = true;
                mensagem = "Conexão estabelecida com a Zebra!";

            } catch (Exception e) {

                mensagem = "Falha na conexão: " +
                        e.getMessage();
            }

            final boolean resultado = conectado;
            final String resultadoMensagem = mensagem;

            handler.post(() -> {

                impressoraConectada = resultado;

                status.setText(resultadoMensagem);

                botaoTeste.setEnabled(true);
                botaoTeste.setText(
                        "TESTAR CONEXÃO COM A ZEBRA"
                );

                if (resultado) {
                    status.setTextColor(
                            Color.rgb(100, 220, 130)
                    );
                } else {
                    status.setTextColor(
                            Color.rgb(255, 100, 100)
                    );
                }

                // A conexão sozinha não libera impressão.
                // É necessário carregar a etiqueta oficial.
                imprimir.setEnabled(false);
            });
        });
    }

    private void configurarLeitor() {

        leitorReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(
                    Context context, Intent intent) {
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

        String valor =
                intent.getStringExtra("barcode_string");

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
                campoLeitura.setSelection(
                        campoLeitura.length()
                );

                codigo.setText("Código: " + codigoLido);

                status.setText(
                        "Código recebido! Aguardando consulta " +
                        "ao sistema Atacadão."
                );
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

        executor.shutdownNow();
    }
}

