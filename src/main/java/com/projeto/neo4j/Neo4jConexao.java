package com.projeto.neo4j;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;

public class Neo4jConexao {

    private static final String URI = "bolt://localhost:7687";
    private static final String USUARIO = "neo4j";
    private static final String SENHA = "senha1234";

    private static Driver driver;

    private Neo4jConexao() {}

    public static Driver getDriver() {
        if (driver == null) {
            driver = GraphDatabase.driver(URI, AuthTokens.basic(USUARIO, SENHA));
        }
        return driver;
    }

    public static void fechar() {
        if (driver != null) {
            driver.close();
            driver = null;
        }
    }
}
