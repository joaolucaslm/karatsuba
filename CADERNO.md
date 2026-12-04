# Caderno: Parte II (versão para copiar à mão)

**Como usar este arquivo**
- Tudo que está **dentro dos blocos cinza** vai para o caderno.
- 📐 = **desenhar** (árvore, gráfico).
- `(opcional)` = só se sobrar espaço.
- No final há a lista do que **não** precisa ir para o caderno.
- A versão completa, com mais explicação, fica em `ANALISE.md`. Use para estudar e
  para o vídeo.

**Sugestão de páginas (cerca de 12):** item 1 (1 pág.) · item 2 (½) · item 3 (1½) ·
item 4 (3) · item 5 (1) · item 6 (1½) · item 7 (2½, com os gráficos) · item 8 (1).

---

## Topo da 1ª página: notação

```
NOTAÇÃO
 n    = nº de dígitos de cada número (na base B)
 B    = base (no meu programa B = 10⁴ → cada "dígito" guarda 4 algarismos)
 T(n) = tempo p/ multiplicar 2 números de n dígitos
 M(n) = nº de multiplicações elementares (dígito × dígito)
 c, c', d = constantes
 lg = log₂

 Obs: n na base 10⁴ = (nº de algarismos)/4 → só muda constante, o Θ é o mesmo
```

---

## 1) Operações auxiliares

```
1) OPERAÇÕES AUXILIARES

• SOMA (com vai-um)
  Percorro do dígito menos significativo p/ o mais significativo:
      s = a[i] + b[i] + vaiUm
      se s ≥ B → escrevo s − B  e  vaiUm = 1
      senão    → escrevo s      e  vaiUm = 0

  vaiUm é no máx. 1, pois  s ≤ (B−1) + (B−1) + 1 = 2B − 1 < 2B
  ⇒ resultado tem no máx. n + 1 dígitos

  Ex. (B = 10⁴):  [9999, 9999] + [1]
      i=0:  9999 + 1     = 10000 → escrevo 0, vai 1
      i=1:  9999 + 0 + 1 = 10000 → escrevo 0, vai 1
      sobrou 1 → [0, 0, 1] = 1 0000 0000 ✓

  Custo: o laço roda n vezes, cada volta faz nº constante (k) de operações
      T(n) = k·n + k₀
      T(n) ≤ (k + k₀)·n            → O(n)
      tenho que ler os n dígitos   → Ω(n)
      ∴ T_soma(n) = Θ(n)

• SUBTRAÇÃO (com empresta-um), exige a ≥ b
      s = a[i] − b[i] − empresta
      se s < 0 → escrevo s + B  e  empresta = 1
      senão    → escrevo s      e  empresta = 0

  Ex.:  [0, 0, 1] − [1]  (= 100000000 − 1)
      i=0:  0 − 1     = −1 → escrevo 9999, empresta 1
      i=1:  0 − 0 − 1 = −1 → escrevo 9999, empresta 1
      i=2:  1 − 0 − 1 =  0 → escrevo 0
      = [9999, 9999, 0] = 99999999 ✓

  Mesmo laço de n voltas ⇒ T_sub(n) = Θ(n)

• DESLOCAMENTO (× Bᵐ)
  Multiplicar por Bᵐ = colocar m zeros no final
  (igual na base 10: × 10³ = pôr 3 zeros)
      [1234] × B² = [0, 0, 1234]
  Só copio n dígitos + m zeros ⇒ Θ(n + m)
  Nas recursões m ≤ n ⇒ Θ(n)
  Obs: não multiplica dígito nenhum → não conta como mult. elementar

  CONCLUSÃO: soma, subtração e deslocamento são Θ(n).
  Em cada chamada da divisão e conquista uso uma quantidade FIXA dessas
  operações ⇒ a parte de "dividir + juntar" custa Θ(n) = cn
                                    ↑ esse é o cn das recorrências
```

---

## 2) Multiplicação clássica

