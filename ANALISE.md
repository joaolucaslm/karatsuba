# Parte II – Análise de Complexidade

Este texto segue a ordem dos itens 1 a 8 da Parte II do enunciado. Cada passagem
está explicada para poder ser passada para o caderno. Os números experimentais
vêm dos arquivos em `resultados/` (máquina de desenvolvimento, n0 = 96).

---

## 0. Convenções usadas em toda a análise

| Símbolo | Significado |
|---|---|
| `B` | Base da representação. No programa, B = 10⁴ (cada posição guarda 4 dígitos decimais). |
| `n` | Número de **dígitos na base B** (posições do vetor) de cada operando. |
| `T(n)` | Tempo (número de operações básicas) para multiplicar dois números de n dígitos. |
| `M(n)` | Número de **multiplicações elementares** (dígito × dígito). |
| `c`, `c'` | Constantes positivas que não dependem de n. |
| `lg` | Logaritmo na base 2: `lg n = log₂ n`. |

**Observação sobre a base:** um número com N dígitos decimais tem n = ⌈N/4⌉
dígitos na base 10⁴. Como n e N diferem só por um fator constante (4), a classe
de complexidade é a mesma nas duas unidades. Por exemplo, (N/4)² = N²/16 continua
Θ(N²). Por isso a análise é feita em n e vale para dígitos decimais também.

**Lembrete das notações:**
- `f(n) = O(g(n))` quando f cresce **no máximo** como g (limite superior).
- `f(n) = Ω(g(n))` quando f cresce **no mínimo** como g (limite inferior).
- `f(n) = Θ(g(n))` quando valem as duas ao mesmo tempo (crescimento exato).

---

## 1. Operações auxiliares: soma, subtração e deslocamento são Θ(n)

### 1.1 Soma com vai-um (carry)

Os números são vetores de dígitos, guardados do menos para o mais significativo:
`a = [a₀, a₁, …, a_{n−1}]` e `b = [b₀, b₁, …, b_{n−1}]`.

```
vaiUm ← 0
para i de 0 até n−1:
    s ← a[i] + b[i] + vaiUm
    se s ≥ B:  r[i] ← s − B ;  vaiUm ← 1
    senão:     r[i] ← s     ;  vaiUm ← 0
se vaiUm = 1:  r[n] ← 1          (o resultado ganha um dígito)
```

**Por que o vai-um é no máximo 1:** cada dígito vale no máximo B − 1, então
`s ≤ (B−1) + (B−1) + 1 = 2B − 1 < 2B`. Logo s "estoura" B no máximo uma vez, e o
vai-um é 0 ou 1. O resultado tem no máximo **n + 1** dígitos.

**Exemplo (B = 10⁴):** 99999999 + 1, ou seja, `[9999, 9999] + [1]`.
```
i = 0:  9999 + 1 + 0 = 10000 ≥ B  →  r[0] = 0,  vaiUm = 1
i = 1:  9999 + 0 + 1 = 10000 ≥ B  →  r[1] = 0,  vaiUm = 1
fim:    r[2] = 1                  →  r = [0, 0, 1] = 1 0000 0000 ✓
```

**Custo:**
- O laço executa **exatamente n vezes**.
- Cada volta faz um número **constante** de operações: 2 leituras, 2 somas,
  1 comparação, 1 escrita e 1 atribuição. Chamemos esse custo de k₁.
- Fora do laço há um custo constante k₀.

```
T_soma(n) = k₁·n + k₀
```
- Limite superior: `k₁n + k₀ ≤ (k₁ + k₀)·n` para n ≥ 1, portanto **O(n)**.
- Limite inferior: o algoritmo precisa ler os n dígitos de cada operando e
  escrever n dígitos no resultado, portanto **Ω(n)**.
- Conclusão: **T_soma(n) = Θ(n)**.

### 1.2 Subtração com empresta-um (borrow)

Exige a ≥ b. O Karatsuba nunca subtrai um número maior de um menor (veja o item 4).

```
emprestaUm ← 0
para i de 0 até n−1:
    s ← a[i] − b[i] − emprestaUm
    se s < 0:  r[i] ← s + B ;  emprestaUm ← 1
    senão:     r[i] ← s     ;  emprestaUm ← 0
```

**Por que o empresta-um é no máximo 1:** `s ≥ 0 − (B−1) − 1 = −B`, então somar B
uma única vez já deixa s ≥ 0.

**Exemplo:** 100000000 − 1, ou seja, `[0, 0, 1] − [1]`.
```
i = 0:  0 − 1 − 0 = −1 < 0  →  r[0] = 9999, emprestaUm = 1
i = 1:  0 − 0 − 1 = −1 < 0  →  r[1] = 9999, emprestaUm = 1
i = 2:  1 − 0 − 1 =  0      →  r[2] = 0
r = [9999, 9999, 0] = 99999999 ✓
```

**Custo:** é a mesma estrutura da soma, um laço de n voltas com trabalho constante
em cada uma. Portanto **T_sub(n) = k₂·n + k₀ = Θ(n)**.

### 1.3 Deslocamento: multiplicação por Bᵐ

Na base B, multiplicar por Bᵐ é colocar m zeros nas posições menos
significativas. É o mesmo que, na base 10, multiplicar por 10³ colocando três
zeros no fim do número.

```
desloca([1234], 2) = [0, 0, 1234] = 1234 · B²
```

**Custo:** basta criar um vetor de n + m posições e copiar os n dígitos, então
**T_desl(n, m) = Θ(n + m)**. Nos algoritmos recursivos sempre vale m ≤ n, logo
n + m ≤ 2n e o custo é **Θ(n)**. Nenhum dígito é multiplicado: por isso o
deslocamento **não conta** como multiplicação elementar.

### 1.4 Conclusão do item 1

Soma, subtração e deslocamento custam todos **Θ(n)**. Nas recorrências dos itens
seguintes, a parte de "dividir e combinar" usa um número **fixo** dessas operações,
sem depender de n. Uma quantidade constante de operações Θ(n) continua Θ(n), e
esse custo é escrito como **cn**.

---

## 2. Multiplicação clássica: Θ(n²)

### 2.1 Algoritmo

É a "conta armada" da escola: cada dígito de x multiplica todos os dígitos de y,
e o resultado vai sendo acumulado na posição certa.

