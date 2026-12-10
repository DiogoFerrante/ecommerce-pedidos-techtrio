# Sistema de Gestão de Pedidos — E-commerce TechTrio

Projeto acadêmico desenvolvido na unidade curricular de Desenvolvimento Back-end do curso de Análise e Desenvolvimento de Sistemas (ADS), da Faculdade de Tecnologia SENAI Antonio Adolpho Lobbe.

## Integrantes

- Diogo Antonio Ferrante
- Ana Beatriz Viotto
- Breno Xavier

## 1. Sobre o projeto

O E-commerce TechTrio é um sistema de gerenciamento de pedidos desenvolvido para aplicar conceitos de programação orientada a objetos, desenvolvimento back-end, persistência de dados e testes automatizados.

O sistema permite gerenciar clientes e produtos, criar pedidos com múltiplos itens, calcular valores, processar pagamentos e controlar o estoque.

Além das funcionalidades de negócio, o projeto possui uma interface web para facilitar a utilização do sistema.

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
- Interface web com páginas de clientes, produtos, pedidos, pagamentos e dashboard.

## 3. Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java 17 | Linguagem de programação |
| Spring Boot 4.2.0 | Estrutura principal da aplicação |
| Spring MVC | Desenvolvimento web |
| Thymeleaf | Integração entre Java e HTML |
| HTML5 | Estrutura das páginas |
| CSS3 | Estilização da interface |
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
│   │   │   │   ├── controller/
│   │   │   │   ├── demonstracao/
│   │   │   │   ├── entidade/
│   │   │   │   ├── excecao/
│   │   │   │   ├── modelo/
│   │   │   │   │   └── pagamento/
│   │   │   │   ├── repositorio/
│   │   │   │   ├── servico/
│   │   │   │   └── App.java
│   │   │   └── resources/
│   │   │       ├── static/css/
│   │   │       ├── templates/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── front/
├── pom.xml
└── README.md
```

### Responsabilidade dos pacotes

- `controller`: recebe as requisições e controla as páginas da aplicação.
- `demonstracao`: contém recursos de demonstração do sistema.
- `entidade`: classes utilizadas na persistência com JPA.
- `excecao`: exceções personalizadas.
- `modelo`: modelos e regras de negócio.
- `modelo.pagamento`: formas e processamento de pagamentos.
- `repositorio`: comunicação com o banco de dados.
- `servico`: implementação das regras e operações do sistema.
- `resources/templates`: páginas HTML utilizadas pelo Thymeleaf.
- `resources/static/css`: arquivos de estilização.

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

Entre na pasta do backend:

```cmd
cd back
```

Execute:

```cmd
mvn spring-boot:run
```

Após a inicialização, acesse a aplicação pelo navegador no endereço local configurado pelo Spring Boot, normalmente na porta 8080.

## 8. Testes automatizados

O projeto utiliza JUnit 5 e Mockito para verificar o comportamento das classes, serviços, regras de negócio e formas de pagamento.

Para executar os testes, entre na pasta `back` e execute:

```cmd
mvn clean test
```

### Resultado dos testes

Na última execução realizada:

- 102 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.

O projeto também utiliza JaCoCo para gerar relatórios de cobertura dos testes.

O relatório pode ser consultado em:

```text
back/target/site/jacoco/index.html
```

## 9. Considerações finais

O desenvolvimento do E-commerce TechTrio permitiu aplicar conhecimentos de programação orientada a objetos, desenvolvimento web com Java e Spring Boot, persistência de dados com MySQL, organização em camadas, tratamento de exceções e testes automatizados.

O projeto resultou em uma aplicação web funcional para gerenciamento de clientes, produtos, pedidos e pagamentos, contribuindo para a experiência prática de desenvolvimento de sistemas.

## Repositório

GitHub: https://github.com/DiogoFerrante/ecommerce-pedidos-techtrio