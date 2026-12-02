package com.labirintotilt.game.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.labirintotilt.game.model.CatalogoLoja;
import com.labirintotilt.game.model.LabirintoGerador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * View do jogo: desenha o labirinto, as moedas, a bolinha e roda a física.
 * O mapa é gerado aleatoriamente para cada fase.
 */
public class LabirintoView extends View {

    public static final int CELULA_CAMINHO = LabirintoGerador.CAMINHO;
    public static final int CELULA_PAREDE = LabirintoGerador.PAREDE;
    public static final int CELULA_INICIO = LabirintoGerador.INICIO;
    public static final int CELULA_CHEGADA = LabirintoGerador.CHEGADA;
    public static final int CELULA_BURACO = LabirintoGerador.BURACO;
    public static final int CELULA_MOEDA = LabirintoGerador.MOEDA;
    public static final int CELULA_PEDRA = 6;

    public static final int MODO_USO_NENHUM = 0;
    public static final int MODO_USO_MARTELO = 1;
    public static final int MODO_USO_PEDRA = 2;

    private static final float ALPHA_FILTRO_PASSA_BAIXA = 0.28f;
    private static final float SENSIBILIDADE_ACELERACAO = 300f;
    private static final float SENSIBILIDADE_COLA = 155f;
    private static final float ATRITO_POR_FRAME = 0.985f;
    private static final float RESTITUICAO_COLISAO = 0.42f;
    private static final float VELOCIDADE_MAXIMA = 1100f;
    private static final int SUBPASSOS_FISICA = 6;
    private static final long DURACAO_RASTRO_MS = 720L;

    public interface OnLabirintoListener {
        void onTempoAtualizado(long tempoDecorridoMs);

        void onCaiuNoBuraco(int totalQuedas);

        void onMoedaColetada(int moedasColetadas, int totalMoedas);

        void onFaseConcluida(long tempoFinalMs, int moedasColetadas, int totalMoedas);

        void onItemAplicado(String idItem);

        void onAcaoInvalida(String mensagem);
    }

    private OnLabirintoListener listener;

    private LabirintoGerador.Mapa mapa;
    private int[][] grade;
    private int linhas;
    private int colunas;
    private int nivelAtual = 1;

    private int moedasColetadas = 0;
    private int totalMoedas = LabirintoGerador.MOEDAS_POR_FASE;

    private float cellSize;
    private float offsetX;
    private float offsetY;

    private float bolaX;
    private float bolaY;
    private float raioBola;
    private float velX;
    private float velY;

    private float inicioX;
    private float inicioY;

    private float accelFiltradaX;
    private float accelFiltradaY;

    private boolean jogoAtivo = false;
    private boolean jogoPausado = false;
    private boolean modoToqueFallback = false;
    private boolean modoCola = false;
    private int modoUso = MODO_USO_NENHUM;
    private int destaqueLinha = -1;
    private int destaqueColuna = -1;

    private long ultimoFrameMs = 0L;
    private long tempoAcumuladoMs = 0L;
    private long ultimoAvisoTempoMs = 0L;
    private int totalQuedas = 0;
    private long ultimoPontoRastroMs = 0L;

    private float ultimoToqueX;
    private float ultimoToqueY;

    private CatalogoLoja.Bola bolaEstilo = CatalogoLoja.BOLA_CLASSICA;
    private CatalogoLoja.Rastro rastroEstilo = CatalogoLoja.getRastro("rastro_nenhum");
    private CatalogoLoja.Tema temaAtual = CatalogoLoja.getTema("tema_classico");

    private final Paint paintFundo = new Paint();
    private final Paint paintPiso = new Paint();
    private final Paint paintGrade = new Paint();
    private final Paint paintParede = new Paint();
    private final Paint paintParedeBorda = new Paint();
    private final Paint paintParedeTopo = new Paint();
    private final Paint paintInicio = new Paint();
    private final Paint paintInicioBorda = new Paint();
    private final Paint paintChegada = new Paint();
    private final Paint paintChegadaBorda = new Paint();
    private final Paint paintChegadaGlow = new Paint();
    private final Paint paintBuraco = new Paint();
    private final Paint paintBuracoBorda = new Paint();
    private final Paint paintBuracoGlow = new Paint();
    private final Paint paintMoeda = new Paint();
    private final Paint paintMoedaBorda = new Paint();
    private final Paint paintMoedaBrilho = new Paint();
    private final Paint paintSombra = new Paint();
    private final Paint paintBola = new Paint();
    private final Paint paintBolaBrilho = new Paint();
    private final Paint paintBolaBorda = new Paint();
    private final Paint paintPadrao = new Paint();
    private final Paint paintRastro = new Paint();
    private final Paint paintPedra = new Paint();
    private final Paint paintPedraBorda = new Paint();
    private final Paint paintCola = new Paint();
    private final Paint paintDestaque = new Paint();
    private final Paint paintPausa = new Paint();
    private final Paint paintPausaTexto = new Paint();

    private final Path pathGrade = new Path();
    private final Path pathEstrelaChegada = new Path();
    private final Path pathClipBolinha = new Path();
    private final Path pathBoard = new Path();
    private final RectF rectBoard = new RectF();
    private final RectF rectAux = new RectF();

    private Bitmap avatarBitmap;
    private boolean usarFotoNaBolinha = false;

    private static class PontoRastro {
        final float x;
        final float y;
        final long tempo;