```
r ← vetor de 2n zeros
para i de 0 até n−1:                 ← laço externo: n voltas
    vaiUm ← 0
    para j de 0 até n−1:             ← laço interno: n voltas
        t ← r[i+j] + x[i]·y[j] + vaiUm     ← 1 multiplicação elementar
        r[i+j] ← t mod B
        vaiUm  ← t div B
    r[i+n] ← vaiUm
```

### 2.2 Exemplo (base 10, para ficar curto): 23 × 45

x = [3, 2] e y = [5, 4].
```
i = 0 (x₀ = 3):  j = 0: 0 + 3·5 + 0 = 15 → r[0] = 5, vai 1
                 j = 1: 0 + 3·4 + 1 = 13 → r[1] = 3, vai 1   → r[2] = 1
i = 1 (x₁ = 2):  j = 0: 3 + 2·5 + 0 = 13 → r[1] = 3, vai 1
                 j = 1: 1 + 2·4 + 1 = 10 → r[2] = 0, vai 1   → r[3] = 1
r = [5, 3, 0, 1] = 1035  ✓  (4 = 2·2 multiplicações elementares)
```

### 2.3 Contagem

O corpo do laço interno roda uma vez para **cada par (i, j)**, e cada execução
faz exatamente uma multiplicação elementar `x[i]·y[j]`:

```
M(n) = Σ_{i=0}^{n−1} Σ_{j=0}^{n−1} 1 = Σ_{i=0}^{n−1} n = n · n = n²
```

O tempo também tem os custos constantes de cada volta e as n voltas do laço externo:

```
T(n) = k₁·n² + k₂·n + k₀
```

- Limite superior: `T(n) ≤ (k₁+k₂+k₀)·n²`, portanto **O(n²)**.
- Limite inferior: o algoritmo executa os n² pares **sempre**, qualquer que seja o
  valor dos dígitos (não existe "melhor caso"), portanto **Ω(n²)**.
- Conclusão: **T(n) = Θ(n²)**, com **exatamente n² multiplicações elementares**.
  Para operandos de tamanhos diferentes p e q, são p·q.

**Por que não há overflow:** `t ≤ (B−1) + (B−1)² + (B−1) = B² − 1`. Com B = 10⁴,
isso dá 99.999.999, que cabe num `int` (limite de aproximadamente 2,1·10⁹).

**Confirmação experimental:** o programa contou exatamente n² em todos os tamanhos.
Por exemplo, 4096 posições deram 16.777.216 = 4096².

---

## 3. Divisão e conquista ingênua

### 3.1 A decomposição

Seja m = n/2. Todo número de n dígitos pode ser cortado em uma metade alta e uma
metade baixa:

```
x = x₁·Bᵐ + x₀        (x₁ = m dígitos altos, x₀ = m dígitos baixos)
y = y₁·Bᵐ + y₀
```

Exemplo (base 10): x = 1234 com m = 2 dá x₁ = 12 e x₀ = 34, porque
1234 = 12·10² + 34.

Multiplicando com a propriedade distributiva ("chuveirinho"):

```
x·y = (x₁·Bᵐ + x₀) · (y₁·Bᵐ + y₀)
    = x₁y₁·Bᵐ·Bᵐ + x₁y₀·Bᵐ + x₀y₁·Bᵐ + x₀y₀
    = x₁y₁·B²ᵐ + (x₁y₀ + x₀y₁)·Bᵐ + x₀y₀          ■
```

O passo do meio usa Bᵐ·Bᵐ = B²ᵐ, e o último põe Bᵐ em evidência nos dois termos
do meio.

**Exemplo numérico (base 10):** 1234 × 5678, com x₁ = 12, x₀ = 34, y₁ = 56, y₀ = 78.
```
x₁y₁ = 12·56 = 672
x₁y₀ = 12·78 = 936
x₀y₁ = 34·56 = 1904
x₀y₀ = 34·78 = 2652
x·y  = 672·10⁴ + (936 + 1904)·10² + 2652
     = 6.720.000 + 284.000 + 2.652 = 7.006.652  ✓
```

### 3.2 A recorrência T(n) = 4T(n/2) + cn

Para multiplicar dois números de n dígitos, o algoritmo:

1. **Divide:** corta x e y em metades. São cópias de vetor, Θ(n).
2. **Conquista:** faz **4 multiplicações recursivas** (x₁y₁, x₁y₀, x₀y₁ e x₀y₀),
   cada uma entre números de **n/2** dígitos. Cada uma custa T(n/2), totalizando
   4T(n/2).
3. **Combina:** faz dois deslocamentos (por B²ᵐ e por Bᵐ) e três somas de números
   com até 2n dígitos. Pelo item 1, isso custa Θ(n), ou seja, no máximo cn.

Caso base: n = 1, uma única multiplicação de dígitos, de custo constante.

```
T(n) = 4·T(n/2) + cn      para n > 1
T(1) = d                  (constante)
```

### 3.3 Árvore de recursão

Cada nó de tamanho s gera 4 filhos de tamanho s/2 e "paga" c·s pela divisão e pela
combinação.

```
Nível 0:                         [n]                              custo do nó: cn
                     ┌─────┬──────┴──────┬─────┐
Nível 1:          [n/2]  [n/2]        [n/2]  [n/2]                cada: c·n/2
                  ╱│╲╲   ╱│╲╲          ╱│╲╲   ╱│╲╲
Nível 2:      16 nós de tamanho n/4                               cada: c·n/4
                         ⋮
Nível 3:      64 nós de tamanho n/8                               cada: c·n/8
                         ⋮
Nível lg n:   4^(lg n) = n² folhas de tamanho 1                   cada: d
```

| Nível i | Nº de nós | Tamanho de cada nó | Custo de cada nó | **Custo do nível** |
|---|---|---|---|---|
| 0 | 1 | n | cn | **cn** |
| 1 | 4 | n/2 | cn/2 | 4·cn/2 = **2cn** |
| 2 | 16 | n/4 | cn/4 | 16·cn/4 = **4cn** |
| 3 | 64 | n/8 | cn/8 | 64·cn/8 = **8cn** |
| i | 4ⁱ | n/2ⁱ | cn/2ⁱ | 4ⁱ·cn/2ⁱ = **2ⁱ·cn** |
| lg n (folhas) | 4^(lg n) = n² | 1 | d | **d·n²** |

**De onde vêm os números:**
- **Altura:** o tamanho cai pela metade a cada nível, n → n/2 → n/4 → … → 1.
  Chega a 1 quando n/2ⁱ = 1, isto é, 2ⁱ = n, ou seja, **i = lg n**.
