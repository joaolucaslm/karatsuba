import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Trabalho AV-3: multiplicação de inteiros grandes (clássica, D&amp;C ingênua,
 * Karatsuba e Karatsuba híbrido).
 *
 * <h2>Compilação e execução (a partir da raiz do projeto)</h2>
 * <pre>
 *   javac -encoding UTF-8 -d out src/*.java
 *   java -cp out Main [modo]
 * </pre>
 *
 * <h2>Modos</h2>
 * <ul>
 *   <li>tudo (padrão): teste, depois limiar, depois benchmark com o n0 encontrado.</li>
 *   <li>teste: testes de correção contra BigInteger (código de saída 1 se falhar).</li>
 *   <li>limiar: busca experimental do n0 do Karatsuba híbrido e gera resultados/limiar.csv.</li>
 *   <li>benchmark [n0]: tempos e contagens de todas as versões, gera resultados/resultados.csv
 *       e resultados/razoes.csv. Sem n0, usa Experimento.N0_PADRAO.</li>
 *   <li>manual [a b]: multiplica dois inteiros dados como argumentos ou lidos da
 *       entrada padrão (um por linha) com todas as versões.</li>
 * </ul>
 *
 * <h2>Formato de entrada e saída</h2>
 * Entrada (modo manual): inteiros não negativos em decimal, só dígitos, sem sinal
 * e sem separadores. Zeros à esquerda são aceitos e ignorados.
 * Saída: o produto em decimal e, para cada versão, o tempo (ms) e o número de
 * multiplicações elementares. Nos experimentos, tabelas no console e arquivos
 * CSV (separador vírgula, ponto decimal) na pasta "resultados".
 */
public final class Main {

    public static void main(String[] args) throws IOException {
        String modo = args.length > 0 ? args[0].toLowerCase() : "tudo";
        switch (modo) {
            case "teste":
                System.exit(Testes.executar() ? 0 : 1);
                break;
            case "limiar":
                new Experimento().buscarLimiar();
                break;
            case "benchmark":
                int n0 = args.length > 1 ? Integer.parseInt(args[1]) : Experimento.N0_PADRAO;
                new Experimento().benchmark(n0);
                break;
            case "manual":
                manual(args);
                break;
            case "tudo":
                if (!Testes.executar()) {
                    System.out.println("Testes falharam; experimentos não executados.");
                    System.exit(1);
                }
                Experimento e = new Experimento();
                e.benchmark(e.buscarLimiar());
                break;
            default:
                System.out.println("Modo desconhecido: " + args[0]);
                System.out.println("Uso: java -cp out Main [tudo | teste | limiar | benchmark [n0] | manual [a b]]");
                System.exit(2);
        }
    }

    /**
     * Remove a marca BOM (U+FEFF) que alguns editores e terminais colocam no
     * início do texto.
     */
    private static String semBom(String s) {
        if (s != null && !s.isEmpty() && s.charAt(0) == (char) 0xFEFF) {
            return s.substring(1);
        }
        return s;
    }

    /** Multiplica dois números informados pelo usuário com todas as versões. */
    private static void manual(String[] args) throws IOException {
        String sa;
        String sb;
        if (args.length >= 3) {
            sa = args[1];
            sb = args[2];
        } else {
            BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("Digite o primeiro inteiro:");
            sa = in.readLine();
            System.out.println("Digite o segundo inteiro:");
            sb = in.readLine();
        }

        InteiroGrande a;
        InteiroGrande b;
        try {
            a = InteiroGrande.deString(semBom(sa));
            b = InteiroGrande.deString(semBom(sb));
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada inválida: " + e.getMessage());
            System.exit(2);
            return;
        }

        System.out.printf("a: %d dígitos (%d posições na base %d)%n",
                a.numeroDigitosDecimais(), a.tamanho(), InteiroGrande.BASE);
        System.out.printf("b: %d dígitos (%d posições na base %d)%n%n",
                b.numeroDigitosDecimais(), b.tamanho(), InteiroGrande.BASE);

        List<Multiplicador> versoes = Arrays.asList(
                new MultiplicacaoClassica(),
                new DivisaoConquistaIngenua(),
                new Karatsuba(),
                new KaratsubaHibrido(Experimento.N0_PADRAO));

        InteiroGrande referencia = null;
        boolean todasIguais = true;
        System.out.printf("%-26s %12s %20s%n", "algoritmo", "tempo (ms)", "mult. elementares");
        for (Multiplicador m : versoes) {
            m.zerarContador();
            long t0 = System.nanoTime();
            InteiroGrande p = m.multiplicar(a, b);
            long t1 = System.nanoTime();
            System.out.printf(Locale.ROOT, "%-26s %12.3f %20d%n",
                    m.nome(), (t1 - t0) / 1e6, m.getMultiplicacoesElementares());
            if (referencia == null) {
                referencia = p;
            } else if (!referencia.equals(p)) {
                todasIguais = false;
            }
        }

        System.out.println();
        System.out.println("Produto (" + referencia.numeroDigitosDecimais() + " dígitos):");
        System.out.println(referencia);
        System.out.println("Todas as versões deram o mesmo resultado: " + (todasIguais ? "sim" : "NAO"));
        System.out.println("Conferido com BigInteger: "
                + (Validador.confereProduto(a, b, referencia) ? "correto" : "INCORRETO"));
    }
}
