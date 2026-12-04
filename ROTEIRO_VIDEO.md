# Roteiro do vídeo (máximo 10 min, meta 9 min 30 s)

**Como usar**
- 🎥 **Tela** = o que mostrar. 🗣 **Fala** = o que dizer.
- As palavras em **negrito** na fala são os pontos que não podem faltar.
- Não leia palavra por palavra. Leia o roteiro duas vezes e depois fale com suas
  palavras, olhando só os negritos. Isso soa mais natural e fica mais rápido.
- Em média se fala cerca de 140 palavras por minuto. Se passar do tempo de algum
  bloco, corte primeiro o que está marcado `(cortável)`.

**Antes de gravar**
- Deixe o caderno aberto na página do item 1, o terminal aberto na pasta do
  projeto e o IntelliJ com `Karatsuba.java` aberto.
- Compile antes, para não perder tempo no vídeo:
  ```powershell
  $jdk = "$env:USERPROFILE\.jdks\ms-21.0.12\bin"
  & "$jdk\javac.exe" -encoding UTF-8 -d out src\*.java
  ```
- Para gravar: OBS Studio ou a Barra de Jogo do Windows (`Win + G`) para a tela.
  Para o caderno, celular apoiado em cima da folha, ou a câmera do notebook.

---

## Bloco 0: Abertura (0:00 – 0:25)

🎥 **Tela:** você (ou a primeira página do caderno).

🗣 **Fala:**
> Olá, eu sou [nome], da disciplina [disciplina]. Este é o trabalho AV-3, sobre
> **multiplicação de inteiros grandes**. Implementei em Java **quatro versões**: a
> clássica, a divisão e conquista ingênua, o **Karatsuba** e o Karatsuba híbrido.
> Primeiro mostro rapidamente o programa e depois faço a **análise de complexidade**
> de cada uma.

---

## Bloco 1: O programa (0:25 – 1:50)

🎥 **Tela:** o README no trecho "Representação do inteiro grande" (o desenho do vetor).

🗣 **Fala:**
> O inteiro grande é um **vetor de dígitos na base 10⁴**: cada posição guarda 4
> algarismos, do menos significativo para o mais significativo. Por exemplo,
> 123456789012 vira [9012, 5678, 1234].
>
> Escolhi **10⁴ por causa do overflow**. O maior valor numa conta intermediária é
> B² − 1, ou seja, 99.999.999, que cabe num int. Com 10⁵ já estouraria. E por ser
> potência de 10, converter de e para decimal é simples.

🎥 **Tela:** `Karatsuba.java`, no método `multiplicarRec`.

🗣 **Fala:**
> Sobre essa representação fiz a soma com vai-um, a subtração com empresta-um e o
> deslocamento, que é multiplicar por Bᵐ colocando zeros. Este é o Karatsuba: ele
> corta cada número em **metade alta e metade baixa** e faz **três chamadas
> recursivas**.
>
> Três decisões que o enunciado pede para documentar:
> - Quando os tamanhos são diferentes, eu **completo com zeros à esquerda**.
> - Quando n é ímpar, divido em **⌊n/2⌋ e ⌈n/2⌉**.
> - Quando a soma x₁ + x₀ ganha um dígito, eu deixo e a recursão segue com esse
>   tamanho.
>
> A subtração do Karatsuba **nunca fica negativa**, então não precisei de sinal.

---

## Bloco 2: Demonstração (1:50 – 2:35)

🎥 **Tela:** o terminal. Rode os dois comandos:
```powershell
& "$jdk\java.exe" -cp out Main teste
& "$jdk\java.exe" -cp out Main manual 12345678901234567890 98765432109876543210
```

🗣 **Fala:**
> Aqui rodo os testes: são **quase 10 mil verificações, todas conferidas com
> BigInteger**, que só uso para validar. Zero falhas.
>
> Agora multiplico dois números de 20 dígitos com as quatro versões. Todas dão o
> **mesmo resultado** e ele confere com o BigInteger. O programa também **conta as
> multiplicações elementares** e mede o tempo de cada versão.
>
> Para o experimento, gerei pares aleatórios de 16 até 16384 dígitos, mais 1000,
> 3000 e 5000. Descarto as primeiras execuções por causa do aquecimento da JVM e
> tiro a média de 5. Os resultados aparecem no item 7.

---

## Bloco 3: Itens 1 e 2, auxiliares e clássica (2:35 – 3:15)

🎥 **Tela:** caderno, páginas dos itens 1 e 2.