- **Folhas:** `4^(lg n) = (2²)^(lg n) = (2^(lg n))² = n²`.
- **O custo por nível DOBRA** a cada nível (cn, 2cn, 4cn, …): a árvore fica mais
  pesada embaixo.

### 3.4 Resolvendo a recorrência

Somando os níveis internos (0 até lg n − 1) e depois as folhas:

```
T(n) = Σ_{i=0}^{lg n − 1} 2ⁱ·cn  +  d·n²

A soma é uma série geométrica de razão 2:
    Σ_{i=0}^{k−1} 2ⁱ = 2ᵏ − 1,  com k = lg n  →  2^(lg n) − 1 = n − 1

T(n) = cn·(n − 1) + d·n²
     = (c + d)·n² − cn
     = Θ(n²)
```

**Conferindo pelo Teorema Mestre:** a = 4, b = 2, f(n) = cn.
- `n^(log_b a) = n^(log₂ 4) = n²`.
- `f(n) = cn = O(n^(2 − ε))` com ε = 1. Como f é polinomialmente menor que n²,
  vale o **Caso 1**.
- Portanto `T(n) = Θ(n²)`.

**Contagem de multiplicações elementares:** `M(n) = 4·M(n/2)` com `M(1) = 1`, então
`M(n) = 4^(lg n) = n²`. São **exatamente as mesmas n²** da clássica. O programa
confirmou: 16.777.216 para 4096 posições nas duas versões.

### 3.5 Conclusão do item 3

Dividir em 4 subproblemas de tamanho n/2 dá Θ(n²), **a mesma complexidade da
clássica**. O motivo: o número de subproblemas (4) cresce na mesma proporção em
que o tamanho das multiplicações diminui, pois um problema de tamanho n/2 custa
(n/2)² = n²/4. Ou seja, 4 · n²/4 = n². **Só dividir não ajuda.** Na prática a
ingênua é até **mais lenta**, porque paga a recursão, as alocações e as somas.
No experimento, em n = 16384 dígitos, ela levou 1472 ms contra 57 ms da clássica.

---

## 4. Karatsuba

### 4.1 A identidade x₁y₀ + x₀y₁ = (x₁ + x₀)(y₁ + y₀) − x₁y₁ − x₀y₀

Expandindo o produto das somas pela distributiva:

```
(x₁ + x₀)(y₁ + y₀) = x₁y₁ + x₁y₀ + x₀y₁ + x₀y₀
```

Passando x₁y₁ e x₀y₀ para o outro lado:

```
(x₁ + x₀)(y₁ + y₀) − x₁y₁ − x₀y₀ = x₁y₀ + x₀y₁          ■
```

### 4.2 Por que isso permite usar só 3 multiplicações

Na fórmula do item 3, os produtos **x₁y₁** e **x₀y₀** já precisam ser calculados de
qualquer jeito (são os termos de B²ᵐ e de B⁰). A identidade mostra que o termo do
meio pode ser obtido **reaproveitando esses dois produtos**, com **uma única**
multiplicação nova, (x₁+x₀)(y₁+y₀), mais somas e subtrações.

```
z₂ = x₁·y₁                              ← multiplicação 1
z₀ = x₀·y₀                              ← multiplicação 2
z₁ = (x₁ + x₀)·(y₁ + y₀) − z₂ − z₀      ← multiplicação 3 (+ 2 somas e 2 subtrações)
x·y = z₂·B²ᵐ + z₁·Bᵐ + z₀
```

A ideia é **trocar uma multiplicação (cara, recursiva) por algumas somas e
subtrações (baratas, Θ(n))**. Em vez de 4 multiplicações de tamanho n/2, são 3.

**O mesmo exemplo, 1234 × 5678:**
```
z₂ = 12·56 = 672
z₀ = 34·78 = 2652
(12 + 34)·(56 + 78) = 46·134 = 6164
z₁ = 6164 − 672 − 2652 = 2840          (= 936 + 1904 do item 3 ✓)
x·y = 672·10⁴ + 2840·10² + 2652 = 7.006.652  ✓
```
Foram 3 multiplicações em vez de 4.

**Sinal das subtrações:** como (x₁+x₀)(y₁+y₀) = z₂ + z₀ + (x₁y₀ + x₀y₁) e
x₁y₀ + x₀y₁ ≥ 0, o valor de (x₁+x₀)(y₁+y₀) é sempre ≥ z₂ + z₀. Por isso z₁ nunca
fica negativo, e o programa não precisa representar números negativos.

### 4.3 A recorrência T(n) = 3T(n/2) + cn e a origem do termo cn

- **3T(n/2):** são 3 multiplicações recursivas (z₂, z₀ e o produto das somas), cada
  uma com operandos de cerca de n/2 dígitos. Por enquanto ignoramos o possível
  dígito extra das somas; isso é tratado no item 5.
- **cn:** todo o resto do trabalho do nó. São operações do item 1, cada uma Θ(n),
  e a quantidade delas é **fixa**:

| Operação dentro de um nó de tamanho n | Custo |
|---|---|
| Separar x₁, x₀, y₁, y₀ (cópia das metades) | Θ(n) |
| x₁ + x₀ e y₁ + y₀ (2 somas de n/2 dígitos) | Θ(n) |
| (x₁+x₀)(y₁+y₀) − z₂ − z₀ (2 subtrações de ~n dígitos) | Θ(n) |
| z₂·B²ᵐ e z₁·Bᵐ (2 deslocamentos) | Θ(n) |
| z₂B²ᵐ + z₁Bᵐ + z₀ (2 somas de ~2n dígitos) | Θ(n) |
| **Total** (cerca de 10 operações lineares) | **Θ(n), ou seja, ≤ cn** |

```
T(n) = 3·T(n/2) + cn      para n > 1
T(1) = d
```

### 4.4 Árvore de recursão

```
Nível 0:                        [n]                         custo do nó: cn
                     ┌───────────┼───────────┐
Nível 1:           [n/2]       [n/2]       [n/2]            cada: c·n/2
                   ╱ │ ╲       ╱ │ ╲       ╱ │ ╲
Nível 2:      [n/4][n/4][n/4] … (9 nós de tamanho n/4)      cada: c·n/4
                         ⋮
Nível 3:           27 nós de tamanho n/8                    cada: c·n/8
                         ⋮
Nível lg n:   3^(lg n) = n^(lg 3) folhas de tamanho 1       cada: d
```

