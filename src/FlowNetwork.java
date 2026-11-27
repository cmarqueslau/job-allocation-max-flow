import java.util.ArrayList;
import java.util.List;

public class FlowNetwork {
    private final int V;                    // número de vértices
    private final List<List<FlowEdge>> adj; // adj.get(v) = arestas que tocam v

    public FlowNetwork(int V) {
        this.V = V;
        adj = new ArrayList<>(V);
        for (int v = 0; v < V; v++) adj.add(new ArrayList<>());
    }

    public int V() { return V; }

    // a mesma aresta entra na lista das duas pontas
    public void addEdge(FlowEdge e) {
        adj.get(e.from()).add(e);
        adj.get(e.to()).add(e);
    }

    // todas as arestas ligadas a v (de saída e de entrada)
    public Iterable<FlowEdge> adj(int v) {
        return adj.get(v);
    }
}