import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.io.PrintWriter;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(new File("candidatos-vagas.txt"));
        int C = scanner.nextInt(); // número de candidatos
        int V = scanner.nextInt(); // número de vagas
        int D = scanner.nextInt(); // número de departamentos
        int E = scanner.nextInt(); // número de pares de aptidão

        int[] limiteDepto = new int[D];
        for (int i = 0; i < D; i++) {
            int d = scanner.nextInt();
            limiteDepto[d] = scanner.nextInt();
        }

        record Vaga(int depto, int capacidade) {}
        Vaga[] vagas = new Vaga[V];
        for (int i = 0; i < V; i++) {
            int v = scanner.nextInt();
            int d = scanner.nextInt();
            int capacidade = scanner.nextInt();
            vagas[v] = new Vaga(d, capacidade);
        }

        List<List<Integer>> vagasDoCandidato = new ArrayList<>();
        for (int c = 0; c < C; c++)
            vagasDoCandidato.add(new ArrayList<>());
        for (int i = 0; i < E; i++) {
            int c = scanner.nextInt();
            int v = scanner.nextInt();
            vagasDoCandidato.get(c).add(v);
        }
        scanner.close();

        int numVertices = C + V + D + 2;// +2 da entrada e saída
        FlowNetwork fn = new FlowNetwork(numVertices); 
        // arestas de candidatos com capacidade 1 (uma aresta por candidato)
        for (int i = 0; i < C; i++) {
            FlowEdge edge = new FlowEdge(0, i + 1, 1);
            fn.addEdge(edge);
        }
        List<FlowEdge> arestasCandidatoVaga = new ArrayList<>();
        // arestas da inscrição de cada candidato em uma vaga
        for (int i = 0; i < vagasDoCandidato.size(); i++) {
            for (int j = 0; j < vagasDoCandidato.get(i).size(); j++) {
                FlowEdge edge = new FlowEdge(i + 1, vagasDoCandidato.get(i).get(j) + C + 1, 1);
                fn.addEdge(edge);
                arestasCandidatoVaga.add(edge);
            }
        }
        // arestas do limite de cada vaga associada a um departamento
        for (int i = 0; i < V; i++) {
            FlowEdge edge = new FlowEdge(C + i + 1, C + V + vagas[i].depto() + 1, vagas[i].capacidade());
            fn.addEdge(edge);
        }
        // arestas com o limite do departamento ligando a saída
        for (int i = 0; i < D; i++) {
            FlowEdge edge = new FlowEdge(C + V + i + 1, C + V + D + 1, limiteDepto[i]);
            fn.addEdge(edge);
        }
        int s = 0;
        int t = numVertices - 1;
        FlowEdge edgeTo[] = BFS(fn, numVertices);
        int maxFlow = 0;
        while (edgeTo[t] != null) {
            int v = t;
            while (v != s) {
                FlowEdge edge = edgeTo[v];
                edge.addResidualFlowTo(v, 1);
                v = edge.other(v);
            }
            maxFlow++;
            edgeTo = BFS(fn, numVertices);
        }
        System.out.println("Fluxo máximo encontrado: "+maxFlow);

        int[] totalPorVaga = new int[V];
        int[] totalPorDepto = new int[D];
        
        try (PrintWriter saida = new PrintWriter("saida.txt")) {
            saida.println(maxFlow);
            for (FlowEdge edge : arestasCandidatoVaga) {
                if (edge.flow() == 1) {
                    int c = edge.from() - 1;
                    int v = edge.to() - C - 1;
                    saida.println(c + " " + v);
                    totalPorVaga[v]++;
                    totalPorDepto[vagas[v].depto()]++;
                }
            }

            saida.println("DEPARTAMENTOS");

            for (int d = 0; d < D; d++) {
                saida.println(d + " " + totalPorDepto[d]);
            }
        }

        System.out.println("Total por vaga:");
        for (int v = 0; v < V; v++) {
            System.out.println(v + " " + totalPorVaga[v]);
        }

        System.out.println("Total por departamento:");
        for (int d = 0; d < D; d++) {
            System.out.println(d + " " + totalPorDepto[d]);
        }
    }

    static FlowEdge[] BFS(FlowNetwork network, int numvertices) {
        Queue<Integer> fila = new LinkedList<>();
        fila.offer(0);
        boolean[] marked = new boolean[numvertices];
        marked[0] = true;
        FlowEdge[] edgeTo = new FlowEdge[numvertices];
        while (!fila.isEmpty()) {
            int vertice = fila.poll();
            Iterable<FlowEdge> arestas = network.adj(vertice);
            for (FlowEdge edge : arestas) {
                int x = edge.other(vertice);
                if (!marked[x] && edge.residualCapacityTo(x) > 0) {
                    fila.add(x);
                    marked[x] = true;
                    edgeTo[x] = edge;
                }
            }
        }
        return edgeTo;
    }
}
