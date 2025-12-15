package redeMetro;

import java.util.*;

public class GrafoPonderado {

    static class Aresta {
        int u, v, peso;
        boolean usada;

        Aresta(int u, int v, int peso) {
            this.u = u;
            this.v = v;
            this.peso = peso;
            this.usada = false;
        }

        int outro(int x) {
            return (x == u) ? v : u;
        }
    }

    private final boolean direcionado;
    private final Map<String, Integer> idPorNome = new HashMap<>();
    private final List<String> nomePorId = new ArrayList<>();
    private final List<List<Aresta>> adj = new ArrayList<>();

    public GrafoPonderado(boolean direcionado) {
        this.direcionado = direcionado;
    }

    public boolean isDirecionado() {
        return direcionado;
    }

    public int qtdVertices() {
        return nomePorId.size();
    }

    public String nome(int id) {
        return nomePorId.get(id);
    }

    public Integer id(String nome) {
        return idPorNome.get(nome);
    }

    public int adicionarVertice(String nome) {
        nome = nome.trim();
        if (nome.isEmpty()) throw new IllegalArgumentException("Nome vazio");

        Integer existe = idPorNome.get(nome);
        if (existe != null) return existe;

        int novo = nomePorId.size();
        idPorNome.put(nome, novo);
        nomePorId.add(nome);
        adj.add(new ArrayList<>());
        return novo;
    }

    public void adicionarAresta(String a, String b, int peso) {
        int u = adicionarVertice(a);
        int v = adicionarVertice(b);
        adicionarAresta(u, v, peso);
    }

    public void adicionarAresta(int u, int v, int peso) {
        if (peso <= 0) throw new IllegalArgumentException("Peso deve ser > 0");
        validar(u); validar(v);

        if (direcionado) {
            // direcionado: cria uma aresta só (u->v)
            Aresta e = new Aresta(u, v, peso);
            adj.get(u).add(e);
        } else {
            // não-direcionado: mesma aresta aparece nos dois lados (compartilhando "usada")
            Aresta e = new Aresta(u, v, peso);
            adj.get(u).add(e);
            adj.get(v).add(e);
        }
    }

    public List<Aresta> vizinhos(int u) {
        validar(u);
        return adj.get(u);
    }

    public int grau(int u) {
        return vizinhos(u).size();
    }

    public boolean temAresta(int u, int v) {
        for (Aresta e : vizinhos(u)) {
            if (e.outro(u) == v) return true;
        }
        return false;
    }

    public int pesoAresta(int u, int v) {
        for (Aresta e : vizinhos(u)) {
            if (e.outro(u) == v) return e.peso;
        }
        throw new IllegalArgumentException("Não existe aresta entre " + u + " e " + v);
    }

    public int qtdArestasNaoDirecionado() {
        if (direcionado) throw new UnsupportedOperationException("Use outro contador no dirigido");
        // cada aresta aparece duas vezes (u e v), então soma graus / 2
        int soma = 0;
        for (int i = 0; i < qtdVertices(); i++) soma += grau(i);
        return soma / 2;
    }

    public void resetarArestasUsadas() {
        // suficiente pro não-direcionado: como é o mesmo objeto, reset uma vez já serve
        for (int i = 0; i < qtdVertices(); i++) {
            for (Aresta e : vizinhos(i)) {
                e.usada = false;
            }
        }
    }

    private void validar(int u) {
        if (u < 0 || u >= qtdVertices()) throw new IllegalArgumentException("Vértice inválido: " + u);
    }
}
