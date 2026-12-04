# Multiplicação de Inteiros Grandes: clássica, D&C e Karatsuba

Programa em Java que multiplica inteiros com centenas ou milhares de dígitos
usando quatro algoritmos:

1. **Clássica**, o "método escolar" dígito a dígito.
2. **Divisão e conquista ingênua**, com 4 multiplicações recursivas.
3. **Karatsuba**, com 3 multiplicações recursivas.
4. **Karatsuba híbrido**, que usa a clássica quando o subproblema tem `n <= n0`.

O programa conta as **multiplicações elementares** (posição × posição), mede o
**tempo de execução** e confere **todos** os resultados com `java.math.BigInteger`.

> A análise de complexidade (Parte II do enunciado) está em [ANALISE.md](ANALISE.md) (versão completa)
> e em [CADERNO.md](CADERNO.md) (versão resumida, no formato de caderno).

> `BigInteger` aparece **somente** em `src/Validador.java` e só para conferir resultados.
> Soma, subtração, deslocamento e multiplicação são feitos pelo TAD próprio, `InteiroGrande`.

---

## Como compilar e executar

Requer JDK 8 ou superior. Na raiz do projeto:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main            # roda tudo: testes, depois o limiar n0, depois o benchmark
```

Também dá para abrir a pasta no IntelliJ e executar a classe `Main`.

### Modos de execução

| Comando | O que faz |
|---|---|
| `java -cp out Main` ou `Main tudo` | Testes, busca do n0 e benchmark com o n0 encontrado |
| `java -cp out Main teste` | Testes de correção contra BigInteger (código de saída 1 se algo falhar) |
| `java -cp out Main limiar` | Busca experimental do melhor n0 e gera `resultados/limiar.csv` |
| `java -cp out Main benchmark [n0]` | Mede todas as versões e gera `resultados/resultados.csv` e `resultados/razoes.csv` |
| `java -cp out Main manual [a b]` | Multiplica dois números (dados como argumentos ou digitados) com todas as versões |

Exemplo do modo manual:

```
> java -cp out Main manual 12345678901234567890 98765432109876543210
a: 20 dígitos (5 posições na base 10000)
b: 20 dígitos (5 posições na base 10000)

algoritmo                    tempo (ms)    mult. elementares
classica                          0.008                   25
dc_ingenua                        0.068                   43
karatsuba                         0.063                   27
karatsuba_hibrido(n0=48)          0.005                   25

Produto (40 dígitos):
1219326311370217952237463801111263526900
Todas as versões deram o mesmo resultado: sim
Conferido com BigInteger: correto
```

**Formato de entrada:** inteiros não negativos em decimal, só dígitos, sem sinal e
sem separadores. Zeros à esquerda são aceitos e ignorados. Entradas inválidas
(`-5`, `12a`, texto vazio) são rejeitadas com uma mensagem.

---

## Estrutura do código

```
src/
├── InteiroGrande.java          TAD do inteiro grande + soma, subtração, deslocamento
├── Multiplicador.java          classe base: contador, rotina clássica, caso base
├── MultiplicacaoClassica.java  versão 1: método escolar
├── DivisaoConquistaIngenua.java versão 2: 4 chamadas recursivas
├── Karatsuba.java              versão 3: 3 chamadas recursivas
├── KaratsubaHibrido.java       versão 4: Karatsuba + clássica para n <= n0
├── GeradorOperandos.java       números aleatórios com exatamente n dígitos (semente fixa)
├── Validador.java              conferência com BigInteger (único uso de BigInteger)
├── Testes.java                 testes de correção e de contagem
├── Experimento.java            busca do n0 e benchmark (tempos, contagens, CSV)
└── Main.java                   ponto de entrada (modos de execução)
resultados/                     CSVs gerados pelos experimentos
```

Hierarquia das classes de multiplicação:

```
Multiplicador (abstrata)
├── MultiplicacaoClassica
├── DivisaoConquistaIngenua
└── Karatsuba
    └── KaratsubaHibrido      (só muda o caso base)
```

---

## Representação do inteiro grande

O número é guardado num vetor `int[]` de **posições** na base **B = 10⁴**: cada
posição guarda 4 dígitos decimais. A ordem é *little-endian*, então a posição 0 é a
menos significativa.

```
   123456789012  (12 dígitos decimais)

   índice:    [0]     [1]     [2]
          +-------+-------+-------+
   d    : |  9012 |  5678 |  1234 |
          +-------+-------+-------+
             B^0     B^1     B^2

   valor = 9012·B^0 + 5678·B^1 + 1234·B^2
