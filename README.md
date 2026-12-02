# Labirinto por Inclinação (Tilt Maze)

Projeto Final Individual — **Programação III**  
**Curso:** Sistemas de Informação — UEMG Passos  
**Stack:** Java Nativo • Android Studio • Gradle Kotlin DSL (`build.gradle.kts`)

---

## Visão Geral do Projeto

O **Labirinto por Inclinação** é um jogo mobile 2D nativo em Java no qual o jogador guia uma bolinha através de labirintos com diferentes níveis de dificuldade (**Fácil**, **Médio** e **Difícil**) apenas inclinando o smartphone. A arquitetura consolida todos os padrões e APIs trabalhados ao longo da disciplina de Programação III (*Calculadora*, *AppCadProdutos*, *SimplePaint*, *AppUseCamera*, *SmartWalk* e *LembreteInteligente*).

### Funcionalidades Principais
- **Física e Renderização 2D Customizada:** Labirintos desenhados via `Canvas`, `Paint` (`FILL`, `STROKE`, `setAntiAlias(true)`) e `Path`, com detecção contínua de colisão por eixo, atrito, restituição, buracos/armadilhas e estrela de chegada.
- **Controle por Acelerômetro:** Leitura contínua do `Sensor.TYPE_ACCELEROMETER` com filtro passa-baixa para movimento suave, respeitando o ciclo de vida (`registerListener` em `onResume` e `unregisterListener` em `onPause`). Inclui fallback opcional por toque para testes em emulador.
- **Persistência Local (SQLite + DAO):** Armazenamento local de recordes (jogador, tempo em ms, fase, data/hora e foto de avatar) usando `SQLiteOpenHelper`, `ContentValues` e `Cursor`.
- **Ranking Interativo:** Listagem ordenada por menor tempo em `ListView` com `ArrayAdapter` customizado, filtro por fase e menu de contexto (`onCreateContextMenu`) para exclusão individual ou limpeza total.
- **Personalização com Câmera:** Captura de foto real via `MediaStore.ACTION_IMAGE_CAPTURE` e `FileProvider` (com permissão `CAMERA` em tempo de execução), usada no avatar do ranking e opcionalmente como textura circular da bolinha dentro do labirinto.
- **Notificação de Novo Recorde:** Disparo de notificação de alta prioridade (`NotificationChannel` + `PendingIntent`) ao superar o melhor tempo da fase, com verificação de permissão `POST_NOTIFICATIONS` no Android 13+ (API 33+).

---

## Mapeamento de Recursos da Disciplina

A tabela abaixo mapeia cada recurso exigido na atividade à classe Java exata onde ele foi implementado:

| Recurso Exigido | Projeto de Referência | Classe(s) Java de Implementação | Principais APIs / Métodos Utilizados |
| :--- | :--- | :--- | :--- |
| **Fundamentos de UI e Eventos** | *Calculadora* | `MainActivity`, `GameActivity`, `RankingActivity`, `PerfilActivity` | `AppCompatActivity`, `setContentView(...)`, `findViewById(...)`, `View.OnClickListener` |
| **Navegação Multi-Activity (Intents)** | *AppCadProdutos* | `MainActivity`, `GameActivity`, `RankingActivity`, `PerfilActivity`, `JogadorConfigModel` | `Intent`, `putExtra(...)`, `getSerializableExtra(...)`, `ActivityResultLauncher` |
| **Persistência SQLite / Padrão DAO** | *AppCadProdutos* | `RecordeDAO`, `RecordeModel`, `RankingActivity`, `RecordeAdapter` | `SQLiteOpenHelper`, `ContentValues`, `Cursor`, `rawQuery`, `ListView`, `ArrayAdapter`, `onCreateContextMenu` |
| **Gráficos Customizados (Canvas)** | *SimplePaint* | `LabirintoView` | `View`, `onDraw(Canvas)`, `onSizeChanged(...)`, `Paint`, `Path`, `invalidate()`, `onTouchEvent(...)` |
| **Sensores de Movimento** | *SmartWalk* | `GameActivity`, `LabirintoView` | `SensorManager`, `Sensor.TYPE_ACCELEROMETER`, `SensorEventListener`, `onResume()`, `onPause()`, `onSensorChanged(...)` |
| **Câmera e Permissões** | *AppUseCamera* | `PerfilActivity` | `Manifest.permission.CAMERA`, `ContextCompat.checkSelfPermission`, `FileProvider.getUriForFile`, `MediaStore.ACTION_IMAGE_CAPTURE`, `getExternalFilesDir` |
| **Notificações do Sistema** | *LembreteInteligente* | `NotificacaoHelper`, `MainActivity`, `GameActivity` | `NotificationChannel`, `NotificationCompat.Builder`, `NotificationManager`, `PendingIntent`, `POST_NOTIFICATIONS` (API 33+) |

