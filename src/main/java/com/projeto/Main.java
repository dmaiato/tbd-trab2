package com.projeto;

import com.projeto.menu.MenuPrincipal;
import com.projeto.mongo.MongoConexao;
import com.projeto.neo4j.Neo4jConexao;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("      Sistema de Gerenciamento de Projetos Academicos       ");
        System.out.println("============================================================");
        System.out.println("Conectando aos bancos de dados...");

        try {
            MongoConexao.getDatabase();
            System.out.println("[OK] MongoDB conectado.");
        } catch (Exception e) {
            System.err.println("[ERRO] Nao foi possivel conectar ao MongoDB: " + e.getMessage());
            System.err.println("       Verifique se o container esta em execucao.");
            System.exit(1);
        }

        try {
            Neo4jConexao.getDriver().verifyConnectivity();
            System.out.println("[OK] Neo4j conectado.");
        } catch (Exception e) {
            System.err.println("[ERRO] Nao foi possivel conectar ao Neo4j: " + e.getMessage());
            System.err.println("       Verifique se o container esta em execucao.");
            System.exit(1);
        }

        Scanner scanner = new Scanner(System.in);
        MenuPrincipal menu = new MenuPrincipal(scanner);

        try {
            menu.iniciar();
        } finally {
            scanner.close();
            MongoConexao.fechar();
            Neo4jConexao.fechar();
            System.out.println("Conexoes encerradas.");
        }
    }
}