```

**Por que B = 10⁴:**
- **Não há overflow.** O maior valor intermediário da multiplicação é
  `r + x·y + vaiUm <= (B−1) + (B−1)² + (B−1) = B² − 1 = 99.999.999`, que cabe em
  `int` (máx. ≈ 2,1·10⁹). Com B = 10⁵, `x·y` já estouraria o `int`.
- **A conversão de/para decimal é simples.** Como B é potência de 10, a string é
  cortada em blocos de 4 caracteres. Com B = 2¹⁶ seria preciso dividir o inteiro
  grande por 10 repetidas vezes.
- **É mais rápido.** Há 4 vezes menos posições que com B = 10, e por isso
  16 vezes menos multiplicações elementares na clássica.

A base é uma constante (`InteiroGrande.DIGITOS_POR_POSICAO`) e pode ser trocada
por qualquer valor de 1 a 4.

**Outras características do TAD:**
- **Imutável:** toda operação devolve um objeto novo.
- **Zeros à esquerda:** o vetor *pode* tê-los durante a recursão, de propósito
  (veja abaixo). `normalizado()` os remove, e o resultado final sai sempre normalizado.
- **Sem sinal:** só inteiros ≥ 0. O enunciado pede positivos, e o Karatsuba nunca
  gera subtrações negativas.

### Operações auxiliares, todas Θ(n)

| Operação | Como funciona |
|---|---|
| `soma(o)` | Percorre as posições uma vez, somando e propagando o **vai-um**. O resultado tem `max(n1,n2)` posições, ou uma a mais se sobrar vai-um. |
| `subtrai(o)` | Percorre as posições uma vez com **empresta-um**. Exige `this >= o`; caso contrário lança `ArithmeticException`. |
| `desloca(m)` | Multiplica por `B^m` colocando `m` zeros nas posições baixas. É só cópia de vetor, sem multiplicação. |
| `parteBaixa(m)` / `parteAlta(m)` | Cortam o vetor em `x0` (posições `0..m−1`) e `x1` (posições `m..n−1`). |
| `comTamanho(k)` | Completa com zeros à esquerda até `k` posições. |

---

## Os algoritmos

Para os algoritmos recursivos, cada operando é escrito como
`x = x1·B^m + x0` e `y = y1·B^m + y0`.

### 1. Clássica (`Multiplicador.classico`)
Faz a conta armada de papel na base B. Para cada posição `x[i]`, percorre todas as
`y[j]`, acumula `x[i]·y[j]` em `r[i+j]` e leva o vai-um adiante.
São `|x|·|y|` multiplicações elementares, ou seja, **Θ(n²)**.

### 2. D&C ingênua
```
x·y = x1y1·B^(2m) + (x1y0 + x0y1)·B^m + x0y0
```
São 4 chamadas recursivas (`x1y1`, `x1y0`, `x0y1`, `x0y0`), combinadas com somas e
deslocamentos. O caso base é `n = 1`, com uma multiplicação de dígitos.
A recorrência é `T(n) = 4T(n/2) + cn`, que dá **Θ(n²)**.

### 3. Karatsuba
```
z2 = x1·y1
z0 = x0·y0
z1 = (x1 + x0)(y1 + y0) − z2 − z0        (= x1y0 + x0y1)
x·y = z2·B^(2m) + z1·B^m + z0
```
São só 3 chamadas recursivas, e a recorrência é `T(n) = 3T(n/2) + cn`,
que dá **Θ(n^log₂3) ≈ Θ(n^1,585)**.

### 4. Karatsuba híbrido
É igual ao Karatsuba, mas quando o subproblema tem `n <= n0` posições usa a
clássica, que para n pequeno é mais rápida (não aloca vetores nem faz chamadas
recursivas). Com `n0 = 1` ele se comporta exatamente como o Karatsuba puro.

---

## Decisões de implementação

| Situação | Decisão |
|---|---|
| **Operandos de tamanhos diferentes** | Em cada chamada, `n = max(|a|, |b|)` e o menor é completado com zeros à esquerda até `n`. |
| **n ímpar ou que não é potência de 2** | O corte é em `m = ⌊n/2⌋`: `x0` fica com `⌊n/2⌋` posições e `x1` com `⌈n/2⌉`. O preenchimento vai só até `n`, nunca até a próxima potência de 2. |
| **Dígito extra em `(x1+x0)` e `(y1+y0)`** | A soma fica com o tamanho natural (`⌈n/2⌉` ou `⌈n/2⌉+1`) e a recursão segue nesse tamanho: `T(n) <= 3T(⌈n/2⌉+1) + cn`. A recursão sempre termina, porque o valor da soma é menor que o do operando. |
| **Sinal das subtrações** | `(x1+x0)(y1+y0) = z2 + z0 + (x1y0 + x0y1) >= z2 + z0`, então `z1` nunca é negativo e o TAD não precisa de sinal. |
| **O que conta como multiplicação elementar** | Cada produto posição × posição. Deslocamentos, somas, subtrações e as operações `/` e `%` do vai-um **não** contam. O caso base conta 1 mesmo quando um dígito é 0, para seguir a recorrência. |
| **Unidade do limiar n0** | Posições na base B (1 posição = 4 dígitos decimais). |

---

## Metodologia dos experimentos (`Experimento.java`)

- **Tamanhos:** n ∈ {2⁴, 2⁵, …, 2¹⁴} ∪ {1000, 3000, 5000} dígitos decimais.
- **Operandos:** pares aleatórios com **exatamente** n dígitos (o primeiro dígito
  nunca é 0), gerados com semente fixa. **Todas as versões recebem os mesmos pares.**
- **Aquecimento da JVM:** antes de medir, todas as versões rodam por pelo menos
  2 s, para o compilador JIT otimizar o código. Além disso, para cada n e cada
  versão, 2 execuções são descartadas.
- **Repetições:** 5 medidas por n e versão, com média e desvio padrão.
- **Tempos muito curtos:** quando uma multiplicação leva menos de 1 µs, ela é
  repetida num lote de pelo menos 2 ms e o tempo é dividido pelo número de execuções.
- **Conferência:** cada produto medido é comparado com BigInteger **fora** do
  cronômetro.
- **Busca do n0:** testa n0 ∈ {1, 2, 4, 8, 12, 16, 24, 32, 48, 64, 96, 128, 192, 256}
  em n = 4096 e 16384 dígitos e escolhe o de menor tempo no maior n.

### Arquivos gerados em `resultados/`

| Arquivo | Colunas |
|---|---|
| `resultados.csv` | `algoritmo, n_decimal, n_posicoes, tempo_medio_ms, desvio_ms, mult_elementares_media, validado` |
| `razoes.csv` | `algoritmo, n, 2n, razao_tempo, expoente_tempo, razao_mult, expoente_mult`, com T(2n)/T(n) e expoente = log₂ da razão |
| `limiar.csv` | `n0, n_decimal, n_posicoes, tempo_medio_ms, desvio_ms, mult_elementares_media, validado` |

O console também mostra a inclinação log-log de cada versão (por mínimos
quadrados) e a partir de qual n cada versão fica mais rápida que a clássica.

---

## Testes (`Testes.java`)

Os testes não usam bibliotecas externas, então rodam só com `javac`. Cobrem:
- **Conversão:** ida e volta string ↔ InteiroGrande, e rejeição de entradas inválidas.
- **Operações auxiliares:** soma, subtração, deslocamento e corte em partes, conferidos
  com BigInteger. Incluem vai-um e empresta-um longos, como `999…9 + 1`.
- **As multiplicações**, cada uma em 426 pares:
  - casos de borda: zero, um, `9999`, potências de 10, `999…9 × 999…9`;
  - tamanhos bem diferentes: 1 dígito × 5000 dígitos;
  - tamanhos ímpares;
  - centenas de pares aleatórios.
- **Contagens que precisam bater com a teoria:**
  - n = 2ᵏ posições: a clássica e a ingênua fazem exatamente **n²**;
  - números cujas somas nunca geram vai-um: o Karatsuba faz exatamente **3ᵏ**, e o
    híbrido com n0 = 2ʲ faz exatamente **3^(k−j)·4ʲ**;
  - o híbrido com n0 = 1 conta exatamente o mesmo que o Karatsuba puro.
