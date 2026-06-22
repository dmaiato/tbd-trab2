package com.projeto.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConexao {

    private static final String URI = "mongodb://localhost:27017";
    private static final String BANCO = "projetos_academicos";

    private static MongoClient client;
    private static MongoDatabase database;

    private MongoConexao() {}

    public static MongoDatabase getDatabase() {
        if (client == null) {
            client = MongoClients.create(URI);
            database = client.getDatabase(BANCO);
        }
        return database;
    }

    public static void fechar() {
        if (client != null) {
            client.close();
            client = null;
            database = null;
        }
    }
}