| Nível i | Nº de nós | Tamanho | Custo de cada nó | **Custo do nível** |
|---|---|---|---|---|
| 0 | 1 | n | cn | **cn** |
| 1 | 3 | n/2 | cn/2 | **(3/2)·cn** |
| 2 | 9 | n/4 | cn/4 | **(9/4)·cn** |
| 3 | 27 | n/8 | cn/8 | **(27/8)·cn** |
| i | 3ⁱ | n/2ⁱ | cn/2ⁱ | 3ⁱ·cn/2ⁱ = **(3/2)ⁱ·cn** |
| lg n (folhas) | 3^(lg n) | 1 | d | **d·n^(lg 3)** |

Agora o custo por nível cresce **1,5 vez** a cada nível, e não mais 2 vezes como na
ingênua.

### 4.5 Altura, número de folhas e soma pela série geométrica

**Altura:** o tamanho é dividido por 2 a cada nível, então chega a 1 quando
n/2ʰ = 1, ou seja, **h = lg n**.

**Número de folhas:** em cada nível o número de nós triplica, logo há 3ʰ = 3^(lg n)
folhas. Usando a propriedade `a^(log_b c) = c^(log_b a)`:

```
3^(lg n) = n^(lg 3) ≈ n^1,585
```
Prova da propriedade: tirando lg dos dois lados, lg(3^(lg n)) = lg n · lg 3 e
lg(n^(lg 3)) = lg 3 · lg n, que são iguais.

**Soma dos níveis internos (0 até h−1),** uma série geométrica de razão q = 3/2:

```
Σ_{i=0}^{h−1} qⁱ = (qʰ − 1)/(q − 1)

Σ_{i=0}^{lg n − 1} (3/2)ⁱ·cn = cn · ((3/2)^(lg n) − 1) / (3/2 − 1)
                             = 2cn · ((3/2)^(lg n) − 1)

Mas (3/2)^(lg n) = 3^(lg n) / 2^(lg n) = n^(lg 3) / n

= 2cn · (n^(lg 3)/n − 1) = 2c·n^(lg 3) − 2cn
```

**Total = níveis internos + folhas:**
```
T(n) = 2c·n^(lg 3) − 2cn + d·n^(lg 3)
     = (2c + d)·n^(lg 3) − 2cn
     = Θ(n^(lg 3))
```

A justificativa do Θ: o termo n^(lg 3) cresce mais rápido que n (porque
lg 3 ≈ 1,585 > 1), então −2cn não muda a ordem de crescimento.

**Interpretação:** como a razão 3/2 é maior que 1, os níveis ficam mais caros
descendo a árvore, e **as folhas dominam** o custo. É por isso que o resultado é
o número de folhas, n^(lg 3).

### 4.6 Método da substituição / telescopagem

Seja n = 2ᵏ (logo k = lg n). A recorrência vira:

```
T(2ᵏ) = 3·T(2ᵏ⁻¹) + c·2ᵏ
```

**Dividindo tudo por 3ᵏ:**
```
T(2ᵏ)/3ᵏ = 3·T(2ᵏ⁻¹)/3ᵏ + c·2ᵏ/3ᵏ
T(2ᵏ)/3ᵏ = T(2ᵏ⁻¹)/3ᵏ⁻¹ + c·(2/3)ᵏ
```

**Trocando variável:** seja `tₖ = T(2ᵏ)/3ᵏ`. Então
```
tₖ = tₖ₋₁ + c·(2/3)ᵏ
```

**Telescopando** (escrevendo cada termo em função do anterior até chegar em t₀):
```
tₖ   = tₖ₋₁ + c(2/3)ᵏ
tₖ₋₁ = tₖ₋₂ + c(2/3)ᵏ⁻¹
  ⋮
t₁   = t₀   + c(2/3)¹
─────────────────────────────  (somando tudo, os termos do meio se cancelam)
tₖ   = t₀ + c·Σ_{j=1}^{k} (2/3)ʲ
```

**Calculando:** `t₀ = T(2⁰)/3⁰ = T(1) = d`. A soma geométrica de razão 2/3 é
```
Σ_{j=1}^{k} (2/3)ʲ = (2/3)·(1 − (2/3)ᵏ)/(1 − 2/3) = 2·(1 − (2/3)ᵏ)
```
logo
```
tₖ = d + 2c·(1 − (2/3)ᵏ)
```

**Voltando para T,** multiplicando por 3ᵏ:
```
T(2ᵏ) = 3ᵏ·d + 2c·(3ᵏ − 2ᵏ)
```
Com 3ᵏ = 3^(lg n) = n^(lg 3) e 2ᵏ = n:
```
T(n) = d·n^(lg 3) + 2c·n^(lg 3) − 2cn = (2c + d)·n^(lg 3) − 2cn
```
É **o mesmo resultado da árvore**.

- **Limites:** `d·n^(lg 3) ≤ T(n) ≤ (2c + d)·n^(lg 3)`, então **T(n) = Θ(n^(lg 3))**.
- **Teste com k = 1:** pela recorrência, T(2) = 3d + 2c. Pela fórmula,
  T(2) = 3d + 2c(3 − 2) = 3d + 2c. ✓

### 4.7 Teorema Mestre

Para `T(n) = a·T(n/b) + f(n)`, compara-se f(n) com `n^(log_b a)`.

- a = 3 (subproblemas), b = 2 (fator de redução), f(n) = cn.
- `n^(log_b a) = n^(log₂ 3) ≈ n^1,585`.
- `f(n) = cn = n¹`, e 1 < 1,585. Existe ε = log₂3 − 1 ≈ 0,585 > 0 tal que
  `f(n) = O(n^(log₂3 − ε))`.
- **Caso 1** do Teorema Mestre: f é polinomialmente menor que n^(log_b a), e quem
  domina são as folhas.
- Portanto **T(n) = Θ(n^(log₂ 3))**. ✓

### 4.8 Conclusão e contagem para n = 1024

```
T(n) = Θ(n^(log₂ 3)) ≈ Θ(n^1,585)
```

**Multiplicações elementares.** O Karatsuba só multiplica dígitos nas folhas.
Então `M(n) = 3·M(n/2)`, com `M(1) = 1`, o que dá `M(n) = 3^(lg n) = n^(lg 3)`.

Para **n = 1024 = 2¹⁰**:

