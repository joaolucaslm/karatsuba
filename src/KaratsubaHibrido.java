/**
 * Versão 4: Karatsuba híbrido.
 * <p>
 * Igual ao Karatsuba, mas, quando o subproblema tem n &lt;= n0 posições, troca a
 * recursão pela multiplicação clássica (custo c'n^2). Para n pequeno a clássica
 * é mais rápida na prática: não aloca vetores, não faz chamadas recursivas e
 * não faz somas e subtrações extras. A recursão do Karatsuba só compensa quando
 * n é grande o bastante.
 * <p>
 * O limiar n0 é medido em POSIÇÕES na base B (1 posição = 4 dígitos decimais).
 * Com n0 = 1 o comportamento e a contagem ficam idênticos aos do Karatsuba puro.
 */
public class KaratsubaHibrido extends Karatsuba {

    private final int n0;

    /**
     * @param n0 limiar em posições: subproblemas com n &lt;= n0 usam a clássica
     */
    public KaratsubaHibrido(int n0) {
        if (n0 < 1) {
            throw new IllegalArgumentException("n0 deve ser >= 1");
        }
        this.n0 = n0;
    }

    public int getN0() {
        return n0;
    }

    @Override
    public String nome() {
        return "karatsuba_hibrido(n0=" + n0 + ")";
    }

    @Override
    protected boolean ehCasoBase(int n) {
        return n <= n0;
    }

    /** Usa a clássica sobre os operandos completados até n posições: n^2 multiplicações. */
    @Override
    protected InteiroGrande resolverCasoBase(InteiroGrande a, InteiroGrande b, int n) {
        return classico(a.comTamanho(n), b.comTamanho(n));
    }
}
