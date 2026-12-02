package br.edu.uemg.labirintoinclinacao.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.activities.RankingActivity;

/**
 * Utilitário para criação de canal e disparo de notificações do sistema.
 * Segue o padrão da disciplina (LembreteInteligente):
 * NotificationChannel (API 26+) + NotificationCompat.Builder + PendingIntent + checagem API 33+.
 */
public final class NotificacaoHelper {

    public static final String CHANNEL_ID = "labirinto_recordes_channel";
    private static final String CHANNEL_NAME = "Recordes do Labirinto";
    private static final int NOTIFICATION_ID_RECORDE = 1001;

    private NotificacaoHelper() {
    }

    public static void criarCanalNotificacao(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = (NotificationManager)
                    context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) {
                return;
            }
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alertas quando o jogador bate um novo recorde no labirinto.");
            manager.createNotificationChannel(channel);
        }
    }

    /**
     * Dispara uma notificação de novo recorde que abre a RankingActivity ao ser clicada.
     */
    public static void notificarNovoRecorde(Context context, String nomeJogador,
                                            String tempoFormatado, String fase) {
        // Checagem obrigatória de permissão em tempo de execução no Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            int permissionStatus = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS);
            if (permissionStatus != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        criarCanalNotificacao(context);

        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }

        Intent intentRanking = new Intent(context, RankingActivity.class);
        intentRanking.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intentRanking.putExtra("fase_filtro", fase);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intentRanking,
                pendingFlags
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_trophy_notification)
                .setContentTitle("Novo Recorde na fase " + fase + "!")
                .setContentText(nomeJogador + " concluiu o labirinto em " + tempoFormatado + ".")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(NOTIFICATION_ID_RECORDE, builder.build());
    }
}
