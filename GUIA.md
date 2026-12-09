# Cereja Cocktails: guião de implementação

Este foi o ponto de partida do Cereja na cadeira de Programação de Dispositivos Móveis, no 3.º ano da licenciatura em Engenharia de Sistemas Informáticos na UPCA. O exemplo das aulas era o MyNews. Aqui, a lista de notícias deu lugar a uma lista de cocktails. [Projeto MyNews](https://github.com/lgleto/PDM2627/tree/main/MyNews)

Os exemplos acompanham a primeira versão da app. Nessa altura, o detalhe mostrava os dados que vinham da lista. Na versão atual, a app abre com um cocktail ao acaso e o detalhe usa o identificador para ir buscar a receita completa.

## 0. Visão geral

### 0.1 A arquitetura do MyNews

```
upca/example/mynews/
├── MainActivity.kt        ← Scaffold + NavHost + sealed class Screen
│                            estados da top bar: title, isBaseScreen, topBarActions
├── Helpers.kt             ← extensões (encodeURL, datas)
├── models/
│   └── Article.kt         ← modelo + companion object fromJson(JSONObject)
└── ui/
    ├── components/
    │   ├── MyTopBar.kt
    │   └── MyBottomBar.kt
    └── home/
        ├── ArticlesViewModel.kt  ← ArticlesViewState + ViewModel com o pedido OkHttp
        ├── ArticlesView.kt       ← ArticlesView (liga ao VM) + ArticlesViewContent (desenha)
        ├── ArticleViewRow.kt     ← uma linha da lista
        └── ArticleDetailView.kt  ← detalhe
```

### 0.2 Estrutura inicial do Cereja

```
com/ipca/cocktail_dictionary/
├── MainActivity.kt
├── Helpers.kt                      (encodeURL, igual ao MyNews, + decodeURL)
├── models/
│   ├── Cocktail.kt                 (modelo + fromJson)
│   └── FavoritesRepository.kt      (para o bookmark; o MyNews não tem)
└── ui/
    ├── components/
    │   ├── MyTopBar.kt
    │   ├── MyBottomBar.kt
    │   └── LoadingView.kt          (o teu ficheiro atual, movido)
    ├── home/
    │   ├── CocktailsViewModel.kt
    │   ├── CocktailsView.kt
    │   ├── CocktailViewRow.kt
    │   └── CocktailDetailView.kt   (sem ViewModel, como o ArticleDetailView)
    ├── search/
    │   ├── SearchViewModel.kt
    │   └── SearchView.kt
    └── favorites/
        └── FavoritesView.kt
```

| Ecrã | Tipo | Pedido |
|---|---|---|
| **Cocktails**: lista por letra | base | `search.php?f={letra}` |
| **Pesquisar**: por nome | base | `search.php?s={nome}` |
| **Favoritos** | base | — (em memória) |
| **Detalhe** | detalhe (← voltar, ♥, partilhar) | nenhum: os dados vêm na rota |

### 0.3 Que dados mostrar

A primeira versão usava seis campos da API para preencher a lista e o detalhe.

| Campo da API | Propriedade | Onde aparece |
|---|---|---|
| `idDrink` | `id` | não aparece; serve para os favoritos e para o link de partilha |
| `strDrink` | `name` | lista + detalhe + título da top bar |
| `strCategory` | `category` | lista + detalhe |
| `strAlcoholic` | `alcoholic` | lista + detalhe |
| `strGlass` | `glass` | detalhe |
| `strDrinkThumb` | `thumb` | lista (pequena) + detalhe (grande) |

O exemplo usa `getString` para ler estes campos. Se faltar algum deles na resposta, a leitura pode lançar uma exceção.

> Se quiseres o detalhe mais completo, `strInstructions` (modo de preparação) é o único campo a
> mais que vale a pena. É opcional.


## 1. Dependências e permissão `INTERNET`

### 1.1 `app/build.gradle.kts`

No módulo da app, estas dependências tratam da navegação, dos pedidos HTTP e das imagens.

```kotlin
dependencies {
    // ... o que já tens
    implementation(libs.androidx.navigation.compose)

    // define a BOM and its version
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.5.0"))

    // define any required OkHttp artifacts without version
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.squareup.okhttp3:logging-interceptor")

    val lifecycle_version = "2.4.0"
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")
    // ViewModel utilities for Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle_version")

    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
}
```

### 1.2 `gradle/libs.versions.toml`

```toml
[versions]
# ...
navigationCompose = "2.10.2"

[libraries]
# ...
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
```

### 1.3 `AndroidManifest.xml`

Dentro de `<manifest>`, fora de `<application>`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

> O manifest do MyNews não tem esta linha, mas o enunciado pede-a explicitamente. Declara-a.

Escolhe *Sync Now* no Android Studio e compila o projeto.


## 2. Conhecer a API

Abre os dois endereços no navegador e compara o campo `drinks` nas respostas.

| Pedido | Resposta |
|---|---|
| `https://www.thecocktaildb.com/api/json/v1/1/search.php?f=a` | `{"drinks":[ {…}, {…} ]}` |
| `https://www.thecocktaildb.com/api/json/v1/1/search.php?s=xyzxyz` | `{"drinks":null}` |

Comparando com a NewsAPI do MyNews:

| | NewsAPI (MyNews) | TheCocktailDB |
|---|---|---|
| Lista em | `"articles"` | `"drinks"` |
| Sucesso indicado por | `"status": "ok"` | não há `status` |
| Sem resultados | `"articles": []` | `"drinks": null` |

O `"drinks": null` é a **única** diferença que obriga a mudar uma linha em relação ao professor
(passo 4).

Procura os seis campos da tabela 0.3 no JSON de `search.php?f=m` na entrada de Margarita.


## 3. `Helpers.kt` e `models/Cocktail.kt`

### 3.1 Mover ficheiros

Com *Refactor → Move*, que atualiza `package` e `import` automaticamente:
- `LoadingView.kt` → `com.ipca.cocktail_dictionary.ui.components`

### 3.2 `Helpers.kt`

> Igual ao `Helpers.kt` do MyNews, só com o que vamos usar.

```kotlin
package com.ipca.cocktail_dictionary

import java.net.URLEncoder

fun String.encodeURL(): String {
    return URLEncoder.encode(this, "UTF-8")
}
```

Vais usá-lo em dois sítios:
- ao navegar para o detalhe (passo 6), como o professor faz com o `url` do artigo;
- na Pesquisa (passo 10.3): se alguém escrever "long island", o espaço tem de ser codificado no URL.

No passo 7 vais acrescentar aqui o `decodeURL()`, a função inversa.

### 3.3 `models/Cocktail.kt`

> No MyNews, o exemplo correspondente é `models/Article.kt`, uma classe com `var`s opcionais e `companion object fromJson`.

**Substitui** o teu `Cocktail.kt` atual (apaga o antigo, com a `data class` grande e o
`IngredientItem`) por isto, no pacote `models`:

```kotlin
package com.ipca.cocktail_dictionary.models

import org.json.JSONObject

class Cocktail(
    var id: String? = null,
    var name: String? = null,
    var category: String? = null,
    var alcoholic: String? = null,
    var glass: String? = null,
    var thumb: String? = null,
) {
    companion object {
        fun fromJson(cocktailJson: JSONObject): Cocktail {
            return Cocktail(
                id = cocktailJson.getString("idDrink"),
                name = cocktailJson.getString("strDrink"),
                category = cocktailJson.getString("strCategory"),
                alcoholic = cocktailJson.getString("strAlcoholic"),
                glass = cocktailJson.getString("strGlass"),
                thumb = cocktailJson.getString("strDrinkThumb"),
            )
        }
    }
}
```

A função `fromJson` lê o JSON e cria um objeto `Cocktail`. O nome dos campos na app (`category`) é independente do nome na API
(`strCategory`).

Compila o projeto para confirmar que os imports apontam para o novo pacote.


## 4. O ViewModel com o pedido (`ui/home/CocktailsViewModel.kt`)

> No MyNews, o exemplo correspondente é `ui/home/ArticlesViewModel.kt`. O pedido segue a mesma estrutura. As duas verificações assinaladas tratam dos erros HTTP e das pesquisas sem resultados.

```kotlin
package com.ipca.cocktail_dictionary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ipca.cocktail_dictionary.models.Cocktail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class CocktailsViewState(
    val cocktails: List<Cocktail> = arrayListOf(),
    val error: String? = null,
    val isLoading: Boolean = false,
    val letter: String = "a",
)

class CocktailsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CocktailsViewState())
    val uiState: StateFlow<CocktailsViewState> = _uiState.asStateFlow()

    fun fetchCocktails(letter: String = "a") {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            letter = letter,
        )

        viewModelScope.launch(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("https://www.thecocktaildb.com/api/json/v1/1/search.php?f=$letter")
                .build()
            try {
                val response = client.newCall(request).execute()

                // ➕ 1) códigos HTTP inesperados (404, 500, …)
                if (!response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Erro do servidor: ${response.code}",
                    )
                    return@launch
                }

                val result = response.body!!.string()
                val resultJson = JSONObject(result)

                val cocktailsResult = arrayListOf<Cocktail>()
                // ➕ 2) sem resultados a API manda "drinks": null (não uma lista vazia)
                if (!resultJson.isNull("drinks")) {
                    val drinksJson = resultJson.getJSONArray("drinks")
                    for (index in 0..<drinksJson.length()) {
                        val drinkJson = drinksJson.getJSONObject(index)
                        cocktailsResult.add(Cocktail.fromJson(drinkJson))
                    }
                }

                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        cocktails = cocktailsResult,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                println(e.localizedMessage)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage,
                )
            }
        }
    }
}
```

### 4.1 Erros HTTP e pesquisas sem resultados

1. **`isSuccessful`.** O enunciado pede para "tratar códigos HTTP inesperados". Um 404 **não**
   lança exceção: o `execute()` devolve uma resposta normal com `code = 404`, e o `catch` nunca a
   apanha. O MyNews resolve isto com o `"status": "ok"` da NewsAPI. A TheCocktailDB não tem
   `status`, por isso verificamos o código HTTP.
2. **`isNull("drinks")`.** Sem isto, uma pesquisa sem resultados faz `getJSONArray` lançar uma exceção, cai
   no `catch` e mostra **erro**. O enunciado quer o estado **lista vazia**, que é diferente.

### 4.2 Onde corre o pedido e quem atualiza o ecrã

- **`Dispatchers.IO`**: o pedido corre numa thread de fundo. O `execute()` é **síncrono**: fica
  parado à espera da resposta. Se corresse na Main Thread, o Android lançava
  `NetworkOnMainThreadException`.
- **`Dispatchers.Main`**: o resultado volta à thread principal para atualizar o estado.
- **`_uiState` privado, `uiState` público**: só o ViewModel altera o estado. A UI só o lê.
- **`copy(...)`**: cria um estado novo, mudando só os campos indicados.
- O `response.body!!` dá um *warning* com o OkHttp 5 (o `body` já não pode ser null). É igual ao
  MyNews e compila.

> O enunciado pede "Construir e executar pedidos HTTP GET de forma
> assíncrona (`enqueue`)". O professor ensinou `execute()` dentro de `Dispatchers.IO`, que também é
> assíncrono do ponto de vista da UI. Para a avaliação, confirma com o docente se esta implementação cumpre o requisito.

Para testar o pedido antes de criar o ecrã, acrescenta esta chamada no `onCreate` da `MainActivity`:

```kotlin
CocktailsViewModel().fetchCocktails("a")
```

Corre a app: no Logcat não deve aparecer nenhum erro. Liga o **modo de avião** e corre outra vez:
no Logcat (`System.out`) aparece a mensagem do `println` do `catch` ("Unable to resolve host…").
Depois apaga a linha.


## 5. A linha da lista (`ui/home/CocktailViewRow.kt`)

> No MyNews, o exemplo correspondente é `ArticleViewRow(modifier, article)`. O `clickable` vem de fora, pelo `modifier`.

```kotlin
@Composable
fun CocktailViewRow(
    modifier: Modifier = Modifier,
    cocktail: Cocktail,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(8.dp)),
            placeholder = painterResource(R.drawable.ic_launcher_foreground),
            model = cocktail.thumb ?: "no image",
            contentDescription = "image cocktail",
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = cocktail.name ?: "",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${cocktail.category} · ${cocktail.alcoholic}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CocktailViewRowPreview() {
    Cocktail_dictionaryTheme {
        CocktailViewRow(
            cocktail = Cocktail(
                name = "Margarita",
                category = "Ordinary Drink",
                alcoholic = "Alcoholic",
            )
        )
    }
}
```

> Opcional: a API dá uma versão pequena da imagem se acrescentares `/small` ao URL
> (`model = "${cocktail.thumb}/small"`). A lista carrega mais depressa.


## 6. O ecrã da lista (`ui/home/CocktailsView.kt`)

> No MyNews, o exemplo correspondente é `ArticlesView` + `ArticlesViewContent` + `ArticlesViewPreview`.

```kotlin
@Composable
fun CocktailsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: CocktailsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    CocktailsViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        onLetterClick = { letter -> viewModel.fetchCocktails(letter) },
    )

    LaunchedEffect(Unit) {
        if (uiState.cocktails.isEmpty()) {
            viewModel.fetchCocktails(uiState.letter)
        }
    }
}

@Composable
fun CocktailsViewContent(
    modifier: Modifier = Modifier,
    uiState: CocktailsViewState = CocktailsViewState(),
    navController: NavController = rememberNavController(),
    onLetterClick: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {

        // 🏋️ Escolher a letra: LazyRow com ('a'..'z'); cada letra é um
        //    FilterChip(selected = uiState.letter == "$letter", onClick = { onLetterClick("$letter") },
        //               label = { Text("$letter".uppercase()) })

        when {
            uiState.isLoading -> {
                LoadingView()
            }
            uiState.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(uiState.error)
                }
            }
            uiState.cocktails.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Não há cocktails com a letra ${uiState.letter.uppercase()}")
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(items = uiState.cocktails) { index, cocktail ->
                        CocktailViewRow(
                            modifier = Modifier.clickable {
                                navController.navigate(
                                    Screen.CocktailDetail.route
                                        .replace("{id}", cocktail.id?.encodeURL() ?: "")
                                        .replace("{name}", cocktail.name?.encodeURL() ?: "")
                                        .replace("{category}", cocktail.category?.encodeURL() ?: "")
                                        .replace("{alcoholic}", cocktail.alcoholic?.encodeURL() ?: "")
                                        .replace("{glass}", cocktail.glass?.encodeURL() ?: "")
                                        .replace("{thumb}", cocktail.thumb?.encodeURL() ?: "")
                                )
                            },
                            cocktail = cocktail,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CocktailsViewPreview() {
    Cocktail_dictionaryTheme {
        CocktailsViewContent(
            uiState = CocktailsViewState(
                cocktails = arrayListOf(
                    Cocktail(name = "Margarita", category = "Ordinary Drink", alcoholic = "Alcoholic"),
                    Cocktail(name = "Mojito", category = "Cocktail", alcoholic = "Alcoholic"),
                ),
            )
        )
    }
}
```

Os quatro estados do enunciado estão no `when`:

| Estado | Ramo |
|---|---|
| loading | `uiState.isLoading` → `LoadingView()` |
| erro | `uiState.error != null` → texto do erro |
| lista vazia | `uiState.cocktails.isEmpty()` → mensagem |
| sucesso | `else` → `LazyColumn` |

> **Porquê o `if` dentro do `LaunchedEffect`?** No MyNews, o `LaunchedEffect(Unit)` volta a
> correr sempre que o ecrã reaparece (ao voltar do detalhe ou ao rodar o ecrã), e a lista recarrega
> de cada vez. Como o ViewModel sobrevive a isso, basta carregar se ainda não houver dados. Sem o `if`, a app repete o pedido ao regressar à lista.

Na `MainActivity`, troca temporariamente o `LoadingView` por
`CocktailsView(modifier = Modifier.padding(innerPadding))`. Aparece a lista com imagens.
Testa o modo de avião (aparece o erro) e uma letra sem cocktails (aparece a mensagem de lista vazia).


## 7. O detalhe (`ui/home/CocktailDetailView.kt`)

### 7.1 Os dados vêm na rota, como no MyNews

> No MyNews, o `ArticleDetailView` **não tem ViewModel nem faz pedidos**. A lista já tem o
> artigo, por isso passa o que o detalhe precisa (`{title}` e `{url}`) na rota.

Neste exemplo, a lista já tem os seis campos que aparecem no detalhe. A rota leva esses valores até ao ecrã seguinte.

```
cocktail_detail/{id}/{name}/{category}/{alcoholic}/{glass}/{thumb}
```

**Codificar ao enviar.** Alguns valores têm caracteres que partem a rota:

| Valor real | Problema |
|---|---|
| `Coffee / Tea`, `9 1/2 Weeks`, `Margarita/Coupette glass` | a `/` separa segmentos da rota |
| `https://www.thecocktaildb.com/images/…/abc.jpg` | idem (o professor tem o mesmo problema com o `url`) |
| `Egg Nog #4` | o `#` corta o URL |

Por isso, ao navegar, cada valor passa pelo `encodeURL()`, **exatamente como o professor faz com o
`url`** (passo 6). A `/` passa a `%2F` e o espaço passa a `+`.

**Descodificar ao receber.** O Navigation converte `%2F` de volta em `/`, mas **não** converte `+`
em espaço. Sem descodificar, aparecia "Coffee+/+Tea". Acrescenta ao `Helpers.kt` a função inversa
do `encodeURL()`:

```kotlin
fun String.decodeURL(): String {
    return URLDecoder.decode(this, "UTF-8")
}
```

(`import java.net.URLDecoder`)

### 7.2 `CocktailDetailView`

Nesta primeira versão, o ecrã recebe o cocktail pela rota e apresenta os dados.
É o mesmo que o `ArticleDetailView`, que só recebe o `url`.

```kotlin
@Composable
fun CocktailDetailView(
    modifier: Modifier = Modifier,
    cocktail: Cocktail = Cocktail(),
) {
    // 🏋️ Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)):
    //   - AsyncImage(model = cocktail.thumb) com fillMaxWidth() + aspectRatio(1f) + clip(RoundedCornerShape(16.dp))
    //   - Text(cocktail.name ?: "") em headlineMedium
    //   - Text("Categoria: ${cocktail.category}")
    //   - Text("Tipo: ${cocktail.alcoholic}")
    //   - Text("Copo: ${cocktail.glass}")
}

@Preview(showBackground = true)
@Composable
fun CocktailDetailViewPreview() {
    Cocktail_dictionaryTheme {
        CocktailDetailView(
            cocktail = Cocktail(
                name = "Margarita",
                category = "Ordinary Drink",
                alcoholic = "Alcoholic",
                glass = "Cocktail glass",
            )
        )
    }
}
```

A linha (`CocktailViewRow`, passo 5) e o detalhe (`CocktailDetailView`) são Composables
distintos, como o enunciado pede. Os 4 estados (loading, erro, vazio, sucesso) ficam nos ecrãs de
lista, que são os que fazem pedidos.

> **Quando é que precisarias de um `DetailViewModel`?** Se a lista tivesse só parte dos dados
> (por exemplo o `filter.php`, que só devolve id, nome e imagem) ou se quisesses mostrar coisas que
> a lista não tem. Aí passavas só o `{id}` e o detalhe fazia `lookup.php?i={id}`, com o mesmo
> padrão do passo 4. Para estes 6 campos, não é preciso.


## 8. `Screen` e `NavHost` (`MainActivity.kt`)

> Igual ao MyNews: a `sealed class Screen` vai no fim de `MainActivity.kt`.

```kotlin
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Search : Screen("search")
    object Favorites : Screen("favorites")
    object CocktailDetail : Screen("cocktail_detail/{id}/{name}/{category}/{alcoholic}/{glass}/{thumb}")
}
```

`"cocktail_detail/{id}/…"` é o **padrão** registado no NavHost. Os `.replace(...)` do passo 6
transformam-no no **destino concreto**, por exemplo
`"cocktail_detail/11007/Margarita/Ordinary+Drink/Alcoholic/Cocktail+glass/https%3A%2F%2Fwww…jpg"`.

Primeira versão do `setContent`, ainda sem barras:

```kotlin
setContent {
    val navController = rememberNavController()
    Cocktail_dictionaryTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(Screen.Home.route) {
                    CocktailsView(navController = navController)
                }
                composable(Screen.CocktailDetail.route) { backStackEntry ->
                    val cocktail = Cocktail(
                        id = backStackEntry.arguments?.getString("id")?.decodeURL(),
                        name = backStackEntry.arguments?.getString("name")?.decodeURL(),
                        category = backStackEntry.arguments?.getString("category")?.decodeURL(),
                        alcoholic = backStackEntry.arguments?.getString("alcoholic")?.decodeURL(),
                        glass = backStackEntry.arguments?.getString("glass")?.decodeURL(),
                        thumb = backStackEntry.arguments?.getString("thumb")?.decodeURL(),
                    )
                    CocktailDetailView(cocktail = cocktail)
                }
            }
        }
    }
}
```

Tocar numa linha abre o detalhe certo, com a imagem. Testa a letra **C**
("Coffee / Tea") e a letra **E** ("Egg Nog #4"): os textos aparecem sem `+` nem `%2F`. O *voltar*
do sistema regressa à lista.


## 9. Top bar (`ui/components/MyTopBar.kt`)

### 9.1 Ícones

Como o professor: *File → New → Vector Asset → Clip art* (ou *Local file* para SVGs). Cria:

| Ícone | Nome |
|---|---|
| arrow_back_ios | `outline_arrow_back_ios_24` |
| share | `outline_share_24` |
| favorite | `baseline_favorite_24` |
| favorite_border | `outline_favorite_border_24` |
| home | `outline_home_24` |
| search | `outline_search_24` |

### 9.2 `MyTopBar`

> Copia o `MyTopBar.kt` do MyNews. Só muda o título por defeito.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopBar(
    navController: NavController = rememberNavController(),
    title: String = "Cocktails",
    isBaseScreen: Boolean = true,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        navigationIcon = {
            if (!isBaseScreen) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        painter = painterResource(R.drawable.outline_arrow_back_ios_24),
                        contentDescription = "button back",
                    )
                }
            }
        },
        actions = { actions() },
    )
}
```

### 9.3 Estados na `MainActivity`

> Igual ao MyNews: três `var` no `setContent`, e cada `composable(...)` define os seus valores.

```kotlin
setContent {
    val navController = rememberNavController()
    var title by remember { mutableStateOf("Cocktails") }
    var isBaseScreen by remember { mutableStateOf(true) }
    var topBarActions by remember { mutableStateOf<@Composable () -> Unit>({}) }

    Cocktail_dictionaryTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                MyTopBar(
                    navController = navController,
                    title = title,
                    isBaseScreen = isBaseScreen,
                    actions = topBarActions,
                )
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(Screen.Home.route) {
                    title = "Cocktails"
                    isBaseScreen = true
                    topBarActions = {}
                    CocktailsView(navController = navController)
                }
                composable(Screen.CocktailDetail.route) { backStackEntry ->
                    val cocktail = Cocktail(
                        id = backStackEntry.arguments?.getString("id")?.decodeURL(),
                        name = backStackEntry.arguments?.getString("name")?.decodeURL(),
                        category = backStackEntry.arguments?.getString("category")?.decodeURL(),
                        alcoholic = backStackEntry.arguments?.getString("alcoholic")?.decodeURL(),
                        glass = backStackEntry.arguments?.getString("glass")?.decodeURL(),
                        thumb = backStackEntry.arguments?.getString("thumb")?.decodeURL(),
                    )
                    title = cocktail.name ?: ""          // como o MyNews: o título vem da rota
                    isBaseScreen = false
                    topBarActions = {}                   // passo 11
                    CocktailDetailView(cocktail = cocktail)
                }
            }
        }
    }
}
```

| | Ecrã base | Ecrã de detalhe |
|---|---|---|
| Título | fixo | nome do cocktail |
| Botão ← | não | sim (`popBackStack()`) |
| Ações | nenhuma | ♥ e partilhar |

No detalhe aparece o nome do cocktail no título e a seta ←, que volta à lista.


## 10. Bottom bar (`ui/components/MyBottomBar.kt`)

### 10.1 `MyBottomBar`

> Copia o `MyBottomBar.kt` do MyNews e troca os itens. **Uma alteração obrigatória:** o
> enunciado pede `rememberSaveable` em vez de `remember`.

```kotlin
data class BottomBarItem(
    val icon: Int,
    val label: String,
    val route: String,
)

