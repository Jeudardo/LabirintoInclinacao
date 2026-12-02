# Labirinto Tilt 🎮

Um jogo casual para Android em que você guia uma bolinha por labirintos gerados
aleatoriamente apenas inclinando o celular. Colete moedas, desbloqueie fases e
personalize tudo na loja.

## O que tem no jogo

- **30 fases com mapas aleatórios** — cada fase sorteia um labirinto novo, com
  tamanho e quantidade de buracos que aumentam aos poucos.
- **3 moedas por fase** — as moedas ficam guardadas no seu perfil e podem ser
  gastas na loja. Toda fase tem um caminho garantido até a estrela e até cada
  moeda.
- **Progressão** — ao chegar na estrela, a próxima fase é desbloqueada.
- **Loja completa**:
  - 5 bolinhas coloridas por 5 moedas cada;
  - 3 bolinhas com textura (listras, xadrez e poá) por 10 moedas cada;
  - 4 rastros especiais (brilho, fogo, arco-íris e estelar) por 10 moedas cada;
  - 5 temas de mapa (neon, floresta, doce, espaço e vulcão) por 20 moedas cada;
  - martelo, pedra e cola por 2 moedas cada.
- **Itens utilizáveis**:
  - 🔨 **Martelo** quebra um trecho de parede;
  - 🪨 **Pedra** tampa um buraco;
  - 🧴 **Cola** deixa a bolinha firme, sem deslizar.
- **Perfil local** — escolha seu apelido e, se quiser, use uma foto sua como
  textura da bolinha. O nome aparece somente no seu aparelho.
- **Controles** — acelerômetro em aparelhos físicos e modo de arrastar o dedo
  para emuladores ou aparelhos sem sensor.

## Como jogar

1. Abra **Jogar Agora** e escolha uma fase liberada.
2. Incline o celular para movimentar a bolinha.
3. Desvie dos buracos, colete moedas e alcance a estrela.
4. Use os itens da barra inferior quando precisar de uma ajuda.
5. Volte ao menu para visitar a loja e trocar o visual.

## Como compilar

Requisitos:

- Android Studio com JDK 17;
- Android SDK 34.

Pelo Android Studio, abra a pasta raiz do projeto (onde fica o
`settings.gradle.kts`) e aguarde o Gradle Sync.

Pela linha de comando:

```bat
gradlew.bat :app:assembleDebug
```

O APK de debug é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Estrutura principal

```text
app/src/main/java/com/labirintotilt/game/
├── activities/   Menu, fases, partida, loja e perfil
├── model/        Catálogo da loja e gerador de labirintos
├── util/         Preferências locais do jogador
└── view/         Renderização, física e prévias dos cosméticos
```

O projeto usa Java nativo, `Canvas`/`Paint` para o desenho do jogo,
`SensorManager` para o acelerômetro, `SharedPreferences` para o progresso e
`FileProvider` para a foto do perfil.