| Método | Fórmula | Multiplicações elementares |
|---|---|---|
| Clássica | n² = 1024² | **1.048.576** |
| D&C ingênua | 4^(lg n) = 4¹⁰ | **1.048.576** |
| Karatsuba | 3^(lg n) = 3¹⁰ | **59.049** |

O Karatsuba faz 1.048.576 / 59.049 ≈ **17,8 vezes menos** multiplicações elementares.

**No programa (base 10⁴):**
- 1024 dígitos decimais são 256 posições: a clássica fez **65.536 = 256²** e o
  Karatsuba ideal faria 3⁸ = 6.561.
- 1024 *posições* (4096 dígitos decimais): a clássica fez **1.048.576 = 1024²**,
  exatamente o valor teórico.
- O Karatsuba medido foi 110.309, cerca de 1,87 × 59.049. A diferença vem do dígito
  extra nas somas, explicado no item 5. O expoente continua 1,585.

---

## 5. Tamanhos que não são potência de 2

### 5.1 De onde vêm ⌈n/2⌉ e o "+1"

- **n ímpar:** não dá para cortar ao meio exatamente. O programa usa m = ⌊n/2⌋.
  A metade baixa x₀ fica com **⌊n/2⌋** dígitos e a alta x₁ com **⌈n/2⌉**.
  Exemplo: n = 5 dá x₀ com 2 dígitos e x₁ com 3.
- **Operandos de tamanhos diferentes:** o menor é completado com zeros à esquerda
  até ter o mesmo tamanho n do maior.
- **Dígito extra da soma:** x₁ e x₀ são menores que B^⌈n/2⌉, então
  ```
  x₁ + x₀ < 2·B^⌈n/2⌉ ≤ B^(⌈n/2⌉+1)
  ```
  A soma tem no máximo **⌈n/2⌉ + 1** dígitos, e o dígito extra é no máximo 1.
  Exemplo (base 10): x = 99, com x₁ = 9 e x₀ = 9, dá x₁ + x₀ = 18, que tem 2
  dígitos, enquanto as metades tinham 1.

### 5.2 A recorrência T(n) ≤ 3T(⌈n/2⌉ + 1) + cn

Os três subproblemas têm tamanhos:
- z₂ = x₁·y₁: ⌈n/2⌉ dígitos;
- z₀ = x₀·y₀: ⌊n/2⌋ dígitos;
- (x₁+x₀)(y₁+y₀): no máximo ⌈n/2⌉ + 1 dígitos.

T é **não decrescente** (multiplicar números maiores nunca é mais barato), e os três
tamanhos são ≤ ⌈n/2⌉ + 1. Então cada subproblema custa no máximo T(⌈n/2⌉ + 1):

```
T(n) ≤ 3·T(⌈n/2⌉ + 1) + cn
```
O termo cn continua o mesmo: são as mesmas operações lineares do item 4.3.

### 5.3 Por que a complexidade assintótica não muda

**Argumento 1: troca de variável.** Defina `S(n) = T(n + 2)`. Note que
`⌈(n+2)/2⌉ + 1 = ⌈n/2⌉ + 1 + 1 = ⌈n/2⌉ + 2`. Então:
```
S(n) = T(n + 2) ≤ 3·T(⌈(n+2)/2⌉ + 1) + c(n + 2)
                = 3·T(⌈n/2⌉ + 2) + c(n + 2)
                = 3·S(⌈n/2⌉) + c(n + 2)
                ≤ 3·S(⌈n/2⌉) + 2cn        (para n ≥ 2)
```
É a recorrência do item 4, só que com ⌈ ⌉, que não altera o Teorema Mestre.
Logo S(n) = O(n^(lg 3)), e
```
T(n) = S(n − 2) = O((n − 2)^(lg 3)) = O(n^(lg 3))
```
Ou seja, o "+1" só **desloca** n por uma constante, e isso não muda a ordem de
crescimento.

**Argumento 2: completar até a próxima potência de 2.** Para o ⌈ ⌉, seja N a menor
potência de 2 com N ≥ n. Então n ≤ N < 2n e, como T é não decrescente:
```
T(n) ≤ T(N) = O(N^(lg 3)) ≤ O((2n)^(lg 3)) = O(3·n^(lg 3)) = O(n^(lg 3))
```
porque (2n)^(lg 3) = 2^(lg 3)·n^(lg 3) = 3·n^(lg 3), e a constante 3 some no O.

**Limite inferior:** o algoritmo faz pelo menos 3 subproblemas de tamanho ⌊n/2⌋,
então T(n) ≥ 3T(⌊n/2⌋) + cn, o que dá Ω(n^(lg 3)). Juntando os dois:
**T(n) = Θ(n^(lg 3))**.

**Argumento 3, intuição pelo tamanho dos nós:** se um nó tem tamanho s, o filho tem
no máximo ⌈s/2⌉ + 1 ≤ s/2 + 1,5. Aplicando isso nível a nível:
```
sᵢ ≤ n/2ⁱ + 3
```
O "+1" se acumula, mas fica **limitado** a +3. Isso acrescenta só um número
**constante** de níveis à árvore, e portanto multiplica o número de folhas por uma
**constante**. O expoente lg 3 não muda.

### 5.4 Confirmação experimental

| Posições (n) | 3^(lg n) ideal | Karatsuba medido | Medido / ideal |
|---|---|---|---|
| 256 | 6.561 | 12.264 | 1,87 |
| 1024 | 59.049 | 110.309 | 1,87 |
| 4096 | 531.441 | 992.535 | 1,87 |

O fator é **constante (≈ 1,87)**, exatamente o que o argumento 3 prevê. A razão
M(2n)/M(n) medida é **3,000**, o valor teórico. Nos testes, com números cujas somas
nunca geram vai-um, a contagem deu **exatamente 3ᵏ**.

A ingênua também sente tamanhos que não são potência de 2. Com 1250 posições ela
fez 2.799.148 multiplicações, contra 1250² = 1.562.500, porque o preenchimento até
⌈n/2⌉ se repete em cada nível. Ainda assim fica abaixo de (2n)² = 4n², então
continua Θ(n²).

---

## 6. Karatsuba híbrido

### 6.1 A recorrência

Para subproblemas pequenos (n ≤ n0) usa-se a clássica, de custo c'n². Para os
grandes, o passo de Karatsuba:

```
T(n) = c'·n²                se n ≤ n0
T(n) = 3·T(n/2) + cn        se n > n0
```

### 6.2 Árvore, altura e número de folhas

