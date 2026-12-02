package br.edu.uemg.labirintoinclinacao.activities;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.util.List;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.model.RecordeModel;

/**
 * Adapter baseado em ArrayAdapter para exibir os recordes do SQLite na ListView.
 */
public class RecordeAdapter extends ArrayAdapter<RecordeModel> {

    public RecordeAdapter(@NonNull Context context, @NonNull List<RecordeModel> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_recorde, parent, false);
        }

        RecordeModel recorde = getItem(position);
        if (recorde != null) {
            TextView txtPosicao = itemView.findViewById(R.id.txtPosicaoItem);
            ImageView imgAvatar = itemView.findViewById(R.id.imgAvatarItem);
            TextView txtNome = itemView.findViewById(R.id.txtNomeItem);
            TextView txtDetalhes = itemView.findViewById(R.id.txtDetalhesItem);
            TextView txtTempo = itemView.findViewById(R.id.txtTempoItem);

            txtPosicao.setText("#" + (position + 1));
            txtNome.setText(recorde.getNomeJogador());
            txtDetalhes.setText(recorde.getFase() + " • " + recorde.getDataHora());
            txtTempo.setText(recorde.getTempoFormatado());

            String caminhoFoto = recorde.getCaminhoFoto();
            if (caminhoFoto != null && !caminhoFoto.isEmpty()) {
                File arquivo = new File(caminhoFoto);
                if (arquivo.exists()) {
                    imgAvatar.setImageURI(Uri.fromFile(arquivo));
                } else {
                    imgAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
                }
            } else {
                imgAvatar.setImageResource(R.drawable.ic_avatar_placeholder);
            }
        }

        return itemView;
    }
}
