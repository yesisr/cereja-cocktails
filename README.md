<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="96" height="96" alt="Ícone do Cereja Cocktails">

# Cereja Cocktails

O Cereja é uma app Android de receitas de cocktails em português de Portugal. Nasceu de um trabalho com uma API em Kotlin para a cadeira de Programação de Dispositivos Móveis, no 3.º ano da licenciatura em Engenharia de Sistemas Informáticos na UPCA.

<p>
  <img src="docs/imagens/inicio.jpg" width="240" alt="Ecrã inicial do Cereja com a sugestão Zima Blaster e o botão para escolher outro cocktail">
  <img src="docs/imagens/receita.jpg" width="240" alt="Receita do Zima Blaster com os ingredientes e as quantidades em mililitros">
</p>

## Funcionalidades

A app abre com um cocktail ao acaso. Para tirar outro, toca no shaker ou abana o telemóvel. Também podes percorrer a lista pela primeira letra ou pesquisar pelo nome.

Cada receita mostra os ingredientes, as medidas e como preparar o cocktail. Onde ainda falta uma tradução, aparece o texto original. Podes partilhar a ligação da receita ou guardá-la nos favoritos durante a sessão.

## Executar localmente

1. Instala o Android Studio, o JDK 21 e a plataforma Android SDK 37.1.
2. Abre a pasta do projeto no Android Studio e deixa o Gradle sincronizar.
3. Usa um emulador ou um telemóvel com Android 7.0 (API 24) ou superior. Se usares um telemóvel, ativa a depuração USB.
4. Seleciona `app` e carrega em **Run**. A app precisa de internet para ir buscar as receitas e as fotografias.

Se preferires o terminal, aponta `JAVA_HOME` para o JDK 21 e `ANDROID_HOME` para a pasta do Android SDK. Com o emulador aberto ou o telemóvel ligado, podes instalar a versão de desenvolvimento.

```bash
./gradlew :app:installDebug
```

## Testes e release

```bash
./gradlew :app:testDebugUnitTest :app:lintRelease
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:assembleRelease
```

Para o teste instrumentado, deixa o emulador aberto ou liga o telemóvel. No Windows, usa `gradlew.bat`.

O APK da versão 1.0 fica em `app/build/outputs/apk/release/app-release-unsigned.apk`. Para o distribuir, usa a tua chave de release e a opção **Build → Generate Signed App Bundle or APK** do Android Studio. [Como assinar um APK](https://developer.android.com/studio/publish/app-signing)

## Projeto e créditos

A app foi escrita em Kotlin com Jetpack Compose. No módulo `app`, os ViewModels fazem os pedidos com OkHttp e o Coil carrega as fotografias. As traduções estão no ficheiro [`traducoes_pt.json`](app/src/main/assets/traducoes_pt.json).

As receitas e as fotografias vêm da TheCocktailDB. A chave pública `1` serve para desenvolvimento e trabalhos académicos. Para publicar a app, é preciso uma chave Premium. [Documentação da TheCocktailDB](https://www.thecocktaildb.com/documentation)

O projeto inclui um guia com exemplos e uma explicação de como o código estava organizado no início. [Guia de implementação](GUIA.md)

As duas fontes da app têm licença SIL Open Font License. [Instrument Sans](licenses/InstrumentSans-OFL.txt) e [Shrikhand](licenses/Shrikhand-OFL.txt)