        PontoRastro(float x, float y, long tempo) {
            this.x = x;
            this.y = y;
            this.tempo = tempo;
        }
    }

    private final List<PontoRastro> rastro = new ArrayList<>();

    public LabirintoView(Context context) {
        super(context);
        inicializarPinceis();
        aplicarTema(temaAtual);
        carregarNivel(1);
    }

    public LabirintoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        inicializarPinceis();
        aplicarTema(temaAtual);
        carregarNivel(1);
    }

    public LabirintoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        inicializarPinceis();
        aplicarTema(temaAtual);
        carregarNivel(1);
    }

    private void inicializarPinceis() {
        paintFundo.setStyle(Paint.Style.FILL);

        paintPiso.setStyle(Paint.Style.FILL);
        paintPiso.setAntiAlias(true);

        paintGrade.setStyle(Paint.Style.STROKE);
        paintGrade.setStrokeWidth(1.2f);
        paintGrade.setAntiAlias(true);

        paintParede.setStyle(Paint.Style.FILL);
        paintParede.setAntiAlias(true);

        paintParedeBorda.setStyle(Paint.Style.STROKE);
        paintParedeBorda.setStrokeWidth(2f);
        paintParedeBorda.setAntiAlias(true);

        paintParedeTopo.setStyle(Paint.Style.STROKE);
        paintParedeTopo.setStrokeWidth(1.4f);
        paintParedeTopo.setAntiAlias(true);
        paintParedeTopo.setColor(0x33FFFFFF);

        paintInicio.setStyle(Paint.Style.FILL);
        paintInicio.setAntiAlias(true);

        paintInicioBorda.setStyle(Paint.Style.STROKE);
        paintInicioBorda.setStrokeWidth(2.5f);
        paintInicioBorda.setAntiAlias(true);

        paintChegada.setStyle(Paint.Style.FILL);
        paintChegada.setAntiAlias(true);

        paintChegadaBorda.setStyle(Paint.Style.STROKE);
        paintChegadaBorda.setStrokeWidth(2.5f);
        paintChegadaBorda.setAntiAlias(true);

        paintChegadaGlow.setStyle(Paint.Style.FILL);
        paintChegadaGlow.setAntiAlias(true);

        paintBuraco.setStyle(Paint.Style.FILL);
        paintBuraco.setAntiAlias(true);

        paintBuracoBorda.setStyle(Paint.Style.STROKE);
        paintBuracoBorda.setStrokeWidth(3f);
        paintBuracoBorda.setAntiAlias(true);

        paintBuracoGlow.setStyle(Paint.Style.FILL);
        paintBuracoGlow.setAntiAlias(true);

        paintMoeda.setStyle(Paint.Style.FILL);
        paintMoeda.setAntiAlias(true);
        paintMoeda.setColor(0xFFFFC107);

        paintMoedaBorda.setStyle(Paint.Style.STROKE);
        paintMoedaBorda.setStrokeWidth(2f);
        paintMoedaBorda.setAntiAlias(true);
        paintMoedaBorda.setColor(0xFFE09B00);

        paintMoedaBrilho.setStyle(Paint.Style.FILL);
        paintMoedaBrilho.setAntiAlias(true);
        paintMoedaBrilho.setColor(0xFFFFF3B0);

        paintSombra.setStyle(Paint.Style.FILL);
        paintSombra.setAntiAlias(true);
        paintSombra.setColor(0x33000000);

        paintBola.setStyle(Paint.Style.FILL);
        paintBola.setAntiAlias(true);

        paintBolaBrilho.setStyle(Paint.Style.FILL);
        paintBolaBrilho.setAntiAlias(true);
        paintBolaBrilho.setColor(0xB3FFFFFF);

        paintBolaBorda.setStyle(Paint.Style.STROKE);
        paintBolaBorda.setStrokeWidth(3f);
        paintBolaBorda.setAntiAlias(true);

        paintPadrao.setStyle(Paint.Style.FILL);
        paintPadrao.setAntiAlias(true);

        paintRastro.setStyle(Paint.Style.FILL);
        paintRastro.setAntiAlias(true);

        paintPedra.setStyle(Paint.Style.FILL);
        paintPedra.setAntiAlias(true);
        paintPedra.setColor(0xFF9E9E9E);

        paintPedraBorda.setStyle(Paint.Style.STROKE);
        paintPedraBorda.setStrokeWidth(2.5f);
        paintPedraBorda.setAntiAlias(true);
        paintPedraBorda.setColor(0xFF616161);

        paintCola.setStyle(Paint.Style.STROKE);
        paintCola.setStrokeWidth(3f);
        paintCola.setAntiAlias(true);
        paintCola.setColor(0xCC66FF99);
        paintCola.setPathEffect(new DashPathEffect(new float[]{8f, 7f}, 0f));

        paintDestaque.setStyle(Paint.Style.STROKE);
        paintDestaque.setStrokeWidth(4f);
        paintDestaque.setAntiAlias(true);
        paintDestaque.setColor(0xFFFF6B35);

        paintPausa.setStyle(Paint.Style.FILL);
        paintPausa.setColor(0x99000000);

        paintPausaTexto.setStyle(Paint.Style.FILL);
        paintPausaTexto.setAntiAlias(true);
        paintPausaTexto.setColor(Color.WHITE);
        paintPausaTexto.setTextAlign(Paint.Align.CENTER);
        paintPausaTexto.setTextSize(48f);
        paintPausaTexto.setFakeBoldText(true);
    }

    public void setOnLabirintoListener(OnLabirintoListener listener) {
        this.listener = listener;
    }

    public void setModoToqueFallback(boolean habilitar) {
        this.modoToqueFallback = habilitar;
    }

    public int getNivelAtual() {
        return nivelAtual;
    }

    public int getMoedasColetadas() {
        return moedasColetadas;
    }

    public int getTotalMoedas() {
        return totalMoedas;
    }

    public boolean isModoColaAtivo() {
        return modoCola;
    }

    public boolean isJogoAtivo() {
        return jogoAtivo && !jogoPausado;
    }

    public int getModoUso() {
        return modoUso;
    }

    public void configurarAvatarBolinha(@Nullable String caminhoFoto, boolean usarFoto) {
        this.usarFotoNaBolinha = usarFoto && caminhoFoto != null && !caminhoFoto.isEmpty();
        if (this.usarFotoNaBolinha) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 4;
            this.avatarBitmap = BitmapFactory.decodeFile(caminhoFoto, opts);
            if (this.avatarBitmap == null) {
                this.usarFotoNaBolinha = false;
            }
        } else {
            this.avatarBitmap = null;
        }
        invalidate();
    }

    public void aplicarVisual(CatalogoLoja.Bola bola, CatalogoLoja.Rastro rastro,
                              CatalogoLoja.Tema tema) {
        if (bola != null) {
            this.bolaEstilo = bola;
        }
        if (rastro != null) {
            this.rastroEstilo = rastro;
        }
        if (tema != null) {
            this.temaAtual = tema;
        }
        aplicarTema(temaAtual);
        atualizarCoresBola();
        invalidate();
    }

    private void aplicarTema(CatalogoLoja.Tema tema) {
        paintFundo.setColor(tema.fundo);
        paintPiso.setColor(tema.piso);
        paintGrade.setColor(tema.grade);
        paintParede.setColor(tema.parede);
        paintParedeBorda.setColor(tema.paredeBorda);
        paintInicio.setColor(comAlfa(tema.inicio, 70));
        paintInicioBorda.setColor(tema.inicio);
        paintChegada.setColor(tema.chegada);
        paintChegadaBorda.setColor(tema.chegadaBorda);
        paintChegadaGlow.setColor(comAlfa(tema.chegada, 55));
        paintBuraco.setColor(tema.buraco);
        paintBuracoBorda.setColor(tema.buracoBorda);
        paintBuracoGlow.setColor(comAlfa(tema.buracoBorda, 45));
        paintDestaque.setColor(tema.chegadaBorda);
        atualizarCoresBola();
    }

    private void atualizarCoresBola() {
        if (usarFotoNaBolinha && avatarBitmap != null) {
            paintBolaBorda.setColor(comAlfa(temaAtual.paredeBorda, 210));
        } else {
            paintBola.setColor(bolaEstilo.corPrimaria);
            paintBolaBorda.setColor(escurecer(bolaEstilo.corPrimaria, 0.55f));
        }
    }

    public void setModoUso(int modo) {
        if (modo == MODO_USO_MARTELO || modo == MODO_USO_PEDRA) {
            this.modoUso = modo;
            this.destaqueLinha = -1;
            this.destaqueColuna = -1;
        } else {
            this.modoUso = MODO_USO_NENHUM;
            this.destaqueLinha = -1;
            this.destaqueColuna = -1;
        }
        invalidate();
    }

    public void cancelarModoUso() {
        modoUso = MODO_USO_NENHUM;
        destaqueLinha = -1;
        destaqueColuna = -1;
        invalidate();
    }

    public void ativarCola() {
        modoCola = true;
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        invalidate();
    }

    /** Gera um novo labirinto aleatório para a fase informada. */
    public void carregarNivel(int nivel) {
        nivelAtual = Math.max(1, Math.min(LabirintoGerador.TOTAL_NIVEIS, nivel));
        mapa = LabirintoGerador.gerar(nivelAtual);
        grade = mapa.grade;
        linhas = mapa.linhas;
        colunas = mapa.colunas;
        totalMoedas = mapa.totalMoedas;
        moedasColetadas = 0;
        modoCola = false;
        modoUso = MODO_USO_NENHUM;
        destaqueLinha = -1;
        destaqueColuna = -1;
        rastro.clear();
        calcularGeometria(getWidth(), getHeight());
        resetarEstadoPartida();
    }

    /** Reinicia a fase atual com um novo mapa aleatório. */
    public void reiniciarPartida() {
        carregarNivel(nivelAtual);
    }

    private void resetarEstadoPartida() {
        bolaX = inicioX;
        bolaY = inicioY;
        velX = 0f;
        velY = 0f;
        accelFiltradaX = 0f;
        accelFiltradaY = 0f;
        tempoAcumuladoMs = 0L;
        totalQuedas = 0;
        moedasColetadas = 0;
        ultimoPontoRastroMs = 0L;
        ultimoAvisoTempoMs = 0L;
        rastro.clear();
        ultimoFrameMs = SystemClock.elapsedRealtime();
        jogoAtivo = true;
        jogoPausado = false;
        if (listener != null) {
            listener.onTempoAtualizado(0L);
            listener.onMoedaColetada(0, totalMoedas);
        }
        invalidate();
    }

    public void iniciarJogo() {
        jogoAtivo = true;
        jogoPausado = false;
        ultimoFrameMs = SystemClock.elapsedRealtime();
        invalidate();
    }

    public void pausarJogo() {
        jogoPausado = true;
    }

    public void retomarJogo() {
        if (jogoAtivo && jogoPausado) {
            jogoPausado = false;
            ultimoFrameMs = SystemClock.elapsedRealtime();
            invalidate();
        }
    }

    /**
     * Recebe os valores brutos do acelerômetro e aplica filtro passa-baixa.
     * Em portrait: inclinar para a direita gera values[0] negativo.
     */
    public void atualizarSensor(float rawSensorX, float rawSensorY) {
        if (!jogoAtivo || jogoPausado) {
            return;
        }
        float alvoX = -rawSensorX;
        float alvoY = rawSensorY;

        accelFiltradaX = accelFiltradaX + ALPHA_FILTRO_PASSA_BAIXA * (alvoX - accelFiltradaX);
        accelFiltradaY = accelFiltradaY + ALPHA_FILTRO_PASSA_BAIXA * (alvoY - accelFiltradaY);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        calcularGeometria(w, h);
        bolaX = inicioX;
        bolaY = inicioY;
    }

    private void calcularGeometria(int w, int h) {
        if (w <= 0 || h <= 0 || grade == null) {
            return;
        }
        float padding = 20f;
        float larguraUtil = Math.max(1f, w - 2 * padding);
        float alturaUtil = Math.max(1f, h - 2 * padding);

        cellSize = Math.min(larguraUtil / colunas, alturaUtil / linhas);
        float larguraLabirinto = cellSize * colunas;
        float alturaLabirinto = cellSize * linhas;

        offsetX = (w - larguraLabirinto) / 2f;
        offsetY = (h - alturaLabirinto) / 2f;
        raioBola = cellSize * 0.32f;

        rectBoard.set(offsetX, offsetY, offsetX + larguraLabirinto, offsetY + alturaLabirinto);
        pathBoard.reset();
        pathBoard.addRoundRect(rectBoard, cellSize * 0.35f, cellSize * 0.35f, Path.Direction.CW);

        pathGrade.reset();
        for (int r = 0; r <= linhas; r++) {
            float y = offsetY + r * cellSize;
            pathGrade.moveTo(offsetX, y);
            pathGrade.lineTo(offsetX + larguraLabirinto, y);
        }
        for (int c = 0; c <= colunas; c++) {
            float x = offsetX + c * cellSize;
            pathGrade.moveTo(x, offsetY);
            pathGrade.lineTo(x, offsetY + alturaLabirinto);
        }

        pathEstrelaChegada.reset();
        for (int r = 0; r < linhas; r++) {
            for (int c = 0; c < colunas; c++) {
                float cx = offsetX + (c + 0.5f) * cellSize;
                float cy = offsetY + (r + 0.5f) * cellSize;
                if (grade[r][c] == CELULA_INICIO) {
                    inicioX = cx;
                    inicioY = cy;
                } else if (grade[r][c] == CELULA_CHEGADA) {
                    construirEstrela(pathEstrelaChegada, cx, cy,
                            cellSize * 0.36f, cellSize * 0.16f, 5);
                }
            }
        }
    }

    private void construirEstrela(Path path, float cx, float cy,
                                  float raioExterno, float raioInterno, int pontas) {
        double passo = Math.PI / pontas;
        double angulo = -Math.PI / 2.0;
        for (int i = 0; i < pontas * 2; i++) {
            float r = (i % 2 == 0) ? raioExterno : raioInterno;
            float x = (float) (cx + Math.cos(angulo) * r);
            float y = (float) (cy + Math.sin(angulo) * r);
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
            angulo += passo;
        }
        path.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (grade == null || cellSize <= 0f) {
            return;
        }

        if (jogoAtivo && !jogoPausado) {
            long agora = SystemClock.elapsedRealtime();
            long deltaMs = agora - ultimoFrameMs;
            ultimoFrameMs = agora;
            if (deltaMs > 50L) {
                deltaMs = 50L;
            }
            if (deltaMs > 0L) {
                tempoAcumuladoMs += deltaMs;
                if (listener != null
                        && tempoAcumuladoMs - ultimoAvisoTempoMs >= 100L) {
                    ultimoAvisoTempoMs = tempoAcumuladoMs;
                    listener.onTempoAtualizado(tempoAcumuladoMs);
                }
                atualizarFisica(deltaMs / 1000f);
                adicionarPontoRastro(agora);
            }
        }

        desenharCena(canvas);

        if (jogoPausado) {
            desenharPausa(canvas);
        }

        if (jogoAtivo && !jogoPausado) {
            invalidate();
        }
    }

    private void desenharCena(Canvas canvas) {
        canvas.drawColor(temaAtual.fundo);

        rectAux.set(rectBoard);
        rectAux.offset(0f, 8f);
        canvas.drawRoundRect(rectAux, cellSize * 0.35f, cellSize * 0.35f, paintSombra);

        canvas.save();
        canvas.clipPath(pathBoard);

        canvas.drawRect(rectBoard, paintPiso);
        canvas.drawPath(pathGrade, paintGrade);

        long agora = SystemClock.elapsedRealtime();
        float pulso = (float) (0.5 + 0.5 * Math.sin(agora / 280.0));

        for (int r = 0; r < linhas; r++) {
            for (int c = 0; c < colunas; c++) {
                int tipo = grade[r][c];
                float left = offsetX + c * cellSize;
                float top = offsetY + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;
                float cx = left + cellSize / 2f;
                float cy = top + cellSize / 2f;

                switch (tipo) {
                    case CELULA_PAREDE:
                        desenharParede(canvas, left, top, right, bottom);
                        break;
                    case CELULA_INICIO:
                        desenharInicio(canvas, cx, cy);
                        break;
                    case CELULA_BURACO:
                        desenharBuraco(canvas, cx, cy, pulso);
                        break;
                    case CELULA_MOEDA:
                        desenharMoeda(canvas, cx, cy, pulso, r, c);
                        break;
                    case CELULA_CHEGADA:
                        desenharChegada(canvas, cx, cy, pulso);
                        break;
                    case CELULA_PEDRA:
                        desenharPedra(canvas, cx, cy);
                        break;
                    default:
                        break;
                }
            }
        }

        desenharDestaque(canvas);
        desenharRastro(canvas, agora);
        desenharBolinha(canvas);

        canvas.restore();
    }

    private void desenharParede(Canvas canvas, float left, float top, float right, float bottom) {
        rectAux.set(left + 1.5f, top + 1.5f, right - 1.5f, bottom - 1.5f);
        canvas.drawRoundRect(rectAux, cellSize * 0.18f, cellSize * 0.18f, paintParede);
        canvas.drawRoundRect(rectAux, cellSize * 0.18f, cellSize * 0.18f, paintParedeBorda);
        rectAux.set(left + 5f, top + 4f, right - 5f, top + 4f + 2f);
        canvas.drawRoundRect(rectAux, 2f, 2f, paintParedeTopo);
    }

    private void desenharInicio(Canvas canvas, float cx, float cy) {
        canvas.drawCircle(cx, cy, cellSize * 0.33f, paintInicio);
        canvas.drawCircle(cx, cy, cellSize * 0.33f, paintInicioBorda);
        canvas.drawCircle(cx, cy, cellSize * 0.11f, paintInicioBorda);
    }

    private void desenharBuraco(Canvas canvas, float cx, float cy, float pulso) {
        float raio = cellSize * 0.32f;
        canvas.drawCircle(cx, cy, raio * (1.15f + pulso * 0.08f), paintBuracoGlow);
        canvas.drawCircle(cx, cy, raio, paintBuracoBorda);
        canvas.drawCircle(cx, cy, raio * 0.72f, paintBuraco);
        canvas.drawCircle(cx - raio * 0.20f, cy - raio * 0.20f, raio * 0.18f,
                paintBuracoGlow);
    }

    private void desenharMoeda(Canvas canvas, float cx, float cy, float pulso,
                               int linha, int coluna) {
        float fase = ((SystemClock.elapsedRealtime() / 9L) + linha * 53L + coluna * 31L) % 360L;
        float sobe = (float) Math.sin(Math.toRadians(fase)) * cellSize * 0.035f;
        float raio = cellSize * (0.21f + pulso * 0.015f);
        float y = cy + sobe;

        paintMoeda.setAlpha(45);
        canvas.drawCircle(cx, y, raio * 1.7f, paintMoeda);
        paintMoeda.setAlpha(255);
        canvas.drawCircle(cx, y, raio, paintMoeda);
        canvas.drawCircle(cx, y, raio, paintMoedaBorda);
        canvas.drawCircle(cx - raio * 0.28f, y - raio * 0.28f, raio * 0.27f, paintMoedaBrilho);

        paintMoedaBorda.setStyle(Paint.Style.STROKE);
        canvas.drawLine(cx, y - raio * 0.45f, cx, y + raio * 0.45f, paintMoedaBorda);
        canvas.drawLine(cx - raio * 0.35f, y, cx + raio * 0.35f, y, paintMoedaBorda);
    }

    private void desenharChegada(Canvas canvas, float cx, float cy, float pulso) {
        canvas.drawCircle(cx, cy, cellSize * (0.42f + pulso * 0.07f), paintChegadaGlow);
        canvas.drawPath(pathEstrelaChegada, paintChegada);
        canvas.drawPath(pathEstrelaChegada, paintChegadaBorda);
    }

    private void desenharPedra(Canvas canvas, float cx, float cy) {
        float raio = cellSize * 0.34f;
        canvas.drawCircle(cx, cy, raio, paintPedra);
        canvas.drawCircle(cx, cy, raio, paintPedraBorda);
        canvas.drawCircle(cx - raio * 0.28f, cy - raio * 0.28f, raio * 0.30f,
                paintMoedaBrilho);
        paintPedraBorda.setStyle(Paint.Style.STROKE);
        canvas.drawLine(cx - raio * 0.45f, cy + raio * 0.15f,
                cx + raio * 0.15f, cy - raio * 0.45f, paintPedraBorda);
    }

    private void desenharDestaque(Canvas canvas) {
        if (modoUso == MODO_USO_NENHUM || destaqueLinha < 0 || destaqueColuna < 0) {
            return;
        }
        float left = offsetX + destaqueColuna * cellSize;
        float top = offsetY + destaqueLinha * cellSize;
        float pulso = (float) (0.5 + 0.5 * Math.sin(SystemClock.elapsedRealtime() / 140.0));
        paintDestaque.setStrokeWidth(2.5f + pulso * 3f);
        paintDestaque.setAlpha(160 + (int) (pulso * 80));
        rectAux.set(left + 3f, top + 3f, left + cellSize - 3f, top + cellSize - 3f);
        canvas.drawRoundRect(rectAux, cellSize * 0.2f, cellSize * 0.2f, paintDestaque);
        paintDestaque.setAlpha(255);
    }

    private void adicionarPontoRastro(long agora) {
        if (rastroEstilo == null
                || CatalogoLoja.RASTRO_NENHUM.equals(rastroEstilo.tipo)) {
            return;
        }
        if (agora - ultimoPontoRastroMs < 26L) {
            return;
        }
        ultimoPontoRastroMs = agora;
        rastro.add(new PontoRastro(bolaX, bolaY, agora));
        if (rastro.size() > 32) {
            rastro.remove(0);
        }
    }

    private void desenharRastro(Canvas canvas, long agora) {
        if (rastroEstilo == null
                || CatalogoLoja.RASTRO_NENHUM.equals(rastroEstilo.tipo)
                || rastro.isEmpty()) {
            return;
        }

        Iterator<PontoRastro> it = rastro.iterator();
        while (it.hasNext()) {
            if (agora - it.next().tempo > DURACAO_RASTRO_MS) {
                it.remove();
            }
        }

        int indice = 0;
        for (PontoRastro ponto : rastro) {
            float idade = Math.min(1f, (agora - ponto.tempo) / (float) DURACAO_RASTRO_MS);
            int alfa = (int) ((1f - idade) * 120f);
            float raio = raioBola * (0.95f - idade * 0.6f);
            if (raio <= 0.5f) {
                indice++;
                continue;
            }

            int cor;
            switch (rastroEstilo.tipo) {
                case CatalogoLoja.RASTRO_FOGO:
                    cor = misturar(0xFFFFD54F, 0xFFE53935, idade);
                    break;
                case CatalogoLoja.RASTRO_ARCOIRIS:
                    float matiz = ((agora / 7L) + indice * 22L) % 360L;
                    cor = Color.HSVToColor(new float[]{matiz, 0.75f, 1f});
                    break;
                case CatalogoLoja.RASTRO_ESTELAR:
                    cor = 0xFFFFD54F;
                    break;
                case CatalogoLoja.RASTRO_BRILHO:
                default:
                    cor = rastroEstilo.cor;
                    break;
            }

            paintRastro.setColor(cor);
            paintRastro.setAlpha(alfa);
            canvas.drawCircle(ponto.x, ponto.y, raio, paintRastro);

            if (CatalogoLoja.RASTRO_ESTELAR.equals(rastroEstilo.tipo)) {
                paintRastro.setAlpha(Math.min(255, alfa + 60));
                paintRastro.setStrokeWidth(2f);
                paintRastro.setStyle(Paint.Style.STROKE);
                float d = raio * 1.7f;
                canvas.drawLine(ponto.x - d, ponto.y, ponto.x + d, ponto.y, paintRastro);
                canvas.drawLine(ponto.x, ponto.y - d, ponto.x, ponto.y + d, paintRastro);
                paintRastro.setStyle(Paint.Style.FILL);
            }
            indice++;
        }
        paintRastro.setAlpha(255);
    }

    private void desenharBolinha(Canvas canvas) {
        canvas.drawCircle(bolaX + 3f, bolaY + 4f, raioBola, paintSombra);

        if (usarFotoNaBolinha && avatarBitmap != null) {
            canvas.save();
            pathClipBolinha.reset();
            pathClipBolinha.addCircle(bolaX, bolaY, raioBola, Path.Direction.CW);
            canvas.clipPath(pathClipBolinha);
            rectAux.set(bolaX - raioBola, bolaY - raioBola,
                    bolaX + raioBola, bolaY + raioBola);
            canvas.drawBitmap(avatarBitmap, null, rectAux, paintBola);
            canvas.restore();
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBolaBorda);
        } else {
            paintBola.setColor(bolaEstilo.corPrimaria);
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBola);

            if (!CatalogoLoja.PADRAO_NENHUM.equals(bolaEstilo.padrao)) {
                canvas.save();
                pathClipBolinha.reset();
                pathClipBolinha.addCircle(bolaX, bolaY, raioBola, Path.Direction.CW);
                canvas.clipPath(pathClipBolinha);
                desenharPadraoBola(canvas);
                canvas.restore();
            }

            canvas.drawCircle(bolaX - raioBola * 0.30f, bolaY - raioBola * 0.30f,
                    raioBola * 0.24f, paintBolaBrilho);
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBolaBorda);
        }

        if (modoCola) {
            canvas.drawCircle(bolaX, bolaY, raioBola + 7f, paintCola);
        }
    }

    private void desenharPadraoBola(Canvas canvas) {
        paintPadrao.setColor(bolaEstilo.corSecundaria);
        float esquerda = bolaX - raioBola;
        float topo = bolaY - raioBola;
        float lado = raioBola * 2f;

        switch (bolaEstilo.padrao) {
            case CatalogoLoja.PADRAO_LISTRAS:
                paintPadrao.setStyle(Paint.Style.STROKE);
                paintPadrao.setStrokeWidth(raioBola * 0.34f);
                for (float d = -lado; d < lado * 2f; d += raioBola * 0.75f) {
                    canvas.drawLine(esquerda + d, topo,
                            esquerda + d - lado, topo + lado, paintPadrao);
                }
                paintPadrao.setStyle(Paint.Style.FILL);
                break;
            case CatalogoLoja.PADRAO_XADREZ:
                float quadrado = lado / 4f;
                for (int linha = 0; linha < 4; linha++) {
                    for (int coluna = 0; coluna < 4; coluna++) {
                        if ((linha + coluna) % 2 == 0) {
                            rectAux.set(esquerda + coluna * quadrado,
                                    topo + linha * quadrado,
                                    esquerda + (coluna + 1) * quadrado,
                                    topo + (linha + 1) * quadrado);
                            canvas.drawRect(rectAux, paintPadrao);
                        }
                    }
                }
                break;
            case CatalogoLoja.PADRAO_POAS:
                float raioPoa = raioBola * 0.16f;
                for (int linha = 0; linha < 3; linha++) {
                    for (int coluna = 0; coluna < 3; coluna++) {
                        float px = esquerda + (coluna + 0.5f) * (lado / 3f);
                        float py = topo + (linha + 0.5f) * (lado / 3f);
                        canvas.drawCircle(px, py, raioPoa, paintPadrao);
                    }
                }
                break;
            default:
                break;
        }
    }

    private void desenharPausa(Canvas canvas) {
        canvas.drawRect(rectBoard, paintPausa);
        paintPausaTexto.setTextSize(cellSize * 0.9f);
        canvas.drawText("PAUSADO", rectBoard.centerX(),
                rectBoard.centerY() + cellSize * 0.3f, paintPausaTexto);
    }

    private void atualizarFisica(float dt) {
        if (modoCola) {
            velX = limitar(accelFiltradaX * SENSIBILIDADE_COLA,
                    -VELOCIDADE_MAXIMA * 0.45f, VELOCIDADE_MAXIMA * 0.45f);
            velY = limitar(accelFiltradaY * SENSIBILIDADE_COLA,
                    -VELOCIDADE_MAXIMA * 0.45f, VELOCIDADE_MAXIMA * 0.45f);
        } else {
            velX += accelFiltradaX * SENSIBILIDADE_ACELERACAO * dt;
            velY += accelFiltradaY * SENSIBILIDADE_ACELERACAO * dt;

            float fatorAtrito = (float) Math.pow(ATRITO_POR_FRAME, dt * 60f);
            velX *= fatorAtrito;
            velY *= fatorAtrito;

            velX = limitar(velX, -VELOCIDADE_MAXIMA, VELOCIDADE_MAXIMA);
            velY = limitar(velY, -VELOCIDADE_MAXIMA, VELOCIDADE_MAXIMA);
        }

        float subDt = dt / SUBPASSOS_FISICA;
        for (int i = 0; i < SUBPASSOS_FISICA; i++) {
            bolaX += velX * subDt;
            resolverColisoesParedes(true);

            bolaY += velY * subDt;
            resolverColisoesParedes(false);

            if (verificarInteracoes()) {
                break;
            }
        }
    }

    private void resolverColisoesParedes(boolean eixoX) {
        float minX = offsetX + raioBola;
        float maxX = offsetX + colunas * cellSize - raioBola;
        float minY = offsetY + raioBola;
        float maxY = offsetY + linhas * cellSize - raioBola;

        if (bolaX < minX) {
            bolaX = minX;
            velX = -velX * RESTITUICAO_COLISAO;
        } else if (bolaX > maxX) {
            bolaX = maxX;
            velX = -velX * RESTITUICAO_COLISAO;
        }
        if (bolaY < minY) {
            bolaY = minY;
            velY = -velY * RESTITUICAO_COLISAO;
        } else if (bolaY > maxY) {
            bolaY = maxY;
            velY = -velY * RESTITUICAO_COLISAO;
        }

        int colMin = Math.max(0, (int) ((bolaX - raioBola - offsetX) / cellSize) - 1);
        int colMax = Math.min(colunas - 1, (int) ((bolaX + raioBola - offsetX) / cellSize) + 1);
        int linMin = Math.max(0, (int) ((bolaY - raioBola - offsetY) / cellSize) - 1);
        int linMax = Math.min(linhas - 1, (int) ((bolaY + raioBola - offsetY) / cellSize) + 1);

        for (int r = linMin; r <= linMax; r++) {
            for (int c = colMin; c <= colMax; c++) {
                if (grade[r][c] != CELULA_PAREDE) {
                    continue;
                }
                float left = offsetX + c * cellSize;
                float top = offsetY + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                float closestX = Math.max(left, Math.min(bolaX, right));
                float closestY = Math.max(top, Math.min(bolaY, bottom));
                float dx = bolaX - closestX;
                float dy = bolaY - closestY;
                float distSq = dx * dx + dy * dy;

                if (distSq < raioBola * raioBola) {
                    float dist = (float) Math.sqrt(distSq);
                    if (dist > 0.0001f) {
                        float overlap = raioBola - dist;
                        float nx = dx / dist;
                        float ny = dy / dist;
                        bolaX += nx * overlap;
                        bolaY += ny * overlap;

                        if (eixoX && Math.abs(nx) > 0.2f) {
                            velX = -velX * RESTITUICAO_COLISAO;
                        } else if (!eixoX && Math.abs(ny) > 0.2f) {
                            velY = -velY * RESTITUICAO_COLISAO;
                        }
                    } else {
                        if (eixoX) {
                            velX = -velX * RESTITUICAO_COLISAO;
                        } else {
                            velY = -velY * RESTITUICAO_COLISAO;
                        }
                    }
                }
            }
        }
    }

    /** Retorna true quando a física deve parar (queda ou chegada). */
    private boolean verificarInteracoes() {
        int c = (int) ((bolaX - offsetX) / cellSize);
        int r = (int) ((bolaY - offsetY) / cellSize);
        if (r < 0 || r >= linhas || c < 0 || c >= colunas) {
            return false;
        }

        int tipo = grade[r][c];
        float cx = offsetX + (c + 0.5f) * cellSize;
        float cy = offsetY + (r + 0.5f) * cellSize;
        float dx = bolaX - cx;
        float dy = bolaY - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (tipo == CELULA_MOEDA && dist < cellSize * 0.30f) {
            grade[r][c] = CELULA_CAMINHO;
            moedasColetadas++;
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (listener != null) {
                listener.onMoedaColetada(moedasColetadas, totalMoedas);
            }
            return false;
        }

        if (tipo == CELULA_BURACO && dist < cellSize * 0.25f) {
            bolaX = inicioX;
            bolaY = inicioY;
            velX = 0f;
            velY = 0f;
            totalQuedas++;
            rastro.clear();
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            if (listener != null) {
                listener.onCaiuNoBuraco(totalQuedas);
            }
            return true;
        }

        if (tipo == CELULA_CHEGADA && dist < cellSize * 0.34f) {
            jogoAtivo = false;
            velX = 0f;
            velY = 0f;
            performHapticFeedback(HapticFeedbackConstants.CONFIRM);
            if (listener != null) {
                listener.onFaseConcluida(tempoAcumuladoMs, moedasColetadas, totalMoedas);
            }
            return true;
        }

        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        if (modoUso != MODO_USO_NENHUM && jogoAtivo && !jogoPausado) {
            int[] celula = celulaEm(x, y);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (celula != null) {
                    destaqueLinha = celula[0];
                    destaqueColuna = celula[1];
                    invalidate();
                }
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                if (celula != null) {
                    destaqueLinha = celula[0];
                    destaqueColuna = celula[1];
                    invalidate();
                }
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (celula != null) {
                    aplicarItemNaCelula(celula[0], celula[1]);
                } else if (listener != null) {
                    listener.onAcaoInvalida("Toque dentro do labirinto.");
                }
                return true;
            }
        }

        if (!modoToqueFallback || !jogoAtivo || jogoPausado) {
            return super.onTouchEvent(event);
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                ultimoToqueX = x;
                ultimoToqueY = y;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = x - ultimoToqueX;
                float dy = y - ultimoToqueY;
                accelFiltradaX = Math.max(-6f, Math.min(6f, dx * 0.15f));
                accelFiltradaY = Math.max(-6f, Math.min(6f, dy * 0.15f));
                ultimoToqueX = x;
                ultimoToqueY = y;
                return true;
            case MotionEvent.ACTION_UP:
                accelFiltradaX = 0f;
                accelFiltradaY = 0f;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Nullable
    private int[] celulaEm(float x, float y) {
        int c = (int) ((x - offsetX) / cellSize);
        int r = (int) ((y - offsetY) / cellSize);
        if (r < 0 || r >= linhas || c < 0 || c >= colunas) {
            return null;
        }
        return new int[]{r, c};
    }

    private void aplicarItemNaCelula(int r, int c) {
        boolean naBorda = r <= 0 || r >= linhas - 1 || c <= 0 || c >= colunas - 1;

        if (modoUso == MODO_USO_MARTELO) {
            if (naBorda || grade[r][c] != CELULA_PAREDE) {
                if (listener != null) {
                    listener.onAcaoInvalida("Escolha uma parede interna para quebrar.");
                }
                return;
            }
            grade[r][c] = CELULA_CAMINHO;
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            modoUso = MODO_USO_NENHUM;
            destaqueLinha = -1;
            destaqueColuna = -1;
            if (listener != null) {
                listener.onItemAplicado("martelo");
            }
            invalidate();
            return;
        }

        if (modoUso == MODO_USO_PEDRA) {
            if (grade[r][c] != CELULA_BURACO) {
                if (listener != null) {
                    listener.onAcaoInvalida("Escolha um buraco para tampar.");
                }
                return;
            }
            grade[r][c] = CELULA_PEDRA;
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            modoUso = MODO_USO_NENHUM;
            destaqueLinha = -1;
            destaqueColuna = -1;
            if (listener != null) {
                listener.onItemAplicado("pedra");
            }
            invalidate();
        }
    }

    private static float limitar(float valor, float minimo, float maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private static int comAlfa(int cor, int alfa) {
        return Color.argb(alfa, Color.red(cor), Color.green(cor), Color.blue(cor));
    }

    private static int escurecer(int cor, float fator) {
        return Color.rgb(
                (int) (Color.red(cor) * fator),
                (int) (Color.green(cor) * fator),
                (int) (Color.blue(cor) * fator));
    }

    private static int misturar(int de, int para, float fracao) {
        float f = Math.max(0f, Math.min(1f, fracao));
        return Color.rgb(
                (int) (Color.red(de) + (Color.red(para) - Color.red(de)) * f),
                (int) (Color.green(de) + (Color.green(para) - Color.green(de)) * f),
                (int) (Color.blue(de) + (Color.blue(para) - Color.blue(de)) * f));
    }
}
