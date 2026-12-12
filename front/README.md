# Front-end — E-commerce TechTrio

Interface web estática (HTML, CSS e JavaScript puro) que consome a API REST do back-end.

## Como executar

1. Inicie o back-end (`cd back` e `mvn spring-boot:run`), que responde em `http://localhost:8080/api`.
2. Sirva esta pasta com um servidor HTTP local na porta 5500, por exemplo:
   - Live Server (VS Code), ou
   - `npx serve -l 5500`
3. Acesse `http://localhost:5500`.

> Não abra os arquivos com duplo clique (`file://`): o navegador bloqueia as chamadas à API (CORS).

## Configuração

O endereço da API fica na primeira linha de `js/api.js`:

```js
const API_URL = "http://localhost:8080/api";
```

Se servir o front em outra porta, inclua a origem em `app.cors.allowed-origins` no `application.properties` do back-end.

## Estrutura

- `index.html`, `produtos.html`, `clientes.html`, `pedidos.html`, `pagamentos.html`: páginas.
- `css/style.css`: estilos.
- `js/api.js`: funções compartilhadas (chamadas HTTP, mensagens, formatação).
- `js/<pagina>.js`: lógica de cada página.
