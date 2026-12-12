# Sistema de Gestão de Pedidos — E-commerce TechTrio

Projeto acadêmico desenvolvido na unidade curricular de Desenvolvimento Back-end do curso de Análise e Desenvolvimento de Sistemas (ADS), da Faculdade de Tecnologia SENAI Antonio Adolpho Lobbe.

## Integrantes

- Diogo Antonio Ferrante
- Ana Beatriz Viotto
- Breno Xavier

## 1. Sobre o projeto

O E-commerce TechTrio é um sistema de gerenciamento de pedidos desenvolvido para aplicar conceitos de programação orientada a objetos, desenvolvimento back-end, persistência de dados e testes automatizados.

O sistema permite gerenciar clientes e produtos, criar pedidos com múltiplos itens, calcular valores, processar pagamentos e controlar o estoque.

Além das funcionalidades de negócio, o projeto possui uma API REST (back-end) e uma interface web separada (front-end) que consome essa API.

## 2. Funcionalidades

- Cadastro e gerenciamento de clientes.
- Cadastro e gerenciamento de produtos.
- Criação e gerenciamento de pedidos.
- Inclusão de múltiplos produtos em um pedido.
- Cálculo automático do valor total dos pedidos.
- Controle e atualização do estoque.
- Processamento de pagamentos.
- Pagamento via Pix.
- Pagamento com cartão de crédito.
- Pagamento por boleto.
- Pagamento em dinheiro.
- Tratamento de exceções específicas.
- Persistência de dados no MySQL.
- API REST em JSON para clientes, produtos, pedidos, pagamentos e dashboard.
- Interface web (front-end separado) com páginas de clientes, produtos, pedidos, pagamentos e dashboard.

## 3. Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java 17 | Linguagem de programação |
| Spring Boot 4.2.0 | Estrutura principal da aplicação |
| Spring MVC (`@RestController`) | API REST em JSON |
| HTML5 | Estrutura das páginas do front-end |
| CSS3 | Estilização da interface |
| JavaScript (`fetch`) | Comunicação do front-end com a API |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| MySQL | Banco de dados |
| Maven | Gerenciamento do projeto |
| JUnit 5 | Testes automatizados |
| Mockito | Simulação de dependências nos testes |
| JaCoCo 0.8.16 | Relatórios de cobertura de testes |
| Git e GitHub | Controle de versão |

## 4. Conceitos de programação aplicados

O desenvolvimento utiliza conceitos de Programação Orientada a Objetos:

- **Encapsulamento:** proteção e organização dos dados das classes.
- **Herança:** reutilização de características entre classes.
- **Abstração:** representação de comportamentos e características essenciais.
- **Polimorfismo:** diferentes implementações para um mesmo comportamento.
- **Interfaces:** definição de contratos para as classes.
- **Tratamento de exceções:** controle de situações inesperadas.
- **Separação de responsabilidades:** organização do código em camadas.

Um exemplo de polimorfismo está no processamento de pagamentos. O sistema utiliza uma estrutura comum chamada `FormaPagamento`, com implementações específicas para Pix, cartão de crédito, boleto e dinheiro.

## 5. Organização do projeto

O projeto está organizado da seguinte maneira:

```text
ecommerce-pedidos-techtrio/
├── back/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/techtrio/ecommerce/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── demonstracao/
│   │   │   │   ├── entidade/
│   │   │   │   ├── excecao/
│   │   │   │   ├── modelo/
│   │   │   │   │   └── pagamento/
│   │   │   │   ├── repositorio/
│   │   │   │   ├── servico/
│   │   │   │   └── App.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── front/
│   ├── css/
│   ├── js/
│   └── *.html
├── pom.xml
└── README.md
```

### Responsabilidade dos pacotes

- `config`: configurações da aplicação (CORS).
- `controller`: controllers REST (`/api/...`) e tratamento global de erros.
- `dto`: objetos de requisição e resposta da API (JSON).
- `demonstracao`: contém recursos de demonstração do sistema.
- `entidade`: classes utilizadas na persistência com JPA.
- `excecao`: exceções personalizadas.
- `modelo`: modelos e regras de negócio.
- `modelo.pagamento`: formas e processamento de pagamentos.
- `repositorio`: comunicação com o banco de dados.
- `servico`: implementação das regras e operações do sistema.
- `front`: interface web (HTML, CSS e JavaScript) que consome a API.

## 6. Banco de dados

O sistema utiliza MySQL com o banco de dados `ecommerce_techtrio`.

As principais tabelas são:

- clientes
- produtos
- pedidos
- itens_pedido
- pagamentos

A comunicação com o banco é realizada por meio do Spring Data JPA e Hibernate.

### Configuração das credenciais

O arquivo `application.properties` utiliza variáveis de ambiente para proteger as credenciais de acesso:

- `DB_USER`: usuário do MySQL.
- `DB_PASSWORD`: senha do MySQL.

A aplicação utiliza o endereço local do MySQL na porta 3306.

## 7. Como executar o projeto

