package com.labirintotilt.game.activities;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.labirintotilt.game.R;
import com.labirintotilt.game.model.LabirintoGerador;
import com.labirintotilt.game.util.GamePrefs;

/** Grade de fases com bloqueio progressivo. */
public class FasesAdapter extends BaseAdapter {

    private final Context context;
    private final LayoutInflater inflater;

    public FasesAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return LabirintoGerador.TOTAL_NIVEIS;
    }

    @Override
    public Object getItem(int position) {
        return position + 1;
    }

    @Override
    public long getItemId(int position) {
        return position + 1;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_fase, parent, false);
        }

        TextView txtNumero = view.findViewById(R.id.txtNumeroFase);
        TextView txtStatus = view.findViewById(R.id.txtStatusFase);

        int nivel = position + 1;
        boolean desbloqueado = GamePrefs.isNivelDesbloqueado(context, nivel);
        boolean concluido = nivel <= GamePrefs.getNivelConcluido(context);

        GradientDrawable fundo = new GradientDrawable();
        fundo.setCornerRadius(dp(18));
        if (!desbloqueado) {
            fundo.setColor(ContextCompat.getColor(context, R.color.level_locked));
            fundo.setStroke(dp(1), 0x1A2B2140);
        } else {
            fundo.setColor(corDaFaixa(nivel));
            fundo.setStroke(concluido ? dp(3) : dp(1),
                    concluido ? ContextCompat.getColor(context, R.color.coin_gold) : 0x33FFFFFF);
        }
        view.setBackground(fundo);
        view.setAlpha(desbloqueado ? 1f : 0.75f);

        txtNumero.setText(String.valueOf(nivel));
        txtNumero.setTextColor(desbloqueado
                ? Color.WHITE
                : ContextCompat.getColor(context, R.color.text_secondary));

        if (concluido) {
            txtStatus.setText("✓");
            txtStatus.setTextColor(ContextCompat.getColor(context, R.color.coin_gold));
        } else if (!desbloqueado) {
            txtStatus.setText("🔒");
            txtStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        } else {
            txtStatus.setText("");
        }

        return view;
    }

    private int corDaFaixa(int nivel) {
        if (nivel <= 5) {
            return ContextCompat.getColor(context, R.color.level_easy);
        }
        if (nivel <= 15) {
            return ContextCompat.getColor(context, R.color.level_medium);
        }
        if (nivel <= 25) {
            return ContextCompat.getColor(context, R.color.level_hard);
        }
        return ContextCompat.getColor(context, R.color.level_insane);
    }

    private int dp(int valor) {
        return (int) (valor * context.getResources().getDisplayMetrics().density);
    }
}