🗣 **Fala:**
> Item 1. A **soma** percorre os n dígitos uma vez, e cada volta faz um número
> constante de operações. O vai-um é no máximo 1, porque a soma de dois dígitos
> mais 1 é menor que 2B. Então a soma é **Θ(n)**. A subtração é o mesmo laço, e o
> deslocamento só copia o vetor: **as três são Θ(n)**. Esse é o **cn** que aparece
> nas recorrências.
>
> Item 2. Na **clássica**, cada dígito de x multiplica todos os de y: são dois laços
> de n voltas, o que dá **exatamente n² multiplicações**, sempre. Então é
> **Θ(n²)**.

---

## Bloco 4: Item 3, D&C ingênua (3:15 – 4:25)

🎥 **Tela:** caderno, item 3: a fórmula, depois a árvore.

🗣 **Fala:**
> Item 3. Escrevo x = x₁·Bᵐ + x₀ e faço o mesmo com y. Aplicando a distributiva,
> x·y = **x₁y₁·B²ᵐ + (x₁y₀ + x₀y₁)·Bᵐ + x₀y₀**. São **4 multiplicações de tamanho
> n/2**, mais somas e deslocamentos, que custam cn. Então
> **T(n) = 4T(n/2) + cn**.

🎥 **Tela:** aponte os níveis da árvore.

> Na árvore: o nível 0 tem 1 nó e custo cn. O nível 1 tem 4 nós de n/2, custo 2cn.
> O nível 2 tem 16 nós, custo 4cn. **O custo dobra a cada nível.** A altura é
> **lg n**, e as folhas são 4^(lg n) = **n²**. Somando a PG, dá **Θ(n²)**. O Teorema
> Mestre confirma: a = 4, b = 2, n^(log₂4) = n², caso 1.
>
> Conclusão: **só dividir não melhora nada**. Quatro problemas de metade do tamanho
> custam 4 vezes n²/4, que é n² de novo.

---

## Bloco 5: Item 4, Karatsuba (4:25 – 6:40). É o mais importante.

🎥 **Tela:** caderno, a identidade e os z₂, z₁, z₀.

🗣 **Fala:**
> Item 4, o Karatsuba. Expandindo (x₁ + x₀)(y₁ + y₀), aparecem os quatro produtos.
> Passando x₁y₁ e x₀y₀ para o outro lado: **x₁y₀ + x₀y₁ = (x₁+x₀)(y₁+y₀) − x₁y₁ −
> x₀y₀**.
>
> A ideia é que **x₁y₁ e x₀y₀ eu já calculo de qualquer jeito**. Então o termo do
> meio sai com **uma multiplicação só**. São **3 em vez de 4**: troquei uma
> multiplicação, que é cara, por somas e subtrações, que são Θ(n).
>
> `(cortável)` Por exemplo, 1234 × 5678: 12 × 56 = 672, 34 × 78 = 2652,
> 46 × 134 = 6164, e 6164 − 672 − 2652 = 2840. O resultado é 7.006.652, com só 3
> multiplicações.
>
> O cn vem das duas somas, das duas subtrações, dos deslocamentos e das somas
> finais: um número fixo de operações Θ(n). Então **T(n) = 3T(n/2) + cn**.

🎥 **Tela:** a árvore do Karatsuba.

> Na árvore, cada nível tem **3 vezes mais nós**, cada um com **metade do tamanho**,
> então o custo do nível é **(3/2)ⁱ·cn**. A altura é **lg n** e as folhas são
> **3^(lg n) = n^(lg 3)**. Somando a **série geométrica de razão 3/2**, dá
> (2c + d)·n^(lg 3) − 2cn, ou seja, **Θ(n^(lg 3))**. Como a razão é maior que 1,
> **as folhas dominam**.

🎥 **Tela:** a telescopagem, depois o Teorema Mestre.

> Pela **telescopagem**, com n = 2ᵏ, divido a recorrência por 3ᵏ. Cada termo vira o
> anterior mais c·(2/3)ᵏ. Somando tudo, os termos do meio se cancelam e sobra uma PG
> de razão 2/3. Voltando, chego **na mesma fórmula da árvore**.
>
> E pelo **Teorema Mestre**: a = 3, b = 2, n^(log₂3) ≈ n^1,585. Como f(n) = n é
> menor, é o **caso 1**. Logo **T(n) = Θ(n^1,585)**.
>
> Para **n = 1024**: a clássica faz 1024², que é **1.048.576** multiplicações. O
> Karatsuba faz 3¹⁰, que é **59.049**: **quase 18 vezes menos**.

