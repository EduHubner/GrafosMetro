package redeMetro;

import java.util.*;

public class MainGrafos {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GrafoPonderado g = new GrafoPonderado(false); // metrô geralmente não-direcionado

        while (true) {
            System.out.println("\n=== TRABALHO DE GRAFOS (METRÔ FICTÍCIO) ===");
            System.out.println("1) Adicionar estação (vértice)");
            System.out.println("2) Adicionar conexão (aresta com peso)");
            System.out.println("3) Mostrar lista de estações");
            System.out.println("4) Euler: verificar e gerar trilha/ciclo");
            System.out.println("5) Dijkstra: menor rota entre duas estações");
            System.out.println("6) Hamilton: tentar caminho e ciclo a partir de uma estação");
            System.out.println("7) Carregar exemplo pronto (15 estações misturado)");
            System.out.println("0) Sair");
            System.out.print("Opção: ");

            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1" -> {
                        System.out.print("Nome da estação: ");
                        String nome = sc.nextLine().trim();
                        int id = g.adicionarVertice(nome);
                        System.out.println("OK: " + nome + " (id=" + id + ")");
                    }
                    case "2" -> {
                        System.out.print("Estação A: ");
                        String a = sc.nextLine().trim();
                        System.out.print("Estação B: ");
                        String b = sc.nextLine().trim();
                        System.out.print("Peso (minutos): ");
                        int w = Integer.parseInt(sc.nextLine().trim());
                        g.adicionarAresta(a, b, w);
                        System.out.println("OK: aresta adicionada.");
                    }
                    case "3" -> {
                        System.out.println("Estações cadastradas:");
                        for (int i = 0; i < g.qtdVertices(); i++) {
                            System.out.println("[" + i + "] " + g.nome(i) + " (grau=" + g.grau(i) + ")");
                        }
                    }
                    case "4" -> {
                        System.out.println("=== EULER ===");
                        var tipo = AlgoritmosGrafos.tipoEuleriano(g);
                        System.out.println("Tipo: " + tipo);

                        var trilha = AlgoritmosGrafos.trilhaEuleriana(g);
                        System.out.print("Trilha/Ciclo: ");
                        imprimir(g, trilha);
                    }
                    case "5" -> {
                        System.out.println("=== DIJKSTRA ===");
                        int o = pedirId(sc, g, "Origem (nome): ");
                        int d = pedirId(sc, g, "Destino (nome): ");

                        var r = AlgoritmosGrafos.dijkstra(g, o, d);
                        if (r.custo == Integer.MAX_VALUE) {
                            System.out.println("Não existe caminho entre as estações.");
                        } else {
                            System.out.println("Custo mínimo: " + r.custo);
                            System.out.print("Caminho: ");
                            imprimir(g, r.caminho);
                        }
                    }
                    case "6" -> {
                        System.out.println("=== HAMILTON ===");
                        int inicio = pedirId(sc, g, "Estação inicial (nome): ");

                        var cam = AlgoritmosGrafos.caminhoHamiltoniano(g, inicio);
                        System.out.println("Caminho Hamiltoniano encontrado? " + (!cam.isEmpty()));
                        System.out.print("Caminho: ");
                        imprimir(g, cam);

                        var ciclo = AlgoritmosGrafos.cicloHamiltoniano(g, inicio);
                        System.out.println("Ciclo Hamiltoniano encontrado? " + (!ciclo.isEmpty()));
                        System.out.print("Ciclo: ");
                        if (!ciclo.isEmpty()) {
                            List<Integer> fechado = new ArrayList<>(ciclo);
                            fechado.add(inicio);
                            imprimir(g, fechado);
                        } else {
                            System.out.println("(vazio)");
                        }
                    }
                    case "7" -> {
                        carregarExemploMisturado(g);
                        System.out.println("Exemplo carregado.");
                    }
                    case "0" -> {
                        System.out.println("Saindo.");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static int pedirId(Scanner sc, GrafoPonderado g, String msg) {
        System.out.print(msg);
        String nome = sc.nextLine().trim();
        Integer id = g.id(nome);
        if (id == null) throw new IllegalArgumentException("Estação não cadastrada: " + nome);
        return id;
    }

    private static void imprimir(GrafoPonderado g, List<Integer> path) {
        if (path == null || path.isEmpty()) {
            System.out.println("(vazio)");
            return;
        }
        for (int i = 0; i < path.size(); i++) {
            System.out.print(g.nome(path.get(i)));
            if (i < path.size() - 1) System.out.print(" -> ");
        }
        System.out.println();
    }

    // grafo exemplo
    private static void carregarExemploMisturado(GrafoPonderado g) {
        g.adicionarAresta("Terminal Norte", "Terminal Sul", 4);
        g.adicionarAresta("Terminal Sul", "Vila Nova", 3);
        g.adicionarAresta("Vila Nova", "Central", 2);

        g.adicionarAresta("Central", "Museu", 3);
        g.adicionarAresta("Central", "Mercado", 2);
        g.adicionarAresta("Central", "Hospital", 4);
        g.adicionarAresta("Central", "Parque", 3);
        g.adicionarAresta("Central", "Porto", 5);

        g.adicionarAresta("Museu", "Parque", 2);
        g.adicionarAresta("Museu", "Jardim", 3);
        g.adicionarAresta("Museu", "Mercado", 4);

        g.adicionarAresta("Parque", "Jardim", 2);
        g.adicionarAresta("Parque", "Mercado", 3);
        g.adicionarAresta("Parque", "Universidade", 4);
        g.adicionarAresta("Parque", "Estádio", 3);

        g.adicionarAresta("Jardim", "Universidade", 2);
        g.adicionarAresta("Jardim", "Mercado", 3);

        g.adicionarAresta("Mercado", "Porto", 4);
        g.adicionarAresta("Mercado", "Hospital", 3);

        g.adicionarAresta("Porto", "Industrial", 3);
        g.adicionarAresta("Porto", "Estádio", 2);

        g.adicionarAresta("Industrial", "Universidade", 4);

        g.adicionarAresta("Estádio", "Universidade", 2);
        g.adicionarAresta("Universidade", "Hospital", 3);
        g.adicionarAresta("Universidade", "Lago", 5);

        g.adicionarAresta("Hospital", "Lago", 2);
        g.adicionarAresta("Lago", "Aeroporto", 4);
        g.adicionarAresta("Estádio", "Aeroporto", 6);
    }
}
