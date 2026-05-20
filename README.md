# 🎬 CineApp

Aplicativo Android para descoberta de filmes e séries populares, desenvolvido em **Kotlin** com arquitetura de Views tradicional (XML). Projeto acadêmico desenvolvido para a disciplina de Desenvolvimento Mobile.

---

## 📱 Telas

| Tela Principal | Detalhes | Favoritos |
|---|---|---|
| Lista de filmes e séries com paginação | Poster, sinopse, nota e favoritar | Seus filmes e séries salvos |

---

## ✨ Funcionalidades

- 🎬 Listagem de **filmes populares** via API TMDB
- 📺 Listagem de **séries populares** via API TMDB
- 🔀 Exibição em **ordem aleatória** a cada carregamento
- ➕ Botões para **carregar mais** filmes ou séries (paginação)
- ⭐ Sistema de **favoritos** — salva e remove com um toque
- 💾 **Cache local** em SQLite — funciona sem internet após primeiro acesso
- 🖼️ Carregamento de **posters** via Coil

---

## 🛠️ Tecnologias e Requisitos Acadêmicos

| Requisito | Implementação |
|---|---|
| **Activities** | `MainActivity`, `DetailActivity`, `FavoritesActivity` |
| **Intents** | Navegação entre telas com `putExtra` / `getExtra` |
| **Consumo de API** | [TMDB API](https://www.themoviedb.org/documentation/api) — filmes e séries em PT-BR |
| **AsyncTask / Thread** | `FetchMoviesTask` executa requisições HTTP em background |
| **SQLite local** | `DatabaseHelper` com tabelas `movies` (cache) e `favorites` |

---

## 🏗️ Estrutura do Projeto

```
app/src/main/
├── java/com/example/cineapp/
│   ├── MainActivity.kt          # Tela principal — lista + paginação
│   ├── DetailActivity.kt        # Detalhes do filme/série + favoritar
│   ├── FavoritesActivity.kt     # Lista de favoritos
│   ├── adapter/
│   │   └── MovieAdapter.kt      # RecyclerView adapter
│   ├── database/
│   │   └── DatabaseHelper.kt    # SQLite — cache e favoritos
│   ├── model/
│   │   └── Movie.kt             # Data class
│   └── network/
│       └── FetchMoviesTask.kt   # AsyncTask + chamada HTTP + parse JSON
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── activity_detail.xml
    │   ├── activity_favorites.xml
    │   └── item_movie.xml
    └── xml/
        └── network_security_config.xml
```

---

## 🚀 Como rodar o projeto

### Pré-requisitos

- Android Studio (qualquer versão recente)
- Android SDK API 23+
- Conta gratuita no [TMDB](https://www.themoviedb.org)

### Passo a passo

**1. Clone o repositório**
```bash
git clone https://github.com/seu-usuario/CineApp.git
cd CineApp
```

**2. Obtenha sua chave da API TMDB**
- Acesse [themoviedb.org](https://www.themoviedb.org) e crie uma conta gratuita
- Vá em **Configurações → API → Criar chave de desenvolvedor**
- Copie sua **API Key (v3 auth)**

**3. Insira a chave no projeto**

Abra `app/src/main/java/com/example/cineapp/network/FetchMoviesTask.kt` e substitua:

```kotlin
val apiKey = "SUA_API_KEY_AQUI"
```

pela sua chave real:

```kotlin
val apiKey = "sua_chave_tmdb_aqui"
```

**4. Rode o projeto**
- Abra no Android Studio
- Conecte um dispositivo ou inicie um emulador (API 23+)
- Clique em ▶ **Run**

---

## 📦 Dependências

```kotlin
// AndroidX
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
implementation("androidx.recyclerview:recyclerview:1.3.2")
implementation("androidx.cardview:cardview:1.0.0")

// Coil — carregamento de imagens
implementation("io.coil-kt:coil:2.6.0")
```

---

## 🔌 API

Este projeto utiliza a **[The Movie Database API (TMDB)](https://www.themoviedb.org/documentation/api)**, que é gratuita para uso não comercial.

Endpoints utilizados:
- `GET /movie/popular` — filmes populares paginados
- `GET /tv/popular` — séries populares paginadas

> **Nota:** A API key não está incluída no repositório por segurança. Siga o passo a passo acima para configurar a sua.

---

## 🗃️ Banco de Dados SQLite

O app mantém dois bancos locais:

| Tabela | Descrição |
|---|---|
| `movies` | Cache dos filmes/séries carregados da API |
| `favorites` | Filmes e séries favoritados pelo usuário |

O cache permite que a lista seja exibida imediatamente ao abrir o app, mesmo sem conexão com a internet.

---

## 📋 Configurações do projeto

| Configuração | Valor |
|---|---|
| **Min SDK** | API 23 (Android 6.0 Marshmallow) |
| **Target SDK** | API 34 (Android 14) |
| **Linguagem** | Kotlin |
| **Build system** | Gradle com Kotlin DSL |
| **Cobertura de dispositivos** | ~99,6% dos dispositivos Android |

---

## 👥 Autores

Desenvolvido em grupo para trabalho acadêmico.

---

## 📄 Licença

Este projeto é de uso acadêmico. Os dados de filmes e séries são fornecidos pela [TMDB](https://www.themoviedb.org).

<br>

<p align="center">
  <img src="https://www.themoviedb.org/assets/2/v4/logos/v2/blue_long_2-9665a76b1ae401a07e3e9165c039565def42b08ec93714c4ea8d8fca2dfabb2b.svg" width="200" alt="TMDB Logo"/>
</p>

<p align="center">
  <em>Este produto usa a API TMDB mas não é endossado ou certificado pela TMDB.</em>
</p>
