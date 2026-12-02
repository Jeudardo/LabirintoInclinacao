package br.edu.uemg.labirintoinclinacao.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import br.edu.uemg.labirintoinclinacao.model.JogadorConfigModel;

/**
 * View customizada responsável por renderizar o labirinto e simular a física da bolinha.
 * Segue o padrão SimplePaint (estende android.view.View, Paint, Path, Canvas, onDraw, invalidate),
 * integrado com os valores do acelerômetro (padrão SmartWalk).
 */
public class LabirintoView extends View {

    // Códigos das células da matriz do labirinto
    public static final int CELULA_CAMINHO = 0;
    public static final int CELULA_PAREDE = 1;
    public static final int CELULA_INICIO = 2;
    public static final int CELULA_CHEGADA = 3;
    public static final int CELULA_BURACO = 4;

    // Constantes de física e suavização do sensor
    private static final float ALPHA_FILTRO_PASSA_BAIXA = 0.25f;
    private static final float SENSIBILIDADE_ACELERACAO = 220f;
    private static final float ATRITO_POR_FRAME = 0.94f;
    private static final float RESTITUICAO_COLISAO = 0.35f;
    private static final float VELOCIDADE_MAXIMA = 750f;
    private static final int SUBPASSOS_FISICA = 4;

    public interface OnLabirintoListener {
        void onTempoAtualizado(long tempoDecorridoMs);
        void onCaiuNoBuraco(int totalQuedas);
        void onChegadaAlcancada(long tempoFinalMs);
    }

    private OnLabirintoListener listener;

    // Mapas por dificuldade
    private int[][] mapaAtual;
    private int linhas;
    private int colunas;

    // Geometria calculada em onSizeChanged
    private float cellSize;
    private float offsetX;
    private float offsetY;

    // Estado físico da bolinha (posição em pixels na View, velocidade em px/s)
    private float bolaX;
    private float bolaY;
    private float raioBola;
    private float velX;
    private float velY;

    // Posição inicial em pixels (para resetar ao cair em buraco)
    private float inicioX;
    private float inicioY;

    // Aceleração filtrada vinda do SensorEventListener
    private float accelFiltradaX;
    private float accelFiltradaY;

    // Controle de tempo e estado da partida
    private boolean jogoAtivo = false;
    private boolean jogoPausado = false;
    private boolean modoToqueFallback = false;
    private long ultimoFrameMs = 0L;
    private long tempoAcumuladoMs = 0L;
    private int totalQuedas = 0;

    // Controle opcional de toque para teste rápido em emulador sem sensor
    private float ultimoToqueX;
    private float ultimoToqueY;

    // Pincéis (Paint) e geometria vetorial (Path) - Padrão SimplePaint
    private Paint paintPiso;
    private Paint paintGrade;
    private Paint paintParede;
    private Paint paintParedeBorda;
    private Paint paintInicio;
    private Paint paintChegada;
    private Paint paintChegadaBorda;
    private Paint paintBuraco;
    private Paint paintBuracoBorda;
    private Paint paintBolinha;
    private Paint paintBolinhaBrilho;
    private Paint paintBolinhaBorda;
    private Paint paintSombra;

    private Path pathGrade;
    private Path pathEstrelaChegada;
    private Path pathClipBolinha;
    private final RectF rectAux = new RectF();

    // Textura opcional da bolinha com a foto da câmera
    private Bitmap avatarBitmap;
    private boolean usarFotoNaBolinha = false;

    public LabirintoView(Context context) {
        super(context);
        inicializarPincéis();
        carregarFase(JogadorConfigModel.FASE_FACIL);
    }

