package com.projeto.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.projeto.model.Projeto;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProjetoRepository {

    private static final String COLECAO = "projetos";

    private MongoCollection<Document> getColecao() {
        MongoDatabase db = MongoConexao.getDatabase();
        return db.getCollection(COLECAO);
    }

    public void inserir(Projeto projeto) {
        Document doc = projetoParaDocument(projeto);
        getColecao().insertOne(doc);
        projeto.setId(doc.getObjectId("_id").toHexString());
        System.out.println("\n[MongoDB] Projeto inserido com ID: " + projeto.getId());
    }

    public List<Projeto> listarTodos() {
        List<Projeto> lista = new ArrayList<>();
        try (MongoCursor<Document> cursor = getColecao().find().iterator()) {
            while (cursor.hasNext()) {
                lista.add(documentParaProjeto(cursor.next()));
            }
        }
        return lista;
    }

    public boolean atualizar(String id, String campo, String novoValor) {
        Bson filtro = Filters.eq("_id", new ObjectId(id));
        Bson update = Updates.set(campo, novoValor);
        UpdateResult resultado = getColecao().updateOne(filtro, update);
        return resultado.getModifiedCount() > 0;
    }

    public boolean atualizarTecnologias(String id, List<String> techs) {
        Bson filtro = Filters.eq("_id", new ObjectId(id));
        Bson update = Updates.set("tecnologias", techs);
        UpdateResult resultado = getColecao().updateOne(filtro, update);
        return resultado.getModifiedCount() > 0;
    }

    public boolean remover(String id) {
        Bson filtro = Filters.eq("_id", new ObjectId(id));
        DeleteResult resultado = getColecao().deleteOne(filtro);
        return resultado.getDeletedCount() > 0;
    }

    public List<Projeto> buscarPorProfessor(String professor) {
        Bson filtro = Filters.regex("professorResponsavel", professor, "i");
        return executarBusca(filtro, null);
    }

    public List<Projeto> buscarPorStatus(String status) {
        Bson filtro = Filters.eq("status", status);
        return executarBusca(filtro, null);
    }

    public List<Projeto> buscarPorTecnologia(String tecnologia) {
        Bson filtro = Filters.in("tecnologias", tecnologia);
        return executarBusca(filtro, null);
    }

    public List<Projeto> listarOrdenadosPorNome() {
        return executarBusca(null, Sorts.ascending("nome"));
    }

    public List<Projeto> listarOrdenadosPorData() {
        return executarBusca(null, Sorts.descending("dataCriacao"));
    }

    public void contarPorStatus() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$status")
                .append("total", new Document("$sum", 1))),
            new Document("$sort", new Document("total", -1))
        );

        System.out.println("\n[MongoDB] Contagem de projetos por status:");
        System.out.println("  ----------------------------------------");
        try (MongoCursor<Document> cursor = getColecao().aggregate(pipeline).iterator()) {
            boolean encontrou = false;
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.printf("  Status: %-15s | Total: %d%n",
                    doc.getString("_id"), doc.getInteger("total"));
                encontrou = true;
            }
            if (!encontrou) {
                System.out.println("  Nenhum dado encontrado.");
            }
        }
        System.out.println("  ----------------------------------------");
    }

    public void contarPorProfessor() {
        List<Document> pipeline = Arrays.asList(
            new Document("$group", new Document("_id", "$professorResponsavel")
                .append("projetos", new Document("$sum", 1))),
            new Document("$sort", new Document("projetos", -1))
        );

        System.out.println("\n[MongoDB] Projetos por professor:");
        System.out.println("  ----------------------------------------");
        try (MongoCursor<Document> cursor = getColecao().aggregate(pipeline).iterator()) {
            boolean encontrou = false;
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.printf("  Professor: %-20s | Projetos: %d%n",
                    doc.getString("_id"), doc.getInteger("projetos"));
                encontrou = true;
            }
            if (!encontrou) {
                System.out.println("  Nenhum dado encontrado.");
            }
        }
        System.out.println("  ----------------------------------------");
    }

    private List<Projeto> executarBusca(Bson filtro, Bson ordenacao) {
        List<Projeto> lista = new ArrayList<>();
        var query = (filtro != null) ? getColecao().find(filtro) : getColecao().find();
        if (ordenacao != null) {
            query = query.sort(ordenacao);
        }
        try (MongoCursor<Document> cursor = query.iterator()) {
            while (cursor.hasNext()) {
                lista.add(documentParaProjeto(cursor.next()));
            }
        }
        return lista;
    }

    private Document projetoParaDocument(Projeto p) {
        return new Document()
            .append("nome", p.getNome())
            .append("professorResponsavel", p.getProfessorResponsavel())
            .append("tecnologias", p.getTecnologias())
            .append("descricao", p.getDescricao())
            .append("dataCriacao", p.getDataCriacao().toString())
            .append("status", p.getStatus());
    }

    private Projeto documentParaProjeto(Document doc) {
        Projeto p = new Projeto();
        p.setId(doc.getObjectId("_id").toHexString());
        p.setNome(doc.getString("nome"));
        p.setProfessorResponsavel(doc.getString("professorResponsavel"));
        p.setTecnologias(doc.getList("tecnologias", String.class));
        p.setDescricao(doc.getString("descricao"));
        p.setDataCriacao(LocalDate.parse(doc.getString("dataCriacao")));
        p.setStatus(doc.getString("status"));
        return p;
    }

    public long contarTotal() {
        return getColecao().countDocuments();
    }
}
