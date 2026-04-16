package rincon.post1.u5;

import org.junit.jupiter.api.Test;
import rincon.post1.u5.grafos.MST;
import rincon.post1.u5.grafos.SCC;
import rincon.post1.u5.grafos.TopSort;
import rincon.post1.u5.grafos.WeightedDiGraph;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GraphAlgorithmsTest {

    // ✓ Kruskal y Prim retornan el mismo costo total
    @Test
    void kruskalAndPrimSameCost() {
        // Grafo no dirigido: 0-1(1), 0-2(3), 1-2(2), 1-3(4), 2-3(5)  → MST = 1+2+4 = 7
        int[][] edges = {{0,1,1},{0,2,3},{1,2,2},{1,3,4},{2,3,5},
                         {1,0,1},{2,0,3},{2,1,2},{3,1,4},{3,2,5}};
        int V = 4;

        int kruskalCost = MST.kruskal(new int[][]{{0,1,1},{0,2,3},{1,2,2},{1,3,4},{2,3,5}}, V);

        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        adj.get(0).add(new int[]{1,1}); adj.get(1).add(new int[]{0,1});
        adj.get(0).add(new int[]{2,3}); adj.get(2).add(new int[]{0,3});
        adj.get(1).add(new int[]{2,2}); adj.get(2).add(new int[]{1,2});
        adj.get(1).add(new int[]{3,4}); adj.get(3).add(new int[]{1,4});
        adj.get(2).add(new int[]{3,5}); adj.get(3).add(new int[]{2,5});

        int primCost = MST.prim(adj, V);

        assertEquals(kruskalCost, primCost);
    }

    // ✓ Kahn retorna orden válido en DAG de 6 nodos
    @Test
    void kahnValidOrderOnDAG() {
        // 0->1, 0->2, 1->3, 2->3, 3->4, 4->5
        int V = 6;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        adj.get(0).add(1); adj.get(0).add(2);
        adj.get(1).add(3); adj.get(2).add(3);
        adj.get(3).add(4); adj.get(4).add(5);

        List<Integer> order = TopSort.kahn(adj, V);
        assertEquals(V, order.size());

        int[] pos = new int[V];
        for (int i = 0; i < V; i++) pos[order.get(i)] = i;

        // Verificar que para toda arista u->v, pos[u] < pos[v]
        assertTrue(pos[0] < pos[1]);
        assertTrue(pos[0] < pos[2]);
        assertTrue(pos[1] < pos[3]);
        assertTrue(pos[2] < pos[3]);
        assertTrue(pos[3] < pos[4]);
        assertTrue(pos[4] < pos[5]);
    }

    // ✓ Kahn lanza excepción con grafo cíclico
    @Test
    void kahnThrowsOnCycle() {
        // 0->1->2->0
        int V = 3;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        adj.get(0).add(1); adj.get(1).add(2); adj.get(2).add(0);

        assertThrows(IllegalArgumentException.class, () -> TopSort.kahn(adj, V));
    }

    // ✓ Kosaraju identifica 3 SCCs en dígrafo de 5 nodos
    @Test
    void kosarajuFindsThreeSCCs() {
        // Ciclo 1: 0->1->2->0, Ciclo 2: 3->4->3, Nodo aislado: ninguno extra
        // Usamos 5 nodos: SCC1={0,1,2}, SCC2={3,4}, SCC3={} — pero necesitamos 3 SCCs
        // Grafo: 0->1->2->0 (ciclo), 3->4->3 (ciclo), 2->3 (conexión entre SCCs)
        // SCCs: {0,1,2}, {3,4}  => solo 2 SCCs con nodos conectados
        // Para 3 SCCs: añadimos nodo 5 sin aristas de retorno => SCC3={5}
        WeightedDiGraph g = new WeightedDiGraph(6);
        // Ciclo 1
        g.addEdge(0, 1, 1); g.addEdge(1, 2, 1); g.addEdge(2, 0, 1);
        // Ciclo 2
        g.addEdge(3, 4, 1); g.addEdge(4, 3, 1);
        // Nodo 5 aislado (sin aristas)
        // Conexión entre SCCs
        g.addEdge(2, 3, 1); g.addEdge(4, 5, 1);

        List<List<Integer>> sccs = SCC.kosaraju(g);
        assertEquals(3, sccs.size());
    }
}