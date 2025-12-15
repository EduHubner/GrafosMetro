package redeMetro;

import java.util.*;

public class AlgoritmosGrafos {

    // EULERIANO

    public enum TipoEuleriano {
        NAO_EULERIANO,
        CAMINHO_EULERIANO,
        CICLO_EULERIANO
    }

    // Diz se o grafo tem ciclo euleriano, caminho euleriano ou nenhum dos dois
    public static TipoEuleriano tipoEuleriano(GrafoPonderado g) {
        if (g.isDirecionado())
            throw new UnsupportedOperationException("Euler aqui só no não-direcionado");

        // Regra 1: o grafo precisa ser conexo (ignorando vértices isolados)
        if (!conexoIgnorandoIsolados(g))
            return TipoEuleriano.NAO_EULERIANO;

        // Regra 2: conta quantos vértices têm grau ímpar
        int impares = 0;
        for (int i = 0; i < g.qtdVertices(); i++) {
            if (g.grau(i) % 2 != 0) impares++;
        }

        // 0 ímpares => ciclo euleriano
        if (impares == 0) return TipoEuleriano.CICLO_EULERIANO;

        // 2 ímpares => caminho euleriano (aberto)
        if (impares == 2) return TipoEuleriano.CAMINHO_EULERIANO;

        // qualquer outro valor => não existe trilha euleriana
        return TipoEuleriano.NAO_EULERIANO;
    }

    // Gera uma trilha/ciclo euleriano (se existir). Se não existir, retorna vazio.
    public static List<Integer> trilhaEuleriana(GrafoPonderado g) {
        TipoEuleriano t = tipoEuleriano(g);
        if (t == TipoEuleriano.NAO_EULERIANO) return List.of();

        // Se for CAMINHO, começa em um vértice ímpar. Se for CICLO, começa em qualquer com grau>0
        int inicio = escolherInicioEuler(g, t);
        if (inicio == -1) return List.of(); // grafo sem arestas

        // reseta as arestas usadas (pra poder construir a trilha)
        g.resetarArestasUsadas();

        // Algoritmo de Hierholzer (monta a trilha usando pilha)
        Deque<Integer> pilha = new ArrayDeque<>();
        List<Integer> saida = new ArrayList<>();
        pilha.push(inicio);

        while (!pilha.isEmpty()) {
            int u = pilha.peek();

            // tenta achar uma aresta que ainda não foi usada a partir de u
            GrafoPonderado.Aresta proxima = acharArestaNaoUsada(g, u);

            if (proxima != null) {
                // marca como usada e anda para o próximo vértice
                proxima.usada = true;
                int v = proxima.outro(u);
                pilha.push(v);
            } else {
                // se não tem mais arestas saindo, fecha essa parte da trilha
                saida.add(pilha.pop());
            }
        }

        // a construção sai “ao contrário”, então inverte
        Collections.reverse(saida);

        // validação simples: numa trilha euleriana, tamanho do caminho = arestas + 1
        int e = g.qtdArestasNaoDirecionado();
        if (!saida.isEmpty() && saida.size() == e + 1) return saida;

        return List.of();
    }

    // Acha uma aresta ainda disponível (não usada) a partir do vértice u
    private static GrafoPonderado.Aresta acharArestaNaoUsada(GrafoPonderado g, int u) {
        for (GrafoPonderado.Aresta e : g.vizinhos(u)) {
            if (!e.usada) return e;
        }
        return null;
    }

    private static int escolherInicioEuler(GrafoPonderado g, TipoEuleriano t) {
        if (t == TipoEuleriano.CAMINHO_EULERIANO) {
            for (int i = 0; i < g.qtdVertices(); i++) {
                if (g.grau(i) % 2 != 0) return i;
            }
        }
        for (int i = 0; i < g.qtdVertices(); i++) {
            if (g.grau(i) > 0) return i;
        }
        return -1;
    }

    // BFS para verificar conectividade, ignorando vértices com grau 0
    private static boolean conexoIgnorandoIsolados(GrafoPonderado g) {
        int n = g.qtdVertices();
        int inicio = -1;

        for (int i = 0; i < n; i++) {
            if (g.grau(i) > 0) { inicio = i; break; }
        }
        if (inicio == -1) return true; // sem arestas => “trivial”

        boolean[] vis = new boolean[n];
        ArrayDeque<Integer> fila = new ArrayDeque<>();
        vis[inicio] = true;
        fila.add(inicio);

        while (!fila.isEmpty()) {
            int u = fila.poll();
            for (GrafoPonderado.Aresta e : g.vizinhos(u)) {
                int v = e.outro(u);
                if (!vis[v]) {
                    vis[v] = true;
                    fila.add(v);
                }
            }
        }

        for (int i = 0; i < n; i++) {
            if (g.grau(i) > 0 && !vis[i]) return false;
        }
        return true;
    }