```
2) MULTIPLICAÇÃO CLÁSSICA (método escolar)

  Cada dígito de x multiplica todos os dígitos de y (conta armada):
      para i = 0 até n−1
          para j = 0 até n−1
              r[i+j] += x[i]·y[j]  (+ vai-um)      ← 1 mult. elementar

  Ex. (base 10):      23
                    × 45
                    ----
                     115     ← 5·3 e 5·2
                    92       ← 4·3 e 4·2
                    ----
                    1035     → 4 multiplicações = 2·2 ✓

  Contagem:
      M(n) = Σᵢ₌₀ⁿ⁻¹ Σⱼ₌₀ⁿ⁻¹ 1 = Σᵢ₌₀ⁿ⁻¹ n = n·n = n²

  Os 2 laços sempre rodam inteiros (não existe melhor caso):
      T(n) = k·n² + k'·n + k₀
      ⇒ O(n²) e Ω(n²)
      ∴ T(n) = Θ(n²)    (exatamente n² mult. elementares)

  Obs. overflow: maior valor = (B−1) + (B−1)² + (B−1) = B² − 1
      com B = 10⁴ → 99.999.999 < 2³¹ ≈ 2,1·10⁹ → cabe em int ✓
```

---

## 3) Divisão e conquista ingênua

```
3) DIVISÃO E CONQUISTA INGÊNUA

• DECOMPOSIÇÃO (m = n/2)
      x = x₁·Bᵐ + x₀        x₁ = metade alta, x₀ = metade baixa
      y = y₁·Bᵐ + y₀
  Ex.: 1234 = 12·10² + 34 → x₁ = 12, x₀ = 34

      x·y = (x₁Bᵐ + x₀)(y₁Bᵐ + y₀)                    ← distributiva
          = x₁y₁·B²ᵐ + x₁y₀·Bᵐ + x₀y₁·Bᵐ + x₀y₀       ← Bᵐ·Bᵐ = B²ᵐ
          = x₁y₁·B²ᵐ + (x₁y₀ + x₀y₁)·Bᵐ + x₀y₀        ■  ← Bᵐ em evidência

  Ex.: 1234 × 5678
      x₁y₁ = 12·56 = 672        x₁y₀ = 12·78 = 936
      x₀y₁ = 34·56 = 1904       x₀y₀ = 34·78 = 2652
      672·10⁴ + (936 + 1904)·10² + 2652 = 7.006.652 ✓   (4 mults)

• RECORRÊNCIA
      4 multiplicações de tamanho n/2        → 4T(n/2)
      deslocamentos + somas p/ juntar        → Θ(n) = cn
      caso base: n = 1 → 1 mult. de dígitos  → T(1) = d

      T(n) = 4T(n/2) + cn
```

📐 **Desenhar a árvore:**

```
  nível 0:                  n                              → cn
                   /     /     \     \
  nível 1:      n/2    n/2    n/2    n/2                   → 4·c(n/2) = 2cn
                ////   ////   ////   ////
  nível 2:          16 nós de tamanho n/4                  → 16·c(n/4) = 4cn
  nível 3:          64 nós de tamanho n/8                  → 64·c(n/8) = 8cn
     ⋮
  nível i:          4ⁱ nós de tamanho n/2ⁱ                 → 2ⁱ·cn
     ⋮
  folhas:           4^(lg n) = n² nós de tamanho 1         → d·n²

   nível | nº de nós | tamanho | custo do nível
     0   |     1     |    n    |   cn
     1   |     4     |   n/2   |   2cn
     2   |    16     |   n/4   |   4cn
     3   |    64     |   n/8   |   8cn
     i   |    4ⁱ     |  n/2ⁱ   |   2ⁱ·cn
    lg n |    n²     |    1    |   d·n²
```

```
  Altura: n/2ʰ = 1 → 2ʰ = n → h = lg n
  Folhas: 4^(lg n) = (2²)^(lg n) = (2^(lg n))² = n²
  O custo DOBRA a cada nível (cn, 2cn, 4cn, ...)

• RESOLVENDO (somo os níveis)
      T(n) = cn·(1 + 2 + 4 + ... + 2^(lg n − 1)) + d·n²
                 └── PG de razão 2: soma = 2ᵏ − 1 ──┘
           = cn·(2^(lg n) − 1) + d·n²
           = cn·(n − 1) + d·n²
           = (c + d)·n² − cn
      ∴ T(n) = Θ(n²)

  Teorema Mestre: a = 4, b = 2, f(n) = cn
      n^(log_b a) = n^(log₂ 4) = n²
      f(n) = n¹ = O(n^(2−ε)) com ε = 1  → CASO 1  → T(n) = Θ(n²) ✓

  Mult. elementares: M(n) = 4M(n/2), M(1) = 1 → M(n) = 4^(lg n) = n²

  CONCLUSÃO: só dividir NÃO melhora nada!
      4 subproblemas de tamanho n/2 custam 4·(n/2)² = 4·n²/4 = n²
      → mesma complexidade da clássica
      Na prática é até mais lento (paga a recursão + as somas)
```