### Pré-requisitos

- JDK 17 ou superior.
- Maven.
- MySQL em execução.
- Node.js (opcional, apenas para servir o front-end com `npx serve`).
- Banco de dados `ecommerce_techtrio` criado.
- Variáveis de ambiente `DB_USER` e `DB_PASSWORD` configuradas.

### Configurar as variáveis de ambiente

No Windows CMD, configure as credenciais na mesma janela em que executará a aplicação:

```cmd
set DB_USER=seu_usuario
set DB_PASSWORD=sua_senha
```

Substitua os valores pelos dados de acesso do seu MySQL.

### Executar a aplicação

#### Back-end (API)

Entre na pasta do backend:

```cmd
cd back
```

Execute:

```cmd
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080/api`.

#### Front-end

O front-end é composto por arquivos estáticos na pasta `front`. Ele precisa ser servido por um servidor HTTP local (não abra o `index.html` com duplo clique). Algumas opções:

- Extensão **Live Server** do VS Code (porta 5500): clique com o botão direito em `front/index.html` e escolha *Open with Live Server*.
- Ou, com Node.js instalado:

```cmd
cd front
npx serve -l 5500
```

Depois acesse `http://localhost:5500`.

O endereço da API está na primeira linha de `front/js/api.js` (`API_URL`). As origens autorizadas a chamar a API (CORS) ficam em `app.cors.allowed-origins`, no `application.properties` (por padrão as portas 5500, 3000 e 5173).

## 8. API REST

Todas as respostas são JSON. Em caso de erro, o corpo é `{"erro": "mensagem"}`.

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| GET | `/api/dashboard` | Totais de produtos, clientes, pedidos e pagamentos | 200 |
| GET | `/api/clientes` | Lista os clientes | 200 |
| POST | `/api/clientes` | Cadastra um cliente | 201 |
| GET | `/api/produtos` | Lista os produtos | 200 |
| POST | `/api/produtos` | Cadastra um produto | 201 |
| GET | `/api/pedidos` | Lista os pedidos | 200 |
| POST | `/api/pedidos` | Cria um pedido com um ou mais itens | 201 |
| GET | `/api/pagamentos` | Lista os pagamentos | 200 |
| POST | `/api/pagamentos` | Processa o pagamento de um pedido | 201 |

Códigos de erro: `400` (dados inválidos), `409` (registro duplicado), `422` (regra de negócio, como estoque insuficiente ou pagamento recusado).

### Exemplos de corpo (POST)

Cliente:

```json
{
  "nome": "Diogo Ferrante",
  "documento": "12345678900",
  "email": "diogo@email.com",
  "telefone": "16999999999",
  "endereco": "Rua das Flores, 100"
}
```

Produto:

```json
{ "codigo": "PROD001", "nome": "Teclado", "preco": 100.00, "quantidadeEmEstoque": 10 }
```

Pedido (`data` no formato AAAA-MM-DD):

```json
{
  "numero": "PED001",
  "documentoCliente": "12345678900",
  "data": "2026-12-10",
  "itens": [
    { "codigoProduto": "PROD001", "quantidade": 2 }
  ]
}
```

Pagamento (`tipo`: `PIX`, `BOLETO`, `CARTAO` ou `DINHEIRO`; envie apenas os campos da forma escolhida):

```json
{ "pedidoId": 1, "tipo": "PIX", "chavePix": "diogo@email.com" }
{ "pedidoId": 1, "tipo": "BOLETO", "codigoBarras": "12345678901234567890" }
{ "pedidoId": 1, "tipo": "CARTAO", "numeroCartao": "1234", "nomeTitular": "Diogo Ferrante", "bandeira": "Visa", "parcelas": 1 }
{ "pedidoId": 1, "tipo": "DINHEIRO", "valorRecebido": 150.00 }
```

## 9. Testes automatizados

O projeto utiliza JUnit 5 e Mockito para verificar o comportamento das classes, serviços, regras de negócio e formas de pagamento.

Para executar os testes, entre na pasta `back` e execute:

```cmd
mvn clean test
```

Os controllers REST são testados com JUnit 5 e Mockito, chamando os métodos diretamente e verificando os objetos retornados e as exceções lançadas. O `RestExceptionHandlerTest` valida o status HTTP e a mensagem de cada tipo de erro.

O projeto também utiliza JaCoCo para gerar relatórios de cobertura dos testes.

O relatório pode ser consultado em:

```text
back/target/site/jacoco/index.html
```

## 10. Considerações finais

O desenvolvimento do E-commerce TechTrio permitiu aplicar conhecimentos de programação orientada a objetos, desenvolvimento web com Java e Spring Boot, persistência de dados com MySQL, organização em camadas, tratamento de exceções e testes automatizados.

O projeto resultou em uma aplicação web funcional para gerenciamento de clientes, produtos, pedidos e pagamentos, contribuindo para a experiência prática de desenvolvimento de sistemas.

## Repositório

GitHub: https://github.com/DiogoFerrante/ecommerce-pedidos-techtrio