    public LabirintoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        inicializarPincéis();
        carregarFase(JogadorConfigModel.FASE_FACIL);
    }

    public LabirintoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        inicializarPincéis();
        carregarFase(JogadorConfigModel.FASE_FACIL);
    }

    private void inicializarPincéis() {
        paintPiso = new Paint();
        paintPiso.setColor(Color.parseColor("#ECEFF1"));
        paintPiso.setStyle(Paint.Style.FILL);
        paintPiso.setAntiAlias(true);

        paintGrade = new Paint();
        paintGrade.setColor(Color.parseColor("#CFD8DC"));
        paintGrade.setStyle(Paint.Style.STROKE);
        paintGrade.setStrokeWidth(1.5f);
        paintGrade.setAntiAlias(true);

        paintParede = new Paint();
        paintParede.setColor(Color.parseColor("#263238"));
        paintParede.setStyle(Paint.Style.FILL);
        paintParede.setAntiAlias(true);

        paintParedeBorda = new Paint();
        paintParedeBorda.setColor(Color.parseColor("#455A64"));
        paintParedeBorda.setStyle(Paint.Style.STROKE);
        paintParedeBorda.setStrokeWidth(3f);
        paintParedeBorda.setAntiAlias(true);

        paintInicio = new Paint();
        paintInicio.setColor(Color.parseColor("#81C784"));
        paintInicio.setStyle(Paint.Style.FILL);
        paintInicio.setAntiAlias(true);

        paintChegada = new Paint();
        paintChegada.setColor(Color.parseColor("#FFB300"));
        paintChegada.setStyle(Paint.Style.FILL);
        paintChegada.setAntiAlias(true);

        paintChegadaBorda = new Paint();
        paintChegadaBorda.setColor(Color.parseColor("#FF6F00"));
        paintChegadaBorda.setStyle(Paint.Style.STROKE);
        paintChegadaBorda.setStrokeWidth(4f);
        paintChegadaBorda.setAntiAlias(true);

        paintBuraco = new Paint();
        paintBuraco.setColor(Color.parseColor("#111111"));
        paintBuraco.setStyle(Paint.Style.FILL);
        paintBuraco.setAntiAlias(true);

        paintBuracoBorda = new Paint();
        paintBuracoBorda.setColor(Color.parseColor("#D32F2F"));
        paintBuracoBorda.setStyle(Paint.Style.STROKE);
        paintBuracoBorda.setStrokeWidth(4f);
        paintBuracoBorda.setAntiAlias(true);

        paintSombra = new Paint();
        paintSombra.setColor(Color.argb(70, 0, 0, 0));
        paintSombra.setStyle(Paint.Style.FILL);
        paintSombra.setAntiAlias(true);

        paintBolinha = new Paint();
        paintBolinha.setColor(Color.parseColor("#1E88E5"));
        paintBolinha.setStyle(Paint.Style.FILL);
        paintBolinha.setAntiAlias(true);

        paintBolinhaBrilho = new Paint();
        paintBolinhaBrilho.setColor(Color.argb(140, 255, 255, 255));
        paintBolinhaBrilho.setStyle(Paint.Style.FILL);
        paintBolinhaBrilho.setAntiAlias(true);

        paintBolinhaBorda = new Paint();
        paintBolinhaBorda.setColor(Color.parseColor("#0D47A1"));
        paintBolinhaBorda.setStyle(Paint.Style.STROKE);
        paintBolinhaBorda.setStrokeWidth(3f);
        paintBolinhaBorda.setAntiAlias(true);

        pathGrade = new Path();
        pathEstrelaChegada = new Path();
        pathClipBolinha = new Path();
    }

    public void setOnLabirintoListener(OnLabirintoListener listener) {
        this.listener = listener;
    }

    public void setModoToqueFallback(boolean habilitar) {
        this.modoToqueFallback = habilitar;
    }

    /**
     * Carrega uma foto salva pela câmera para usar como textura circular da bolinha.
     */
    public void configurarAvatarBolinha(@Nullable String caminhoFoto, boolean usarFoto) {
        this.usarFotoNaBolinha = usarFoto && caminhoFoto != null && !caminhoFoto.isEmpty();
        if (this.usarFotoNaBolinha) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 4;
            this.avatarBitmap = BitmapFactory.decodeFile(caminhoFoto, opts);
        } else {
            this.avatarBitmap = null;
        }
        invalidate();
    }

    /**
     * Seleciona a matriz do labirinto de acordo com a fase escolhida.
     */
    public void carregarFase(String fase) {
        if (JogadorConfigModel.FASE_DIFICIL.equals(fase)) {
            mapaAtual = new int[][]{
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 2, 0, 0, 1, 0, 0, 0, 4, 0, 1},
                    {1, 1, 1, 0, 1, 0, 1, 0, 1, 0, 1},
                    {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1},
                    {1, 0, 1, 4, 1, 1, 1, 1, 1, 0, 1},
                    {1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 1},
                    {1, 0, 1, 0, 1, 4, 1, 0, 1, 0, 1},
                    {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1},
                    {1, 4, 1, 0, 1, 0, 1, 1, 1, 4, 1},
                    {1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1},
                    {1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1},
                    {1, 0, 0, 4, 0, 0, 0, 0, 1, 3, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
            };
        } else if (JogadorConfigModel.FASE_MEDIO.equals(fase)) {
            mapaAtual = new int[][]{
                    {1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {1, 2, 0, 0, 1, 0, 0, 4, 1},
                    {1, 1, 1, 0, 1, 0, 1, 0, 1},
                    {1, 0, 0, 0, 0, 0, 1, 0, 1},
                    {1, 0, 1, 4, 1, 1, 1, 0, 1},
                    {1, 0, 1, 0, 0, 0, 0, 0, 1},
                    {1, 0, 0, 0, 1, 0, 1, 4, 1},
                    {1, 4, 1, 0, 1, 0, 1, 0, 1},
                    {1, 0, 1, 0, 0, 0, 0, 0, 1},
                    {1, 0, 0, 0, 1, 4, 1, 3, 1},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1}
            };
        } else {
            mapaAtual = new int[][]{
                    {1, 1, 1, 1, 1, 1, 1},
                    {1, 2, 0, 0, 1, 0, 1},
                    {1, 1, 1, 0, 1, 0, 1},
                    {1, 0, 0, 0, 0, 0, 1},
                    {1, 0, 1, 1, 1, 4, 1},
                    {1, 0, 0, 0, 1, 0, 1},
                    {1, 4, 1, 0, 0, 0, 1},
                    {1, 0, 0, 0, 1, 3, 1},
                    {1, 1, 1, 1, 1, 1, 1}
            };
        }
        linhas = mapaAtual.length;
        colunas = mapaAtual[0].length;
        calcularGeometria(getWidth(), getHeight());
        reiniciarPartida();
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

    public void reiniciarPartida() {
        bolaX = inicioX;
        bolaY = inicioY;
        velX = 0f;
        velY = 0f;
        accelFiltradaX = 0f;
        accelFiltradaY = 0f;
        tempoAcumuladoMs = 0L;
        totalQuedas = 0;
        ultimoFrameMs = SystemClock.elapsedRealtime();
        jogoAtivo = true;
        jogoPausado = false;
        if (listener != null) {
            listener.onTempoAtualizado(0L);
        }
        invalidate();
    }

    /**
     * Recebe os valores brutos do acelerômetro (event.values[0] e event.values[1])
     * e aplica filtro passa-baixa para movimento suave da bolinha.
     * Em orientação portrait:
     * - Inclinar para direita torna values[0] negativo -> deslocamento positivo em X (-values[0])
     * - Inclinar para frente/topo torna values[1] negativo -> deslocamento negativo em Y (+values[1])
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
        if (w <= 0 || h <= 0 || mapaAtual == null) {
            return;
        }
        float padding = 24f;
        float larguraUtil = Math.max(1f, w - 2 * padding);
        float alturaUtil = Math.max(1f, h - 2 * padding);

        cellSize = Math.min(larguraUtil / colunas, alturaUtil / linhas);
        float larguraLabirinto = cellSize * colunas;
        float alturaLabirinto = cellSize * linhas;

        offsetX = (w - larguraLabirinto) / 2f;
        offsetY = (h - alturaLabirinto) / 2f;
        raioBola = cellSize * 0.33f;

        // Pré-constrói Path da grade do piso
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

        // Localiza início e pré-constrói Path da estrela de chegada
        pathEstrelaChegada.reset();
        for (int r = 0; r < linhas; r++) {
            for (int c = 0; c < colunas; c++) {
                float cx = offsetX + (c + 0.5f) * cellSize;
                float cy = offsetY + (r + 0.5f) * cellSize;
                if (mapaAtual[r][c] == CELULA_INICIO) {
                    inicioX = cx;
                    inicioY = cy;
                } else if (mapaAtual[r][c] == CELULA_CHEGADA) {
                    construirEstrela(pathEstrelaChegada, cx, cy, cellSize * 0.36f, cellSize * 0.16f, 5);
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

        if (mapaAtual == null || cellSize <= 0f) {
            return;
        }

        // 1. Atualiza física e cronômetro se o jogo estiver rodando
        if (jogoAtivo && !jogoPausado) {
            long agora = SystemClock.elapsedRealtime();
            long deltaMs = agora - ultimoFrameMs;
            ultimoFrameMs = agora;
            if (deltaMs > 50L) {
                deltaMs = 50L; // Evita saltos após pausas
            }
            if (deltaMs > 0L) {
                tempoAcumuladoMs += deltaMs;
                if (listener != null) {
                    listener.onTempoAtualizado(tempoAcumuladoMs);
                }
                atualizarFisica(deltaMs / 1000f);
            }
        }

        // 2. Desenha fundo e grade do labirinto
        float larguraTotal = cellSize * colunas;
        float alturaTotal = cellSize * linhas;
        canvas.drawRect(offsetX, offsetY, offsetX + larguraTotal, offsetY + alturaTotal, paintPiso);
        canvas.drawPath(pathGrade, paintGrade);

        // 3. Desenha paredes, início, buracos e chegada
        for (int r = 0; r < linhas; r++) {
            for (int c = 0; c < colunas; c++) {
                int tipo = mapaAtual[r][c];
                float left = offsetX + c * cellSize;
                float top = offsetY + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;
                float cx = left + cellSize / 2f;
                float cy = top + cellSize / 2f;

                if (tipo == CELULA_PAREDE) {
                    rectAux.set(left + 1f, top + 1f, right - 1f, bottom - 1f);
                    canvas.drawRoundRect(rectAux, 6f, 6f, paintParede);
                    canvas.drawRoundRect(rectAux, 6f, 6f, paintParedeBorda);
                } else if (tipo == CELULA_INICIO) {
                    canvas.drawCircle(cx, cy, cellSize * 0.34f, paintInicio);
                } else if (tipo == CELULA_BURACO) {
                    float raioBuraco = cellSize * 0.32f;
                    canvas.drawCircle(cx, cy, raioBuraco, paintBuraco);
                    canvas.drawCircle(cx, cy, raioBuraco, paintBuracoBorda);
                } else if (tipo == CELULA_CHEGADA) {
                    canvas.drawPath(pathEstrelaChegada, paintChegada);
                    canvas.drawPath(pathEstrelaChegada, paintChegadaBorda);
                }
            }
        }

        // 4. Desenha sombra e bolinha (com textura da foto se habilitada)
        canvas.drawCircle(bolaX + 4f, bolaY + 5f, raioBola, paintSombra);

        if (usarFotoNaBolinha && avatarBitmap != null) {
            canvas.save();
            pathClipBolinha.reset();
            pathClipBolinha.addCircle(bolaX, bolaY, raioBola, Path.Direction.CW);
            canvas.clipPath(pathClipBolinha);
            rectAux.set(bolaX - raioBola, bolaY - raioBola, bolaX + raioBola, bolaY + raioBola);
            canvas.drawBitmap(avatarBitmap, null, rectAux, paintBolinha);
            canvas.restore();
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBolinhaBorda);
        } else {
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBolinha);
            canvas.drawCircle(bolaX - raioBola * 0.3f, bolaY - raioBola * 0.3f,
                    raioBola * 0.25f, paintBolinhaBrilho);
            canvas.drawCircle(bolaX, bolaY, raioBola, paintBolinhaBorda);
        }

        // 5. Loop contínuo de redesenho (padrão SimplePaint)
        if (jogoAtivo && !jogoPausado) {
            invalidate();
        }
    }

    private void atualizarFisica(float dt) {
        velX += accelFiltradaX * SENSIBILIDADE_ACELERACAO * dt;
        velY += accelFiltradaY * SENSIBILIDADE_ACELERACAO * dt;

        // Aplica atrito suave
        velX *= ATRITO_POR_FRAME;
        velY *= ATRITO_POR_FRAME;

        // Limita velocidade máxima para manter colisão estável
        velX = Math.max(-VELOCIDADE_MAXIMA, Math.min(VELOCIDADE_MAXIMA, velX));
        velY = Math.max(-VELOCIDADE_MAXIMA, Math.min(VELOCIDADE_MAXIMA, velY));

        float subDt = dt / SUBPASSOS_FISICA;
        for (int i = 0; i < SUBPASSOS_FISICA; i++) {
            // Movimento e colisão separados por eixo permitem deslizar pelas paredes
            bolaX += velX * subDt;
            resolverColisoesParedes(true);

            bolaY += velY * subDt;
            resolverColisoesParedes(false);

            if (verificarArmadilhasEChegada()) {
                break;
            }
        }
    }

    private void resolverColisoesParedes(boolean eixoX) {
        // Mantém a bolinha dentro dos limites externos do labirinto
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

        // Verifica células vizinhas à bolinha
        int colMin = Math.max(0, (int) ((bolaX - raioBola - offsetX) / cellSize) - 1);
        int colMax = Math.min(colunas - 1, (int) ((bolaX + raioBola - offsetX) / cellSize) + 1);
        int linMin = Math.max(0, (int) ((bolaY - raioBola - offsetY) / cellSize) - 1);
        int linMax = Math.min(linhas - 1, (int) ((bolaY + raioBola - offsetY) / cellSize) + 1);

        for (int r = linMin; r <= linMax; r++) {
            for (int c = colMin; c <= colMax; c++) {
                if (mapaAtual[r][c] != CELULA_PAREDE) {
                    continue;
                }
                float left = offsetX + c * cellSize;
                float top = offsetY + r * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                // Ponto mais próximo do retângulo da parede ao centro da bolinha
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
                        // Caso raro de centro exatamente na borda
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

    private boolean verificarArmadilhasEChegada() {
        int c = (int) ((bolaX - offsetX) / cellSize);
        int r = (int) ((bolaY - offsetY) / cellSize);
        if (r < 0 || r >= linhas || c < 0 || c >= colunas) {
            return false;
        }

        int tipo = mapaAtual[r][c];
        if (tipo != CELULA_BURACO && tipo != CELULA_CHEGADA) {
            return false;
        }

        float cx = offsetX + (c + 0.5f) * cellSize;
        float cy = offsetY + (r + 0.5f) * cellSize;
        float dx = bolaX - cx;
        float dy = bolaY - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (tipo == CELULA_BURACO && dist < cellSize * 0.26f) {
            // Caiu na armadilha: reposiciona no início mantendo o cronômetro
            bolaX = inicioX;
            bolaY = inicioY;
            velX = 0f;
            velY = 0f;
            totalQuedas++;
            if (listener != null) {
                listener.onCaiuNoBuraco(totalQuedas);
            }
            return true;
        }

        if (tipo == CELULA_CHEGADA && dist < cellSize * 0.34f) {
            jogoAtivo = false;
            velX = 0f;
            velY = 0f;
            if (listener != null) {
                listener.onChegadaAlcancada(tempoAcumuladoMs);
            }
            return true;
        }

        return false;
    }

    /**
     * Fallback opcional por toque (padrão SimplePaint onTouchEvent) para facilitar
     * testes no emulador caso o aparelho não tenha acelerômetro ou modo toque seja ativado.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!modoToqueFallback || !jogoAtivo || jogoPausado) {
            return super.onTouchEvent(event);
        }
        float x = event.getX();
        float y = event.getY();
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
}
