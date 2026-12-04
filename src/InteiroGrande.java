import java.util.Arrays;

/**
 * TAD InteiroGrande: inteiro NAO NEGATIVO de precisão arbitrária.
 *
 * <h2>Representação</h2>
 * O número é guardado num vetor de "posições" (dígitos na base B), em ordem
 * little-endian: d[0] é a posição MENOS significativa.
 *
 * <pre>
 *   valor = d[0]*B^0 + d[1]*B^1 + ... + d[k-1]*B^(k-1),   com 0 &lt;= d[i] &lt; B
 *
 *   Exemplo: 123456789012 (12 dígitos decimais), B = 10^4
 *
 *        índice:    [0]     [1]     [2]
 *               +-------+-------+-------+
 *        d    : |  9012 |  5678 |  1234 |
 *               +-------+-------+-------+
 *                  B^0     B^1     B^2
 * </pre>
 *
 * <h2>Escolha da base</h2>
 * B = 10^4 (DIGITOS_POR_POSICAO = 4). O pior caso intermediário da
 * multiplicação clássica é r + x*y + vaiUm &lt;= (B-1) + (B-1)^2 + (B-1) = B^2 - 1
 * = 99.999.999, que cabe com folga em int (limite 2.147.483.647). Com
 * B = 10^5 o produto x*y já estouraria o int. Como B é potência de 10, a conversão
 * de/para decimal é feita em blocos de 4 caracteres, sem precisar dividir um
 * inteiro grande (o que seria necessário com B = 2^16).
 *
 * <h2>Zeros à esquerda</h2>
 * O vetor PODE ter zeros nas posições mais significativas. Isso é proposital:
 * nos algoritmos recursivos os operandos são completados com zeros até um
 * tamanho n conhecido, e as metades x1/x0 têm sempre tamanho fixo.
 * {@link #normalizado()} remove esses zeros. O zero é representado por [0].
 *
 * <h2>Imutabilidade</h2>
 * Nenhuma operação altera o objeto: todas devolvem um novo InteiroGrande.
 */
public final class InteiroGrande implements Comparable<InteiroGrande> {

    /** Quantidade de dígitos decimais guardados em cada posição do vetor (1 a 4). */
    public static final int DIGITOS_POR_POSICAO = 4;

    /** Base B = 10^DIGITOS_POR_POSICAO. */
    public static final int BASE = calcularBase(DIGITOS_POR_POSICAO);

    /** Constante zero. */
    public static final InteiroGrande ZERO = new InteiroGrande(new int[]{0});

    /** Posições do número em little-endian; nunca tem tamanho 0. */
    private final int[] d;

    private InteiroGrande(int[] d) {
        this.d = d;
    }

    /** Calcula 10^k e garante que a base escolhida não causa overflow em int. */
    private static int calcularBase(int k) {
        if (k < 1 || k > 4) {
            throw new IllegalStateException(
                    "DIGITOS_POR_POSICAO deve estar entre 1 e 4 (B^2 precisa caber em int)");
        }
        int b = 1;
        for (int i = 0; i < k; i++) {
            b *= 10;
        }
        return b;
    }

    // ------------------------------------------------------------------
    // Criação e conversão
    // ------------------------------------------------------------------