---

## Bloco 6: Item 5, tamanhos que não são potência de 2 (6:40 – 7:20)

🎥 **Tela:** caderno, item 5.

🗣 **Fala:**
> Item 5. Se n é ímpar, divido em **⌊n/2⌋ e ⌈n/2⌉**. E a soma x₁ + x₀ pode ganhar
> **um dígito**: 99 vira 9 + 9 = 18. Então o maior subproblema tem ⌈n/2⌉ + 1 dígitos,
> e **T(n) ≤ 3T(⌈n/2⌉ + 1) + cn**.
>
> Isso **não muda a complexidade**. Chamando S(n) = T(n + 2), volta a ser a mesma
> recorrência, então o +1 só **desloca n por uma constante**. No experimento, o
> Karatsuba fez sempre cerca de **1,87 vezes 3^(lg n)**: a constante é a mesma em
> todo tamanho, e o expoente continua 1,585.

---

## Bloco 7: Item 6, híbrido (7:20 – 8:15)

🎥 **Tela:** caderno, item 6.

🗣 **Fala:**
> Item 6, o híbrido. Se **n ≤ n0, uso a clássica**, com custo c'n². Senão, uso o
> Karatsuba. A árvore **para no n0**: a altura é lg(n/n0) e as folhas são
> (n/n0)^(lg 3). Somando, dá uma **constante vezes n^(lg 3)**. Então **continua
> Θ(n^1,585)**: o limiar não muda o expoente, **só a constante**.
>
> Na prática ajuda muito: a clássica tem **constante pequena**, é só um laço,
> enquanto o Karatsuba aloca vetores, copia, soma e subtrai em cada chamada. Em
> 16384 dígitos, o puro levou **98,8 ms** e o híbrido **7 ms**, **14 vezes mais
> rápido**, mesmo fazendo mais multiplicações.
>
> Vale descer mais um nível quando 3c'(n/2)² + cn < c'n², isto é, quando
> **n > 4c/c'**. Encontrei **n0 ≈ 64 a 96**, o que indica que **c é umas 20 vezes
> c'**.

---

## Bloco 8: Item 7, validação experimental (8:15 – 9:15)

🎥 **Tela:** caderno, as tabelas e depois os gráficos log-log.

🗣 **Fala:**
> Item 7. Aqui estão as tabelas de tempo e de multiplicações. No **gráfico
> log-log**, cada algoritmo vira uma **reta**, e a **inclinação é o expoente**.
>
> Comparando 1024 com 16384 dígitos, que são 4 dobras, os expoentes deram: clássica
> **1,97**, ingênua **2,08**, Karatsuba **1,59** e híbrido **1,57**. Os valores
> teóricos são 2, 2, 1,585 e 1,585, então **bate com a teoria**. Na contagem de
> multiplicações bate exato: razão 4 e razão 3.
>
> O **híbrido passa a clássica a partir de 512 dígitos** e chega a ser 4,4 vezes
> mais rápido. O **puro não passou** até 16384, porque a constante dele é grande,
> mas a diferença vai caindo. Pela tendência, ele passaria por volta de **190 mil
> dígitos**.

---

## Bloco 9: Item 8 e encerramento (9:15 – 9:40)

🎥 **Tela:** caderno, o quadro-resumo.

🗣 **Fala:**
> Para resumir no quadro: a clássica e a ingênua são **Θ(n²)**, o Karatsuba e o
> híbrido são **Θ(n^1,585)**, todos com espaço Θ(n) e profundidade de cerca de lg n.
>
> A lição é que **dividir em 4 não ajuda**, **trocar uma multiplicação por somas
> reduz o expoente**, e **o limiar n0 reduz a constante**, que é o que deixa o
> algoritmo rápido na prática. Obrigado!

---

## Depois de gravar: checklist

- [ ] O vídeo tem **menos de 10:00**.
- [ ] O áudio está audível e o caderno aparece legível (sem reflexo, bem iluminado).
- [ ] Subiu no YouTube como **"Não listado"** ou no Google Drive com **"Qualquer pessoa
      com o link pode ver"**.
- [ ] **Abriu o link numa aba anônima** para ter certeza de que abre (se o vídeo não
      abrir, a nota é zerada).
- [ ] Colocou o link no documento ou num `LINK_VIDEO.txt` dentro do zip.
