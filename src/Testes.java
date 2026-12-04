import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Testes de correção, sem bibliotecas externas: o projeto compila só com javac.
 * <p>
 * Tudo é conferido com BigInteger por meio da classe {@link Validador}.
 * Cobre: conversão de/para string, soma/subtração/deslocamento,
 * as 5 versões de multiplicação (casos de borda e aleatórios) e a contagem de
 * multiplicações elementares em relação à teoria.
 */
public final class Testes {

    private int total = 0;
    private int falhas = 0;
    private final GeradorOperandos gerador = new GeradorOperandos(12345L);

    /** Roda todos os testes e devolve true se nenhum falhou. */
    public static boolean executar() {
        Testes t = new Testes();
        System.out.println("=== Testes de correção ===");
        t.testarConversao();
        t.testarOperacoesAuxiliares();
        t.testarMultiplicacoes();
        t.testarContagens();
        System.out.printf("Resultado: %d verificações, %d falha(s) -> %s%n%n",
                t.total, t.falhas, t.falhas == 0 ? "OK" : "FALHA");
        return t.falhas == 0;
    }

    private void verificar(boolean ok, String formato, Object... args) {
        total++;
        if (!ok) {
            falhas++;
            System.out.println("  FALHA: " + String.format(formato, args));
        }
    }

    private void secao(String nome) {
        System.out.println("- " + nome);
    }

    /** Todas as versões testadas, incluindo o híbrido com vários limiares. */
    private static List<Multiplicador> versoes() {
        return Arrays.asList(
                new MultiplicacaoClassica(),
                new DivisaoConquistaIngenua(),
                new Karatsuba(),
                new KaratsubaHibrido(1),
                new KaratsubaHibrido(3),
                new KaratsubaHibrido(4),
                new KaratsubaHibrido(32));
    }