---

## 4) Karatsuba

```
4) KARATSUBA

• IDENTIDADE
      (x₁ + x₀)(y₁ + y₀) = x₁y₁ + x₁y₀ + x₀y₁ + x₀y₀
  passo x₁y₁ e x₀y₀ p/ o outro lado:
      x₁y₀ + x₀y₁ = (x₁ + x₀)(y₁ + y₀) − x₁y₁ − x₀y₀        ■

• POR QUE SÓ 3 MULTIPLICAÇÕES?
  x₁y₁ e x₀y₀ eu já preciso calcular de qualquer jeito.
  Então o termo do meio sai com só MAIS UMA multiplicação:
      z₂ = x₁·y₁                           (mult. 1)
      z₀ = x₀·y₀                           (mult. 2)
      z₁ = (x₁ + x₀)(y₁ + y₀) − z₂ − z₀    (mult. 3)
      x·y = z₂·B²ᵐ + z₁·Bᵐ + z₀
  → troco 1 multiplicação (cara) por somas/subtrações (baratas, Θ(n))

  Ex.: 1234 × 5678
      z₂ = 12·56 = 672
      z₀ = 34·78 = 2652
      (12 + 34)(56 + 78) = 46·134 = 6164
      z₁ = 6164 − 672 − 2652 = 2840          (= 936 + 1904 ✓)
      672·10⁴ + 2840·10² + 2652 = 7.006.652 ✓    → só 3 mults!

  Obs. sinal: (x₁+x₀)(y₁+y₀) = z₂ + z₀ + (x₁y₀ + x₀y₁) ≥ z₂ + z₀
              ⇒ z₁ nunca dá negativo

• RECORRÊNCIA
      3 multiplicações de tamanho n/2  → 3T(n/2)
      De onde vem o cn (tudo Θ(n), em quantidade fixa):
          - separar x₁, x₀, y₁, y₀
          - 2 somas: x₁ + x₀ e y₁ + y₀
          - 2 subtrações: − z₂ − z₀
          - 2 deslocamentos: · B²ᵐ e · Bᵐ
          - 2 somas finais
      ≈ 10 operações Θ(n) → cn

      T(n) = 3T(n/2) + cn ,    T(1) = d
```

📐 **Desenhar a árvore:**

```
  nível 0:                n                          → cn
                      /   |   \
  nível 1:         n/2   n/2   n/2                   → 3·c(n/2) = (3/2)cn
                  / | \  / | \  / | \
  nível 2:          9 nós de tamanho n/4             → 9·c(n/4) = (9/4)cn
  nível 3:          27 nós de tamanho n/8            → 27·c(n/8) = (27/8)cn
     ⋮
  nível i:          3ⁱ nós de tamanho n/2ⁱ           → (3/2)ⁱ·cn
     ⋮
  folhas:   3^(lg n) = n^(lg 3) nós de tamanho 1     → d·n^(lg 3)

   nível | nº de nós | tamanho | custo do nível
     0   |     1     |    n    |   cn
     1   |     3     |   n/2   |   (3/2)cn
     2   |     9     |   n/4   |   (9/4)cn
     3   |    27     |   n/8   |   (27/8)cn
     i   |    3ⁱ     |  n/2ⁱ   |   (3/2)ⁱ·cn
    lg n | n^(lg 3)  |    1    |   d·n^(lg 3)
```

