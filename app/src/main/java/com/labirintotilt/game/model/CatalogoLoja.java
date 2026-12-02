package com.labirintotilt.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Catálogo com tudo o que pode ser comprado na loja:
 * bolinhas, rastros, temas do mapa e itens utilizáveis.
 */
public final class CatalogoLoja {

    public static final String CAT_BOLA = "bola";
    public static final String CAT_RASTRO = "rastro";
    public static final String CAT_TEMA = "tema";
    public static final String CAT_ITEM = "item";

    public static final String PADRAO_NENHUM = "nenhum";
    public static final String PADRAO_LISTRAS = "listras";
    public static final String PADRAO_XADREZ = "xadrez";
    public static final String PADRAO_POAS = "poas";

    public static final String RASTRO_NENHUM = "nenhum";
    public static final String RASTRO_BRILHO = "brilho";
    public static final String RASTRO_FOGO = "fogo";
    public static final String RASTRO_ARCOIRIS = "arcoiris";
    public static final String RASTRO_ESTELAR = "estelar";

    /** Classe base de um produto da loja. */
    public static class Item {
        public final String id;
        public final String nome;
        public final String categoria;
        public final int preco;

        Item(String id, String nome, String categoria, int preco) {
            this.id = id;
            this.nome = nome;
            this.categoria = categoria;
            this.preco = preco;
        }
    }

    public static class Bola extends Item {
        public final int corPrimaria;
        public final int corSecundaria;
        public final String padrao;

        Bola(String id, String nome, int preco, int corPrimaria, int corSecundaria, String padrao) {
            super(id, nome, CAT_BOLA, preco);
            this.corPrimaria = corPrimaria;
            this.corSecundaria = corSecundaria;
            this.padrao = padrao;
        }
    }

    public static class Rastro extends Item {
        public final String tipo;
        public final int cor;

        Rastro(String id, String nome, int preco, String tipo, int cor) {
            super(id, nome, CAT_RASTRO, preco);
            this.tipo = tipo;
            this.cor = cor;
        }
    }

    public static class Tema extends Item {
        public final int piso;
        public final int grade;
        public final int parede;
        public final int paredeBorda;
        public final int chegada;
        public final int chegadaBorda;
        public final int buraco;
        public final int buracoBorda;
        public final int inicio;
        public final int fundo;

        Tema(String id, String nome, int preco,
             int piso, int grade, int parede, int paredeBorda,
             int chegada, int chegadaBorda, int buraco, int buracoBorda,
             int inicio, int fundo) {
            super(id, nome, CAT_TEMA, preco);
            this.piso = piso;
            this.grade = grade;
            this.parede = parede;
            this.paredeBorda = paredeBorda;
            this.chegada = chegada;
            this.chegadaBorda = chegadaBorda;
            this.buraco = buraco;
            this.buracoBorda = buracoBorda;
            this.inicio = inicio;
            this.fundo = fundo;
        }
    }

    public static class Utilizavel extends Item {
        public final String emoji;
        public final String descricao;

        Utilizavel(String id, String nome, int preco, String emoji, String descricao) {
            super(id, nome, CAT_ITEM, preco);
            this.emoji = emoji;
            this.descricao = descricao;
        }
    }

    public static final Bola BOLA_CLASSICA = new Bola(
            "bola_classica", "Clássica", 0,
            0xFF1E88E5, 0xFF64B5F6, PADRAO_NENHUM);

    private static final List<Bola> BOLAS;
    private static final List<Rastro> RASTROS;
    private static final List<Tema> TEMAS;
    private static final List<Utilizavel> ITENS;
    private static final Map<String, Item> POR_ID = new HashMap<>();