@Composable
fun MyBottomBar(
    navController: NavController = rememberNavController(),
) {
    var selectedIndex by rememberSaveable { mutableStateOf(0) }   // ← rememberSaveable

    val items = listOf(
        BottomBarItem(
            icon = R.drawable.outline_home_24,
            label = "Cocktails",
            route = Screen.Home.route,
        ),
        BottomBarItem(
            icon = R.drawable.outline_search_24,
            label = "Pesquisar",
            route = Screen.Search.route,
        ),
        BottomBarItem(
            icon = R.drawable.baseline_favorite_24,
            label = "Favoritos",
            route = Screen.Favorites.route,
        ),
    )

    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    navController.navigate(item.route)
                    selectedIndex = index
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = { Text(item.label) },
            )
        }
    }
}
```

**Testa a diferença:** com `remember`, escolhe "Favoritos" e roda o ecrã. O separador volta a
"Cocktails", porque a Activity foi recriada e o `remember` perdeu o valor. Com `rememberSaveable`,
o valor é guardado e sobrevive à rotação.

> O MyNews coloca o `NavigationBar` dentro de um `BottomAppBar`, o que deixa a barra com o dobro do espaçamento. O `NavigationBar` sozinho já chega.

### 10.2 Ligar à `MainActivity`

```kotlin
Scaffold(
    topBar = { /* … */ },
    bottomBar = {
        if (isBaseScreen) {                 // escondida no detalhe
            MyBottomBar(navController = navController)
        }
    },
)
```

E acrescenta ao `NavHost` os destinos `Screen.Search` e `Screen.Favorites`, cada um com o seu
`title`, `isBaseScreen = true` e `topBarActions = {}`.

### 10.3 Pesquisa (`ui/search/`)

A pesquisa usa o pedido do passo 4 e a lista do passo 6. O utilizador escreve o nome do cocktail num campo de texto.

- `SearchViewState(cocktails, error, isLoading, query: String = "")`
- `SearchViewModel.search(query: String)`, igual ao `fetchCocktails`, com o URL
  `"https://www.thecocktaildb.com/api/json/v1/1/search.php?s=${query.encodeURL()}"`
  (é aqui que entra o `encodeURL()` do `Helpers.kt`).
- No `SearchViewContent`: um `OutlinedTextField` + um `Button("Pesquisar")`, e por baixo o mesmo
  `when` com os 4 estados e o mesmo `LazyColumn` de `CocktailViewRow`.
- Pesquisa "xyzxyz" para testar a lista vazia. É aqui que a linha ➕ 2 do passo 4 faz diferença.

### 10.4 Favoritos (depois do passo 11)

```kotlin
@Composable
fun FavoritesView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val favorites by FavoritesRepository.favorites.collectAsState()
    // 🏋️ se favorites.isEmpty(): Text("Ainda não tens favoritos")
    //    senão: LazyColumn de CocktailViewRow com o mesmo clickable da Home
}
```

Os três separadores funcionam, a seleção sobrevive à rotação e a bottom bar
desaparece no detalhe.


## 11. Ações da top bar: partilhar e bookmark

### 11.1 `models/FavoritesRepository.kt`

O MyNews não tem favoritos. Precisamos de uma lista que a top bar (para o ♥) e o separador
Favoritos consigam ver ao mesmo tempo. Um `object` com o mesmo `MutableStateFlow` que já usas no
ViewModel resolve isso:

```kotlin
object FavoritesRepository {
    private val _favorites = MutableStateFlow<List<Cocktail>>(arrayListOf())
    val favorites: StateFlow<List<Cocktail>> = _favorites.asStateFlow()

