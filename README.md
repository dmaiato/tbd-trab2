# Gerenciamento de Projetos Acadêmicos

Sistema em Java para gerenciar projetos acadêmicos utilizando MongoDB e Neo4j.

## Requisitos

- Java 17+
- Maven 3.8+
- Docker e Docker Compose

## Como executar

### 1. Subir os bancos de dados

```bash
docker compose up -d
```

Aguarde alguns segundos para os containers iniciarem. Verifique com:

```bash
docker compose ps
```

### 2. Compilar o projeto

```bash
mvn clean package -q
```

### 3. Executar a aplicação

```bash
java -jar target/gerenciamento-academico-1.0.0.jar
```

### 4. Encerrar os containers

```bash
docker compose down
```

Para remover os volumes (apagar dados):

```bash
docker compose down -v
```

---

## Estrutura do projeto

```
projeto-academico/
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/main/java/com/projeto/
    ├── Main.java
    ├── model/
    │   └── Projeto.java
    ├── mongo/
    │   ├── MongoConexao.java
    │   └── ProjetoRepository.java
    ├── neo4j/
    │   ├── Neo4jConexao.java
    │   └── GrafoService.java
    └── menu/
        └── MenuPrincipal.java
```

## Acessos

| Serviço  | Endereço                     | Credenciais        |
|----------|------------------------------|--------------------|
| MongoDB  | `mongodb://localhost:27017`  | sem autenticação   |
| Neo4j UI | `http://localhost:7474`      | neo4j / senha1234  |
| Neo4j Bolt | `bolt://localhost:7687`    | neo4j / senha1234  |

---

## Funcionalidades

### Questão 1 – MongoDB CRUD
- Inserir projeto (nome, professor, tecnologias, descrição, status, data)
- Listar todos os projetos
- Atualizar campo individual (nome, professor, status, descrição, tecnologias)
- Remover por ID

### Questão 2 – Consultas MongoDB
- Busca por professor (regex, case-insensitive)
- Busca por status
- Busca por tecnologia
- Ordenação por nome (A-Z)
- Ordenação por data de criação (mais recentes)
- Agregação: contagem por status
- Agregação: contagem por professor

### Questão 3 – Grafo Neo4j
- Criar nó Professor
- Criar nó Projeto
- Criar relacionamento `RESPONSAVEL_POR`
- Criar relacionamento `PARTICIPA_DE`
- Consulta simples de todo o grafo

### Questão 4 – Consultas Cypher
- Conexões entre professores e projetos com lista de participações
- Quantidade de participações por professor
- Exibição de todos os relacionamentos
- Professores com mais de um projeto

### Questão 5 – Integração
- Lê todos os projetos do MongoDB
- Cria automaticamente nós e relacionamentos no Neo4j
- Exibe resumo final consolidado (totais + detalhamento)
