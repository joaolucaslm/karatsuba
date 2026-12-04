/**
 * Versão 2: divisão e conquista ingênua, com QUATRO multiplicações recursivas.
 *
 * <pre>
 *   x = x1*B^m + x0,   y = y1*B^m + y0
 *   x*y = x1y1*B^(2m) + (x1y0 + x0y1)*B^m + x0y0
 * </pre>
 *
 * Recorrência: T(n) = 4T(n/2) + cn, que resulta em Theta(n^2). Só dividir não
 * melhora nada em relação ao método clássico.
 *
 * <h2>Tamanhos diferentes ou ímpares</h2>
 * Em cada chamada, n = max(|a|, |b|) e os dois operandos são completados com
 * zeros à esquerda até n posições. O corte é em m = floor(n/2): x0 fica com as
 * m posições baixas e x1 com as ceil(n/2) altas. O caso base é n = 1, com uma
 * multiplicação elementar. Quando n é potência de 2, o total é exatamente n^2.
 */
public class DivisaoConquistaIngenua extends Multiplicador {

    @Override
    public String nome() {
        return "dc_ingenua";
    }

    @Override
    protected InteiroGrande multiplicarRec(InteiroGrande a, InteiroGrande b) {
        int n = Math.max(a.tamanho(), b.tamanho());
        if (n == 1) {
            return produtoDeDigitos(a, b);
        }
        a = a.comTamanho(n);
        b = b.comTamanho(n);

        int m = n / 2;                          // floor(n/2) posições na parte baixa
        InteiroGrande x0 = a.parteBaixa(m);
        InteiroGrande x1 = a.parteAlta(m);      // ceil(n/2) posições
        InteiroGrande y0 = b.parteBaixa(m);
        InteiroGrande y1 = b.parteAlta(m);

        // quatro subproblemas de tamanho ~n/2
        InteiroGrande z2 = multiplicarRec(x1, y1);
        InteiroGrande x1y0 = multiplicarRec(x1, y0);
        InteiroGrande x0y1 = multiplicarRec(x0, y1);
        InteiroGrande z0 = multiplicarRec(x0, y0);

        // combinação em Theta(n): somas e deslocamentos
        InteiroGrande meio = x1y0.soma(x0y1);
        return z2.desloca(2 * m)
                .soma(meio.desloca(m))
                .soma(z0)
                .normalizado();
    }
}