    fun toggle(cocktail: Cocktail) {
        if (_favorites.value.any { it.id == cocktail.id }) {
            _favorites.value = _favorites.value.filter { it.id != cocktail.id }
        } else {
            _favorites.value = _favorites.value + cocktail
        }
    }
}
```

### 11.2 `topBarActions` no destino de detalhe

> No MyNews, o destino `ArticleDetail` define `topBarActions = { IconButton(...) }` com o
> `Intent` de partilha. Aqui fazemos igual, e acrescentamos o ♥ antes.

```kotlin
composable(Screen.CocktailDetail.route) { backStackEntry ->
    val cocktail = Cocktail(
        id = backStackEntry.arguments?.getString("id")?.decodeURL(),
        name = backStackEntry.arguments?.getString("name")?.decodeURL(),
        category = backStackEntry.arguments?.getString("category")?.decodeURL(),
        alcoholic = backStackEntry.arguments?.getString("alcoholic")?.decodeURL(),
        glass = backStackEntry.arguments?.getString("glass")?.decodeURL(),
        thumb = backStackEntry.arguments?.getString("thumb")?.decodeURL(),
    )
    val favorites by FavoritesRepository.favorites.collectAsState()

    title = cocktail.name ?: ""
    isBaseScreen = false
    topBarActions = {
        val isFavorite = favorites.any { it.id == cocktail.id }

        // bookmark
        IconButton(onClick = { FavoritesRepository.toggle(cocktail) }) {
            Icon(
                painter = painterResource(
                    if (isFavorite) R.drawable.baseline_favorite_24
                    else R.drawable.outline_favorite_border_24
                ),
                contentDescription = "button favorite",
            )
        }

        // partilhar (igual ao MyNews)
        IconButton(
            onClick = {
                val intentShare = Intent(Intent.ACTION_SEND)
                intentShare.setType("text/plain")
                intentShare.putExtra(Intent.EXTRA_SUBJECT, cocktail.name)
                intentShare.putExtra(
                    Intent.EXTRA_TEXT,
                    "https://www.thecocktaildb.com/drink/${cocktail.id}"
                )
                startActivity(Intent.createChooser(intentShare, "Partilhar"))
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.outline_share_24),
                contentDescription = "button share",
            )
        }
    }
    CocktailDetailView(cocktail = cocktail)
}
```

(`https://www.thecocktaildb.com/drink/{id}` é a página pública do cocktail no site.)

