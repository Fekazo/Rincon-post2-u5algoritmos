package rincon.post1.u5.benchmark;

import org.openjdk.jmh.annotations.*;

import rincon.post1.u5.grafos.BFS;
import rincon.post1.u5.grafos.BFSMatrix;
import rincon.post1.u5.grafos.Dijkstra;
import rincon.post1.u5.grafos.Graph;
import rincon.post1.u5.grafos.MatrixGraph;
import rincon.post1.u5.grafos.RandomGraphGen;
import rincon.post1.u5.grafos.WeightedDiGraph;

import java.util.Random;

@State(Scope.Benchmark)
public class GraphBenchmark {

    @Param({"sparse", "medium", "dense"})
    public String density;

    Graph<Integer>  listGraph;
    MatrixGraph     matGraph;
    WeightedDiGraph weightedGraph;

    static final int V = 500;

    @Setup
    public void setup() {
        int E = switch (density) {
            case "sparse" -> V * 2;
            case "medium" -> V * 10;
            default       -> V * V / 4;
        };
        listGraph    = RandomGraphGen.buildList(V, E);
        matGraph     = RandomGraphGen.buildMatrix(V, E);
        weightedGraph = buildWeighted(V, E);
    }

    /** Grafo dirigido ponderado con pesos = 1 (equivalente a no ponderado). */
    private WeightedDiGraph buildWeighted(int V, int E) {
        WeightedDiGraph g = new WeightedDiGraph(V);
        Random rnd = new Random(42);
        for (int i = 0; i < E; i++) {
            int u = rnd.nextInt(V);
            int v = rnd.nextInt(V);
            g.addEdge(u, v, 1);
        }
        return g;
    }

    @Benchmark
    public int[] bfsList() { return BFS.shortestDistances(listGraph, 0); }

    @Benchmark
    public int[] bfsMatrix() { return BFSMatrix.run(matGraph, 0); }

    @Benchmark
    public int[] dijkstraBenchmark() { return Dijkstra.run(weightedGraph, 0); }

    @Benchmark
    public int[] bfsBenchmark() { return BFS.shortestDistances(listGraph, 0); }
}