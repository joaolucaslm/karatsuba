/**
 * Versão 3: Karatsuba, com apenas TRÊS multiplicações recursivas.
 *
 * <pre>
 *   x = x1*B^m + x0,   y = y1*B^m + y0
 *   z2 = x1*y1
 *   z0 = x0*y0
 *   z1 = (x1 + x0)(y1 + y0) - z2 - z0      (= x1y0 + x0y1)
 *   x*y = z2*B^(2m) + z1*B^m + z0
 * </pre>
 *
 * Recorrência: T(n) = 3T(n/2) + cn, que resulta em Theta(n^log2(3)), aproximadamente Theta(n^1.585).
 * O termo cn vem das somas (x1+x0), (y1+y0), das duas subtrações, dos
 * deslocamentos e das somas finais, todos Theta(n).
 *
 * <h2>Tamanhos diferentes ou ímpares</h2>
 * Igual à versão ingênua: n = max(|a|,|b|), os dois operandos são completados
 * com zeros à esquerda até n, e o corte é em m = floor(n/2), com x0 tendo m
 * posições e x1 ceil(n/2).
 *
 * <h2>Dígito extra em (x1 + x0) e (y1 + y0)</h2>
 * Essas somas podem gerar vai-um e ficar com ceil(n/2) + 1 posições. Elas são
 * passadas assim mesmo para a chamada recursiva, que completa o outro operando
 * com zero se for preciso. Por isso, no pior caso, T(n) &lt;= 3T(ceil(n/2) + 1) + cn.
 * <p>
 * Terminação: para n &gt;= 4 vale ceil(n/2) + 1 &lt; n, então o tamanho diminui. Para
 * n = 2 e n = 3 o tamanho pode se repetir, mas o VALOR diminui. Se s = x1*B^m + x0
 * com x1 &gt; 0, então x1 + x0 &lt; s. Como o valor não pode diminuir para sempre,
 * as somas acabam sem vai-um e a recursão sempre chega a n = 1.
 *
 * <h2>Sinal</h2>
 * (x1+x0)(y1+y0) = z2 + z0 + (x1y0 + x0y1) &gt;= z2 + z0, então as duas
 * subtrações nunca ficam negativas e o TAD sem sinal basta.
 */
public class Karatsuba extends Multiplicador {

    @Override
    public String nome() {
        return "karatsuba";
    }

    /** Diz se a recursão deve parar em n posições. No Karatsuba puro, só em n = 1. */
    protected boolean ehCasoBase(int n) {
        return n == 1;
    }

    /** Resolve o caso base. No Karatsuba puro, uma multiplicação de dígitos. */
    protected InteiroGrande resolverCasoBase(InteiroGrande a, InteiroGrande b, int n) {
        return produtoDeDigitos(a, b);
    }

    @Override
    protected InteiroGrande multiplicarRec(InteiroGrande a, InteiroGrande b) {
        int n = Math.max(a.tamanho(), b.tamanho());
        if (ehCasoBase(n)) {
            return resolverCasoBase(a, b, n);
        }
        a = a.comTamanho(n);
        b = b.comTamanho(n);

        int m = n / 2;                          // floor(n/2) posições na parte baixa
        InteiroGrande x0 = a.parteBaixa(m);
        InteiroGrande x1 = a.parteAlta(m);      // ceil(n/2) posições
        InteiroGrande y0 = b.parteBaixa(m);
        InteiroGrande y1 = b.parteAlta(m);

        // três subproblemas
        InteiroGrande z2 = multiplicarRec(x1, y1);
        InteiroGrande z0 = multiplicarRec(x0, y0);
        InteiroGrande sx = x1.soma(x0);         // ceil(n/2) ou ceil(n/2)+1 posições
        InteiroGrande sy = y1.soma(y0);
        InteiroGrande z1 = multiplicarRec(sx, sy)
                .normalizado()
                .subtrai(z2)
                .subtrai(z0);                   // = x1y0 + x0y1, nunca negativo

        // combinação em Theta(n)
        return z2.desloca(2 * m)
                .soma(z1.desloca(m))
                .soma(z0)
                .normalizado();
    }
}