```
• ALTURA E FOLHAS
      altura: n/2ʰ = 1 → h = lg n
      folhas: 3^(lg n) = n^(lg 3)        (propriedade a^(lg c) = c^(lg a))
          prova: lg(3^(lg n)) = lg n · lg 3 = lg(n^(lg 3)) ✓
      n^(lg 3) ≈ n^1,585

• SOMA DOS NÍVEIS (PG de razão q = 3/2)
      1 + q + q² + ... + q^(h−1) = (qʰ − 1)/(q − 1)

      níveis internos = cn·((3/2)^(lg n) − 1)/(3/2 − 1)
                      = 2cn·((3/2)^(lg n) − 1)
      mas (3/2)^(lg n) = 3^(lg n)/2^(lg n) = n^(lg 3)/n
                      = 2cn·(n^(lg 3)/n − 1)
                      = 2c·n^(lg 3) − 2cn

      T(n) = 2c·n^(lg 3) − 2cn + d·n^(lg 3)       ← internos + folhas
           = (2c + d)·n^(lg 3) − 2cn
      ∴ T(n) = Θ(n^(lg 3))

  Obs: razão 3/2 > 1 → os níveis de baixo pesam mais → as FOLHAS dominam
```

```
• SUBSTITUIÇÃO / TELESCOPAGEM  (n = 2ᵏ, k = lg n)
      T(2ᵏ) = 3T(2ᵏ⁻¹) + c·2ᵏ

  divido tudo por 3ᵏ:
      T(2ᵏ)/3ᵏ = T(2ᵏ⁻¹)/3ᵏ⁻¹ + c·(2/3)ᵏ

  chamo tₖ = T(2ᵏ)/3ᵏ:
      tₖ   = tₖ₋₁ + c(2/3)ᵏ
      tₖ₋₁ = tₖ₋₂ + c(2/3)ᵏ⁻¹
        ⋮
      t₁   = t₀   + c(2/3)¹
  somo tudo (o meio cancela):
      tₖ = t₀ + c·[(2/3) + (2/3)² + ... + (2/3)ᵏ]

      t₀ = T(1)/3⁰ = d
      PG: (2/3)·(1 − (2/3)ᵏ)/(1 − 2/3) = 2·(1 − (2/3)ᵏ)
      tₖ = d + 2c·(1 − (2/3)ᵏ)

  volto p/ T (multiplico por 3ᵏ):
      T(2ᵏ) = d·3ᵏ + 2c·(3ᵏ − 2ᵏ)
  como 3ᵏ = n^(lg 3) e 2ᵏ = n:
      T(n) = (2c + d)·n^(lg 3) − 2cn        ← igual ao da árvore ✓

      d·n^(lg 3) ≤ T(n) ≤ (2c + d)·n^(lg 3)  ⇒  T(n) = Θ(n^(lg 3))

  (opcional) teste k = 1: recorrência → T(2) = 3d + 2c
                          fórmula     → 3d + 2c(3 − 2) = 3d + 2c ✓
```

```
• TEOREMA MESTRE:  T(n) = a·T(n/b) + f(n)
      a = 3, b = 2, f(n) = cn
      n^(log_b a) = n^(log₂ 3) ≈ n^1,585
      f(n) = n¹ e 1 < 1,585 → f(n) = O(n^(log₂3 − ε)), ε ≈ 0,585
      → CASO 1 → T(n) = Θ(n^(log₂ 3)) ✓

• CONCLUSÃO:  T(n) = Θ(n^(log₂ 3)) ≈ Θ(n^1,585)

• CONTA PARA n = 1024 = 2¹⁰
      clássica:  n² = 1024² = 1.048.576 multiplicações
      Karatsuba: M(n) = 3M(n/2) → 3^(lg n) = 3¹⁰ = 59.049 multiplicações
      1.048.576 / 59.049 ≈ 17,8 → o Karatsuba faz ~18x menos
```

---

## 5) Tamanhos que não são potência de 2