---

## Estrutura de Pacotes e Arquivos

```text
LabirintoInclinacao/
├── .gitignore
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/br/edu/uemg/labirintoinclinacao/
        │   ├── activities/
        │   │   ├── MainActivity.java
        │   │   ├── GameActivity.java
        │   │   ├── RankingActivity.java
        │   │   ├── PerfilActivity.java
        │   │   └── RecordeAdapter.java
        │   ├── dao/
        │   │   └── RecordeDAO.java
        │   ├── model/
        │   │   ├── JogadorConfigModel.java
        │   │   └── RecordeModel.java
        │   ├── util/
        │   │   └── NotificacaoHelper.java
        │   └── view/
        │       └── LabirintoView.java
        └── res/
            ├── drawable/
            │   ├── ic_avatar_placeholder.xml
            │   └── ic_trophy_notification.xml
            ├── layout/
            │   ├── activity_main.xml
            │   ├── activity_game.xml
            │   ├── activity_ranking.xml
            │   ├── activity_perfil.xml
            │   └── item_recorde.xml
            ├── values/
            │   ├── colors.xml
            │   ├── strings.xml
            │   └── themes.xml
            └── xml/
                └── file_paths.xml
```

---

## Como Abrir, Compilar e Testar

1. **Abrir no Android Studio:**
   - Selecione **File > Open** e aponte para a **pasta raiz** do projeto (`LabirintoInclinacao` ou `LabirintoInclinacao-main`, onde fica o `settings.gradle.kts`) — **não abra a subpasta `app/` diretamente**.
   - O projeto já inclui `gradle/wrapper/gradle-wrapper.properties` (Gradle 9.3.0 + AGP 8.4.1) e `android.overridePathCheck=true` no `gradle.properties` para evitar bloqueio quando o caminho do usuário no Windows possui acentos (ex.: `João Eduardo`).
   - Aguarde o **Gradle Sync** concluir automaticamente.

2. **Testes em Dispositivo Físico (Recomendado para Acelerômetro):**
   - Ative as **Opções do Desenvolvedor** e a **Depuração USB** no smartphone Android.
   - Conecte via USB e execute o app em `Run 'app'`.
   - Valide em dispositivo físico:
     1. Inclinação nos 4 sentidos (esquerda, direita, cima, baixo) e suavidade do movimento.
     2. Bloqueio da orientação em retrato (`portrait`) durante a partida na `GameActivity`.
     3. Liberação de bateria/sensor ao minimizar o app (`onPause` -> `unregisterListener`) e retomada ao voltar (`onResume`).
     4. Captura de foto real na `PerfilActivity` e exibição circular na bolinha.
     5. Recebimento da notificação ao bater o primeiro recorde ou superar o melhor tempo da fase (Android 13+ exige aceitar a permissão na primeira abertura).

3. **Testes no Emulador Android Studio:**
   - Utilize **Extended Controls (`...`) > Virtual sensors > Accelerometer** para simular inclinações no emulador.
   - Se o perfil do emulador não expuser acelerômetro físico, a `GameActivity` habilita automaticamente o fallback por toque (`onTouchEvent`) na `LabirintoView`.