Carregar no ♥ adiciona o cocktail aos Favoritos. Abrindo-o a partir de lá, o
♥ aparece cheio. O botão partilhar abre o seletor do Android.


## 12. Testar falhas de propósito

| Teste | Como | Esperado |
|---|---|---|
| Sem rede | modo de avião | mensagem de erro, sem crash |
| HTTP inesperado | troca temporariamente `search.php` por `search.phpx` | "Erro do servidor: 404" |
| Lista vazia | pesquisar "xyzxyz" | mensagem de lista vazia, **não** erro |
| Rotação | rodar em cada ecrã | o separador mantém-se |
| Main Thread | Logcat | sem `NetworkOnMainThreadException` |


## 13. Requisitos do enunciado

**OkHttp / rede**
- [ ] Dependência OkHttp + permissão `INTERNET` → passo 1
- [ ] Pedido GET fora da Main Thread → passo 4 (`Dispatchers.IO`)
- [ ] JSON → modelo Kotlin (`Cocktail.fromJson`) → passo 3.3
- [ ] ViewModel + `StateFlow` + `collectAsState` → passos 4, 6
- [ ] Falhas de rede (`catch`) **e** códigos HTTP (`isSuccessful`) → passo 4.1

**Lista → detalhe**
- [ ] `LazyColumn` + item reutilizável (`CocktailViewRow`) → passos 5, 6
- [ ] Navegar para o detalhe do item selecionado → passos 7, 8
- [ ] Estados loading / erro / vazio / sucesso → passo 6
- [ ] Linha e detalhe em Composables distintos → `CocktailViewRow` vs. `CocktailDetailView`