```
5) TAMANHOS QUE NÃO SÃO POTÊNCIA DE 2

• Problema 1: n ímpar → não divide ao meio certinho
      divido em ⌊n/2⌋ (parte baixa) e ⌈n/2⌉ (parte alta)
      ex.: n = 5 → x₀ com 2 dígitos, x₁ com 3
      tamanhos diferentes → completo o menor com zeros à esquerda

• Problema 2: a soma pode ganhar 1 dígito
      x₁, x₀ < B^⌈n/2⌉  →  x₁ + x₀ < 2·B^⌈n/2⌉ ≤ B^(⌈n/2⌉+1)
      ⇒ x₁ + x₀ tem no máx. ⌈n/2⌉ + 1 dígitos
      ex. (base 10): 99 → 9 + 9 = 18 (2 dígitos; as metades tinham 1)

• Tamanho dos 3 subproblemas:
      z₂ → ⌈n/2⌉      z₀ → ⌊n/2⌋      (x₁+x₀)(y₁+y₀) → até ⌈n/2⌉ + 1
  T é crescente (número maior nunca custa menos) → todos ≤ T(⌈n/2⌉ + 1):

      T(n) ≤ 3T(⌈n/2⌉ + 1) + cn

• Por que a complexidade NÃO muda:
  Troca de variável: S(n) = T(n + 2)
      ⌈(n+2)/2⌉ + 1 = ⌈n/2⌉ + 2
      S(n) = T(n + 2) ≤ 3T(⌈n/2⌉ + 2) + c(n + 2)
                      = 3S(⌈n/2⌉) + c(n + 2)
                      ≤ 3S(⌈n/2⌉) + 2cn
  → é a recorrência do item 4 (o ⌈ ⌉ não muda o Teorema Mestre)
  → S(n) = O(n^(lg 3))
  → T(n) = S(n − 2) = O((n − 2)^(lg 3)) = O(n^(lg 3))
  ainda são 3 subproblemas de tamanho ≥ ⌊n/2⌋ → Ω(n^(lg 3))
  ∴ T(n) = Θ(n^(lg 3)): o "+1" só desloca n por uma constante

  Intuição: tamanho no nível i ≤ n/2ⁱ + 3 → o +1 não acumula sem limite,
  só acrescenta poucos níveis → nº de folhas × constante → expoente igual

  No experimento: o Karatsuba fez ≈ 1,87 × 3^(lg n) mults em TODOS os
  tamanhos (constante!) e M(2n)/M(n) = 3,000 → expoente 1,585 mantido ✓
```

---

## 6) Karatsuba híbrido

```
6) KARATSUBA HÍBRIDO

• RECORRÊNCIA
      T(n) = c'n²              se n ≤ n0     (usa a clássica)
      T(n) = 3T(n/2) + cn      se n > n0

• ÁRVORE: igual à do Karatsuba, mas PARA quando chega em n0
      altura: n/2ʰ = n0 → h = lg(n/n0)
      folhas: 3ʰ = 3^(lg(n/n0)) = (n/n0)^(lg 3)
      custo de cada folha: c'·n0²

• SOMA
      folhas   = (n/n0)^(lg 3) · c'n0² = c'·n0^(2 − lg 3) · n^(lg 3)
      internos = 2cn·((3/2)ʰ − 1),  com (3/2)ʰ = (n/n0)^(lg 3 − 1)
               = 2c·n0^(1 − lg 3) · n^(lg 3) − 2cn

      T(n) = [ c'·n0^(2 − lg 3) + 2c·n0^(1 − lg 3) ] · n^(lg 3) − 2cn
             └──────────────── K (constante) ───────────────┘
  n0 é fixo → K é constante
  ∴ T(n) = Θ(n^(lg 3)) → o limiar NÃO muda a complexidade, só a constante

  (opcional) conferindo no programa: n = 4096 posições, n0 = 96
      4096 → 2048 → 1024 → 512 → 256 → 128 → 64 (≤ 96, para)
      h = 6 → 3⁶ = 729 folhas de ~64 dígitos
      729 × 64² ≈ 3,0 milhões de mults; medido: 3.026.825 ✓

• POR QUE FICA MAIS RÁPIDO NA PRÁTICA
  - clássica: laço simples (multiplica e soma), sem alocar memória → c' pequeno
  - Karatsuba: cada chamada aloca vetores, copia, soma, subtrai... → c grande
  - p/ n pequeno: c'n² < trabalho extra do Karatsuba
  - a maioria dos nós da árvore está nos níveis de baixo (n^(lg 3) folhas)
    → cortar esses níveis economiza muito

  Experimento (n = 16384):  n0 = 1 (puro) → 98,8 ms
                            n0 = 96       →  7,0 ms   (14x mais rápido!)
  mesmo fazendo 3x MAIS multiplicações (3,0 milhões contra 1,0 milhão)

• RELAÇÃO DE n0 COM c E c'
  Vale a pena descer mais 1 nível de Karatsuba quando:
      3·c'(n/2)² + cn < c'n²
      (3/4)c'n² + cn  < c'n²
      cn < (1/4)c'n²
      n  > 4c/c'
  ⇒ n0 ≈ 4c/c'   (quanto maior c/c', maior o n0)

  Experimental: melhor n0 ≈ 64 a 96 posições
      → c/c' ≈ 64/4 = 16 até 96/4 = 24 → c ≈ 20·c'
  Ou seja: o trabalho linear do Karatsuba custa ~20x mais por dígito que um
  passo da clássica (faz sentido: ~10 passadas no vetor + alocação)
  Perto do ótimo a curva fica "plana" (32, 64 e 96 dão quase o mesmo tempo)
```