    private static String repete(char c, int vezes) {
        StringBuilder sb = new StringBuilder(vezes);
        for (int i = 0; i < vezes; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static InteiroGrande ig(String s) {
        return InteiroGrande.deString(s);
    }

    // ------------------------------------------------------------------

    private void testarConversao() {
        secao("conversão string <-> InteiroGrande");
        String[] casos = {"0", "7", "9999", "10000", "123456789", "100000000", "1000200030004"};
        for (String s : casos) {
            verificar(ig(s).toString().equals(s), "ida e volta de %s", s);
        }
        verificar(ig("000000123").toString().equals("123"), "zeros à esquerda na entrada");
        verificar(ig("0000").toString().equals("0"), "só zeros vira 0");
        verificar(ig("0").ehZero(), "0 é zero");
        verificar(ig("123456789012").tamanho() == 3, "12 dígitos -> 3 posições");
        verificar(ig("123456789012").digito(0) == 9012, "posição 0 de 123456789012");
        verificar(ig("12345").numeroDigitosDecimais() == 5, "número de dígitos decimais");
        for (int i = 0; i < 200; i++) {
            String s = gerador.stringAleatoria(1 + gerador.inteiro(60));
            verificar(ig(s).toString().equals(s), "ida e volta aleatória de %s", s);
        }
        for (String invalida : new String[]{"", "   ", "-1", "12a3", "1.5"}) {
            boolean lancou = false;
            try {
                ig(invalida);
            } catch (IllegalArgumentException e) {
                lancou = true;
            }
            verificar(lancou, "entrada inválida '%s' deveria ser rejeitada", invalida);
        }
    }

    private void testarOperacoesAuxiliares() {
        secao("soma, subtração, deslocamento, partes e comparação");
        // bordas com propagação longa de vai-um / empresta-um
        String[][] bordas = {
                {"9999", "1"}, {"99999999", "1"}, {"0", "0"}, {"1", "0"},
                {repete('9', 37), "1"}, {"10000", "1"}, {"100000000", "99999999"},
                {"1" + repete('0', 40), "1"}, {"5000", "5000"}};
        for (String[] p : bordas) {
            InteiroGrande a = ig(p[0]);
            InteiroGrande b = ig(p[1]);
            verificar(Validador.confereSoma(a, b, a.soma(b)), "%s + %s", p[0], p[1]);
            verificar(Validador.confereSubtracao(a, b, a.subtrai(b)), "%s - %s", p[0], p[1]);
        }
        for (int i = 0; i < 500; i++) {
            InteiroGrande a = gerador.aleatorio(1 + gerador.inteiro(150));
            InteiroGrande b = gerador.aleatorio(1 + gerador.inteiro(150));
            InteiroGrande s = a.soma(b);
            verificar(Validador.confereSoma(a, b, s), "soma %s + %s", a, b);
            verificar(s.tamanho() <= Math.max(a.tamanho(), b.tamanho()) + 1, "tamanho da soma");
            verificar(Validador.confereComparacao(a, b, a.compareTo(b)), "compareTo %s %s", a, b);
            InteiroGrande maior = a.compareTo(b) >= 0 ? a : b;
            InteiroGrande menor = maior == a ? b : a;
            verificar(Validador.confereSubtracao(maior, menor, maior.subtrai(menor)),
                    "subtração %s - %s", maior, menor);
            int m = gerador.inteiro(12);
            verificar(Validador.confereDeslocamento(a, m, a.desloca(m)), "%s * B^%d", a, m);
            if (a.tamanho() >= 2) {
                int corte = 1 + gerador.inteiro(a.tamanho() - 1);
                InteiroGrande alta = a.parteAlta(corte);
                InteiroGrande baixa = a.parteBaixa(corte);
                verificar(baixa.tamanho() == corte, "tamanho de parteBaixa");
                verificar(alta.desloca(corte).soma(baixa).equals(a),
                        "x1*B^m + x0 == x para %s, m=%d", a, corte);
            }
        }
        verificar(ig("5").subtrai(ig("5")).ehZero(), "a - a == 0");
        boolean lancou = false;
        try {
            ig("5").subtrai(ig("6"));
        } catch (ArithmeticException e) {
            lancou = true;
        }
        verificar(lancou, "5 - 6 deveria lançar ArithmeticException");
        lancou = false;
        try {
            ig("12345").subtrai(ig("123456789"));
        } catch (ArithmeticException e) {
            lancou = true;
        }
        verificar(lancou, "subtraendo maior (com mais posições) deveria lançar exceção");
        InteiroGrande x = ig("123");
        verificar(x.comTamanho(5).tamanho() == 5 && x.comTamanho(5).equals(x),
                "comTamanho mantém o valor");
        verificar(x.comTamanho(5).normalizado().tamanho() == 1, "normalizado remove zeros");
    }

    private void testarMultiplicacoes() {
        secao("multiplicação: todas as versões contra BigInteger");
        List<String[]> pares = new ArrayList<>();
        pares.add(new String[]{"0", "0"});
        pares.add(new String[]{"0", "123456789012345678901234567890"});
        pares.add(new String[]{"1", "98765"});
        pares.add(new String[]{"9999", "9999"});
        pares.add(new String[]{"10000", "10000"});
        pares.add(new String[]{"12345678901234567890", "98765432109876543210"});
        // 99...9 x 99...9 maximiza o vai-um nas somas (x1+x0), (y1+y0)
        for (int len = 1; len <= 40; len++) {
            pares.add(new String[]{repete('9', len), repete('9', len)});
            pares.add(new String[]{repete('9', len), repete('9', len + 3)});
        }
        // potências de 10 (muitos zeros) e tamanhos bem diferentes
        for (int k = 0; k <= 20; k += 3) {
            for (int j = 0; j <= 20; j += 5) {
                pares.add(new String[]{"1" + repete('0', k), "1" + repete('0', j)});
            }
        }
        pares.add(new String[]{"7", gerador.stringAleatoria(5000)});
        pares.add(new String[]{gerador.stringAleatoria(5000), "123"});
        pares.add(new String[]{gerador.stringAleatoria(3000), gerador.stringAleatoria(3000)});
        pares.add(new String[]{gerador.stringAleatoria(5000), gerador.stringAleatoria(1234)});
        pares.add(new String[]{gerador.stringAleatoria(4097), gerador.stringAleatoria(4095)});
        // aleatórios com tamanhos independentes (ímpares, não múltiplos de 4, etc.)
        for (int i = 0; i < 300; i++) {
            pares.add(new String[]{
                    gerador.stringAleatoria(1 + gerador.inteiro(600)),
                    gerador.stringAleatoria(1 + gerador.inteiro(600))});
        }

        for (Multiplicador mult : versoes()) {
            int falhasAntes = falhas;
            for (String[] p : pares) {
                InteiroGrande a = ig(p[0]);
                InteiroGrande b = ig(p[1]);
                InteiroGrande r = mult.multiplicar(a, b);
                verificar(Validador.confereProduto(a, b, r), "%s: %s x %s (|a|=%d, |b|=%d dígitos)",
                        mult.nome(), resumo(p[0]), resumo(p[1]), p[0].length(), p[1].length());
                verificar(r.tamanho() == r.tamanhoSignificativo(),
                        "%s: resultado com zeros à esquerda", mult.nome());
            }
            System.out.printf("    %-26s %d pares %s%n", mult.nome(), pares.size(),
                    falhas == falhasAntes ? "OK" : "COM FALHAS");
        }
    }

    private static String resumo(String s) {
        return s.length() <= 20 ? s : s.substring(0, 8) + "..." + s.substring(s.length() - 8);
    }

    private void testarContagens() {
        secao("contagem de multiplicações elementares");
        MultiplicacaoClassica classica = new MultiplicacaoClassica();
        DivisaoConquistaIngenua ingenua = new DivisaoConquistaIngenua();
        Karatsuba karatsuba = new Karatsuba();
        KaratsubaHibrido hibrido1 = new KaratsubaHibrido(1);

        // n = 2^k posições (4n dígitos decimais): clássica e ingênua fazem exatamente n^2
        for (int k = 0; k <= 8; k++) {
            int n = 1 << k;
            InteiroGrande a = gerador.aleatorio(InteiroGrande.DIGITOS_POR_POSICAO * n);
            InteiroGrande b = gerador.aleatorio(InteiroGrande.DIGITOS_POR_POSICAO * n);
            long esperado = (long) n * n;
            verificar(contar(classica, a, b) == esperado, "clássica n=%d: esperado %d", n, esperado);
            verificar(contar(ingenua, a, b) == esperado, "ingênua n=%d: esperado %d", n, esperado);
            verificar(contar(new KaratsubaHibrido(n), a, b) == esperado,
                    "híbrido com n0 >= n deve ser a clássica (n=%d)", n);
            verificar(contar(hibrido1, a, b) == contar(karatsuba, a, b),
                    "híbrido n0=1 deve contar igual ao Karatsuba puro (n=%d)", n);
        }

        // Números com posições 0 ou 1: as somas (x1+x0) nunca geram vai-um,
        // então o Karatsuba faz exatamente 3^k para n = 2^k, e o híbrido com
        // n0 = 2^j faz 3^(k-j) folhas de custo (2^j)^2.
        for (int k = 0; k <= 10; k++) {
            int n = 1 << k;
            InteiroGrande a = semVaiUm(n);
            InteiroGrande b = semVaiUm(n);
            verificar(contar(karatsuba, a, b) == potencia(3, k),
                    "Karatsuba sem vai-um n=2^%d: esperado 3^%d = %d, obtido %d",
                    k, k, potencia(3, k), contar(karatsuba, a, b));
            for (int j = 0; j <= k; j++) {
                long esperado = potencia(3, k - j) * potencia(4, j);
                long obtido = contar(new KaratsubaHibrido(1 << j), a, b);
                verificar(obtido == esperado, "híbrido n=2^%d, n0=2^%d: esperado %d, obtido %d",
                        k, j, esperado, obtido);
            }
        }
        System.out.println("    contagens conferidas para n = 2^k (k até 10)");
    }

    /** Número de n posições, cada uma 0 ou 1, com a mais significativa igual a 1. */
    private InteiroGrande semVaiUm(int n) {
        int[] v = new int[n];
        for (int i = 0; i < n - 1; i++) {
            v[i] = gerador.inteiro(2);
        }
        v[n - 1] = 1;
        return InteiroGrande.dePosicoes(v);
    }

    private static long contar(Multiplicador m, InteiroGrande a, InteiroGrande b) {
        m.zerarContador();
        m.multiplicar(a, b);
        return m.getMultiplicacoesElementares();
    }

    private static long potencia(long base, int exp) {
        long r = 1;
        for (int i = 0; i < exp; i++) {
            r *= base;
        }
        return r;
    }
}