    static {
        List<Bola> bolas = new ArrayList<>();
        bolas.add(BOLA_CLASSICA);
        bolas.add(new Bola("bola_rubi", "Rubi", 5,
                0xFFE53935, 0xFFFF8A80, PADRAO_NENHUM));
        bolas.add(new Bola("bola_esmeralda", "Esmeralda", 5,
                0xFF2E7D32, 0xFF81C784, PADRAO_NENHUM));
        bolas.add(new Bola("bola_uva", "Uva", 5,
                0xFF7B1FA2, 0xFFCE93D8, PADRAO_NENHUM));
        bolas.add(new Bola("bola_solar", "Solar", 5,
                0xFFF9A825, 0xFFFFE082, PADRAO_NENHUM));
        bolas.add(new Bola("bola_rosa", "Rosa", 5,
                0xFFEC407A, 0xFFF8BBD0, PADRAO_NENHUM));
        bolas.add(new Bola("bola_listrada", "Listrada", 10,
                0xFF1E88E5, 0xFFFFFFFF, PADRAO_LISTRAS));
        bolas.add(new Bola("bola_xadrez", "Xadrez", 10,
                0xFFD32F2F, 0xFFFFEBEE, PADRAO_XADREZ));
        bolas.add(new Bola("bola_poa", "Poá", 10,
                0xFF6A1B9A, 0xFFFFD54F, PADRAO_POAS));
        BOLAS = Collections.unmodifiableList(bolas);

        List<Rastro> rastros = new ArrayList<>();
        rastros.add(new Rastro("rastro_nenhum", "Sem rastro", 0,
                RASTRO_NENHUM, 0x00000000));
        rastros.add(new Rastro("rastro_brilho", "Brilho", 10,
                RASTRO_BRILHO, 0xFF4FC3F7));
        rastros.add(new Rastro("rastro_fogo", "Fogo", 10,
                RASTRO_FOGO, 0xFFFF7043));
        rastros.add(new Rastro("rastro_arcoiris", "Arco-íris", 10,
                RASTRO_ARCOIRIS, 0xFFFF4081));
        rastros.add(new Rastro("rastro_estelar", "Estelar", 10,
                RASTRO_ESTELAR, 0xFFFFD54F));
        RASTROS = Collections.unmodifiableList(rastros);

        List<Tema> temas = new ArrayList<>();
        temas.add(new Tema("tema_classico", "Clássico", 0,
                0xFFECEFF1, 0xFFCFD8DC, 0xFF263238, 0xFF455A64,
                0xFFFFB300, 0xFFFF6F00, 0xFF111111, 0xFFD32F2F,
                0xFF81C784, 0xFFF5F7FA));
        temas.add(new Tema("tema_neon", "Neon", 20,
                0xFF1A1A2E, 0xFF2D2D54, 0xFF3D2C8D, 0xFF00E5FF,
                0xFFFFEA00, 0xFFFF9100, 0xFF050510, 0xFFFF00E5,
                0xFF00E676, 0xFF0F0F1A));
        temas.add(new Tema("tema_floresta", "Floresta", 20,
                0xFFE8F5E9, 0xFFC8E6C9, 0xFF2E7D32, 0xFF1B5E20,
                0xFFFFEB3B, 0xFFF9A825, 0xFF1B3A1F, 0xFF6D4C41,
                0xFF8BC34A, 0xFFF1F8E9));
        temas.add(new Tema("tema_doce", "Doce", 20,
                0xFFFFF0F6, 0xFFFFD6E8, 0xFFE91E63, 0xFFAD1457,
                0xFFFFD54F, 0xFFF57F17, 0xFF5D1049, 0xFFFF80AB,
                0xFF7C4DFF, 0xFFFFE4F1));
        temas.add(new Tema("tema_espaco", "Espaço", 20,
                0xFF0B1026, 0xFF1B2450, 0xFF23305F, 0xFF7C4DFF,
                0xFFFFD700, 0xFFFF8F00, 0xFF02030A, 0xFF00E5FF,
                0xFF64FFDA, 0xFF060816));
        temas.add(new Tema("tema_vulcao", "Vulcão", 20,
                0xFF2B1B1B, 0xFF4A2A2A, 0xFF4E342E, 0xFFFF5722,
                0xFFFFC107, 0xFFFF6D00, 0xFF080404, 0xFFFF3D00,
                0xFFFF7043, 0xFF1B0F0F));
        TEMAS = Collections.unmodifiableList(temas);

        List<Utilizavel> itens = new ArrayList<>();
        itens.add(new Utilizavel("martelo", "Martelo", 2, "\uD83D\uDD28",
                "Quebra um segmento de parede."));
        itens.add(new Utilizavel("pedra", "Pedra", 2, "\uD83E\uDEA8",
                "Tampa um buraco do labirinto."));
        itens.add(new Utilizavel("cola", "Cola", 2, "\uD83E\uDDF4",
                "Deixa a bolinha grudada, sem inércia."));
        ITENS = Collections.unmodifiableList(itens);

        for (Bola b : BOLAS) {
            POR_ID.put(b.id, b);
        }
        for (Rastro r : RASTROS) {
            POR_ID.put(r.id, r);
        }
        for (Tema t : TEMAS) {
            POR_ID.put(t.id, t);
        }
        for (Utilizavel i : ITENS) {
            POR_ID.put(i.id, i);
        }
    }

    private CatalogoLoja() {
    }

    public static List<Bola> getBolas() {
        return BOLAS;
    }

    public static List<Rastro> getRastros() {
        return RASTROS;
    }

    public static List<Tema> getTemas() {
        return TEMAS;
    }

    public static List<Utilizavel> getItens() {
        return ITENS;
    }

    public static Item getItem(String id) {
        return POR_ID.get(id);
    }

    public static Bola getBola(String id) {
        Item item = POR_ID.get(id);
        return (item instanceof Bola) ? (Bola) item : BOLA_CLASSICA;
    }

    public static Rastro getRastro(String id) {
        Item item = POR_ID.get(id);
        if (item instanceof Rastro) {
            return (Rastro) item;
        }
        return RASTROS.get(0);
    }

    public static Tema getTema(String id) {
        Item item = POR_ID.get(id);
        if (item instanceof Tema) {
            return (Tema) item;
        }
        return TEMAS.get(0);
    }
}
