<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" height="112" alt="Ícone do Cereja Cocktails">
  <h1>Cereja</h1>
  <p>Abana o telemóvel para descobrir um cocktail.<br>Lê a receita em português de Portugal.</p>
  <p>
    <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin">
    <img src="https://img.shields.io/badge/Jetpack_Compose-2458A7?logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose">
    <img src="https://img.shields.io/badge/Android_7.0%2B-247344?logo=android&amp;logoColor=white" alt="Android 7.0 ou superior">
  </p>
  <p><a href="https://github.com/yesisr/cereja-cocktails/releases/latest"><strong>Descarregar APK de teste</strong></a></p>
  <p>
    <a href="#capturas">Capturas</a> ·
    <a href="#funcionalidades">Funcionalidades</a> ·
    <a href="#executar-localmente">Executar localmente</a> ·
    <a href="#testes-e-release">Testes e release</a>
  </p>
</div>

## Capturas

<table align="center">
  <tr>
    <td align="center"><img src="docs/imagens/inicio.jpg" width="205" alt="Ecrã inicial com o Zima Blaster e o botão do shaker"></td>
    <td align="center"><img src="docs/imagens/receita.jpg" width="205" alt="Receita do Zima Blaster com ingredientes e quantidades"></td>
  </tr>
  <tr>
    <td align="center">Cocktail ao acaso</td>
    <td align="center">Receita</td>
  </tr>
</table>

<table align="center">
  <tr>
    <td align="center"><img src="docs/imagens/catalogo.jpg" width="205" alt="Catálogo de cocktails com seleção por letra"></td>
    <td align="center"><img src="docs/imagens/pesquisa.jpg" width="205" alt="Campo de pesquisa e sugestões de cocktails clássicos"></td>
    <td align="center"><img src="docs/imagens/favoritos.jpg" width="205" alt="Lista de favoritos com o cocktail Margarita"></td>
  </tr>
  <tr>
    <td align="center">Catálogo A–Z</td>
    <td align="center">Pesquisa</td>
    <td align="center">Favoritos</td>
  </tr>
</table>

## Funcionalidades

- **Cocktail ao acaso.** O início mostra uma sugestão. Toca no shaker ou abana o telemóvel para fazer outro sorteio.
- **Catálogo e pesquisa.** Percorre os cocktails pela primeira letra, escreve um nome ou escolhe um dos clássicos sugeridos.
- **Receitas.** Vê o copo indicado, os ingredientes, as quantidades e a preparação. A app mostra o texto original quando falta uma tradução.
- **Favoritos e partilha.** Guarda cocktails nos favoritos durante a sessão ou partilha a ligação para a receita.

## Executar localmente

Instala o **Android Studio**, o **JDK 21** e a plataforma **Android SDK 37.1**. Para testar, usa um emulador ou um telemóvel com Android 7.0 (API 24) ou superior. A app precisa de internet e já vem configurada com a chave pública de desenvolvimento da TheCocktailDB.

```bash
git clone https://github.com/yesisr/cereja-cocktails.git
cd cereja-cocktails
```

Abre a pasta no Android Studio e espera pela sincronização do Gradle. Seleciona a configuração `app`, escolhe o emulador ou um telemóvel com a depuração USB ativa e carrega em **Run**.

Para instalar pelo terminal, define `JAVA_HOME` com o caminho do JDK 21 e `ANDROID_HOME` com o caminho do Android SDK. Com o emulador aberto ou o telemóvel ligado, corre o comando de instalação.

```bash
./gradlew :app:installDebug
```

## Arquitetura e tecnologias

| Tecnologia | Uso na app |
| --- | --- |
| Kotlin e Jetpack Compose | Ecrãs e animações, incluindo o líquido que reage à inclinação do telemóvel |
| Navigation Compose | Navegação entre os separadores e o detalhe da receita |
| ViewModel e StateFlow | Estado dos ecrãs, do carregamento aos resultados ou à mensagem de erro |
| OkHttp e TheCocktailDB | Pedidos para listar, pesquisar, sortear ou consultar uma receita pelo identificador |
| Coil e AndroidX Palette | Carregamento das fotografias e extração da cor usada na interface |

Ao abrir um cocktail, o ecrã de detalhe usa o identificador para pedir a receita completa. O modelo aplica as traduções ao ler a resposta da API. [ViewModel da receita](app/src/main/java/com/ipca/cocktail_dictionary/ui/home/CocktailDetailViewModel.kt) · [Traduções](app/src/main/assets/traducoes_pt.json)

## Testes e release

| Tarefa | Comando |
| --- | --- |
| Testes unitários | `./gradlew :app:testDebugUnitTest` |
| Testes instrumentados | `./gradlew :app:connectedDebugAndroidTest` |
| Análise estática da release | `./gradlew :app:lintRelease` |
| Gerar o APK de release | `./gradlew :app:assembleRelease` |

Para o teste instrumentado, deixa o emulador aberto ou liga o telemóvel. No Windows, usa `gradlew.bat`.

A build da versão 1.0 produz o APK por assinar em `app/build/outputs/apk/release/app-release-unsigned.apk`. Para o distribuir, usa a tua chave de release e a opção **Build → Generate Signed App Bundle or APK** do Android Studio. [Como assinar um APK](https://developer.android.com/studio/publish/app-signing)

## Contexto do projeto

O Cereja nasceu de um trabalho com uma API em Kotlin para a cadeira de Programação de Dispositivos Móveis, no 3.º ano da licenciatura em Engenharia de Sistemas Informáticos na UPCA.

## Créditos

- Projeto de Bruno Alexandre Moreira de Paiva. [Perfil no GitHub](https://github.com/yesisr)
- As receitas e fotografias vêm da TheCocktailDB. O projeto usa a chave pública `1` para desenvolvimento e trabalhos académicos. A publicação pública requer uma chave Premium. [Documentação da TheCocktailDB](https://www.thecocktaildb.com/documentation)
- As fontes da app têm licença SIL Open Font License. [Instrument Sans](licenses/InstrumentSans-OFL.txt) e [Shrikhand](licenses/Shrikhand-OFL.txt)
