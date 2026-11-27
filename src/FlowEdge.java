public class FlowEdge {
    private final int v;          // origem
    private final int w;          // destino
    private final int capacity;
    private int flow;             // começa em 0

    public FlowEdge(int v, int w, int capacity) {
        this.v = v;
        this.w = w;
        this.capacity = capacity;
        this.flow = 0;
    }

    public int from()     { return v; }
    public int to()       { return w; }
    public int capacity() { return capacity; }
    public int flow()     { return flow; }

    // dado um vértice da aresta, devolve o outro
    public int other(int vertex) {
        if (vertex == v) return w;
        if (vertex == w) return v;
        throw new IllegalArgumentException("vértice inválido");
    }

    // quanto ainda dá para empurrar em direção a 'vertex'
    public int residualCapacityTo(int vertex) {
        if (vertex == v) return flow;             // sentido contrário: desfazer
        if (vertex == w) return capacity - flow;  // sentido normal: o que sobra
        throw new IllegalArgumentException("vértice inválido");
    }

    // empurra 'delta' unidades em direção a 'vertex'
    public void addResidualFlowTo(int vertex, int delta) {
        if (vertex == v) flow -= delta;           // desfaz fluxo
        else if (vertex == w) flow += delta;      // adiciona fluxo
        else throw new IllegalArgumentException("vértice inválido");
    }
}