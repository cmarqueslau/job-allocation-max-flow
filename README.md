# Prática 3 – Fluxo Máximo aplicado à alocação de candidatos com capacidades e restrições por departamento

**BCC6001 – Algoritmos em Grafos**
Universidade Tecnológica Federal do Paraná (UTFPR) – Campus Campo Mourão

Alocação de candidatos a vagas com capacidades e limites por departamento, resolvida com **fluxo máximo** (algoritmo de Edmonds-Karp).

Alunas: Caroline Lau, Victória Mottin, Luiza Basseto

## Como executar

Requer Java 16 ou superior. O programa lê o arquivo `candidatos-vagas.txt` da pasta onde é executado. Execute a partir da raiz do projeto, onde fica o arquivo de entrada:

```bash
javac src/*.java
java -cp src Main
```

## Organização do código

| Arquivo | Conteúdo |
|---|---|
| `src/FlowEdge.java` | Aresta da rede: origem, destino, capacidade e fluxo atual. Também calcula a capacidade residual nos dois sentidos. |
| `src/FlowNetwork.java` | Rede de fluxo por listas de adjacência. Cada aresta aparece na lista das duas pontas, o que permite percorrer as arestas reversas do grafo residual. |
| `src/Main.java` | Leitura da entrada, construção da rede, cálculo do fluxo máximo (BFS + caminhos aumentantes) e geração da saída. |

## Modelagem da rede de fluxo

Sejam `C` candidatos, `V` vagas e `D` departamentos. A rede tem `C + V + D + 2` vértices, numerados assim:

| Vértices | Representam |
|---|---|
| `0` | fonte `s` |
| `1 .. C` | candidatos (candidato `c` → vértice `c + 1`) |
| `C+1 .. C+V` | vagas (vaga `v` → vértice `C + v + 1`) |
| `C+V+1 .. C+V+D` | departamentos (departamento `d` → vértice `C + V + d + 1`) |
| `C+V+D+1` | sumidouro `t` |

Arestas e capacidades. Cada camada garante uma das restrições do enunciado:

| Aresta | Capacidade | Restrição garantida |
|---|---|---|
| `s → candidato c` | 1 | cada candidato ocupa no máximo uma vaga |
| `candidato c → vaga v` (só para os pares `c v` do arquivo de aptidão) | 1 | o candidato só vai para vagas em que está apto |
| `vaga v → departamento d` (o departamento da vaga) | capacidade da vaga | nenhuma vaga ultrapassa sua capacidade individual |
| `departamento d → t` | limite do departamento | o departamento não ultrapassa seu limite global, mesmo que suas vagas ainda tenham capacidade |

Os candidatos sem nenhuma aptidão ficam com a aresta `s → c`, mas sem saída. Por isso nunca recebem fluxo.

Como todas as capacidades são inteiras, o fluxo máximo é inteiro: cada aresta `candidato → vaga` termina com fluxo 0 ou 1. Assim, toda unidade de fluxo corresponde a exatamente um candidato alocado, e **o valor do fluxo máximo é o número máximo de candidatos alocados**.

## Algoritmo

Usamos o método de Ford-Fulkerson com busca em largura (Edmonds-Karp):

1. Uma BFS a partir da fonte procura um caminho até o sumidouro no grafo residual. Uma aresta pode ser usada no sentido direto se ainda tiver capacidade sobrando (`capacidade - fluxo > 0`) e no sentido reverso se já tiver fluxo (`fluxo > 0`), o que desfaz uma escolha anterior.
2. Se o caminho existe, 1 unidade de fluxo é enviada por ele. O gargalo de qualquer caminho aumentante é sempre 1, porque toda aresta que sai da fonte tem capacidade 1.
3. O processo se repete até não existir mais caminho aumentante. Nesse ponto o fluxo é máximo (teorema do fluxo máximo / corte mínimo). Por isso o resultado é ótimo, e não apenas uma solução gulosa: as arestas reversas permitem realocar candidatos escolhidos antes.

## Recuperação das alocações

Depois que o fluxo máximo é calculado:

- **Alocações:** cada aresta `candidato c → vaga v` com fluxo 1 indica que `c` foi alocado em `v`. O candidato é `from() - 1` e a vaga é `to() - C - 1`. As arestas são criadas na ordem crescente dos candidatos, então os pares já saem ordenados.
- **Total por vaga:** é o fluxo da aresta `vaga v → departamento`.
- **Total por departamento:** é o fluxo da aresta `departamento d → t`.

## Resultado

Para o arquivo `candidatos-vagas.txt` fornecido (48 candidatos, 36 vagas, 5 departamentos, 196 pares de aptidão), o fluxo máximo é **41**.