    // DIJKSTRA


    public static class ResultadoDijkstra {
        public final int custo;
        public final List<Integer> caminho;

        public ResultadoDijkstra(int custo, List<Integer> caminho) {
            this.custo = custo;
            this.caminho = caminho;
        }
    }

    // Encontra o caminho de menor custo entre origem e destino (peso = minutos)
    public static ResultadoDijkstra dijkstra(GrafoPonderado g, int origem, int destino) {
        int n = g.qtdVertices();

        int[] dist = new int[n];     // menor custo encontrado até cada vértice
        int[] prev = new int[n];     // para reconstruir o caminho depois
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);

        dist[origem] = 0;

        // Fila de prioridade sempre pega o vértice com menor dist conhecido
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{origem, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int u = cur[0];
            int d = cur[1];

            // ignora entradas antigas da fila
            if (d != dist[u]) continue;

            // se já chegou no destino, pode parar
            if (u == destino) break;

            // relaxa as arestas: tenta melhorar a distância de cada vizinho
            for (GrafoPonderado.Aresta e : g.vizinhos(u)) {
                int v = e.outro(u);
                int nd = dist[u] + e.peso;

                if (dist[u] != Integer.MAX_VALUE && nd < dist[v]) {
                    dist[v] = nd;
                    prev[v] = u;
                    pq.add(new int[]{v, nd});
                }
            }
        }

        // se não chegou, não existe caminho
        if (dist[destino] == Integer.MAX_VALUE) {
            return new ResultadoDijkstra(Integer.MAX_VALUE, List.of());
        }

        // reconstrói o caminho andando de destino até origem usando prev[]
        List<Integer> path = new ArrayList<>();
        for (int at = destino; at != -1; at = prev[at]) path.add(at);
        Collections.reverse(path);

        return new ResultadoDijkstra(dist[destino], path);
    }


    // HAMILTON


    // Tenta achar caminho hamiltoniano: visita todos os vértices 1 vez
    public static List<Integer> caminhoHamiltoniano(GrafoPonderado g, int inicio) {
        int n = g.qtdVertices();
        boolean[] usado = new boolean[n];
        List<Integer> path = new ArrayList<>();

        usado[inicio] = true;
        path.add(inicio);

        if (hamPath(g, inicio, usado, path, n)) return path;
        return List.of();
    }

    // Tenta achar ciclo hamiltoniano: visita todos e volta ao início
    public static List<Integer> cicloHamiltoniano(GrafoPonderado g, int inicio) {
        int n = g.qtdVertices();
        boolean[] usado = new boolean[n];
        List<Integer> path = new ArrayList<>();

        usado[inicio] = true;
        path.add(inicio);

        if (hamCiclo(g, inicio, inicio, usado, path, n)) return path;
        return List.of();
    }

    // Backtracking: tenta adicionar um próximo vértice não visitado
    private static boolean hamPath(GrafoPonderado g, int atual, boolean[] usado, List<Integer> path, int n) {
        if (path.size() == n) return true; // já visitou todos

        for (int prox : vizinhosNaoUsadosOrdenados(g, atual, usado)) {
            usado[prox] = true;
            path.add(prox);

            if (hamPath(g, prox, usado, path, n)) return true;

            // volta atrás (backtracking)
            path.remove(path.size() - 1);
            usado[prox] = false;
        }
        return false;
    }

    // Igual ao anterior, mas no final exige aresta do último para o início
    private static boolean hamCiclo(GrafoPonderado g, int inicio, int atual, boolean[] usado, List<Integer> path, int n) {
        if (path.size() == n) {
            return g.temAresta(atual, inicio);
        }

        for (int prox : vizinhosNaoUsadosOrdenados(g, atual, usado)) {
            usado[prox] = true;
            path.add(prox);

            if (hamCiclo(g, inicio, prox, usado, path, n)) return true;

            path.remove(path.size() - 1);
            usado[prox] = false;
        }
        return false;
    }

    // Heurística simples: tenta primeiro vizinhos com menor grau (reduz tentativas)
    private static List<Integer> vizinhosNaoUsadosOrdenados(GrafoPonderado g, int u, boolean[] usado) {
        List<Integer> cand = new ArrayList<>();
        for (GrafoPonderado.Aresta e : g.vizinhos(u)) {
            int v = e.outro(u);
            if (!usado[v]) cand.add(v);
        }
        cand.sort(Comparator.comparingInt(g::grau));
        return cand;
    }
}