Suponha n = n0·2ʰ. A árvore é igual à do Karatsuba, mas **para** quando o tamanho
chega a n0:

- **Altura:** n/2ʰ = n0, então 2ʰ = n/n0 e **h = lg(n/n0)**.
- **Número de folhas:** `3ʰ = 3^(lg(n/n0)) = (n/n0)^(lg 3)`.
- **Custo de cada folha:** c'·n0², a clássica sobre n0 dígitos.

| Nível i | Nº de nós | Tamanho | Custo do nível |
|---|---|---|---|
| 0 | 1 | n | cn |
| 1 | 3 | n/2 | (3/2)·cn |
| 2 | 9 | n/4 | (3/2)²·cn |
| i | 3ⁱ | n/2ⁱ | (3/2)ⁱ·cn |
| h (folhas) | (n/n0)^(lg 3) | n0 | (n/n0)^(lg 3) · c'n0² |

### 6.3 Soma e complexidade

```
Folhas:     (n/n0)^(lg 3) · c'·n0² = c'·n0^(2 − lg 3) · n^(lg 3)

Internos:   Σ_{i=0}^{h−1} (3/2)ⁱ·cn = 2cn·((3/2)ʰ − 1)
            com (3/2)ʰ = (n/n0)^(lg 3) / (n/n0) = (n/n0)^(lg 3 − 1)
            = 2c·n0^(1 − lg 3)·n^(lg 3) − 2cn

T(n) = [ c'·n0^(2 − lg 3) + 2c·n0^(1 − lg 3) ] · n^(lg 3) − 2cn
```

n0 é uma **constante** fixada antes da execução, então o colchete é uma constante K.
Com isso, `T(n) = K·n^(lg 3) − 2cn` e **T(n) = Θ(n^(lg 3))**. O limiar **não muda a
complexidade**: muda só a **constante** na frente de n^(lg 3).

**Conferência com o programa** (n = 4096 posições, n0 = 96): o tamanho cai como
4096 → 2048 → 1024 → 512 → 256 → 128 → 64, e 64 ≤ 96, então são h = 6 níveis e
**3⁶ = 729 folhas** de cerca de 64 a 65 dígitos.
- Previsão: 729 × 64,4² ≈ 3.020.000 multiplicações.
- Medido: **3.026.825**. ✓

### 6.4 Por que, na prática, o limiar reduz o tempo

A notação Θ esconde as constantes, mas o tempo real depende delas:

