package com.labirintotilt.game.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.labirintotilt.game.model.CatalogoLoja;
import com.labirintotilt.game.model.LabirintoGerador;

/**
 * Persistência local das preferências do jogador: nome, avatar, moedas,
 * itens comprados, cosméticos equipados, utilizáveis e progresso das fases.
 */
public final class GamePrefs {

    public static final String PREFS_NAME = "labirinto_tilt_prefs";

    private static final String K_MOEDAS = "moedas";
    private static final String K_NOME = "nome_jogador";
    private static final String K_FOTO = "caminho_foto";
    private static final String K_USAR_FOTO = "usar_foto_bolinha";
    private static final String K_NIVEL_DESBLOQUEADO = "nivel_desbloqueado";
    private static final String K_NIVEL_CONCLUIDO = "nivel_concluido";

    private static final String K_BOLA = "bola_equipada";
    private static final String K_RASTRO = "rastro_equipado";
    private static final String K_TEMA = "tema_equipado";

    private static final String PREFIXO_COMPRADO = "comprado_";
    private static final String PREFIXO_CONSUMIVEL = "consumivel_";

    public static final String ITEM_MARTELO = "martelo";
    public static final String ITEM_PEDRA = "pedra";
    public static final String ITEM_COLA = "cola";

    private GamePrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- moedas

    public static int getMoedas(Context context) {
        return prefs(context).getInt(K_MOEDAS, 0);
    }

    public static void adicionarMoedas(Context context, int quantidade) {
        if (quantidade <= 0) {
            return;
        }
        prefs(context).edit()
                .putInt(K_MOEDAS, getMoedas(context) + quantidade)
                .apply();
    }

    public static boolean gastarMoedas(Context context, int quantidade) {
        int atual = getMoedas(context);
        if (quantidade <= 0 || atual < quantidade) {
            return false;
        }
        prefs(context).edit().putInt(K_MOEDAS, atual - quantidade).apply();
        return true;
    }

    // ---------------------------------------------------------------- perfil

    public static String getNome(Context context) {
        return prefs(context).getString(K_NOME, "Jogador");
    }

    public static boolean temNomeDefinido(Context context) {
        String nome = prefs(context).getString(K_NOME, null);
        return nome != null && !nome.trim().isEmpty();
    }

    public static void setNome(Context context, String nome) {
        prefs(context).edit().putString(K_NOME, nome == null ? "Jogador" : nome.trim()).apply();
    }

    public static String getCaminhoFoto(Context context) {
        return prefs(context).getString(K_FOTO, null);
    }

    public static void setCaminhoFoto(Context context, String caminho) {
        prefs(context).edit().putString(K_FOTO, caminho).apply();
    }

    public static boolean isUsarFotoNaBolinha(Context context) {
        return prefs(context).getBoolean(K_USAR_FOTO, true);
    }

    public static void setUsarFotoNaBolinha(Context context, boolean usar) {
        prefs(context).edit().putBoolean(K_USAR_FOTO, usar).apply();
    }

    // -------------------------------------------------------------- progresso

    public static int getNivelDesbloqueado(Context context) {
        return prefs(context).getInt(K_NIVEL_DESBLOQUEADO, 1);
    }

    public static int getNivelConcluido(Context context) {
        return prefs(context).getInt(K_NIVEL_CONCLUIDO, 0);
    }

    public static void concluirNivel(Context context, int nivel) {
        int proximo = Math.min(LabirintoGerador.TOTAL_NIVEIS, nivel + 1);
        int concluido = Math.max(getNivelConcluido(context), nivel);
        prefs(context).edit()
                .putInt(K_NIVEL_DESBLOQUEADO, Math.max(proximo, getNivelDesbloqueado(context)))
                .putInt(K_NIVEL_CONCLUIDO, concluido)
                .apply();
    }

    public static boolean isNivelDesbloqueado(Context context, int nivel) {
        return nivel >= 1 && nivel <= getNivelDesbloqueado(context);
    }

    // ------------------------------------------------------------- cosméticos

    public static boolean isPossuido(Context context, String idItem) {
        CatalogoLoja.Item item = CatalogoLoja.getItem(idItem);
        if (item == null) {
            return false;
        }
        if (item.preco <= 0) {
            return true;
        }
        return prefs(context).getBoolean(PREFIXO_COMPRADO + idItem, false);
    }

    public static void marcarPossuido(Context context, String idItem) {
        prefs(context).edit().putBoolean(PREFIXO_COMPRADO + idItem, true).apply();
    }

    public static String getBolaEquipada(Context context) {
        return prefs(context).getString(K_BOLA, "bola_classica");
    }

    public static void setBolaEquipada(Context context, String id) {
        prefs(context).edit().putString(K_BOLA, id).apply();
    }

    public static String getRastroEquipado(Context context) {
        return prefs(context).getString(K_RASTRO, "rastro_nenhum");
    }

    public static void setRastroEquipado(Context context, String id) {
        prefs(context).edit().putString(K_RASTRO, id).apply();
    }

    public static String getTemaEquipado(Context context) {
        return prefs(context).getString(K_TEMA, "tema_classico");
    }

    public static void setTemaEquipado(Context context, String id) {
        prefs(context).edit().putString(K_TEMA, id).apply();
    }

    // ------------------------------------------------------------ utilizáveis

    public static int getConsumivel(Context context, String id) {
        return prefs(context).getInt(PREFIXO_CONSUMIVEL + id, 0);
    }

    public static void adicionarConsumivel(Context context, String id, int quantidade) {
        if (quantidade <= 0) {
            return;
        }
        prefs(context).edit()
                .putInt(PREFIXO_CONSUMIVEL + id, getConsumivel(context, id) + quantidade)
                .apply();
    }

    public static boolean consumir(Context context, String id) {
        int atual = getConsumivel(context, id);
        if (atual <= 0) {
            return false;
        }
        prefs(context).edit()
                .putInt(PREFIXO_CONSUMIVEL + id, atual - 1)
                .apply();
        return true;
    }
}
