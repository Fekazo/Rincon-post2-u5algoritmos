package rincon.post1.u5;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import rincon.post1.u5.grafos.BellmanFord;
import rincon.post1.u5.grafos.Dijkstra;
import rincon.post1.u5.grafos.WeightedDiGraph;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShortestPathTest {

    // Grafo de 5 vértices: 0->1(2), 0->2(4), 1->2(1), 1->3(7), 2->4(3), 3->4(1)
    // dist desde 0: [0, 2, 3, 9, 6]
    private WeightedDiGraph buildGraph5() {
        WeightedDiGraph g = new WeightedDiGraph(5);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 4);
        g.addEdge(1, 2, 1);
        g.addEdge(1, 3, 7);
        g.addEdge(2, 4, 3);
        g.addEdge(3, 4, 1);
        return g;
    }

    private int[][] buildEdges5() {
        return new int[][]{
            {0, 1, 2}, {0, 2, 4}, {1, 2, 1},
            {1, 3, 7}, {2, 4, 3}, {3, 4, 1}
        };
    }

    // ✓ Dijkstra.run produce dist[] correcto
    @Test
    void dijkstraRunCorrectDistances() {
        int[] dist = Dijkstra.run(buildGraph5(), 0);
        assertArrayEquals(new int[]{0, 2, 3, 9, 6}, dist);
    }

    // ✓ Dijkstra.path retorna lista vacía para vértice no alcanzable
    @Test
    void dijkstraPathEmptyWhenUnreachable() {
        WeightedDiGraph g = new WeightedDiGraph(3);
        g.addEdge(0, 1, 5);
        // vértice 2 no es alcanzable desde 0
        List<Integer> path = Dijkstra.path(g, 0, 2);
        assertTrue(path.isEmpty());
    }

    // ✓ BellmanFord.hasNegCycle = true con ciclo negativo
    @Test
    void bellmanFordDetectsNegativeCycle() {
        // 0->1(1), 1->2(-3), 2->0(1) => ciclo negativo total = -1
        int[][] edges = {{0,1,1},{1,2,-3},{2,0,1}};
        BellmanFord.Result r = BellmanFord.run(edges, 3, 0);
        assertTrue(r.hasNegCycle());
    }

    // ✓ BellmanFord.hasNegCycle = false sin ciclo negativo
    @Test
    void bellmanFordNoNegativeCycle() {
        BellmanFord.Result r = BellmanFord.run(buildEdges5(), 5, 0);
        assertFalse(r.hasNegCycle());
    }

    // ✓ BellmanFord produce mismas distancias que Dijkstra (test parametrizado por src)
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void bellmanFordMatchesDijkstra(int src) {
        WeightedDiGraph g = buildGraph5();
        int[][] edges = buildEdges5();

        int[] distDijkstra = Dijkstra.run(g, src);
        int[] distBF = BellmanFord.run(edges, 5, src).dist();

        assertArrayEquals(distDijkstra, distBF);
    }
}