import java.util.*;
import java.io.*;

/**
 * UFPB - Centro de Informática
 * Disciplina: Estrutura de Dados e Complexidade de Algoritmos
 *
 * Implementação dos algoritmos:
 *   - Kruskal  
 *   - Prim
 *   - Dijkstra
 *
 * Formato do arquivo de entrada:
 *   n
 *   w_ij  (triângulo superior da Matriz de Adjacência)
 *
 * Exemplo (n=4):
 *   4
 *   23 17 19
 *   22 20
 *   25
 */
public class GraphAlgorithms {

    // =========================================================================
    // LEITURA DO GRAFO
    // =========================================================================

    /**
     * Lê o arquivo de entrada e retorna a matriz de adjacência simétrica.
     * Arestas inexistentes ficam com Integer.MAX_VALUE (infinito).
     */
    static int[][] readGraph(String filename) throws IOException {
        Scanner sc = new Scanner(new File(filename));
        int n = sc.nextInt();
        int[][] w = new int[n][n];

        // Inicializa com "infinito" (sem aresta)
        for (int[] row : w) Arrays.fill(row, Integer.MAX_VALUE);
        for (int i = 0; i < n; i++) w[i][i] = 0;

        // Lê o triângulo superior e espelha para o inferior
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                if (sc.hasNextInt()) {
                    int val = sc.nextInt();
                    w[i][j] = val;
                    w[j][i] = val;
                }
            }
        }
        sc.close();
        return w;
    }

    // =========================================================================
    // ALGORITMO DE KRUSKAL
    // =========================================================================

    /** Representa uma aresta do grafo. */
    static class Edge implements Comparable<Edge> {
        int u, v, weight;
        Edge(int u, int v, int weight) {
            this.u = u; this.v = v; this.weight = weight;
        }
        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.weight, other.weight);
        }
    }

    /** Union-Find (Disjoint Set Union) para Kruskal. */
    static class UnionFind {
        int[] parent, rank;

        UnionFind(int n) {
            parent = new int[n];
            rank   = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]); // compressão
            return parent[x];
        }

        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false; // mesmo componente → forma ciclo
            if (rank[ra] < rank[rb]) { int tmp = ra; ra = rb; rb = tmp; }
            parent[rb] = ra;
            if (rank[ra] == rank[rb]) rank[ra]++;
            return true;
        }
    }

    /**
     * Kruskal – Árvore de Espalhamento Mínimo.
     * Complexidade: O(E log E)
     */
    static void kruskal(int[][] w) {
        int n = w.length;
        List<Edge> edges = new ArrayList<>();

        // Coleta todas as arestas (triângulo superior)
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                if (w[i][j] != Integer.MAX_VALUE)
                    edges.add(new Edge(i, j, w[i][j]));

        Collections.sort(edges); // ordena por peso crescente

        UnionFind uf = new UnionFind(n);
        List<Edge> mst = new ArrayList<>();
        int totalWeight = 0;

        for (Edge e : edges) {
            if (uf.union(e.u, e.v)) {   // não forma ciclo → inclui na MST
                mst.add(e);
                totalWeight += e.weight;
                if (mst.size() == n - 1) break; // MST completa
            }
        }

        // Saída
        System.out.println("=== KRUSKAL – Árvore de Espalhamento Mínimo ===");
        for (Edge e : mst)
            System.out.printf("  Aresta (%d, %d)  peso = %d%n", e.u, e.v, e.weight);
        System.out.println("  Custo total = " + totalWeight);
        System.out.println();
    }

    // =========================================================================
    // ALGORITMO DE PRIM
    // =========================================================================

    /**
     * Prim – Árvore de Espalhamento Mínimo.
     * Complexidade: O(V²) com matriz de adjacência
     */
    static void prim(int[][] w) {
        int n = w.length;
        int[] key    = new int[n];   // menor peso de aresta que conecta v à MST
        int[] parent = new int[n];   // predecessor na MST
        boolean[] inMST = new boolean[n];

        Arrays.fill(key, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        key[0] = 0; // vértice inicial

        for (int iter = 0; iter < n; iter++) {
            // Escolhe o vértice fora da MST com menor key (estratégia gulosa)
            int u = -1;
            for (int v = 0; v < n; v++)
                if (!inMST[v] && (u == -1 || key[v] < key[u])) u = v;

            inMST[u] = true;

            // Relaxa os vizinhos de u
            for (int v = 0; v < n; v++) {
                if (!inMST[v] && w[u][v] != Integer.MAX_VALUE && w[u][v] < key[v]) {
                    key[v]    = w[u][v];
                    parent[v] = u;
                }
            }
        }

        // Saída
        int totalWeight = 0;
        System.out.println("=== PRIM – Árvore de Espalhamento Mínimo ===");
        for (int v = 1; v < n; v++) {
            System.out.printf("  Aresta (%d, %d)  peso = %d%n", parent[v], v, key[v]);
            totalWeight += key[v];
        }
        System.out.println("  Custo total = " + totalWeight);
        System.out.println();
    }

    // =========================================================================
    // ALGORITMO DE DIJKSTRA
    // =========================================================================

    /**
     * Dijkstra – Caminho Mínimo de u=0 até v=n-1.
     * Complexidade: O(V²) com matriz de adjacência
     */
    static void dijkstra(int[][] w) {
        int n   = w.length;
        int src = 0;
        int dst = n - 1;

        int[] dist    = new int[n];   // distância mínima de src
        int[] parent  = new int[n];   // predecessor no caminho mínimo
        boolean[] visited = new boolean[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[src] = 0;

        for (int iter = 0; iter < n; iter++) {
            // Vértice não visitado com menor distância (estratégia gulosa)
            int u = -1;
            for (int v = 0; v < n; v++)
                if (!visited[v] && (u == -1 || dist[v] < dist[u])) u = v;

            if (dist[u] == Integer.MAX_VALUE) break; // restante inacessível

            visited[u] = true;

            // Relaxamento das arestas saindo de u
            for (int v = 0; v < n; v++) {
                if (!visited[v] && w[u][v] != Integer.MAX_VALUE) {
                    long novaD = (long) dist[u] + w[u][v];
                    if (novaD < dist[v]) {
                        dist[v]   = (int) novaD;
                        parent[v] = u;
                    }
                }
            }
        }

        // Reconstrói o caminho de src até dst
        System.out.println("=== DIJKSTRA – Caminho Mínimo ===");
        if (dist[dst] == Integer.MAX_VALUE) {
            System.out.printf("  Não existe caminho de %d até %d%n", src, dst);
        } else {
            // Reconstrói o caminho percorrendo os predecessores
            List<Integer> path = new ArrayList<>();
            for (int v = dst; v != -1; v = parent[v]) path.add(v);
            Collections.reverse(path);

            System.out.printf("  Origem = %d  |  Destino = %d%n", src, dst);
            System.out.print("  Caminho: ");
            for (int i = 0; i < path.size(); i++) {
                System.out.print(path.get(i));
                if (i < path.size() - 1) System.out.print(" → ");
            }
            System.out.println();
            System.out.println("  Distância mínima = " + dist[dst]);
        }
        System.out.println();
    }

    // =========================================================================
    // MAIN
    // =========================================================================

    public static void main(String[] args) {
        // Se não for passado arquivo, usa os dados de exemplo do enunciado
        String filename = (args.length > 0) ? args[0] : null;

        int[][] w;

        if (filename != null) {
            try {
                w = readGraph(filename);
            } catch (IOException e) {
                System.err.println("Erro ao ler o arquivo: " + e.getMessage());
                return;
            }
        } else {
            // Exemplo do enunciado:
            //   4
            //   23 17 19
            //   22 20
            //   25
            // Matriz simétrica resultante (INF = sem aresta):
            //       0   1   2   3
            //   0 [ 0  23  17  19 ]
            //   1 [23   0  22  20 ]
            //   2 [17  22   0  25 ]
            //   3 [19  20  25   0 ]
            int INF = Integer.MAX_VALUE;
            w = new int[][]{
                { 0, 23, 17, 19},
                {23,  0, 22, 20},
                {17, 22,  0, 25},
                {19, 20, 25,  0}
            };
            System.out.println("Usando grafo de exemplo do enunciado (n=4):");
            System.out.println();
        }

        kruskal(w);
        prim(w);
        dijkstra(w);
    }
}
