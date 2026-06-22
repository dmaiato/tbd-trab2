package com.projeto.menu;

import com.projeto.model.Projeto;
import com.projeto.mongo.ProjetoRepository;
import com.projeto.neo4j.GrafoService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MenuPrincipal {

    private final Scanner scanner;
    private final ProjetoRepository repository;
    private final GrafoService grafoService;

    public MenuPrincipal(Scanner scanner) {
        this.scanner = scanner;
        this.repository = new ProjetoRepository();
        this.grafoService = new GrafoService();
    }

    public void iniciar() {
        int opcao = -1;
        while (opcao != 0) {
            exibirMenuPrincipal();
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> menuMongoCrud();
                case 2 -> menuMongoConsultas();
                case 3 -> menuNeo4jGrafo();
                case 4 -> menuNeo4jConsultas();
                case 5 -> menuIntegracao();
                case 0 -> System.out.println("\nEncerrando o sistema. Ate logo!\n");
                default -> System.out.println("\nOpcao invalida. Tente novamente.");
            }
        }
    }


    private void exibirMenuPrincipal() {
        System.out.println();
        System.out.println("--- GERENCIAMENTO DE PROJETOS ACADEMICOS ---");
        System.out.println("1. MongoDB  - CRUD de Projetos");
        System.out.println("2. MongoDB  - Consultas e Agregacoes");
        System.out.println("3. Neo4j    - Gerenciar Grafo");
        System.out.println("4. Neo4j    - Consultas Cypher");
        System.out.println("5. Integracao MongoDB + Neo4j");
        System.out.println("0. Sair");
        System.out.println();
        System.out.print("Opcao: ");
    }

    private void menuMongoCrud() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- MongoDB: CRUD de Projetos ---");
            System.out.println("  1. Inserir novo projeto");
            System.out.println("  2. Listar todos os projetos");
            System.out.println("  3. Atualizar projeto");
            System.out.println("  4. Remover projeto");
            System.out.println("  0. Voltar");
            System.out.print("Opcao: ");
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> inserirProjeto();
                case 2 -> listarProjetos();
                case 3 -> atualizarProjeto();
                case 4 -> removerProjeto();
                case 0 -> {}
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void inserirProjeto() {
        System.out.println("\n-- Inserir Projeto --");
        System.out.print("Nome do projeto: ");
        String nome = scanner.nextLine().trim();

        System.out.print("Professor responsavel: ");
        String professor = scanner.nextLine().trim();

        System.out.print("Tecnologias utilizadas (separadas por virgula): ");
        String techInput = scanner.nextLine().trim();
        List<String> tecnologias = Arrays.stream(techInput.split(","))
            .map(String::trim)
            .collect(Collectors.toList());

        System.out.print("Descricao: ");
        String descricao = scanner.nextLine().trim();

        System.out.print("Status (Em andamento / Concluido / Pausado): ");
        String status = scanner.nextLine().trim();

        Projeto projeto = new Projeto(nome, professor, tecnologias, descricao, LocalDate.now(), status);
        repository.inserir(projeto);
    }

    private void listarProjetos() {
        List<Projeto> projetos = repository.listarTodos();
        if (projetos.isEmpty()) {
            System.out.println("\nNenhum projeto cadastrado.");
            return;
        }
        System.out.println("\n-- Lista de Projetos --");
        for (Projeto p : projetos) {
            System.out.println("\n" + p);
            System.out.println("  ----------------------------------------");
        }
        System.out.printf("Total: %d projeto(s)%n", projetos.size());
    }

    private void atualizarProjeto() {
        System.out.println("\n-- Atualizar Projeto --");
        System.out.print("ID do projeto: ");
        String id = scanner.nextLine().trim();

        System.out.println("O que deseja atualizar?");
        System.out.println("  1. Nome");
        System.out.println("  2. Professor responsavel");
        System.out.println("  3. Status");
        System.out.println("  4. Descricao");
        System.out.println("  5. Tecnologias");
        System.out.print("Opcao: ");
        int campo = lerInteiro();

        boolean ok = false;
        switch (campo) {
            case 1 -> {
                System.out.print("Novo nome: ");
                ok = repository.atualizar(id, "nome", scanner.nextLine().trim());
            }
            case 2 -> {
                System.out.print("Novo professor: ");
                ok = repository.atualizar(id, "professorResponsavel", scanner.nextLine().trim());
            }
            case 3 -> {
                System.out.print("Novo status: ");
                ok = repository.atualizar(id, "status", scanner.nextLine().trim());
            }
            case 4 -> {
                System.out.print("Nova descricao: ");
                ok = repository.atualizar(id, "descricao", scanner.nextLine().trim());
            }
            case 5 -> {
                System.out.print("Novas tecnologias (separadas por virgula): ");
                List<String> techs = Arrays.stream(scanner.nextLine().split(","))
                    .map(String::trim).collect(Collectors.toList());
                ok = repository.atualizarTecnologias(id, techs);
            }
            default -> System.out.println("Opcao invalida.");
        }
        System.out.println(ok ? "[MongoDB] Projeto atualizado com sucesso." : "[MongoDB] Nenhum projeto encontrado com esse ID.");
    }

    private void removerProjeto() {
        System.out.println("\n-- Remover Projeto --");
        System.out.print("ID do projeto a remover: ");
        String id = scanner.nextLine().trim();
        boolean ok = repository.remover(id);
        System.out.println(ok ? "[MongoDB] Projeto removido." : "[MongoDB] Nenhum projeto encontrado com esse ID.");
    }

    private void menuMongoConsultas() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- MongoDB: Consultas ---");
            System.out.println("  1. Buscar por professor");
            System.out.println("  2. Buscar por status");
            System.out.println("  3. Buscar por tecnologia");
            System.out.println("  4. Listar ordenado por nome");
            System.out.println("  5. Listar ordenado por data (mais recentes)");
            System.out.println("  6. Contagem por status (agregacao)");
            System.out.println("  7. Contagem por professor (agregacao)");
            System.out.println("  0. Voltar");
            System.out.print("Opcao: ");
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> {
                    System.out.print("Nome do professor: ");
                    exibirLista(repository.buscarPorProfessor(scanner.nextLine().trim()));
                }
                case 2 -> {
                    System.out.print("Status (Em andamento / Concluido / Pausado): ");
                    exibirLista(repository.buscarPorStatus(scanner.nextLine().trim()));
                }
                case 3 -> {
                    System.out.print("Tecnologia: ");
                    exibirLista(repository.buscarPorTecnologia(scanner.nextLine().trim()));
                }
                case 4 -> exibirLista(repository.listarOrdenadosPorNome());
                case 5 -> exibirLista(repository.listarOrdenadosPorData());
                case 6 -> repository.contarPorStatus();
                case 7 -> repository.contarPorProfessor();
                case 0 -> {}
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void exibirLista(List<Projeto> projetos) {
        if (projetos.isEmpty()) {
            System.out.println("\nNenhum resultado encontrado.");
            return;
        }
        System.out.println("\nResultados encontrados: " + projetos.size());
        for (Projeto p : projetos) {
            System.out.println("\n" + p);
            System.out.println("  ----------------------------------------");
        }
    }

    private void menuNeo4jGrafo() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- Neo4j: Gerenciar Grafo ---");
            System.out.println("  1. Criar no Professor");
            System.out.println("  2. Criar no Projeto");
            System.out.println("  3. Criar relacionamento RESPONSAVEL_POR");
            System.out.println("  4. Criar relacionamento PARTICIPA_DE");
            System.out.println("  5. Consulta simples do grafo");
            System.out.println("  0. Voltar");
            System.out.print("Opcao: ");
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> {
                    System.out.print("Nome do professor: ");
                    grafoService.criarNoProfessor(scanner.nextLine().trim());
                }
                case 2 -> {
                    System.out.print("ID do projeto (MongoDB): ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Nome do projeto: ");
                    String nome = scanner.nextLine().trim();
                    System.out.print("Status: ");
                    String status = scanner.nextLine().trim();
                    grafoService.criarNoProjeto(id, nome, status);
                }
                case 3 -> {
                    System.out.print("Nome do professor: ");
                    String prof = scanner.nextLine().trim();
                    System.out.print("ID do projeto (mongoId): ");
                    String id = scanner.nextLine().trim();
                    grafoService.criarRelacionamentoResponsavel(prof, id);
                }
                case 4 -> {
                    System.out.print("Nome do professor participante: ");
                    String prof = scanner.nextLine().trim();
                    System.out.print("ID do projeto (mongoId): ");
                    String id = scanner.nextLine().trim();
                    grafoService.criarRelacionamentoParticipacao(prof, id);
                }
                case 5 -> grafoService.consultarGrafoSimples();
                case 0 -> {}
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void menuNeo4jConsultas() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- Neo4j: Consultas Cypher ---");
            System.out.println("  1. Conexoes entre professores e projetos");
            System.out.println("  2. Quantidade de participacoes por professor");
            System.out.println("  3. Exibir todos os relacionamentos");
            System.out.println("  4. Professores com mais de um projeto");
            System.out.println("  0. Voltar");
            System.out.print("Opcao: ");
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> grafoService.conexoesProfessorProjeto();
                case 2 -> grafoService.quantidadeParticipacoesPorProfessor();
                case 3 -> grafoService.exibirTodosRelacionamentos();
                case 4 -> grafoService.professoresComMaisDeUmProjeto();
                case 0 -> {}
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void menuIntegracao() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- Integracao MongoDB + Neo4j ---");
            System.out.println("  1. Sincronizar projetos do MongoDB para o Neo4j");
            System.out.println("  2. Exibir resumo final");
            System.out.println("  0. Voltar");
            System.out.print("Opcao: ");
            opcao = lerInteiro();
            switch (opcao) {
                case 1 -> {
                    List<Projeto> projetos = repository.listarTodos();
                    if (projetos.isEmpty()) {
                        System.out.println("Nenhum projeto no MongoDB para sincronizar.");
                    } else {
                        grafoService.sincronizarDoMongo(projetos);
                    }
                }
                case 2 -> grafoService.exibirResumoFinal();
                case 0 -> {}
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private int lerInteiro() {
        try {
            String linha = scanner.nextLine().trim();
            return Integer.parseInt(linha);
        } catch (NumberFormatException e) {
            return -99;
        }
    }
}
