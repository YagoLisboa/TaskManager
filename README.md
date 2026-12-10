# 🚀 TaskManager

![JDK](https://img.shields.io/badge/JDK-25-orange)
![Java Release](https://img.shields.io/badge/Java%20Release-25-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![JavaFX](https://img.shields.io/badge/JavaFX-25.0.5.1-blue)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57)
![Tests](https://img.shields.io/badge/Tests-75%20passing-brightgreen)
![Architecture](https://img.shields.io/badge/Architecture-Layered-blue)
![Conventional Commits](https://img.shields.io/badge/Conventional%20Commits-1.0.0-yellow)


## 📖 Sobre o projeto

Este repositório consolida a entrega técnica da Residência Tecnológica TIC Hub 20 - Trilha Desenvolvimento Java do Capacita iRede.

O TaskManager é uma aplicação de gerenciamento de tarefas desenvolvida em Java, concebida como projeto prático do curso FullStack Java e aprimorada progressivamente como projeto de portfólio profissional.

O projeto tem como objetivo consolidar conhecimentos de desenvolvimento de software, aplicando conceitos de programação orientada a objetos, arquitetura em camadas, persistência de dados, interfaces gráficas, testes automatizados e boas práticas de engenharia de software.

A versão intermediária evolui a aplicação original, que utilizava interação via terminal e armazenamento em memória, para uma aplicação desktop com interface gráfica JavaFX e persistência relacional utilizando SQLite e JDBC.

A evolução do TaskManager considera também os requisitos do módulo Java Avançado do programa Capacita iRede, com carga horária de 80 horas.

As decisões arquiteturais buscam estabelecer fundamentos para futuras evoluções com Spring Boot, JPA, Hibernate, APIs REST, segurança e documentação de serviços.

Essa evolução será conduzida incrementalmente, preservando a separação de responsabilidades, a testabilidade e a independência das regras de negócio em relação às tecnologias de apresentação e persistência.

## 📖 Sobre o programa

O Capacita IREDE é um programa de Capacitação e Residência Tecnológica financiado e promovido pelo Ministério da Ciência, Tecnologia e Inovação (MCTI).

O Programa é uma iniciativa criada para impulsionar sua carreira na área de tecnologia e abrir portas no mercado digital, que não para de crescer.

A execução fica por conta do IREDE, uma instituição de pesquisa e inovação referência em transformação digital e capacitação profissional no Nordeste.

A Coordenação PPI fica por conta da Softex - Associação para Promoção da Excelência do Software Brasileiro.

## 🎯 Objetivos

- Consolidar os fundamentos da linguagem Java.
- Aplicar os princípios da programação orientada a objetos.
- Promover separação de responsabilidades.
- Desenvolver interfaces gráficas com JavaFX.
- Implementar persistência relacional com JDBC e SQLite.
- Desenvolver testes unitários e de integração.
- Aplicar práticas de versionamento e controle de qualidade.
- Construir uma aplicação sustentável e evolutiva.

## ✅ Funcionalidades implementadas

### Gerenciamento de tarefas

- Cadastro de tarefas comuns.
- Cadastro de tarefas prioritárias.
- Listagem de tarefas.
- Identificação individual das tarefas.
- Edição de título e descrição.
- Alteração de prioridade.
- Conversão entre tarefas comuns e prioritárias.
- Conclusão de tarefas.
- Exclusão com confirmação.
- Validação de título obrigatório.
- Preservação do estado de conclusão durante a edição.

### Interface gráfica

- Interface desktop desenvolvida com JavaFX.
- Estrutura visual declarada em FXML.
- Estilização com CSS.
- Formulários para cadastro e edição.
- Tabela de tarefas com identificação, título, descrição, prioridade e status.
- Atualização do contador de tarefas.
- Controle de disponibilidade dos botões conforme a seleção.
- Mensagens de aviso e tratamento visual de erros.

### Persistência

- Banco de dados SQLite.
- Conexão utilizando JDBC.
- Inicialização e preparação do banco de dados.
- Operações de persistência por meio de repositório.
- Persistência dos dados após encerramento e reinicialização da aplicação.

## 🛠️ Stack tecnológica

| Tecnologia | Aplicação |
|---|---|
| Java JDK 25 | Linguagem e plataforma |
| JavaFX 25.0.5.1 | Interface gráfica |
| FXML | Declaração de interfaces |
| CSS | Estilização |
| SQLite 3.54.1.0 | Banco de dados |
| JDBC | Acesso ao banco de dados |
| JUnit 5.14.3 | Testes automatizados |
| Apache Maven | Gerenciamento de dependências e build |
| Git | Controle de versão |
| GitHub | Hospedagem do repositório |
| Apache NetBeans 32 | Ambiente de desenvolvimento |
| Scene Builder | Construção visual das interfaces |

### Configuração de build

- Maven Compiler Plugin: 3.16.0.
- Maven Surefire Plugin: 3.6.1.
- JavaFX Maven Plugin: 0.0.8.
- Java Release: 25.
- Codificação dos arquivos: UTF-8.

## 📐 Arquitetura

O projeto utiliza uma organização em camadas, separando responsabilidades entre inicialização, apresentação, gerenciamento das tarefas, domínio e persistência.

### Estrutura do projeto

```text
TaskManager/
├── docs/
│   └── adr/
│       ├── README.md
│       ├── template.md
│       └── 0001-adocao-de-adrs.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── app/
│   │   │   │   ├── Main.java
│   │   │   │   └── MainApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── GerenciadorTarefas.java
│   │   │   │   ├── TarefaController.java
│   │   │   │   └── TaskManager.java
│   │   │   ├── database/
│   │   │   │   ├── DatabaseConnection.java
│   │   │   │   └── DatabaseInitializer.java
│   │   │   ├── exceptions/
│   │   │   │   └── TarefaInvalidaException.java
│   │   │   ├── model/
│   │   │   │   ├── Tarefa.java
│   │   │   │   └── TarefaPrioritaria.java
│   │   │   └── repository/
│   │   │       └── SqliteTarefaRepository.java
│   │   └── resources/
│   │       ├── css/
│   │       │   └── styles.css
│   │       └── fxml/
│   │           └── main-view.fxml
│   └── test/
│       └── java/
│           ├── app/
│           │   └── TarefaControllerFXMLTest.java
│           ├── controller/
│           │   ├── GerenciadorTarefasTest.java
│           │   └── TaskManagerTest.java
│           ├── database/
│           │   ├── DatabaseConnectionTest.java
│           │   └── DatabaseInitializerTest.java
│           ├── model/
│           │   ├── TarefaTest.java
│           │   └── TarefaPrioritariaTest.java
│           └── repository/
│               └── SqliteTarefaRepositoryTest.java
├── .gitattributes
├── .gitignore
├── pom.xml
└── README.md
```

### Responsabilidades dos pacotes

| Pacote | Responsabilidade |
|---|---|
| `app` | Inicialização da aplicação |
| `controller` | Controle da interface e gerenciamento das operações |
| `model` | Entidades e regras do domínio |
| `database` | Conexão e inicialização do banco de dados |
| `repository` | Operações de persistência |
| `exceptions` | Exceções personalizadas |

### Princípios arquiteturais

- Separação de responsabilidades.
- Alta coesão e baixo acoplamento.
- Programação orientada a objetos.
- Encapsulamento.
- Princípios SOLID quando aplicáveis.
- Simplicidade arquitetural (KISS).
- Implementação orientada a necessidades reais (YAGNI).
- Testabilidade.
- Evolução incremental.

### Registros de decisões arquiteturais

As decisões arquiteturais relevantes são documentadas por meio de Architecture Decision Records (ADRs).

Consulte o [índice de ADRs](docs/adr/README.md) para conhecer o histórico das decisões arquiteturais.

## 🚀 Como executar

### Pré-requisitos

- Java JDK 25.
- Apache Maven 3.10.2 ou superior.
- Git.

### Clonar o repositório

```bash
git clone https://github.com/YagoLisboa/TaskManager.git
cd TaskManager
```

### Acessar a versão intermediária

```bash
git fetch origin
git switch --track origin/feature/java-intermediate
```

### Executar a aplicação

```bash
mvn javafx:run
```

### Executar os testes

```bash
mvn clean test
```

### Gerar o artefato

```bash
mvn clean package
```

O arquivo JAR será gerado no diretório `target/`.

### Executar a verificação completa

```bash
mvn clean verify
```

Esse comando executa a compilação, os testes automatizados e o empacotamento do projeto.

## 🧪 Testes automatizados

O projeto utiliza JUnit 5 para validar o comportamento das entidades, gerenciamento de tarefas, persistência e integração com a interface gráfica.

### Resultado da validação

**75 testes executados, sem falhas, erros ou testes ignorados.**

| Classe de teste | Testes |
|---|---:|
| TarefaControllerFXMLTest | 20 |
| GerenciadorTarefasTest | 10 |
| TaskManagerTest | 8 |
| DatabaseConnectionTest | 1 |
| DatabaseInitializerTest | 1 |
| TarefaPrioritariaTest | 9 |
| TarefaTest | 9 |
| SqliteTarefaRepositoryTest | 17 |
| **Total** | **75** |

### Cenários funcionais

A aplicação também foi submetida a uma validação manual com os seguintes cenários:

- Cadastro de tarefa comum.
- Cadastro de tarefa prioritária.
- Edição de título e descrição.
- Conclusão de tarefa.
- Exclusão de tarefa.
- Tentativa de cadastro sem título.
- Reinicialização da aplicação para verificar a persistência.

Resultado: 7 de 7 cenários validados.

### Testes de falha e integridade

Também foram implementados testes para verificar o comportamento da aplicação diante de falhas de persistência, incluindo:

- Falha ao concluir uma tarefa.
- Falha ao atualizar uma tarefa.
- Falha ao excluir uma tarefa.
- Falha ao cadastrar uma tarefa.
- Falha ao carregar tarefas durante a inicialização.

O objetivo é garantir que erros de persistência não provoquem alterações indevidas na interface ou nos dados existentes.

A cobertura percentual de código ainda não está configurada como métrica oficial do projeto.

## 🔐 Segurança

O projeto adota práticas preventivas de segurança no controle de versão:

- Exclusão de arquivos sensíveis do versionamento.
- Prevenção do versionamento de credenciais.
- Consultas parametrizadas na persistência.
- Revisão das alterações antes dos commits.
- Tratamento de exceções de persistência.

Auditorias automatizadas de segurança e análise de vulnerabilidades permanecem como evoluções planejadas.

## 📊 Observabilidade e desempenho

A implementação de logging estruturado e métricas de desempenho ainda não faz parte da versão intermediária entregue.

Esses recursos serão introduzidos progressivamente nas próximas etapas, mediante necessidades técnicas identificadas.

## 🔄 Integração contínua e qualidade

A versão intermediária possui compilação e execução de testes automatizados por meio do Maven.

A integração contínua com GitHub Actions, análise estática e auditoria automatizada de dependências permanecem no roadmap.

## 📌 Versionamento

O projeto utiliza Git como sistema de controle de versão e adota Conventional Commits.

Exemplos:

| Prefixo | Finalidade |
|---|---|
| `feat` | Nova funcionalidade |
| `fix` | Correção de defeito |
| `refactor` | Reorganização interna |
| `docs` | Documentação |
| `test` | Testes |
| `chore` | Manutenção |
| `build` | Build e dependências |
| `ci` | Integração contínua |
| `perf` | Desempenho |

A versão inicial é preservada na branch `main`.

A evolução intermediária é desenvolvida na branch `feature/java-intermediate`.

## 🗺️ Roadmap

### Fase 0 — Preparação técnica

- [x] Auditoria do projeto original.
- [x] Preservação da versão inicial.
- [x] Criação da branch intermediária.
- [x] Configuração do JDK 25.
- [x] Configuração do Maven.
- [x] Modernização do `.gitignore`.
- [x] Criação do `.gitattributes`.
- [x] Registro de decisões arquiteturais.

### Fase 1 — Evolução do domínio

- [x] Revisão das entidades.
- [x] Identificadores de tarefas.
- [x] Modelagem de prioridades.
- [x] Edição de tarefas.
- [x] Validações.
- [x] Gerenciamento das tarefas.

### Fase 2 — Persistência

- [x] Configuração do SQLite.
- [x] Conexão JDBC.
- [x] Inicialização do banco de dados.
- [x] Implementação do repositório.
- [x] Operações de persistência.

### Fase 3 — Interface gráfica

- [x] Configuração do JavaFX.
- [x] Desenvolvimento de interfaces FXML.
- [x] Estilização CSS.
- [x] Listagem de tarefas.
- [x] Formulários de cadastro e edição.
- [x] Conclusão de tarefas.
- [x] Exclusão com confirmação.

### Fase 4 — Qualidade e testes

- [x] Testes das entidades.
- [x] Testes do gerenciamento.
- [x] Testes do repositório.
- [x] Testes de integração com a interface.
- [x] Testes de falhas de persistência.
- [x] Verificação completa do build.

### Fase 5 — Entrega intermediária

- [x] Validação funcional.
- [x] Execução de 75 testes automatizados.
- [x] Geração do artefato JAR.
- [x] Revisão da documentação.
- [x] Preparação da publicação da versão intermediária.
- [ ] Publicação da branch intermediária.

### Fase 6 — Evolução contínua

- [ ] Ampliar a cobertura de testes.
- [ ] Aprimorar a separação de responsabilidades.
- [ ] Revisar a integração entre interface, serviços e repositórios.
- [ ] Reduzir acoplamentos identificados.
- [ ] Introduzir logging estruturado.
- [ ] Implementar métricas de desempenho.
- [ ] Configurar GitHub Actions.
- [ ] Implementar auditoria automatizada de segurança.
- [ ] Aprimorar a documentação arquitetural.

### Fase 7 — ORM e persistência avançada

- [ ] Configurar JPA e Hibernate.
- [ ] Implementar mapeamento de entidades.
- [ ] Desenvolver consultas com JPQL.
- [ ] Desenvolver consultas com Criteria API.
- [ ] Revisar transações e integridade dos dados.

### Fase 8 — Backend e APIs REST

- [ ] Configurar Spring Boot.
- [ ] Implementar controllers REST.
- [ ] Disponibilizar operações CRUD.
- [ ] Implementar DTOs.
- [ ] Implementar validação de requisições.
- [ ] Centralizar o tratamento de exceções.
- [ ] Aplicar boas práticas RESTful.

### Fase 9 — Segurança e documentação de API

- [ ] Configurar Spring Security.
- [ ] Implementar autenticação e autorização.
- [ ] Implementar JWT.
- [ ] Documentar a API com Swagger/OpenAPI.
- [ ] Implementar testes de segurança.

### Fase 10 — Qualidade e entrega avançada

- [ ] Ampliar testes de integração REST.
- [ ] Revisar cobertura de testes.
- [ ] Aprimorar integração contínua.
- [ ] Avaliar desempenho.
- [ ] Aprimorar observabilidade.
- [ ] Executar auditoria de segurança.
- [ ] Validar requisitos do módulo avançado.

## ⚠️ Limitações e melhorias futuras

A versão intermediária entrega uma aplicação desktop funcional com persistência local.

Ainda não fazem parte do escopo entregue:

- API REST.
- Autenticação e autorização.
- Persistência com JPA/Hibernate.
- Logging estruturado.
- Métricas de desempenho.
- Pipeline de integração contínua.
- Relatório automatizado de cobertura de código.

Esses pontos constituem oportunidades de evolução para as próximas etapas do projeto.

## 🎓 Contexto acadêmico

Projeto desenvolvido como parte da formação FullStack Java, com evolução incremental dos fundamentos da linguagem para conceitos intermediários de desenvolvimento de software.

Além dos requisitos acadêmicos, o projeto busca incorporar práticas utilizadas em ambientes profissionais de desenvolvimento.

## 👨‍💻 Autor

**Yago Lisboa**

GitHub: [YagoLisboa](https://github.com/YagoLisboa)

---

*Desenvolvido com ☕, dedicação e compromisso com a evolução contínua da engenharia de software.*
