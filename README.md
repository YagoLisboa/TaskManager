# 🚀 TaskManager

![JDK](https://img.shields.io/badge/JDK-25%20LTS-orange)
![Java Release](https://img.shields.io/badge/Java%20Release-23-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![Architecture](https://img.shields.io/badge/Architecture-Layered-blue)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)
![Conventional Commits](https://img.shields.io/badge/Conventional%20Commits-1.0.0-yellow)

## 📖 Sobre o projeto

O **TaskManager** é uma aplicação de gerenciamento de
tarefas desenvolvida em Java, concebida como projeto
prático do curso FullStack Java e aprimorada
progressivamente como projeto de portfólio profissional.

O projeto tem como objetivo consolidar conhecimentos
de desenvolvimento de software, aplicando conceitos
de programação orientada a objetos, arquitetura em
camadas, persistência de dados, testes automatizados
e boas práticas de engenharia de software.

A versão inicial disponibiliza uma interface interativa
via terminal e gerenciamento de tarefas em memória.

A versão intermediária encontra-se em desenvolvimento,
com evolução planejada para interface gráfica,
persistência relacional e automação de qualidade.

A evolução do TaskManager considera também os requisitos
do módulo Java Avançado do programa Capacita iRede,
com carga horária de 80 horas.

As decisões arquiteturais da versão intermediária
buscam estabelecer fundamentos para a futura evolução
da aplicação com Spring Boot, JPA, Hibernate, APIs REST,
segurança e documentação de serviços.

Essa evolução será conduzida incrementalmente,
preservando a separação de responsabilidades,
a testabilidade e a independência das regras de negócio
em relação às tecnologias de apresentação e persistência.

---

## 🎯 Objetivos

- Consolidar os fundamentos da linguagem Java.
- Aplicar os princípios da programação orientada a objetos.
- Promover separação de responsabilidades.
- Desenvolver interfaces gráficas com JavaFX.
- Implementar persistência relacional com JDBC e SQLite.
- Desenvolver testes automatizados.
- Aplicar práticas de versionamento e integração contínua.
- Introduzir observabilidade e avaliação de desempenho.
- Construir uma aplicação sustentável e evolutiva.

---

## ✅ Funcionalidades implementadas

- Cadastro de tarefas comuns.
- Cadastro de tarefas prioritárias.
- Listagem de tarefas.
- Conclusão de tarefas.
- Remoção de tarefas.
- Gerenciamento de tarefas em memória.
- Menu interativo via terminal.
- Tratamento de exceções personalizadas.
- Separação entre apresentação e lógica de gerenciamento.

---

## 🛠️ Stack tecnológica

### Ambiente atual

| Tecnologia | Versão / aplicação |
|------------|--------------------|
| Java | JDK 25 LTS |
| Compilação Java | Release 23, em transição para 25 |
| Apache Maven | 3.10.2 no ambiente de desenvolvimento |
| Apache NetBeans | 32 |
| Git | Controle de versão |
| GitHub | Hospedagem do repositório |

### Tecnologias planejadas para o módulo intermediário

| Tecnologia | Finalidade |
|------------|------------|
| JavaFX | Interface gráfica |
| FXML | Declaração de interfaces |
| CSS | Estilização da interface |
| Scene Builder | Desenvolvimento visual |
| SQLite | Banco de dados relacional |
| JDBC | Acesso ao banco de dados |
| DAO | Abstração da persistência |
| JUnit | Testes automatizados |
| GitHub Actions | Integração contínua |
| Gitleaks | Detecção de segredos |
| Logging | Observabilidade da aplicação |

### Tecnologias previstas para o módulo avançado

| Tecnologia | Finalidade |
|------------|------------|
| Spring Boot | Desenvolvimento de aplicações backend |
| JPA | Especificação de persistência de entidades |
| Hibernate | Implementação de ORM |
| JPQL | Consultas orientadas a entidades |
| Criteria API | Construção programática de consultas |
| REST | Comunicação entre aplicações |
| DTO | Transferência de dados entre camadas e clientes |
| Spring Security | Autenticação e autorização |
| JWT | Tokens para autenticação em APIs |
| Swagger/OpenAPI | Documentação de contratos REST |
| PostgreSQL (candidato) | Persistência relacional em ambiente servidor |

A seleção definitiva das dependências, versões e
tecnologias de infraestrutura ocorrerá durante
a implementação do módulo avançado.

---

## 📐 Arquitetura

O projeto utiliza uma organização em camadas,
com separação de responsabilidades entre a
apresentação, o gerenciamento das tarefas e
as entidades do domínio.

### Estrutura atual

```text
TaskManager/
├── .gitattributes
├── .gitignore
├── README.md
├── pom.xml
└── src/
    └── main/
        └── java/
            ├── app/
            │   └── Main.java
            ├── controller/
            │   └── TaskManager.java
            ├── exceptions/
            │   └── TarefaInvalidaException.java
            └── model/
                ├── Tarefa.java
                └── TarefaPrioritaria.java
```

### Responsabilidades dos pacotes

| Pacote | Responsabilidade |
|--------|------------------|
| `app` | Inicialização e interação com o usuário |
| `controller` | Gerenciamento das operações sobre tarefas |
| `model` | Representação das entidades do domínio |
| `exceptions` | Definição de exceções personalizadas |

A estrutura original será preservada durante a
evolução do projeto, com a inclusão de novos
pacotes conforme as necessidades identificadas.

### Estratégia de evolução arquitetural

O TaskManager adota uma estratégia de arquitetura
evolutiva, buscando atender aos requisitos atuais
sem comprometer as futuras possibilidades de expansão.

As decisões de engenharia serão orientadas pelos
seguintes princípios:

- Separação de responsabilidades.
- Alta coesão e baixo acoplamento.
- Princípios SOLID.
- Simplicidade arquitetural (KISS).
- Implementação orientada a necessidades reais (YAGNI).
- Independência das regras de negócio em relação à interface.
- Encapsulamento das operações de persistência.
- Utilização de contratos e abstrações quando apropriado.
- Testabilidade das regras de negócio.
- Segurança desde a concepção.
- Evolução incremental e redução de dívida técnica.

A versão intermediária estabelecerá os fundamentos
necessários para uma futura integração com Spring Boot,
JPA, Hibernate e APIs REST.

As tecnologias do módulo avançado não serão introduzidas
prematuramente. Cada abstração deverá possuir uma
justificativa técnica e uma responsabilidade concreta.

### Registros de decisões arquiteturais

As decisões arquiteturais relevantes do TaskManager
são documentadas por meio de Architecture Decision
Records (ADRs).

Esses registros preservam o contexto, as alternativas,
as justificativas e as consequências das decisões
tomadas durante a evolução do projeto.

Consulte o [índice de ADRs](docs/adr/README.md)
para conhecer o histórico das decisões arquiteturais.

---

## 🧠 Conceitos aplicados

### Programação orientada a objetos

- Encapsulamento de atributos.
- Herança entre entidades.
- Polimorfismo.
- Sobrescrita de métodos.
- Utilização de coleções tipadas.
- Tratamento de exceções personalizadas.

### Engenharia de software

- Separação de responsabilidades.
- Organização modular.
- Controle de versão.
- Commits incrementais.
- Padronização de arquivos de texto.
- Documentação técnica.
- Prevenção de versionamento acidental de credenciais.

---

## 🚀 Como executar

### Pré-requisitos

- Java JDK 23 ou superior.
- Apache Maven.
- Git.

O ambiente recomendado para o desenvolvimento
da versão intermediária utiliza Java 25 LTS.

### Clonar o repositório

```bash
git clone https://github.com/YagoLisboa/TaskManager.git
cd TaskManager
```

### Acessar a versão intermediária

Quando a branch de desenvolvimento estiver
disponível no repositório remoto:

```bash
git switch feature/java-intermediate
```

### Compilar o projeto

```bash
mvn clean compile
```

### Executar a aplicação

```bash
java -cp target/classes app.Main
```

### Gerar o artefato

```bash
mvn clean package
```

O arquivo JAR será gerado no diretório `target/`.

### Verificar o build

```bash
mvn clean verify
```

Esse comando executa o ciclo de build até a fase
de verificação, incluindo compilação, execução
dos testes disponíveis e empacotamento.

Nesta etapa, o projeto ainda não possui testes
automatizados implementados.


### Executar pela IDE

1. Abra o projeto Maven na IDE de sua preferência.
2. Configure uma plataforma Java compatível.
3. Localize a classe `app.Main`.
4. Execute a aplicação.

---

## 🧪 Estratégia de testes

A implementação de testes automatizados faz parte
da evolução intermediária do projeto.

A estratégia planejada contempla:

- Testes unitários das entidades.
- Testes das regras de gerenciamento.
- Testes de validação de entradas.
- Testes de exceções.
- Testes da camada DAO.
- Testes de integração com SQLite em memória.
- Testes de regressão.

O projeto utilizará JUnit como ferramenta de
automatização dos testes.

Até a implementação dessa etapa, o projeto não
possui métricas oficiais de cobertura de testes.

---

## 🔐 Segurança

O projeto adota práticas preventivas de
segurança no controle de versão:

- Regras de exclusão de arquivos sensíveis do versionamento.
- Prevenção do versionamento de arquivos de ambiente.
- Prevenção do versionamento de chaves privadas.
- Exclusão de logs e artefatos temporários do versionamento.
- Revisão das alterações antes dos commits.

As regras do `.gitignore` representam uma medida
preventiva e não substituem auditorias de segurança
ou ferramentas de detecção de segredos.


### Evoluções planejadas

- Auditoria de segredos com Gitleaks.
- Análise de vulnerabilidades em dependências.
- Validação consistente das entradas.
- Consultas parametrizadas com PreparedStatement.
- Tratamento adequado de exceções de persistência.

---

## 📊 Observabilidade e desempenho

A versão intermediária prevê a introdução
progressiva de mecanismos de observabilidade.

### Indicadores planejados

- Tempo de inicialização da aplicação.
- Tempo de execução das operações.
- Latência das consultas ao banco de dados.
- Tempo de carregamento das tarefas.
- Registro de falhas e exceções.
- Avaliação do consumo de recursos.

As métricas serão documentadas após a
implementação e a execução de medições reais.

---

## 🔄 Integração contínua e qualidade

A estratégia de qualidade prevê:

- Build automatizado.
- Execução automatizada dos testes.
- Análise estática de código.
- Verificação de dependências.
- Detecção de segredos.
- Validação das alterações antes da integração.

A automação será implementada progressivamente
por meio do GitHub Actions.

---

## 📌 Versionamento

O projeto utiliza Git como sistema de controle
de versão e adota a convenção Conventional Commits.

Exemplos de classificação:

| Prefixo | Finalidade |
|---------|------------|
| feat | Nova funcionalidade |
| fix | Correção de defeito |
| refactor | Reorganização interna |
| docs | Documentação |
| test | Testes |
| chore | Manutenção |
| build | Build e dependências |
| ci | Integração contínua |
| perf | Desempenho |

A versão inicial é preservada na branch `main`.

A evolução intermediária é desenvolvida na branch:

`feature/java-intermediate`

---

## 🗺️ Roadmap

### Fase 0 — Preparação técnica

- [x] Auditoria do projeto original.
- [x] Preservação da versão inicial.
- [x] Criação da branch de desenvolvimento.
- [x] Configuração do JDK 25 LTS.
- [x] Configuração do Maven.
- [x] Configuração do ambiente de desenvolvimento.
- [x] Modernização do `.gitignore`.
- [x] Criação do `.gitattributes`.
- [x] Modernização da documentação.
- [ ] Atualização do `pom.xml`.
- [ ] Auditoria de segurança.
- [ ] Validação final da preparação.

### Fase 1 — Evolução do domínio

- [ ] Revisar as entidades existentes.
- [ ] Aprimorar as validações.
- [ ] Introduzir identificadores de tarefas.
- [ ] Modelar prioridades.
- [ ] Implementar edição de tarefas.
- [ ] Aplicar Generics e wildcards.

### Fase 2 — Persistência

- [ ] Configurar SQLite.
- [ ] Modelar o banco de dados.
- [ ] Implementar conexão JDBC.
- [ ] Implementar interfaces DAO.
- [ ] Utilizar PreparedStatement e ResultSet.
- [ ] Implementar transações quando necessárias.

### Fase 3 — Interface gráfica

- [ ] Configurar JavaFX.
- [ ] Desenvolver interfaces FXML.
- [ ] Integrar Scene Builder.
- [ ] Implementar estilização CSS.
- [ ] Desenvolver listagem de tarefas.
- [ ] Implementar formulários de cadastro e edição.
- [ ] Implementar conclusão de tarefas.
- [ ] Implementar remoção com confirmação.

### Fase 4 — Qualidade e observabilidade

- [ ] Consolidar testes unitários.
- [ ] Consolidar testes de integração.
- [ ] Implementar logging.
- [ ] Implementar métricas de desempenho.
- [ ] Configurar análise estática.
- [ ] Configurar GitHub Actions.
- [ ] Executar testes de regressão.

### Fase 5 — Entrega intermediária

- [ ] Revisar os requisitos acadêmicos.
- [ ] Validar funcionalidades.
- [ ] Atualizar a documentação.
- [ ] Registrar evidências de testes.
- [ ] Preparar a apresentação do projeto.
- [ ] Publicar a versão intermediária.

### Fase 6 — Preparação para o módulo avançado

- [ ] Revisar a arquitetura da versão intermediária.
- [ ] Avaliar o reaproveitamento das regras de negócio.
- [ ] Revisar os contratos de persistência.
- [ ] Revisar a suíte de testes existente.
- [ ] Identificar oportunidades de redução de dívida técnica.
- [ ] Definir a estratégia de migração tecnológica.

### Fase 7 — ORM e persistência avançada

- [ ] Configurar JPA e Hibernate.
- [ ] Implementar mapeamento de entidades.
- [ ] Implementar relacionamentos OneToMany.
- [ ] Implementar relacionamentos ManyToOne.
- [ ] Implementar relacionamentos ManyToMany.
- [ ] Desenvolver consultas com JPQL.
- [ ] Desenvolver consultas com Criteria API.
- [ ] Revisar transações e integridade dos dados.
- [ ] Definir a estratégia de migração do banco de dados.

### Fase 8 — Backend e APIs REST

- [ ] Configurar Spring Boot.
- [ ] Aplicar fundamentos de Web Services.
- [ ] Implementar controllers REST.
- [ ] Disponibilizar operações CRUD.
- [ ] Implementar DTOs e mapeamento de dados.
- [ ] Implementar validação de requisições.
- [ ] Centralizar o tratamento de exceções.
- [ ] Padronizar códigos de status HTTP.
- [ ] Aplicar boas práticas RESTful.
- [ ] Avaliar paginação, ordenação e filtros.

### Fase 9 — Segurança e documentação de API

- [ ] Configurar Spring Security.
- [ ] Implementar autenticação.
- [ ] Implementar autorização.
- [ ] Implementar autenticação baseada em JWT.
- [ ] Proteger endpoints.
- [ ] Documentar a API com Swagger/OpenAPI.
- [ ] Implementar testes de segurança.

### Fase 10 — Qualidade e entrega avançada

- [ ] Implementar testes de integração REST.
- [ ] Revisar a cobertura de testes.
- [ ] Aprimorar a integração contínua.
- [ ] Avaliar desempenho do backend.
- [ ] Aprimorar logging e observabilidade.
- [ ] Executar auditoria de segurança.
- [ ] Revisar documentação técnica.
- [ ] Validar os requisitos do módulo avançado.
- [ ] Preparar a apresentação do projeto.
- [ ] Publicar a versão avançada.

---

## ⚠️ Limitações atuais

- Os dados são armazenados em memória.
- As tarefas não são preservadas após o encerramento.
- A interação ocorre exclusivamente via terminal.
- A edição completa de tarefas ainda não foi implementada.
- Não existem testes automatizados nesta etapa.
- A integração contínua ainda não está configurada.
- Não existem métricas de desempenho consolidadas.

Essas limitações fazem parte do escopo de evolução
da versão intermediária.

---

## 🎓 Contexto acadêmico

Projeto desenvolvido como parte da formação
FullStack Java, com evolução incremental dos
fundamentos da linguagem para conceitos
intermediários de desenvolvimento de software.

Além dos requisitos acadêmicos, o projeto busca
incorporar práticas utilizadas em ambientes
profissionais de desenvolvimento.

---

## 👨‍💻 Autor

**Yago Lisboa**

GitHub: [YagoLisboa](https://github.com/YagoLisboa)

---

*Desenvolvido com ☕, dedicação e compromisso
com a evolução contínua da engenharia de software.*