---

## 7) Validação experimental

```
7) VALIDAÇÃO EXPERIMENTAL

Como medi: pares aleatórios com n dígitos, os mesmos p/ todas as versões,
2 execuções de aquecimento descartadas + média de 5 execuções.
Todos os resultados conferidos com BigInteger ✓

TABELA 1: tempo médio (ms)
      n    | clássica | ingênua | Karatsuba | híbrido (n0=96)
     256   |  0,0074  |  0,233  |   0,130   |   0,0065
     512   |  0,030   |  1,05   |   0,488   |   0,026
    1000   |  0,131   |  5,53   |   2,82    |   0,115
    1024   |  0,241   |  4,56   |   1,89    |   0,164
    2048   |  0,730   |  28,3   |   6,53    |   0,427
    3000   |  2,33    |  76,9   |   14,1    |   1,06
    4096   |  3,70    |  110    |   13,5    |   1,67
    5000   |  5,87    |  243    |   32,8    |   2,03
    8192   |  10,8    |  448    |   59,7    |   4,33
   16384   |  56,9    |  1472   |   156     |   12,9

TABELA 2: multiplicações elementares
      n    | clássica   | ingênua    | Karatsuba | híbrido
     256   |      4.096 |      4.096 |     1.375 |     4.096
    1024   |     65.536 |     65.536 |    12.264 |    37.277
    4096   |  1.048.576 |  1.048.576 |   110.309 |   335.930
    5000   |  1.562.500 |  2.799.148 |   164.900 |   498.990
   16384   | 16.777.216 | 16.777.216 |   992.535 | 3.026.825
  (n em algarismos decimais; na base 10⁴ são n/4 posições:
   ex.: 1024 → 256 posições → 256² = 65.536)
```

📐 **Desenhar os 2 gráficos log-log:**

```
Por que log-log: se T(n) ≈ K·nᵖ → lg T = lg K + p·lg n
→ vira uma RETA, e a inclinação da reta é o expoente p

GRÁFICO 1: tempo  (eixo x = lg n, de 4 a 14 / eixo y = lg T em ns, de 5 a 31)
   lg n      |  4    6    8    10    12    14
   clássica  | 5,7  8,7  12,9  17,9  21,8  25,8
   ingênua   | 10,1 14,0 17,8  22,1  26,7  30,5
   Karatsuba | 10,7 13,7 17,0  20,9  23,7  27,2
   híbrido   | 5,3  8,8  12,7  17,3  20,7  23,6

GRÁFICO 2: multiplicações  (eixo x = lg n / eixo y = lg M, de 4 a 24)
   lg n               |  4    6    8    10    12    14
   clássica e ingênua |  4    8    12   16    20    24    (inclinação 2)
   Karatsuba          | 4,0  7,3  10,4  13,6  16,8  19,9  (inclinação ≈ 1,58)
   híbrido            |  4    8    12   15,2  18,4  21,5  (dobra no n0)
```

