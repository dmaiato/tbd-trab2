package com.projeto.neo4j;

import com.projeto.model.Projeto;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;

import java.util.List;
import java.util.Map;

public class GrafoService {

    public void criarNoProfessor(String nome) {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            session.run(
                "MERGE (p:Professor {nome: $nome})",
                Values.parameters("nome", nome)
            );
            System.out.println("[Neo4j] No Professor criado/verificado: " + nome);
        }
    }

    public void criarNoProjeto(String id, String nome, String status) {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            session.run(
                "MERGE (proj:Projeto {mongoId: $id}) " +
                "SET proj.nome = $nome, proj.status = $status",
                Values.parameters("id", id, "nome", nome, "status", status)
            );
            System.out.println("[Neo4j] No Projeto criado/verificado: " + nome);
        }
    }

    public void criarRelacionamentoResponsavel(String nomeProfessor, String projetoId) {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            session.run(
                "MATCH (p:Professor {nome: $prof}), (proj:Projeto {mongoId: $id}) " +
                "MERGE (p)-[:RESPONSAVEL_POR]->(proj)",
                Values.parameters("prof", nomeProfessor, "id", projetoId)
            );
            System.out.println("[Neo4j] Relacionamento RESPONSAVEL_POR criado.");
        }
    }

    public void criarRelacionamentoParticipacao(String nomeProfessor, String projetoId) {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            session.run(
                "MATCH (p:Professor {nome: $prof}), (proj:Projeto {mongoId: $id}) " +
                "MERGE (p)-[:PARTICIPA_DE]->(proj)",
                Values.parameters("prof", nomeProfessor, "id", projetoId)
            );
            System.out.println("[Neo4j] Relacionamento PARTICIPA_DE criado para " + nomeProfessor);
        }
    }

    public void consultarGrafoSimples() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            Result result = session.run(
                "MATCH (p:Professor)-[r]->(proj:Projeto) " +
                "RETURN p.nome AS professor, type(r) AS relacao, proj.nome AS projeto " +
                "ORDER BY p.nome"
            );

            System.out.println("\n[Neo4j] Grafo de participacoes:");
            System.out.println("  -------------------------------------------------------");
            boolean encontrou = false;
            while (result.hasNext()) {
                var record = result.next();
                System.out.printf("  %-20s -[%-17s]-> %s%n",
                    record.get("professor").asString(),
                    record.get("relacao").asString(),
                    record.get("projeto").asString());
                encontrou = true;
            }
            if (!encontrou) {
                System.out.println("  Nenhum relacionamento encontrado no grafo.");
            }
            System.out.println("  -------------------------------------------------------");
        }
    }

    public void conexoesProfessorProjeto() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            Result result = session.run(
                "MATCH (p:Professor)-[:RESPONSAVEL_POR|PARTICIPA_DE]->(proj:Projeto) " +
                "RETURN p.nome AS professor, collect(proj.nome) AS projetos, " +
                "       count(proj) AS total " +
                "ORDER BY total DESC"
            );

            System.out.println("\n[Neo4j] Conexoes entre professores e projetos:");
            System.out.println("  -------------------------------------------------------");
            while (result.hasNext()) {
                var record = result.next();
                System.out.printf("  Professor : %s%n", record.get("professor").asString());
                System.out.printf("  Projetos  : %s%n", record.get("projetos").asList());
                System.out.printf("  Total     : %d%n", record.get("total").asLong());
                System.out.println("  .......................................................");
            }
        }
    }

    public void quantidadeParticipacoesPorProfessor() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            Result result = session.run(
                "MATCH (p:Professor)-[r]->(proj:Projeto) " +
                "RETURN p.nome AS professor, count(r) AS participacoes " +
                "ORDER BY participacoes DESC"
            );

            System.out.println("\n[Neo4j] Quantidade de participacoes por professor:");
            System.out.println("  ----------------------------------------");
            while (result.hasNext()) {
                var record = result.next();
                System.out.printf("  %-25s -> %d participacao(oes)%n",
                    record.get("professor").asString(),
                    record.get("participacoes").asLong());
            }
            System.out.println("  ----------------------------------------");
        }
    }

    public void exibirTodosRelacionamentos() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            Result result = session.run(
                "MATCH (a)-[r]->(b) " +
                "RETURN labels(a)[0] AS tipoA, " +
                "       coalesce(a.nome, a.mongoId) AS nomeA, " +
                "       type(r) AS relacao, " +
                "       labels(b)[0] AS tipoB, " +
                "       coalesce(b.nome, b.mongoId) AS nomeB " +
                "ORDER BY type(r), nomeA"
            );

            System.out.println("\n[Neo4j] Todos os relacionamentos do grafo:");
            System.out.println("  -------------------------------------------------------");
            boolean encontrou = false;
            while (result.hasNext()) {
                var rec = result.next();
                System.out.printf("  (%s: %s) -[%s]-> (%s: %s)%n",
                    rec.get("tipoA").asString(), rec.get("nomeA").asString(),
                    rec.get("relacao").asString(),
                    rec.get("tipoB").asString(), rec.get("nomeB").asString());
                encontrou = true;
            }
            if (!encontrou) {
                System.out.println("  Grafo vazio.");
            }
            System.out.println("  -------------------------------------------------------");
        }
    }

    public void professoresComMaisDeUmProjeto() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {
            Result result = session.run(
                "MATCH (p:Professor)-[r]->(proj:Projeto) " +
                "WITH p, count(proj) AS total " +
                "WHERE total > 1 " +
                "RETURN p.nome AS professor, total " +
                "ORDER BY total DESC"
            );

            System.out.println("\n[Neo4j] Professores envolvidos em mais de um projeto:");
            System.out.println("  ----------------------------------------");
            boolean encontrou = false;
            while (result.hasNext()) {
                var rec = result.next();
                System.out.printf("  %-25s -> %d projetos%n",
                    rec.get("professor").asString(), rec.get("total").asLong());
                encontrou = true;
            }
            if (!encontrou) {
                System.out.println("  Nenhum professor com mais de um projeto.");
            }
            System.out.println("  ----------------------------------------");
        }
    }

    public void sincronizarDoMongo(List<Projeto> projetos) {
        System.out.println("\n[Integracao] Sincronizando " + projetos.size() + " projeto(s) do MongoDB para o Neo4j...");

        for (Projeto p : projetos) {
            criarNoProfessor(p.getProfessorResponsavel());
            criarNoProjeto(p.getId(), p.getNome(), p.getStatus());
            criarRelacionamentoResponsavel(p.getProfessorResponsavel(), p.getId());
        }

        System.out.println("[Integracao] Sincronizacao concluida.");
    }

    public void exibirResumoFinal() {
        Driver driver = Neo4jConexao.getDriver();
        try (Session session = driver.session()) {

            long totalProfessores = session.run("MATCH (p:Professor) RETURN count(p) AS total")
                .single().get("total").asLong();

            long totalProjetos = session.run("MATCH (p:Projeto) RETURN count(p) AS total")
                .single().get("total").asLong();

            long totalRelacionamentos = session.run("MATCH ()-[r]->() RETURN count(r) AS total")
                .single().get("total").asLong();

            System.out.println("\n============================================================");
            System.out.println("              RESUMO FINAL DO SISTEMA");
            System.out.println("============================================================");
            System.out.printf("  Professores no grafo    : %d%n", totalProfessores);
            System.out.printf("  Projetos no grafo       : %d%n", totalProjetos);
            System.out.printf("  Relacionamentos totais  : %d%n", totalRelacionamentos);
            System.out.println("------------------------------------------------------------");

            Result result = session.run(
                "MATCH (p:Professor)-[r]->(proj:Projeto) " +
                "RETURN p.nome AS professor, proj.nome AS projeto, " +
                "       proj.status AS status, type(r) AS tipo " +
                "ORDER BY p.nome, proj.nome"
            );

            System.out.println("  Detalhamento:");
            while (result.hasNext()) {
                var rec = result.next();
                System.out.printf("    [%s] %s -> \"%s\" (%s)%n",
                    rec.get("tipo").asString(),
                    rec.get("professor").asString(),
                    rec.get("projeto").asString(),
                    rec.get("status").asString());
            }
            System.out.println("============================================================");
        }
    }
}
