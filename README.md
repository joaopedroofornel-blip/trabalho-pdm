# Sistema de Avaliação de Produtos (AHP + TOPSIS)

Aplicativo Android desenvolvido em **Kotlin**, **Jetpack Compose (Material 3)**, arquitetura **MVVM**, **Firebase Firestore** (com fallback para `categories_seed.json`) e **Coil 3** para apoio à tomada de decisão multicritério na escolha de produtos.

## Funcionalidades principais
- **Catálogo de categorias e produtos:** listagem em `category_list`, detalhes da categoria em `category_detail` e ficha do produto em `product_detail` com suporte a imagens via Coil 3 (`AsyncImage`) e fallback automático para iniciais quando `imageUrl` está vazio ou falha no carregamento.
- **Avaliação de critérios via AHP (`ahp_matrix`):** comparação par a par na escala de Saaty, cálculo de pesos, $\lambda_{\max}$, Índice de Consistência ($IC$) e Razão de Consistência ($RC$), com alerta visual e bloqueio de avanço quando $RC > 0,10$.
- **Avaliação de alternativas e resumo (`product_evaluation` e `summary_review`):** seleção de produtos, preenchimento dos valores por critério (benefício e custo), consolidação da matriz de decisão e disparo do processamento TOPSIS.
- **Ranking multicritério (`topsis_ranking`):** destaque do 1º colocado, pódio, métricas $d^+$, $d^-$, coeficiente de proximidade ($CC_i$) e score AHP, navegação para detalhes do produto e reinício do fluxo via **Nova avaliação**.

## Estrutura de navegação
`splash` → `category_list` → `category_detail` → `product_detail` / `ahp_matrix` → `product_evaluation` → `summary_review` → `topsis_ranking`

## Como executar o projeto
1. Abra o projeto no **Android Studio** (JDK 11, `compileSdk = 37`, `minSdk = 26`).
2. Adicione o arquivo `google-services.json` válido do projeto Firebase em `app/google-services.json` e garanta a permissão `<uses-permission android:name="android.permission.INTERNET" />` no `AndroidManifest.xml`.
3. Sincronize o Gradle (**Sync Project with Gradle Files**).
4. Execute em um emulador ou dispositivo Android (`run app`). Caso a coleção `categories` no Firestore esteja indisponível ou vazia, o repositório utiliza `app/src/main/assets/categories_seed.json` como fallback.

## Como rodar os testes
- **Testes unitários locais (JVM):**
  ```bash
  ./gradlew test