```
• ESTIMANDO O EXPOENTE
      T(2n)/T(n) = 2ᵖ  →  p = lg( T(2n)/T(n) )
      teoria: p = 2 → razão 4;   p = 1,585 → razão 3

  As razões de tempo de uma dobra p/ outra oscilam bastante (cache, coleta
  de lixo, JIT do Java...), então uso os extremos 1024 → 16384 (4 dobras):
      p = lg( T(16384)/T(1024) ) / 4

      clássica : lg(56,9 / 0,241) / 4 = lg(236) / 4  = 1,97   (teórico 2)
      ingênua  : lg(1472 / 4,56)  / 4 = lg(323) / 4  = 2,08   (teórico 2)
      Karatsuba: lg(156 / 1,89)   / 4 = lg(82,6) / 4 = 1,59   (teórico 1,585)
      híbrido  : lg(12,9 / 0,164) / 4 = lg(78,3) / 4 = 1,57   (teórico 1,585)

  Pela contagem: M(2n)/M(n) = 4,000 (clássica/ingênua) e 3,000 (Karatsuba)
      → p = 2,000 e 1,585 EXATOS ✓

• A PARTIR DE QUAL n O KARATSUBA GANHA DA CLÁSSICA?
  - Híbrido: a partir de n = 512 dígitos (0,026 ms contra 0,030 ms)
             em 16384 já é 4,4x mais rápido
  - Puro: NÃO ganhou até 16384 (156 ms contra 57 ms), mesmo fazendo
          17x menos multiplicações
      mas a diferença cai:  T_Kar/T_clás = 7,9 (1024) → 3,7 (4096) → 2,7 (16384)
      cada dobra divide essa razão por 2^(2 − 1,585) ≈ 1,33
      → faltam lg(2,75)/lg(1,33) ≈ 3,5 dobras
      → n ≈ 16384 · 2^3,5 ≈ 190.000 dígitos (estimativa)
  - Lição: o Θ esconde as constantes; o puro tem c muito grande
```

---

## 8) Quadro-resumo

Dica: faça esta tabela com a folha **deitada** ou use duas páginas.

```
8) QUADRO-RESUMO

 Versão    | Recorrência            | Método            | Tempo       | Espaço | Profundidade
 ----------|------------------------|-------------------|-------------|--------|----------------
 Soma/Sub  | — (1 laço)             | contagem direta   | Θ(n)        | Θ(n)   | — (sem recursão)
 Desloc.   | — (cópia)              | contagem direta   | Θ(n)        | Θ(n)   | — (sem recursão)
 Clássica  | — (2 laços)            | ΣΣ 1 = n²         | Θ(n²)       | Θ(n)   | 0 (iterativa)
 Ingênua   | T(n) = 4T(n/2) + cn    | árvore + Mestre   | Θ(n²)       | Θ(n)   | lg n
           |                        | (caso 1)          |             |        |
 Karatsuba | T(n) = 3T(n/2) + cn    | árvore + PG,      | Θ(n^1,585)  | Θ(n)   | lg n + O(1)
           | (geral: ≤ 3T(⌈n/2⌉+1)  | telescopagem,     |             |        |
           |  + cn)                 | Mestre (caso 1)   |             |        |
 Híbrido   | c'n² se n ≤ n0         | árvore cortada    | Θ(n^1,585)  | Θ(n)   | lg(n/n0) + O(1)
           | 3T(n/2) + cn se n > n0 | em n0             |             |        |

 Espaço Θ(n): a recursão desce em profundidade, só existe 1 caminho por vez;
   o nível i guarda Θ(n/2ⁱ) → n + n/2 + n/4 + ... ≤ 2n = Θ(n)

 RESUMO: dividir em 4 não ajuda (n²); trocar 1 multiplicação por somas
 (Karatsuba) cai p/ n^1,585; o limiar n0 não muda o expoente, mas reduz
 muito a constante → é o que deixa rápido na prática.
```

---

## O que NÃO precisa ir para o caderno

Isso está no `ANALISE.md` só como apoio. Pode deixar de fora:

| Tirar | Por quê |
|---|---|
| Nomes de classes e métodos Java, nomes de arquivos `.csv` | O caderno é análise, não código |
| Pseudocódigo completo com `vaiUm ← 0` etc. | A descrição curta do item 1 basta |
| Tabelas completas com 14 linhas (n = 16 até 128) | Em n pequeno os tempos são minúsculos; as linhas de 256 para cima mostram tudo |
| Tabela das razões T(2n)/T(n) dobra a dobra | Basta dizer que oscilam e usar os extremos |
| Mínimos quadrados (regressão) | O método dos extremos já estima o expoente |
| Argumento da "próxima potência de 2" no item 5 | A troca S(n) = T(n+2) já prova |
| Fórmula da derivada n0* ≈ 2,8·c/c' no item 6 | O modelo de um passo (n0 ≈ 4c/c') é mais simples e suficiente |
| Coletor de lixo e memória total alocada | Basta a justificativa curta do espaço Θ(n) |
| Definições de O, Ω, Θ | Só se o professor costuma cobrar |