**Navegação**
- [ ] `sealed class Screen` + `NavHost` / `NavController` → passo 8
- [ ] `Scaffold` com `topBar`, `bottomBar` e conteúdo → passos 9, 10
- [ ] `NavigationBar` + `NavigationBarItem` → passo 10
- [ ] Top bar com título, voltar, partilhar e bookmark → passos 9, 11
- [ ] `isBaseScreen` + `popBackStack` → passo 9
- [ ] `rememberSaveable` na bottom bar → passo 10.1


## Problemas frequentes

| Sintoma | Causa provável |
|---|---|
| Erro "Unable to resolve host" mesmo com rede | falta a permissão `INTERNET`, ou o emulador está sem rede |
| Pesquisa sem resultados mostra **erro** em vez de lista vazia | falta o `if (!resultJson.isNull("drinks"))` |
| Spinner infinito | há um caminho no `try` que não põe `isLoading = false` |
| Imagens não aparecem | falta `coil-network-okhttp` |
| `NetworkOnMainThreadException` | o `execute()` não está dentro de `launch(Dispatchers.IO)` |
| Separador volta ao primeiro ao rodar | `remember` em vez de `rememberSaveable` |
| Crash ou "destino não encontrado" ao abrir um cocktail | um valor com `/` ou `#` foi para a rota sem `encodeURL()` |
| Aparece "Coffee+/+Tea" no detalhe | faltou o `decodeURL()` ao ler os argumentos |
| Imagem do detalhe não aparece | o `thumb` não foi codificado ou descodificado (é um URL cheio de `/`) |
