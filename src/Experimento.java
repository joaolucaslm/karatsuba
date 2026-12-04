import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Experimentos de tempo e de contagem de multiplicações elementares.
 *
 * <ul>
 *   <li>{@link #buscarLimiar()}: mede o Karatsuba híbrido com vários n0 e escolhe o melhor.</li>
 *   <li>{@link #benchmark(int)}: roda as 4 versões (clássica, ingênua, Karatsuba e
 *       híbrido) para n em {2^4, ..., 2^14} e {1000, 3000, 5000}.</li>
 * </ul>
 *
 * Metodologia:
 * <ul>
 *   <li>Aquecimento global da JVM antes de qualquer medida, para o compilador
 *       JIT já ter otimizado o código.</li>
 *   <li>Para cada n e cada versão: AQUECIMENTO execuções descartadas e depois
 *       REPETICOES medidas (uma por par). Reporta média e desvio padrão.</li>
 *   <li>Para n pequeno, cada medida repete a multiplicação num lote de pelo menos
 *       TEMPO_MINIMO_LOTE_MS e divide o tempo pelo número de execuções.</li>
 *   <li>Os mesmos pares de operandos para todas as versões (semente fixa).</li>
 *   <li>Só a multiplicação fica dentro do cronômetro (System.nanoTime). A
 *       conferência com BigInteger é feita depois, fora da medida.</li>
 * </ul>
 * Os resultados vão para o console e para arquivos CSV na pasta "resultados".
 */
public final class Experimento {

    /** Tamanhos em dígitos decimais: 2^4 ... 2^14, mais 1000, 3000 e 5000. */
    public static final int[] TAMANHOS = {
            16, 32, 64, 128, 256, 512, 1000, 1024, 2048, 3000, 4096, 5000, 8192, 16384};

    /** Execuções descartadas (aquecimento) antes das medidas, para cada n e versão. */
    public static final int AQUECIMENTO = 2;

    /** Execuções medidas, para cada n e versão. */
    public static final int REPETICOES = 5;

    /** Semente dos operandos: rodando de novo, os pares são os mesmos. */
    public static final long SEMENTE = 20261201L;

    /**
     * n0 (em posições) usado quando o limiar não é passado nem medido. É o
     * valor encontrado pelo modo "limiar" na máquina de desenvolvimento (32 e 64
     * ficaram muito próximos). Em outra máquina, rode "limiar" de novo.
     */
    public static final int N0_PADRAO = 48;

    /** Duração mínima de cada medida; para n pequeno a multiplicação é repetida até atingir isso. */
    public static final double TEMPO_MINIMO_LOTE_MS = 2.0;

    /** Duração mínima do aquecimento global da JVM, em segundos. */
    public static final double AQUECIMENTO_JVM_SEGUNDOS = 2.0;

    /** Valores de n0 (em posições na base B) testados na busca do limiar. */
    public static final int[] CANDIDATOS_N0 = {1, 2, 4, 8, 12, 16, 24, 32, 48, 64, 96, 128, 192, 256};

    /** Tamanhos (dígitos decimais) usados na busca do limiar. */
    public static final int[] TAMANHOS_LIMIAR = {4096, 16384};

    private static final Path PASTA = Paths.get("resultados");

    /** Resultado agregado (média de REPETICOES execuções) de uma versão num tamanho n. */
    public static final class Medicao {
        private final String algoritmo;
        private final int nDecimal;
        private final int nPosicoes;
        private final double mediaMs;
        private final double desvioMs;
        private final double multMedia;
        private final boolean validado;

        Medicao(String algoritmo, int nDecimal, int nPosicoes,
                double mediaMs, double desvioMs, double multMedia, boolean validado) {
            this.algoritmo = algoritmo;
            this.nDecimal = nDecimal;
            this.nPosicoes = nPosicoes;
            this.mediaMs = mediaMs;
            this.desvioMs = desvioMs;
            this.multMedia = multMedia;
            this.validado = validado;
        }

        public String algoritmo() { return algoritmo; }
        public int nDecimal() { return nDecimal; }
        public int nPosicoes() { return nPosicoes; }
        public double mediaMs() { return mediaMs; }
        public double desvioMs() { return desvioMs; }
        public double multMedia() { return multMedia; }
        public boolean validado() { return validado; }
    }

    private boolean jvmAquecida = false;

    /** Evita que o JIT descarte multiplicações cujo resultado não é usado. */
    private static volatile long sumidouro;

    private static List<Multiplicador> versoes(int n0) {
        return Arrays.asList(
                new MultiplicacaoClassica(),
                new DivisaoConquistaIngenua(),
                new Karatsuba(),
                new KaratsubaHibrido(n0));
    }

    // ------------------------------------------------------------------
    // Aquecimento e medição
    // ------------------------------------------------------------------

    /** Roda todas as versões várias vezes em tamanhos médios, sem medir nada. */
    public void aquecerJvm() {
        if (jvmAquecida) {
            return;
        }
        System.out.print("Aquecendo a JVM (compilação JIT)... ");
        long t0 = System.nanoTime();
        GeradorOperandos g = new GeradorOperandos(SEMENTE - 1);
        List<Multiplicador> ms = new ArrayList<>(versoes(N0_PADRAO));
        ms.add(new KaratsubaHibrido(4));
        ms.add(new KaratsubaHibrido(128));
        int[] tamanhos = {64, 256, 1024, 2048};
        int[] vezes = {300, 60, 10, 3};
        InteiroGrande[][][] pares = new InteiroGrande[tamanhos.length][][];
        for (int t = 0; t < tamanhos.length; t++) {
            pares[t] = g.pares(tamanhos[t], 3);
        }
        // repete rodadas até completar o tempo mínimo de aquecimento
        do {
            for (int t = 0; t < tamanhos.length; t++) {
                for (int v = 0; v < vezes[t]; v++) {
                    InteiroGrande[] p = pares[t][v % pares[t].length];
                    for (Multiplicador m : ms) {
                        sumidouro += m.multiplicar(p[0], p[1]).tamanho();
                    }
                }
            }
        } while ((System.nanoTime() - t0) / 1e9 < AQUECIMENTO_JVM_SEGUNDOS);
        jvmAquecida = true;
        System.out.printf(Locale.ROOT, "ok (%.1f s)%n%n", (System.nanoTime() - t0) / 1e9);
    }

    /**
     * Mede uma versão sobre os pares dados: AQUECIMENTO execuções descartadas,
     * depois uma medida por par.
     * <p>
     * Para n pequeno, uma única multiplicação leva menos de um microssegundo,
     * abaixo da resolução útil do cronômetro. Por isso cada medida executa a
     * MESMA multiplicação 'vezes' vezes seguidas (um lote de pelo menos
     * TEMPO_MINIMO_LOTE_MS) e divide o tempo total por 'vezes'. Para n grande,
     * vezes = 1. A contagem de multiplicações elementares também é dividida por
     * 'vezes', o que é exato porque os algoritmos são determinísticos.
     */
    private static Medicao medir(Multiplicador mult, InteiroGrande[][] pares, int nDecimal) {
        System.gc();
        long menorAquecimentoNs = Long.MAX_VALUE;
        for (int i = 0; i < AQUECIMENTO; i++) {
            InteiroGrande[] p = pares[i % pares.length];
            long t0 = System.nanoTime();
            sumidouro += mult.multiplicar(p[0], p[1]).tamanho();
            menorAquecimentoNs = Math.min(menorAquecimentoNs, System.nanoTime() - t0);
        }
        long vezes = (long) Math.ceil(TEMPO_MINIMO_LOTE_MS * 1e6 / Math.max(1, menorAquecimentoNs));
        vezes = Math.max(1, Math.min(vezes, 1_000_000));

        double[] tempos = new double[pares.length];
        long somaMult = 0;
        boolean validado = true;
        for (int i = 0; i < pares.length; i++) {
            InteiroGrande a = pares[i][0];
            InteiroGrande b = pares[i][1];
            InteiroGrande produto = null;
            mult.zerarContador();
            long t0 = System.nanoTime();
            for (long k = 0; k < vezes; k++) {
                produto = mult.multiplicar(a, b);
            }
            long t1 = System.nanoTime();
            tempos[i] = (t1 - t0) / 1e6 / vezes;
            somaMult += mult.getMultiplicacoesElementares() / vezes;
            // conferência fora do cronômetro
            validado &= Validador.confereProduto(a, b, produto);
        }

        double media = 0;
        for (double t : tempos) {
            media += t;
        }
        media /= tempos.length;
        double var = 0;
        for (double t : tempos) {
            var += (t - media) * (t - media);
        }
        double desvio = tempos.length > 1 ? Math.sqrt(var / (tempos.length - 1)) : 0;

        int nPosicoes = pares[0][0].tamanho();
        return new Medicao(mult.nome(), nDecimal, nPosicoes, media, desvio,
                (double) somaMult / pares.length, validado);
    }

    // ------------------------------------------------------------------
    // Busca experimental do limiar n0
    // ------------------------------------------------------------------

    /**
     * Mede o Karatsuba híbrido para cada n0 em CANDIDATOS_N0, nos tamanhos de
     * TAMANHOS_LIMIAR, e devolve o n0 de menor tempo médio no maior tamanho.
     */
    public int buscarLimiar() throws IOException {
        aquecerJvm();
        System.out.println("=== Busca do limiar n0 do Karatsuba híbrido ===");
        System.out.println("(n0 em posições na base B = " + InteiroGrande.BASE
                + "; 1 posição = " + InteiroGrande.DIGITOS_POR_POSICAO + " dígitos decimais)");
        GeradorOperandos g = new GeradorOperandos(SEMENTE + 1);
        List<String> linhasCsv = new ArrayList<>();
        linhasCsv.add("n0,n_decimal,n_posicoes,tempo_medio_ms,desvio_ms,mult_elementares_media,validado");

        int melhorN0 = CANDIDATOS_N0[0];
        for (int n : TAMANHOS_LIMIAR) {
            InteiroGrande[][] pares = g.pares(n, REPETICOES);
            System.out.printf("%nn = %d dígitos (%d posições)%n", n, pares[0][0].tamanho());
            System.out.printf("  %6s %14s %12s %20s %9s%n",
                    "n0", "média (ms)", "desvio (ms)", "mult. elementares", "validado");
            double melhorTempo = Double.MAX_VALUE;
            for (int n0 : CANDIDATOS_N0) {
                Medicao m = medir(new KaratsubaHibrido(n0), pares, n);
                System.out.printf(Locale.ROOT, "  %6d %14.6f %12.6f %20.0f %9s%n",
                        n0, m.mediaMs(), m.desvioMs(), m.multMedia(), m.validado() ? "sim" : "NAO");
                linhasCsv.add(String.format(Locale.ROOT, "%d,%d,%d,%.6f,%.6f,%.1f,%b",
                        n0, n, m.nPosicoes(), m.mediaMs(), m.desvioMs(), m.multMedia(), m.validado()));
                if (m.mediaMs() < melhorTempo) {
                    melhorTempo = m.mediaMs();
                    melhorN0 = n0;           // fica o melhor do último (maior) tamanho
                }
            }
            System.out.printf("  -> melhor n0 para n = %d: %d posições%n", n, melhorN0);
        }
        Path arq = salvar("limiar.csv", linhasCsv);
        System.out.printf("%nn0 escolhido: %d posições (= %d dígitos decimais). CSV: %s%n%n",
                melhorN0, melhorN0 * InteiroGrande.DIGITOS_POR_POSICAO, arq);
        return melhorN0;
    }

    // ------------------------------------------------------------------
    // Benchmark principal
    // ------------------------------------------------------------------

    /** Roda as 4 versões para todos os tamanhos de TAMANHOS. */
    public List<Medicao> benchmark(int n0) throws IOException {
        aquecerJvm();
        System.out.println("=== Benchmark (n0 do híbrido = " + n0 + " posições) ===");
        System.out.printf("%d execuções de aquecimento descartadas + %d medidas por n e versão%n%n",
                AQUECIMENTO, REPETICOES);
        GeradorOperandos g = new GeradorOperandos(SEMENTE);
        List<Multiplicador> ms = versoes(n0);
        List<Medicao> resultados = new ArrayList<>();

        System.out.printf("%7s %8s  %-26s %14s %12s %20s %9s%n", "n", "posições",
                "algoritmo", "média (ms)", "desvio (ms)", "mult. elementares", "validado");
        for (int n : TAMANHOS) {
            InteiroGrande[][] pares = g.pares(n, REPETICOES);   // mesmos pares para todas
            for (Multiplicador mult : ms) {
                Medicao m = medir(mult, pares, n);
                resultados.add(m);
                System.out.printf(Locale.ROOT, "%7d %8d  %-26s %14.6f %12.6f %20.0f %9s%n",
                        n, m.nPosicoes(), m.algoritmo(), m.mediaMs(), m.desvioMs(),
                        m.multMedia(), m.validado() ? "sim" : "NAO");
            }
        }

        List<String> csv = new ArrayList<>();
        csv.add("algoritmo,n_decimal,n_posicoes,tempo_medio_ms,desvio_ms,mult_elementares_media,validado");
        for (Medicao m : resultados) {
            csv.add(String.format(Locale.ROOT, "%s,%d,%d,%.6f,%.6f,%.1f,%b", m.algoritmo(),
                    m.nDecimal(), m.nPosicoes(), m.mediaMs(), m.desvioMs(), m.multMedia(), m.validado()));
        }
        Path arq = salvar("resultados.csv", csv);
        System.out.println("\nCSV: " + arq);

        boolean tudoValidado = resultados.stream().allMatch(Medicao::validado);
        System.out.println("Todos os resultados conferem com BigInteger: " + (tudoValidado ? "SIM" : "NAO"));

        Map<String, TreeMap<Integer, Medicao>> porAlgoritmo = agrupar(resultados);
        imprimirExpoentes(porAlgoritmo);
        imprimirCruzamento(porAlgoritmo, ms.get(3).nome(), n0);
        return resultados;
    }

    private static Map<String, TreeMap<Integer, Medicao>> agrupar(List<Medicao> resultados) {
        Map<String, TreeMap<Integer, Medicao>> mapa = new LinkedHashMap<>();
        for (Medicao m : resultados) {
            mapa.computeIfAbsent(m.algoritmo(), k -> new TreeMap<>()).put(m.nDecimal(), m);
        }
        return mapa;
    }

    private static boolean potenciaDe2(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    private static double log2(double x) {
        return Math.log(x) / Math.log(2);
    }

    /**
     * Para cada versão, as razões T(2n)/T(n) e M(2n)/M(n) entre potências de 2
     * consecutivas, e o expoente estimado log2 da razão. Também a inclinação da
     * reta log-log por mínimos quadrados (n &gt;= 512, onde o ruído é menor).
     * Salva tudo em resultados/razoes.csv.
     */
    private static void imprimirExpoentes(Map<String, TreeMap<Integer, Medicao>> porAlgoritmo)
            throws IOException {
        System.out.println("\n=== Razões entre potências de 2 consecutivas (expoente = log2 da razão) ===");
        List<String> csv = new ArrayList<>();
        csv.add("algoritmo,n,2n,razao_tempo,expoente_tempo,razao_mult,expoente_mult");
        for (Map.Entry<String, TreeMap<Integer, Medicao>> e : porAlgoritmo.entrySet()) {
            System.out.printf("%n%s%n", e.getKey());
            System.out.printf("  %13s %14s %10s %14s %10s%n",
                    "n -> 2n", "T(2n)/T(n)", "expoente", "M(2n)/M(n)", "expoente");
            List<double[]> pontos = new ArrayList<>();    // {log2 n, log2 T, log2 M}
            for (Medicao m : e.getValue().values()) {
                int n = m.nDecimal();
                if (!potenciaDe2(n)) {
                    continue;
                }
                if (n >= 512) {
                    pontos.add(new double[]{log2(n), log2(m.mediaMs()), log2(m.multMedia())});
                }
                Medicao dobro = e.getValue().get(2 * n);
                if (dobro == null) {
                    continue;
                }
                double rt = dobro.mediaMs() / m.mediaMs();
                double rm = dobro.multMedia() / m.multMedia();
                System.out.printf(Locale.ROOT, "  %6d->%-6d %14.3f %10.3f %14.3f %10.3f%n",
                        n, 2 * n, rt, log2(rt), rm, log2(rm));
                csv.add(String.format(Locale.ROOT, "%s,%d,%d,%.4f,%.4f,%.4f,%.4f",
                        e.getKey(), n, 2 * n, rt, log2(rt), rm, log2(rm)));
            }
            System.out.printf(Locale.ROOT,
                    "  inclinação log-log (mínimos quadrados, n >= 512): tempo %.3f | mult. %.3f%n",
                    inclinacao(pontos, 1), inclinacao(pontos, 2));
        }
        System.out.println("\n(valores teóricos: clássica e ingênua = 2; Karatsuba = log2(3) = 1.585)");
        System.out.println("CSV: " + salvar("razoes.csv", csv));
    }

    /** Inclinação da reta y = a + b*x por mínimos quadrados (x = coluna 0, y = coluna col). */
    private static double inclinacao(List<double[]> pontos, int col) {
        int k = pontos.size();
        if (k < 2) {
            return Double.NaN;
        }
        double mx = 0;
        double my = 0;
        for (double[] p : pontos) {
            mx += p[0];
            my += p[col];
        }
        mx /= k;
        my /= k;
        double num = 0;
        double den = 0;
        for (double[] p : pontos) {
            num += (p[0] - mx) * (p[col] - my);
            den += (p[0] - mx) * (p[0] - mx);
        }
        return num / den;
    }

    /**
     * Para cada versão, o menor n a partir do qual ela fica mais rápida que a
     * clássica em TODOS os tamanhos maiores medidos.
     * <p>
     * Para n &lt;= n0 posições o híbrido executa exatamente a clássica, e qualquer
     * diferença de tempo é ruído. Por isso esses tamanhos não entram na
     * comparação do híbrido.
     */
    private static void imprimirCruzamento(Map<String, TreeMap<Integer, Medicao>> porAlgoritmo,
                                           String nomeHibrido, int n0) {
        System.out.println("\n=== A partir de qual n cada versão fica mais rápida que a clássica ===");
        TreeMap<Integer, Medicao> classica = porAlgoritmo.get("classica");
        for (Map.Entry<String, TreeMap<Integer, Medicao>> e : porAlgoritmo.entrySet()) {
            if (e.getKey().equals("classica")) {
                continue;
            }
            boolean ehHibrido = e.getKey().equals(nomeHibrido);
            Integer aPartirDe = null;
            for (Medicao m : e.getValue().descendingMap().values()) {
                Medicao c = classica.get(m.nDecimal());
                if (ehHibrido && m.nPosicoes() <= n0) {
                    break;                      // aqui o híbrido É a clássica
                }
                if (m.mediaMs() < c.mediaMs()) {
                    aPartirDe = m.nDecimal();
                } else {
                    break;
                }
            }
            if (aPartirDe == null) {
                System.out.printf("  %-26s não ficou mais rápida no intervalo medido (até n = %d)%n",
                        e.getKey(), classica.lastKey());
            } else {
                System.out.printf("  %-26s mais rápida a partir de n = %d dígitos decimais%n",
                        e.getKey(), aPartirDe);
            }
            if (ehHibrido) {
                System.out.printf("  %-26s (para n <= %d posições = %d dígitos, o híbrido é a própria clássica)%n",
                        "", n0, n0 * InteiroGrande.DIGITOS_POR_POSICAO);
            }
        }
        System.out.println();
    }

    private static Path salvar(String nome, List<String> linhas) throws IOException {
        Files.createDirectories(PASTA);
        Path arq = PASTA.resolve(nome);
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(arq, StandardCharsets.UTF_8))) {
            for (String l : linhas) {
                w.println(l);
            }
        }
        return arq;
    }
}
