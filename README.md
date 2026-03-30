# Zettalenium: Arquitetura para Testes Automatizados (API & Web)

**Zettalenium** é um _framework_ projetado para a **automação eficiente de testes de API REST e de Interface Web (Selenium)**. Construído em **Java 17** e gerenciado com **Maven**, este projeto fornece uma base de testes prontos, além de uma **camada comum de infraestrutura** que simplifica drasticamente a escrita, execução, documentação e manutenção da massa de dados de teste.

Este repositório está **pronto para uso imediato**, seja para execução local ou em ambientes de Integração Contínua (CI).

---

## Sumário

* [Visão Geral e Propósito](#visão-geral-e-propósito)
* [Requisitos de Sistema](#requisitos-de-sistema)
* [Configuração Inicial](#configuração-inicial)
* [Executando os Testes](#executando-os-testes)
* [Logs e Relatórios](#_logs_-e-relatórios)
* [Padronização de Código e Descrições](#padronização-de-código-e-descrições)
* [Dicas de Uso](#dicas-de-uso)
* [Licença e Atribuição](#licença-e-atribuição)

---

## Visão Geral e Propósito

Zettalenium oferece:

* **Testes Prontos:** Exemplos e bases de testes API e Web implementados.
* **Infraestrutura Comum:** Uma camada base para reutilização de código em _assertions_, utilitários, chamadas de API e manipulação de _WebElements_.
* **Gestão de Dados:** Facilidade para configuração, limpeza (_seed/cleanup_) e uso de _payloads_ e massas de dados.

---

## Requisitos de Sistema

Certifique-se de que os seguintes componentes estão instalados e configurados:

* **Java 17 (JDK)**
* **Maven 3.8+**
* **Google Chrome** (Necessário para a execução dos testes Web)
* **Acesso** aos serviços e bancos de dados alvo (conforme aplicável aos testes configurados).

>  O **ChromeDriver** é baixado e gerenciado automaticamente por um utilitário interno, mas pode ser configurado manualmente, se necessário.

---

## Configuração Inicial

### Propriedades de Execução

Edite o arquivo `src/test/resources/application.properties` para configurar:

- URLs dos ambientes (API e Web).
- Credenciais de teste e usuários.
- Configurações de conexão com o banco de dados (se aplicável).

### WebDriver (Google Chrome)

- **Configuração Manual**:  
  Em ambientes restritos, defina a propriedade `webdriver.chrome.driver` apontando para o binário do ChromeDriver compatível.

### Banco de Dados (DB)

A camada `br.zettalenium.test.core.db` oferece anotações e utilitários que facilitam a limpeza automática dos dados (antes/depois da execução).  
Exemplos de _scripts_ de limpeza/_seed_ estão em `src/test/resources/queries/`.

---

## Executando os Testes

O gerenciamento da execução é feito via Maven, utilizando a meta `test`.

### Execução de Todos os Testes
Para executar o *suite* completo (API e Web):
```
  mvn -q -DskipTests=false test
```

---

## _Logs_ e Relatórios

- **_Logs_**:  
  A saída detalhada dos logs de execução é gerada no diretório `log4j-output/logs`.

- **Documentação HTML**:  
  O arquivo `documentation.html` é gerado após a execução, oferecendo um sumário navegável, evidências e relatórios dos testes (API e Web) e suas quantidades.  
  Este arquivo é um artefato ideal para publicação em _pipelines_ de CI/CD.

---

## Padronização de Código e Descrições

### Java
- **Padrão:** Eclipse 2.1
- **IntelliJ:** usar a extensão **Adapter for Eclipse Code Formatter** com o perfil Eclipse 2.1.

### JSON
- **Padrão:** formatador nativo do IntelliJ
- **Indentação:** 4 espaços.

### SQL
- **Padrão:** PostgreSQL com palavras-chave em **minúsculas**.
- **IntelliJ:**  
  `Settings > Editor > Code Style > SQL`
    - Dialect: **PostgreSQL**
  
  `Settings > Editor > Code Style > SQL > PostgreSQL > Case`
    - Keywords: **lowercase**
    - Aliases: **lowercase**
    - Identifiers: **uppercase**

  `Settings > Editor > Code Style > SQL > PostgreSQL > Queries`
    - Keep sections elements under header
    - Align section elements
    - Align line comments at right of elements
    - Alling ' = '
    - Wrap the first JOIN
    - Wrap the next JOIN

### Descrições de Testes
- Devem ser **curtas, claras** e escritas em **uma frase**, usando verbos no **presente**.
- A descrição deve indicar **o que é verificado** e **qual é o resultado esperado**.

**Formato recomendado:**  
`Verifica <comportamento> quando <condição> e <resultado esperado>.`

---

##  Dicas de Uso

- **Padronização**:  
  Mantenha a criação de _payloads_ padronizada utilizando os arquivos JSON armazenados em `src/test/resources/json`.

- **Falhas Intermitentes (UI)**:  
  Em casos de falhas de interface (Selenium), geralmente o problema está relacionado à incompatibilidade entre o ChromeDriver e a versão do Google Chrome instalado.  
  Mantenha o _driver_ e o chrome sempre atualizado.

---

## Licença e Atribuição

Este projeto é uma iniciativa de testes do **SIDAGRO/IMA** e utiliza extensivamente bibliotecas open-source:

- [Selenium](https://www.selenium.dev/)
- [Apache HTTP Client](https://hc.apache.org/httpcomponents-client-5.3.x/index.html)
- [Log4j](https://logging.apache.org/log4j/2.x/)
- [JUnit](https://junit.org/)
- [TestNG](https://testng.org/)

*(entre outras)*

Respeite as licenças respectivas de cada biblioteca utilizada. 