- **Clássica (c' pequeno):** o laço interno é só "multiplica, soma, guarda". Não
  aloca memória, não chama funções e usa bem a cache.
- **Karatsuba (c grande):** cada nó aloca vários vetores, copia metades, faz 2
  somas, 2 subtrações, 2 deslocamentos e 2 somas finais, e ainda paga a chamada
  recursiva.

Para n pequeno, `c'n²` é **menor** que o trabalho extra do Karatsuba. Descer a
recursão até n = 1 gasta muito tempo em nós minúsculos, que são a maioria: há
3^(lg n) folhas. O limiar corta os níveis mais baixos da árvore, justamente os
que têm mais nós.

**Dados de `resultados/limiar.csv`** (n = 16384 dígitos = 4096 posições):

| n0 | Tempo (ms) | Multiplicações elementares |
|---|---|---|
| 1 (Karatsuba puro) | 98,8 | 992.593 |
| 8 | 13,3 | 1.276.774 |
| 32 | 7,1 | 2.059.748 |
| **96** | **7,0** | 3.026.542 |
| 256 | 9,4 | 4.762.488 |

Com n0 = 96, o tempo caiu **14 vezes** em relação ao puro, mesmo fazendo **3 vezes
mais** multiplicações elementares. Fazer menos multiplicações não basta: o custo de
cada nó da recursão (c) pesa mais que o custo de cada multiplicação (c').

### 6.5 Relação entre n0 e as constantes c e c'

**Modelo de um passo:** num problema de tamanho n, compensa fazer **mais um nível**
de Karatsuba (em vez de usar a clássica direto) quando
```
3·c'·(n/2)² + cn  <  c'·n²
(3/4)·c'·n² + cn  <  c'·n²
cn  <  (1/4)·c'·n²
n   >  4c/c'
```
Então o limiar ideal fica perto de **n0 ≈ 4·c/c'**. Ele é **proporcional a c/c'**:
quanto mais cara for a parte linear do Karatsuba (c) em relação a uma operação do
laço da clássica (c'), maior deve ser n0.

**Modelo da árvore inteira:** minimizando o colchete K(n0) do item 6.3 (derivando em
n0 e igualando a zero), chega-se a n0* = [2(lg 3 − 1)/(2 − lg 3)]·(c/c') ≈ 2,8·c/c'.
De novo, proporcional a c/c'.

**O valor experimental:** o tempo ficou praticamente igual para n0 entre 32 e 96
posições, com o mínimo em torno de 64 a 96 (256 a 384 dígitos decimais). Com
n0 ≈ 4c/c', isso dá **c/c' ≈ 15 a 25**: na implementação, o trabalho linear do
Karatsuba custa cerca de 20 vezes mais por dígito que um passo da clássica. Faz
sentido, porque cada nó percorre os dados umas 10 vezes (cópias, somas,
subtrações, deslocamentos) e ainda aloca memória.

Perto do ótimo a curva é **plana** (32 a 96 dão tempos quase iguais), porque a
diferença entre os dois lados da desigualdade é pequena perto de n ≈ 4c/c'.

---

## 7. Validação experimental

### 7.1 Como os dados foram obtidos

- Pares aleatórios com exatamente n dígitos decimais, para n ∈ {2⁴ … 2¹⁴} ∪ {1000, 3000, 5000}.
- Todas as versões recebem **os mesmos pares**.
- 2 execuções de aquecimento são descartadas e são feitas 5 medidas por n. A tabela
  mostra a média.
- Todo resultado foi conferido com BigInteger: **100% corretos**.
- Arquivos: `resultados/resultados.csv`, `razoes.csv` e `limiar.csv`.

### 7.2 Tabela de tempo médio (ms)

| n (dígitos) | posições | Clássica | Ingênua | Karatsuba | Híbrido (n0=96) |
|---|---|---|---|---|---|
| 16 | 4 | 0,000051 | 0,00110 | 0,00160 | 0,000039 |
| 32 | 8 | 0,000110 | 0,00400 | 0,00407 | 0,000091 |
| 64 | 16 | 0,000402 | 0,0164 | 0,0133 | 0,000441 |
| 128 | 32 | 0,00225 | 0,0845 | 0,0664 | 0,00200 |
| 256 | 64 | 0,00740 | 0,233 | 0,130 | 0,00649 |
| 512 | 128 | 0,0303 | 1,05 | 0,488 | 0,0256 |
| 1000 | 250 | 0,131 | 5,53 | 2,82 | 0,115 |
| 1024 | 256 | 0,241 | 4,56 | 1,89 | 0,164 |
| 2048 | 512 | 0,730 | 28,3 | 6,53 | 0,427 |
| 3000 | 750 | 2,33 | 76,9 | 14,1 | 1,06 |
| 4096 | 1024 | 3,70 | 110,1 | 13,5 | 1,67 |
| 5000 | 1250 | 5,87 | 242,5 | 32,8 | 2,03 |
| 8192 | 2048 | 10,75 | 447,9 | 59,7 | 4,33 |
| 16384 | 4096 | 56,90 | 1472,0 | 156,4 | 12,86 |

### 7.3 Tabela de multiplicações elementares (média)

| n (dígitos) | posições | Clássica | Ingênua | Karatsuba | Híbrido (n0=96) |
|---|---|---|---|---|---|
| 16 | 4 | 16 | 16 | 16 | 16 |
| 32 | 8 | 64 | 64 | 50 | 64 |
| 64 | 16 | 256 | 256 | 152 | 256 |
| 128 | 32 | 1.024 | 1.024 | 458 | 1.024 |
| 256 | 64 | 4.096 | 4.096 | 1.375 | 4.096 |
| 512 | 128 | 16.384 | 16.384 | 4.095 | 12.417 |
| 1000 | 250 | 62.500 | 65.452 | 11.979 | 35.471 |
| 1024 | 256 | 65.536 | 65.536 | 12.264 | 37.277 |
| 2048 | 512 | 262.144 | 262.144 | 36.775 | 112.192 |
| 3000 | 750 | 562.500 | 849.556 | 70.248 | 239.067 |
| 4096 | 1024 | 1.048.576 | 1.048.576 | 110.309 | 335.930 |
| 5000 | 1250 | 1.562.500 | 2.799.148 | 164.900 | 498.990 |
| 8192 | 2048 | 4.194.304 | 4.194.304 | 330.827 | 1.008.950 |
| 16384 | 4096 | 16.777.216 | 16.777.216 | 992.535 | 3.026.825 |

O híbrido é igual à clássica até 256 dígitos, porque ali n ≤ n0 = 96 posições.

### 7.4 Como desenhar os gráficos log-log no caderno

**Por que log-log:** se T(n) ≈ K·nᵖ, tirando lg dos dois lados:
```
lg T = lg K + p · lg n
```
No gráfico de **lg T contra lg n**, cada algoritmo vira uma **reta**, e a
**inclinação dessa reta é o expoente p**.

**Montagem:**
- Eixo x: lg n, de 4 a 14 (n = 16 até 16384).
- Eixo y: lg do tempo em **nanossegundos**, de 5 a 31 (usar ns deixa todos os
  valores positivos).
- Marque os pontos das tabelas abaixo e ligue os pontos de cada algoritmo.

**Gráfico 1: tempo, lg T(ns).** Só as potências de 2.

| lg n | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Clássica | 5,7 | 6,8 | 8,7 | 11,1 | 12,9 | 14,9 | 17,9 | 19,5 | 21,8 | 23,4 | 25,8 |
| Ingênua | 10,1 | 12,0 | 14,0 | 16,4 | 17,8 | 20,0 | 22,1 | 24,8 | 26,7 | 28,7 | 30,5 |
| Karatsuba | 10,7 | 12,0 | 13,7 | 16,0 | 17,0 | 18,9 | 20,9 | 22,6 | 23,7 | 25,8 | 27,2 |
| Híbrido | 5,3 | 6,5 | 8,8 | 11,0 | 12,7 | 14,7 | 17,3 | 18,7 | 20,7 | 22,1 | 23,6 |

**Gráfico 2: multiplicações elementares, lg M.** O eixo y vai de 4 a 24.

| lg n | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Clássica e Ingênua | 4 | 6 | 8 | 10 | 12 | 14 | 16 | 18 | 20 | 22 | 24 |
| Karatsuba | 4,0 | 5,7 | 7,3 | 8,8 | 10,4 | 12,0 | 13,6 | 15,2 | 16,8 | 18,3 | 19,9 |
| Híbrido | 4 | 6 | 8 | 10 | 12 | 13,6 | 15,2 | 16,8 | 18,4 | 19,9 | 21,5 |

**O que se vê no gráfico 2:**
- **Clássica e ingênua:** a mesma reta, subindo **2 unidades** a cada unidade de x.
  Inclinação 2.
- **Karatsuba:** reta subindo cerca de **1,58** por unidade. Inclinação 1,585.
- **Híbrido:** igual à clássica até lg n = 8 e, a partir daí, com a inclinação do
  Karatsuba. Há uma "dobra" no limiar.

Para conferir: na clássica, lg M = 2·lg n − 4, porque M = (n/4)² com n em dígitos
decimais.

### 7.5 Razões T(2n)/T(n) e expoente estimado

Se T(n) ≈ K·nᵖ, então `T(2n)/T(n) = 2ᵖ` e portanto **p = lg(T(2n)/T(n))**.
- Teoria para expoente 2: razão 4.
- Teoria para expoente 1,585: razão 3.

| n → 2n | Clássica: razão (p) | Ingênua: razão (p) | Karatsuba: razão (p) | Híbrido: razão (p) |
|---|---|---|---|---|
| 512 → 1024 | 7,95 (2,99) | 4,33 (2,11) | 3,88 (1,96) | 6,41 (2,68) |
| 1024 → 2048 | 3,02 (1,60) | 6,20 (2,63) | 3,45 (1,79) | 2,60 (1,38) |
| 2048 → 4096 | 5,07 (2,34) | 3,89 (1,96) | 2,07 (1,05) | 3,92 (1,97) |
| 4096 → 8192 | 2,91 (1,54) | 4,07 (2,02) | 4,42 (2,14) | 2,59 (1,37) |
| 8192 → 16384 | 5,29 (2,40) | 3,29 (1,72) | 2,62 (1,39) | 2,97 (1,57) |
| **Contagem M(2n)/M(n)** | **4,000 (2,000)** | **4,000 (2,000)** | **3,000 (1,585)** | **3,000 (1,585)** |

**Leitura:**
- As razões de **contagem** batem **exatamente** com a teoria (4 e 3).
- As razões de **tempo** oscilam bastante de uma dobra para a outra. Medições de
  milissegundos sofrem com coleta de lixo, cache, compilação JIT e outros
  programas rodando, mas **oscilam em volta** do valor teórico. Por isso é melhor
  estimar o expoente com **vários pontos de uma vez**, como abaixo.

**Estimativas mais robustas:**

1. **Entre os extremos 1024 e 16384** (4 dobras): `p = lg(T(16384)/T(1024)) / 4`.
2. **Mínimos quadrados**: a reta que melhor passa pelos pontos com n ≥ 512 no
   gráfico log-log.

| Algoritmo | Teórico | p pelos extremos | p por mínimos quadrados | p pela contagem |
|---|---|---|---|---|
| Clássica | 2 | lg(235,9)/4 = **1,97** | 2,09 | **2,000** |
| Ingênua | 2 | lg(322,9)/4 = **2,08** | 2,12 | **2,000** |
| Karatsuba | 1,585 | lg(82,6)/4 = **1,59** | 1,65 | **1,584** |
| Híbrido | 1,585 | lg(78,3)/4 = **1,57** | 1,74* | **1,586** |

\* A regressão do híbrido sai mais alta porque inclui n = 512, onde ele ainda está
saindo do regime da clássica (expoente 2).

**Conclusão:** os expoentes medidos confirmam a teoria. A clássica e a ingênua
ficam perto de 2, e o Karatsuba e o híbrido perto de 1,585.

### 7.6 A partir de qual n o Karatsuba fica mais rápido que a clássica

- **Karatsuba híbrido (n0 = 96):** mais rápido a partir de **n = 512 dígitos
  decimais**, o primeiro tamanho em que ele de fato usa a recursão (128 posições
  > 96). Em 512 dígitos foram 0,0256 ms contra 0,0303 ms. A vantagem cresce com n
  e chega a **4,4 vezes** em 16384 dígitos (12,9 ms contra 56,9 ms).

- **Karatsuba puro:** **não** ficou mais rápido no intervalo medido. Mesmo fazendo
  17 vezes menos multiplicações, a constante c dele é grande demais (item 6.4).
  Mas a desvantagem **diminui** com n:

  | n | T_Karatsuba / T_clássica |
  |---|---|
  | 1024 | 7,85 |
  | 4096 | 3,65 |
  | 16384 | 2,75 |

  Pela teoria, a cada dobra de n a razão cai por um fator de
  2^(2 − 1,585) = 2^0,415 ≈ 1,33. Para ir de 2,75 a 1 são precisas
  lg(2,75)/lg(1,33) ≈ 3,5 dobras. Então o puro deve passar a clássica perto de
  **n ≈ 16384 · 2^3,5 ≈ 190.000 dígitos decimais**. É uma extrapolação, não foi
  medida.

- **Em número de multiplicações**, o Karatsuba já faz menos que a clássica a partir
  de n = 32 dígitos (50 contra 64). A diferença entre isso e o tempo mostra o peso
  das constantes escondidas pelo Θ.

---

## 8. Quadro-resumo

| Versão | Recorrência | Método de resolução | Tempo | Espaço | Profundidade máx. da recursão |
|---|---|---|---|---|---|
| Soma / Subtração | — (laço único) | Contagem direta: n voltas | **Θ(n)** | Θ(n) | — (sem recursão) |
| Deslocamento por Bᵐ | — (cópia) | Contagem direta: n + m cópias | **Θ(n + m)**, Θ(n) para m ≤ n | Θ(n + m) | — |
| Clássica | — (2 laços aninhados) | Somatório duplo Σᵢ Σⱼ 1 = n² | **Θ(n²)** | Θ(n) (vetor de 2n) | 0 (iterativa) |
| D&C ingênua | T(n) = 4T(n/2) + cn | Árvore de recursão + Teorema Mestre (caso 1) | **Θ(n²)** | Θ(n) | ⌈lg n⌉ |
| Karatsuba | T(n) = 3T(n/2) + cn, e no caso geral T(n) ≤ 3T(⌈n/2⌉+1) + cn | Árvore + série geométrica, telescopagem e Teorema Mestre (caso 1) | **Θ(n^(lg 3)) ≈ Θ(n^1,585)** | Θ(n) | lg n + O(1) |
| Karatsuba híbrido | T(n) = c'n² se n ≤ n0; 3T(n/2) + cn se n > n0 | Árvore truncada com (n/n0)^(lg 3) folhas | **Θ(n^(lg 3))**, com constante menor | Θ(n) | lg(n/n0) + O(1) |

**Justificativa do espaço Θ(n) nas versões recursivas:**
- A recursão é executada em profundidade: em cada momento só existe **um caminho**
  da raiz até o nó atual.
- Um nó no nível i guarda suas metades e seus resultados parciais, Θ(n/2ⁱ).
- Somando ao longo do caminho: `Σ c·n/2ⁱ ≤ c·n·(1 + 1/2 + 1/4 + …) = 2cn = Θ(n)`.
- A pilha de chamadas tem lg n quadros, o que também é O(n).
- Os vetores que já foram usados são liberados pelo coletor de lixo do Java. O total
  **alocado** ao longo da execução é maior (Θ(n²) na ingênua e Θ(n^(lg 3)) no
  Karatsuba), mas a memória **ocupada ao mesmo tempo** é Θ(n).

**Profundidade:**
- **Ingênua:** o tamanho cai de n para ⌈n/2⌉ a cada nível, então são ⌈lg n⌉ níveis.
  Para 4096 posições, 12 níveis.
- **Karatsuba:** lg n mais um número constante de níveis extras, por causa do dígito
  do vai-um (item 5.3: o tamanho fica limitado a n/2ⁱ + 3).
- **Híbrido:** para quando chega a n0. Para 4096 posições com n0 = 96, foram
  **6 níveis** (item 6.3).

**Resumo em uma frase:** dividir em 4 não melhora nada (Θ(n²)). Trocar uma
multiplicação por somas, como faz o Karatsuba, reduz o expoente de 2 para
lg 3 ≈ 1,585. Parar a recursão num limiar n0 não muda o expoente, mas reduz muito a
constante, e é isso que deixa o algoritmo rápido na prática.
