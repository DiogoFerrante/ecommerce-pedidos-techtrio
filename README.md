
# Sistema de Gestão de Pedidos — E-commerce TechTrio

Projeto acadêmico desenvolvido na unidade curricular de Desenvolvimento Back-end do curso de Análise e Desenvolvimento de Sistemas (ADS), da Faculdade de Tecnologia SENAI Antonio Adolpho Lobbe.

## Integrantes

- Diogo Antonio Ferrante
- Ana Beatriz Viotto
- Breno Xavier

## 1. Sobre o projeto

O projeto consiste no desenvolvimento de um sistema de gerenciamento de pedidos para um e-commerce, com o objetivo de aplicar conceitos de programação orientada a objetos, persistência de dados, desenvolvimento back-end e testes automatizados.

A aplicação permite cadastrar clientes e produtos, criar pedidos, calcular valores, processar pagamentos e controlar o estoque dos produtos.

## 2. Funcionalidades implementadas

- Cadastro e persistência de clientes.
- Cadastro e persistência de produtos.
- Criação de pedidos com múltiplos itens.
- Cálculo do valor total dos pedidos.
- Controle e atualização do estoque.
- Processamento de pagamentos.
- Diferentes formas de pagamento: Pix, cartão de crédito, dinheiro e boleto.
- Tratamento de exceções específicas.
- Persistência dos dados no banco de dados MySQL.

## 3. Tecnologias utilizadas

- Java 17 (versão de compilação configurada).
- Spring Boot 4.2.0.
- Maven.
- Spring Data JPA.
- Hibernate.
- MySQL.
- JUnit 5.
- Mockito.
- JaCoCo 0.8.16.
- Git e GitHub.

## 4. Conceitos aplicados

O desenvolvimento utiliza conceitos de programação orientada a objetos:

- Encapsulamento.
- Herança.
- Abstração.
- Polimorfismo.
- Interfaces.
- Tratamento de exceções.
- Relacionamento entre entidades.
- Separação de responsabilidades em camadas.

O processamento de pagamentos utiliza uma interface comum e diferentes implementações para cada forma de pagamento.

## 5. Organização do projeto

O backend está localizado na pasta `back`.

```text
ecommerce-pedidos-techtrio/
├── back/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/techtrio/ecommerce/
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
│   │       └── java/com/techtrio/ecommerce/
│   └── pom.xml
├── front/
├── README.md
└── pom.xml
```

### Responsabilidade dos pacotes

- `demonstracao`: execução da demonstração do sistema.
- `entidade`: entidades utilizadas na persistência com JPA.
- `excecao`: exceções personalizadas.
- `modelo`: classes e regras de negócio.
- `modelo.pagamento`: formas e processamento de pagamentos.
- `repositorio`: acesso aos dados por meio do Spring Data JPA.
- `servico`: regras e operações da aplicação.

## 6. Banco de dados

O sistema utiliza MySQL com o banco de dados `ecommerce_techtrio`.

As principais tabelas são:

- clientes
- produtos
- pedidos
- itens_pedido
- pagamentos

A persistência é realizada por meio do Spring Data JPA e Hibernate.

### Configuração das credenciais

Antes de executar a aplicação, configure as variáveis de ambiente:

- `DB_USER`: usuário do MySQL.
- `DB_PASSWORD`: senha do MySQL.

O arquivo `application.properties` utiliza essas variáveis para estabelecer a conexão com o banco.

## 7. Como executar o projeto

### Pré-requisitos

- JDK compatível com Java 17 ou superior.
- Maven.
- MySQL em execução.
- Banco de dados `ecommerce_techtrio` criado.
- Variáveis de ambiente `DB_USER` e `DB_PASSWORD` configuradas.

### Executar a aplicação

Abra o terminal na pasta `back`:

```bash
cd back
```

Execute:

```bash
mvn spring-boot:run
```

### Executar a demonstração

Para executar a demonstração de cadastro, pedido, pagamento e atualização de estoque:

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--app.demonstracao.ativa=true"
```

## 8. Testes automatizados

O projeto utiliza JUnit 5 e Mockito para verificar o comportamento das classes, serviços, regras de negócio e formas de pagamento.

Para executar os testes, entre na pasta `back` e execute:

```bash
mvn clean test
```

### Resultado dos testes

Na última execução registrada:

- 57 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.

### Cobertura de testes

O JaCoCo é utilizado para gerar relatórios de cobertura.

Na última execução registrada, a cobertura de instruções foi de aproximadamente 36%.

Para visualizar o relatório, abra:

```text
back/target/site/jacoco/index.html
```

## 9. Limitações e próximos passos

O projeto possui o back-end implementado e uma demonstração executável pelo terminal.

Ainda não foram implementados:

- Interface gráfica ou frontend funcional.
- API REST.
- Integração com serviços reais de pagamento.

Essas funcionalidades podem ser desenvolvidas em etapas futuras, conforme os conteúdos e requisitos da unidade curricular.

## 10. Considerações finais

O desenvolvimento do projeto permitiu aplicar conceitos de programação orientada a objetos, organização em camadas, persistência de dados com MySQL, tratamento de exceções e testes automatizados.

A implementação contribuiu para o aprendizado prático do desenvolvimento back-end utilizando Java e Spring Boot.

## Repositório

GitHub: https://github.com/DiogoFerrante/ecommerce-pedidos-techtrio
