# ADR-0001 — Adoção de Architecture Decision Records



| Metadado | Valor |
|----------|-------|
| Estado | Aceito |
| Data | 2026-12-02 |
| Responsável | Yago Lisboa |
| ADRs relacionados | Nenhum |



## 1. Contexto



O TaskManager foi inicialmente desenvolvido como

projeto acadêmico do módulo básico de Java.



Sua evolução contempla os módulos intermediário

e avançado, incorporando progressivamente novas

tecnologias, requisitos e responsabilidades

arquiteturais.



Entre as evoluções planejadas estão JavaFX,

JDBC, SQLite, testes automatizados, observabilidade,

JPA, Hibernate, Spring Boot e APIs REST.



Durante esse processo, diversas decisões técnicas

precisarão ser tomadas e eventualmente revisadas.



Registrar todas essas decisões exclusivamente

no README ou nas mensagens de commit dificultaria

a recuperação de suas justificativas originais.



Existe, portanto, a necessidade de estabelecer

um mecanismo de documentação arquitetural

simples, rastreável e sustentável.



## 2. Fatores de decisão



- Evolução incremental do projeto.

- Preservação do conhecimento técnico.

- Rastreabilidade das decisões arquiteturais.

- Manutenibilidade da documentação.

- Facilidade de consulta.

- Simplicidade operacional.

- Integração com o Git.

- Preparação para os módulos acadêmicos futuros.

- Desenvolvimento de competências profissionais.



## 3. Alternativas consideradas



### Alternativa A — Documentar decisões no README



Concentrar a documentação arquitetural no

arquivo README.md.



**Vantagens:**



- Centralização da documentação.

- Facilidade de acesso inicial.

- Ausência de novos arquivos.



**Desvantagens:**



- Crescimento excessivo do README.

- Dificuldade para recuperar decisões específicas.

- Mistura entre apresentação do projeto e justificativas arquiteturais.

- Dificuldade para acompanhar decisões substituídas.



### Alternativa B — Utilizar exclusivamente commits



Registrar as decisões nas mensagens e descrições

dos commits Git.



**Vantagens:**



- Integração natural com o versionamento.

- Associação direta com alterações realizadas.

- Ausência de estrutura documental adicional.



**Desvantagens:**



- Contexto arquitetural fragmentado.

- Dificuldade para documentar alternativas.

- Limitações na apresentação das consequências.

- Maior esforço para consultar decisões históricas.



### Alternativa C — Adotar ADRs em Markdown



Criar registros individuais para decisões

arquiteturais relevantes, armazenados no

próprio repositório.



**Vantagens:**



- Documentação estruturada.

- Rastreabilidade das justificativas.

- Preservação das alternativas consideradas.

- Facilidade de revisão e consulta.

- Integração com Git e GitHub.

- Independência de ferramentas proprietárias.

- Separação entre documentação geral e decisões.



**Desvantagens:**



- Necessidade de manutenção documental.

- Pequeno esforço adicional por decisão.

- Risco de documentação excessiva.



## 4. Decisão



Adotar Architecture Decision Records em Markdown

como mecanismo de documentação das decisões

arquiteturais relevantes do TaskManager.



Os documentos serão armazenados no diretório:



docs/adr/



Cada ADR terá um identificador numérico sequencial,

um título descritivo, uma data e um estado.



Será utilizado um modelo simplificado inspirado

no Markdown Architectural Decision Records (MADR).



O README principal continuará responsável pela

apresentação do projeto, instruções de execução,

funcionalidades e roadmap geral.



As mensagens de commit continuarão registrando

as alterações realizadas no código e na documentação.



Os ADRs complementarão esses mecanismos, registrando

principalmente as justificativas arquiteturais,

alternativas e consequências das decisões.



Somente decisões tecnicamente relevantes deverão

originar novos ADRs.



Quando uma decisão aceita for substituída, seu

histórico será preservado e um novo ADR registrará

a justificativa da mudança.



## 5. Consequências



### Positivas



- Maior transparência das decisões técnicas.

- Preservação do conhecimento arquitetural.

- Facilidade de recuperação de justificativas.

- Melhoria da documentação profissional.

- Apoio à evolução entre os módulos acadêmicos.

- Redução da dependência de conhecimento informal.

- Melhor fundamentação de futuras refatorações.



### Negativas



- Esforço adicional de documentação.

- Necessidade de manter o índice atualizado.

- Necessidade de revisar o estado das decisões.



### Riscos e mitigação



| Risco | Estratégia de mitigação |
|-------|-------------------------|
| Documentação excessiva | Registrar somente decisões relevantes |
| ADRs desatualizados | Revisar decisões durante mudanças arquiteturais |
| Duplicação de conteúdo | Separar responsabilidades entre README, ADRs e commits |
| Burocratização | Utilizar um modelo simples e adaptável |
| Perda de histórico | Preservar ADRs substituídos no repositório |



## 6. Critérios de validação



- [x] Diretório docs/adr criado.

- [x] Índice dos ADRs disponibilizado.

- [x] Modelo reutilizável disponibilizado.

- [x] ADR-0001 documentado.

- [x] Referência aos ADRs adicionada ao README principal.

- [x] Documentos normalizados em UTF-8 e LF.

- [x] Alterações revisadas antes do commit.

- [x] Documentação versionada no Git.



## 7. Referências



- Markdown Architectural Decision Records (MADR): https://adr.github.io/madr/



- Architecture Decision Records: https://adr.github.io/



- README do TaskManager.



- Commit 180beeb: modernização da documentação e definição do roadmap de evolução arquitetural.



## 8. Histórico



| Data | Alteração |
|------|-----------|
| 2026-12-02 | Decisão de adoção dos ADRs |
