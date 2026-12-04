import java.math.BigInteger;

/**
 * Conferência dos resultados com java.math.BigInteger.
 * <p>
 * Este é o ÚNICO arquivo do projeto que usa BigInteger, e só para conferir
 * resultados, como o enunciado permite. Nenhuma operação dos algoritmos
 * depende dele: os números passam para BigInteger por meio da string decimal.
 */
public final class Validador {

    private Validador() {
    }

    private static BigInteger big(InteiroGrande x) {
        return new BigInteger(x.toString());
    }

    /** Confere se p == a * b. */
    public static boolean confereProduto(InteiroGrande a, InteiroGrande b, InteiroGrande p) {
        return big(a).multiply(big(b)).toString().equals(p.toString());
    }

    /** Confere se s == a + b. */
    public static boolean confereSoma(InteiroGrande a, InteiroGrande b, InteiroGrande s) {
        return big(a).add(big(b)).toString().equals(s.toString());
    }

    /** Confere se r == a - b. */
    public static boolean confereSubtracao(InteiroGrande a, InteiroGrande b, InteiroGrande r) {
        return big(a).subtract(big(b)).toString().equals(r.toString());
    }

    /** Confere se r == a * B^m (B = 10^DIGITOS_POR_POSICAO). */
    public static boolean confereDeslocamento(InteiroGrande a, int m, InteiroGrande r) {
        BigInteger fator = BigInteger.TEN.pow(InteiroGrande.DIGITOS_POR_POSICAO * m);
        return big(a).multiply(fator).toString().equals(r.toString());
    }

    /** Confere se o sinal de 'resultado' bate com a comparação de a e b. */
    public static boolean confereComparacao(InteiroGrande a, InteiroGrande b, int resultado) {
        return Integer.signum(big(a).compareTo(big(b))) == Integer.signum(resultado);
    }
}
