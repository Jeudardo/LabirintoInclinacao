package com.labirintotilt.game.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.labirintotilt.game.R;
import com.labirintotilt.game.model.CatalogoLoja;
import com.labirintotilt.game.util.GamePrefs;
import com.labirintotilt.game.view.PreviewCosmeticoView;

import java.util.HashMap;
import java.util.Map;

/** Loja de cosméticos e itens consumíveis. */
public class ShopActivity extends AppCompatActivity {

    private TextView txtMoedasLoja;
    private LinearLayout linearLoja;
    private ScrollView scrollLoja;

    private final Map<Integer, Integer> rolagemHorizontal = new HashMap<>();
    private int indiceSecao = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        txtMoedasLoja = findViewById(R.id.txtMoedasLoja);
        linearLoja = findViewById(R.id.linearLoja);
        scrollLoja = findViewById(R.id.scrollLoja);
        View btnVoltar = findViewById(R.id.btnVoltarLoja);

        btnVoltar.setOnClickListener(v -> finish());
        montarLoja();
    }

    @Override
    protected void onResume() {
        super.onResume();
        montarLoja();
    }

    private void montarLoja() {
        int rolagem = scrollLoja == null ? 0 : scrollLoja.getScrollY();
        linearLoja.removeAllViews();
        atualizarMoedas();
        indiceSecao = 0;

        adicionarSecao("🎨 Bolinhas",
                "Cores por 5 moedas e texturas por 10.",
                CatalogoLoja.getBolas());

        adicionarSecao("✨ Rastros",
                "Um rastro divertido atrás da bolinha. 10 moedas cada.",
                CatalogoLoja.getRastros());

        adicionarSecao("🗺️ Temas do mapa",
                "Piso, paredes, buracos e estrela com outra cara. 20 moedas cada.",
                CatalogoLoja.getTemas());

        adicionarSecao("🎒 Itens de fase",
                "Consumíveis para usar durante o labirinto. 2 moedas cada.",
                CatalogoLoja.getItens());

        scrollLoja.post(() -> scrollLoja.scrollTo(0, rolagem));
    }

    private void adicionarSecao(String titulo, String subtitulo,
                                java.util.List<? extends CatalogoLoja.Item> itens) {
        TextView txtTitulo = new TextView(this);
        txtTitulo.setText(titulo);
        txtTitulo.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        txtTitulo.setTextSize(18f);
        txtTitulo.setTypeface(txtTitulo.getTypeface(), android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams paramsTitulo = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        paramsTitulo.topMargin = dp(18);
        linearLoja.addView(txtTitulo, paramsTitulo);

        TextView txtSubtitulo = new TextView(this);
        txtSubtitulo.setText(subtitulo);
        txtSubtitulo.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        txtSubtitulo.setTextSize(12f);
        LinearLayout.LayoutParams paramsSub = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        paramsSub.topMargin = dp(2);
        paramsSub.bottomMargin = dp(10);
        linearLoja.addView(txtSubtitulo, paramsSub);

        HorizontalScrollView rolagem = new HorizontalScrollView(this);
        rolagem.setHorizontalScrollBarEnabled(false);
        rolagem.setClipToPadding(false);
        rolagem.setPadding(0, 0, dp(4), dp(4));
        rolagem.setOverScrollMode(View.OVER_SCROLL_NEVER);

        final int secaoAtual = indiceSecao++;
        int scrollAnterior = rolagemHorizontal.containsKey(secaoAtual)
                ? rolagemHorizontal.get(secaoAtual) : 0;
        rolagem.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) ->
                rolagemHorizontal.put(secaoAtual, scrollX));

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        linha.setGravity(Gravity.TOP);
        rolagem.addView(linha, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT,
                HorizontalScrollView.LayoutParams.WRAP_CONTENT));

        for (CatalogoLoja.Item item : itens) {
            linha.addView(criarCard(item, linha));
        }

        linearLoja.addView(rolagem, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        if (scrollAnterior > 0) {
            rolagem.post(() -> rolagem.scrollTo(scrollAnterior, 0));
        }
    }

    private View criarCard(CatalogoLoja.Item item, LinearLayout pai) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View card = inflater.inflate(R.layout.item_loja, pai, false);

        PreviewCosmeticoView preview = card.findViewById(R.id.previewItemLoja);
        TextView txtNome = card.findViewById(R.id.txtNomeItemLoja);
        TextView txtDetalhe = card.findViewById(R.id.txtDetalheItemLoja);
        TextView txtPreco = card.findViewById(R.id.txtPrecoItemLoja);
        MaterialButton btnAcao = card.findViewById(R.id.btnAcaoItemLoja);

        preview.setItem(item);
        txtNome.setText(item.nome);
        txtPreco.setTextColor(ContextCompat.getColor(this, R.color.coin_dark));

        if (CatalogoLoja.CAT_ITEM.equals(item.categoria)) {
            CatalogoLoja.Utilizavel utilizavel = (CatalogoLoja.Utilizavel) item;
            int estoque = GamePrefs.getConsumivel(this, item.id);
            txtDetalhe.setText(utilizavel.descricao);
            txtPreco.setText(item.preco + " moedas  •  você tem " + estoque);
            btnAcao.setText("Comprar");
            btnAcao.setEnabled(true);
            btnAcao.setOnClickListener(v -> comprarConsumivel(item));
            return card;
        }

        boolean equipado = estaEquipado(item);
        boolean possuido = GamePrefs.isPossuido(this, item.id);

        switch (item.categoria) {
            case CatalogoLoja.CAT_BOLA:
                txtDetalhe.setText("Muda a cor e o estilo da bolinha.");
                break;
            case CatalogoLoja.CAT_RASTRO:
                txtDetalhe.setText("Deixa um rastro enquanto ela rola.");
                break;
            default:
                txtDetalhe.setText("Renova o visual do labirinto.");
                break;
        }

        if (item.preco <= 0) {
            txtPreco.setText("Grátis");
        } else {
            txtPreco.setText(item.preco + " moedas");
        }

        if (equipado) {
            btnAcao.setText("Equipado");
            btnAcao.setEnabled(false);
            btnAcao.setAlpha(0.75f);
        } else if (possuido) {
            btnAcao.setText("Equipar");
            btnAcao.setEnabled(true);
            btnAcao.setAlpha(1f);
            btnAcao.setOnClickListener(v -> {
                equipar(item);
                montarLoja();
            });
        } else {
            btnAcao.setText("Comprar");
            btnAcao.setEnabled(true);
            btnAcao.setAlpha(1f);
            btnAcao.setOnClickListener(v -> comprarCosmetico(item));
        }

        return card;
    }

    private void comprarConsumivel(CatalogoLoja.Item item) {
        if (!GamePrefs.gastarMoedas(this, item.preco)) {
            avisarMoedasInsuficientes(item);
            return;
        }
        GamePrefs.adicionarConsumivel(this, item.id, 1);
        Toast.makeText(this, item.nome + " adicionado à mochila!",
                Toast.LENGTH_SHORT).show();
        montarLoja();
    }

    private void comprarCosmetico(CatalogoLoja.Item item) {
        if (!GamePrefs.gastarMoedas(this, item.preco)) {
            avisarMoedasInsuficientes(item);
            return;
        }
        GamePrefs.marcarPossuido(this, item.id);
        aplicarEquipamento(item);
        Toast.makeText(this, item.nome + " comprado e equipado!",
                Toast.LENGTH_SHORT).show();
        montarLoja();
    }

    private void avisarMoedasInsuficientes(CatalogoLoja.Item item) {
        Toast.makeText(this,
                "Faltam moedas para comprar " + item.nome + ". Jogue mais fases!",
                Toast.LENGTH_SHORT).show();
    }

    private void equipar(CatalogoLoja.Item item) {
        aplicarEquipamento(item);
        String mensagem;
        switch (item.categoria) {
            case CatalogoLoja.CAT_BOLA:
                mensagem = item.nome + " equipada!";
                break;
            case CatalogoLoja.CAT_RASTRO:
                mensagem = item.nome + " equipado!";
                break;
            case CatalogoLoja.CAT_TEMA:
                mensagem = item.nome + " aplicado!";
                break;
            default:
                return;
        }
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }

    private void aplicarEquipamento(CatalogoLoja.Item item) {
        switch (item.categoria) {
            case CatalogoLoja.CAT_BOLA:
                GamePrefs.setBolaEquipada(this, item.id);
                break;
            case CatalogoLoja.CAT_RASTRO:
                GamePrefs.setRastroEquipado(this, item.id);
                break;
            case CatalogoLoja.CAT_TEMA:
                GamePrefs.setTemaEquipado(this, item.id);
                break;
            default:
                break;
        }
    }

    private boolean estaEquipado(CatalogoLoja.Item item) {
        switch (item.categoria) {
            case CatalogoLoja.CAT_BOLA:
                return item.id.equals(GamePrefs.getBolaEquipada(this));
            case CatalogoLoja.CAT_RASTRO:
                return item.id.equals(GamePrefs.getRastroEquipado(this));
            case CatalogoLoja.CAT_TEMA:
                return item.id.equals(GamePrefs.getTemaEquipado(this));
            default:
                return false;
        }
    }

    private void atualizarMoedas() {
        txtMoedasLoja.setText(String.valueOf(GamePrefs.getMoedas(this)));
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }
}