    /**
     * Converte uma string decimal (só dígitos, sem sinal) em InteiroGrande.
     * A string é lida da direita para a esquerda em blocos de
     * DIGITOS_POR_POSICAO caracteres; cada bloco vira uma posição.
     *
     * @throws IllegalArgumentException se a string for vazia ou tiver algo que não seja dígito
     */
    public static InteiroGrande deString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("string nula");
        }
        s = s.trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException("string vazia");
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException(
                        "caractere inválido '" + c + "' (apenas inteiros não negativos são aceitos)");
            }
        }
        int len = s.length();
        int nPos = (len + DIGITOS_POR_POSICAO - 1) / DIGITOS_POR_POSICAO;
        int[] v = new int[nPos];
        int fim = len;                      // fim (exclusivo) do bloco atual
        for (int i = 0; i < nPos; i++) {
            int ini = Math.max(0, fim - DIGITOS_POR_POSICAO);
            int valor = 0;
            for (int k = ini; k < fim; k++) {
                valor = valor * 10 + (s.charAt(k) - '0');
            }
            v[i] = valor;
            fim = ini;
        }
        return new InteiroGrande(v).normalizado();
    }

    /** Cria um InteiroGrande a partir de um int não negativo (usado no caso base). */
    public static InteiroGrande deValor(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("valor negativo");
        }
        if (valor < BASE) {
            return new InteiroGrande(new int[]{valor});
        }
        int n = 0;
        int[] tmp = new int[11];            // um int tem no máximo 10 dígitos decimais
        while (valor > 0) {
            tmp[n++] = valor % BASE;
            valor /= BASE;
        }
        return new InteiroGrande(Arrays.copyOf(tmp, n));
    }

    /**
     * Cria um InteiroGrande a partir de um vetor de posições (little-endian).
     * O vetor é copiado, então quem chamou pode alterá-lo depois sem efeito aqui.
     */
    public static InteiroGrande dePosicoes(int[] posicoes) {
        if (posicoes == null || posicoes.length == 0) {
            throw new IllegalArgumentException("vetor de posições vazio");
        }
        for (int p : posicoes) {
            if (p < 0 || p >= BASE) {
                throw new IllegalArgumentException("posição fora do intervalo [0, B): " + p);
            }
        }
        return new InteiroGrande(posicoes.clone());
    }

    /**
     * Envolve um vetor SEM copiar. Uso interno (mesmo pacote) pelos algoritmos de
     * multiplicação, que criam o vetor do resultado e não o alteram depois.
     */
    static InteiroGrande envolver(int[] posicoes) {
        return new InteiroGrande(posicoes);
    }

    /**
     * Acesso direto ao vetor interno, SEM cópia. Uso interno (mesmo pacote) pela
     * multiplicação clássica, para o laço interno não pagar o custo de uma cópia.
     * Quem chama não pode alterar o vetor.
     */
    int[] vetorInterno() {
        return d;
    }

    /** Representação decimal, sem zeros à esquerda. */
    @Override
    public String toString() {
        int topo = tamanhoSignificativo() - 1;
        StringBuilder sb = new StringBuilder((topo + 1) * DIGITOS_POR_POSICAO);
        sb.append(d[topo]);                 // a posição mais significativa sai sem preenchimento
        for (int i = topo - 1; i >= 0; i--) {
            String bloco = Integer.toString(d[i]);
            // as demais posições precisam ter exatamente DIGITOS_POR_POSICAO dígitos
            for (int k = bloco.length(); k < DIGITOS_POR_POSICAO; k++) {
                sb.append('0');
            }
            sb.append(bloco);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /** Tamanho do vetor (conta também os zeros à esquerda, se houver). */
    public int tamanho() {
        return d.length;
    }

    /** Quantidade de posições sem contar os zeros à esquerda (o zero tem 1 posição). */
    public int tamanhoSignificativo() {
        int t = d.length - 1;
        while (t > 0 && d[t] == 0) {
            t--;
        }
        return t + 1;
    }

    /** Quantidade de dígitos decimais do número. */
    public int numeroDigitosDecimais() {
        int sig = tamanhoSignificativo();
        return (sig - 1) * DIGITOS_POR_POSICAO + Integer.toString(d[sig - 1]).length();
    }

    /** Posição i (0 = menos significativa); devolve 0 para i além do vetor. */
    public int digito(int i) {
        return i < d.length ? d[i] : 0;
    }

    public boolean ehZero() {
        return tamanhoSignificativo() == 1 && d[0] == 0;
    }

    // ------------------------------------------------------------------
    // Operações auxiliares: soma, subtração e deslocamento (todas Theta(n))
    // ------------------------------------------------------------------

    /**
     * Soma com vai-um (carry). Percorre as posições da menos para a mais
     * significativa uma única vez: Theta(max(|a|, |b|)).
     * <p>
     * O resultado tem tamanho max(|a|,|b|), ou max(|a|,|b|) + 1 quando sobra
     * vai-um no final. É esse dígito extra que aparece em (x1 + x0) no Karatsuba.
     */
    public InteiroGrande soma(InteiroGrande o) {
        int[] a = this.d;
        int[] b = o.d;
        int n = Math.max(a.length, b.length);
        int[] r = new int[n];
        int vaiUm = 0;
        for (int i = 0; i < n; i++) {
            int s = (i < a.length ? a[i] : 0) + (i < b.length ? b[i] : 0) + vaiUm;
            if (s >= BASE) {                // s <= 2(B-1) + 1, então no máximo um "B"
                r[i] = s - BASE;
                vaiUm = 1;
            } else {
                r[i] = s;
                vaiUm = 0;
            }
        }
        if (vaiUm != 0) {                   // sobrou vai-um: o resultado ganha uma posição
            r = Arrays.copyOf(r, n + 1);
            r[n] = vaiUm;
        }
        return new InteiroGrande(r);
    }

    /**
     * Subtração com empresta-um (borrow), Theta(|a|). Exige this &gt;= o.
     * <p>
     * Os inteiros deste TAD não têm sinal. Isso basta porque, no Karatsuba,
     * (x1+x0)(y1+y0) - x1y1 - x0y0 = x1y0 + x0y1 &gt;= 0: as subtrações
     * intermediárias nunca ficam negativas. O resultado mantém o tamanho de this
     * (pode sobrar zero à esquerda).
     *
     * @throws ArithmeticException se o &gt; this (o resultado seria negativo)
     */
    public InteiroGrande subtrai(InteiroGrande o) {
        int[] a = this.d;
        int[] b = o.d;
        int n = a.length;
        if (o.tamanhoSignificativo() > n) {
            throw new ArithmeticException("subtração com resultado negativo");
        }
        int[] r = new int[n];
        int emprestaUm = 0;
        for (int i = 0; i < n; i++) {
            int s = a[i] - (i < b.length ? b[i] : 0) - emprestaUm;
            if (s < 0) {                    // pega "1" emprestado da próxima posição
                s += BASE;
                emprestaUm = 1;
            } else {
                emprestaUm = 0;
            }
            r[i] = s;
        }
        if (emprestaUm != 0) {
            throw new ArithmeticException("subtração com resultado negativo");
        }
        return new InteiroGrande(r);
    }

    /**
     * Deslocamento: multiplica por B^m colocando m zeros nas posições menos
     * significativas. É só uma cópia do vetor, sem multiplicação de dígitos:
     * Theta(|a| + m).
     */
    public InteiroGrande desloca(int m) {
        if (m < 0) {
            throw new IllegalArgumentException("deslocamento negativo");
        }
        if (m == 0) {
            return this;                    // objeto imutável: pode ser reaproveitado
        }
        int[] r = new int[d.length + m];
        System.arraycopy(d, 0, r, m, d.length);
        return new InteiroGrande(r);
    }

    // ------------------------------------------------------------------
    // Operações de suporte à divisão e conquista
    // ------------------------------------------------------------------

    /** x0: as m posições menos significativas (tamanho exatamente m). */
    public InteiroGrande parteBaixa(int m) {
        if (m < 1) {
            throw new IllegalArgumentException("m deve ser >= 1");
        }
        return new InteiroGrande(Arrays.copyOfRange(d, 0, m)); // completa com 0 se m > |d|
    }

    /** x1: as posições de índice &gt;= m (tamanho |d| - m). */
    public InteiroGrande parteAlta(int m) {
        if (m < 0 || m >= d.length) {
            throw new IllegalArgumentException("m deve estar em [0, tamanho)");
        }
        return new InteiroGrande(Arrays.copyOfRange(d, m, d.length));
    }

    /**
     * Mesmo valor com o vetor de tamanho exatamente k (completa com zeros à
     * esquerda). Só permite reduzir o tamanho se as posições removidas forem zero.
     */
    public InteiroGrande comTamanho(int k) {
        if (k == d.length) {
            return this;
        }
        if (k < tamanhoSignificativo()) {
            throw new IllegalArgumentException("tamanho " + k + " não comporta o número");
        }
        return new InteiroGrande(Arrays.copyOf(d, k));
    }

    /** Remove os zeros à esquerda. */
    public InteiroGrande normalizado() {
        int sig = tamanhoSignificativo();
        if (sig == d.length) {
            return this;
        }
        return new InteiroGrande(Arrays.copyOf(d, sig));
    }

    // ------------------------------------------------------------------
    // Comparação e igualdade (por VALOR, ignorando zeros à esquerda)
    // ------------------------------------------------------------------

    @Override
    public int compareTo(InteiroGrande o) {
        int na = this.tamanhoSignificativo();
        int nb = o.tamanhoSignificativo();
        if (na != nb) {
            return Integer.compare(na, nb);
        }
        for (int i = na - 1; i >= 0; i--) {
            if (d[i] != o.d[i]) {
                return Integer.compare(d[i], o.d[i]);
            }
        }
        return 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof InteiroGrande)) {
            return false;
        }
        return compareTo((InteiroGrande) obj) == 0;
    }

    @Override
    public int hashCode() {
        int h = 1;
        int sig = tamanhoSignificativo();
        for (int i = 0; i < sig; i++) {
            h = 31 * h + d[i];
        }
        return h;
    }
}
