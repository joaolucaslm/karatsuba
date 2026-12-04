/**
 * Base comum das versões de multiplicação.
 * <p>
 * Guarda o contador de multiplicações elementares (posição x posição) e tem
 * a rotina clássica e o caso base de 1 posição, usados por mais de uma versão.
 * <p>
 * O que conta como multiplicação elementar: cada produto x[i] * y[j] entre
 * duas posições. NÃO contam os deslocamentos por B^m (cópia de vetor), as
 * somas e subtrações, nem as operações / e % do vai-um (normalização).
 */
public abstract class Multiplicador {

    /** Multiplicações elementares feitas desde o último zerarContador(). */
    protected long multiplicacoesElementares;

    /** Nome curto da versão (usado no console e nos CSV). */
    public abstract String nome();

    /**
     * Multiplica a * b e devolve o resultado sem zeros à esquerda. Os operandos
     * são normalizados antes, para que zeros à esquerda vindos de fora não
     * aumentem a contagem.
     */
    public final InteiroGrande multiplicar(InteiroGrande a, InteiroGrande b) {
        return multiplicarRec(a.normalizado(), b.normalizado()).normalizado();
    }

    /** Implementação de cada versão. Pode devolver um resultado com zeros à esquerda. */
    protected abstract InteiroGrande multiplicarRec(InteiroGrande a, InteiroGrande b);

    public void zerarContador() {
        multiplicacoesElementares = 0;
    }

    public long getMultiplicacoesElementares() {
        return multiplicacoesElementares;
    }

    /**
     * Multiplicação clássica ("método escolar"), Theta(|a| * |b|).
     * <p>
     * Para cada posição x[i] percorremos todas as posições y[j], acumulando
     * x[i]*y[j] em r[i+j] e levando o vai-um para a posição seguinte. É a conta
     * armada de papel, só que na base B. São |a| * |b| multiplicações elementares.
     * <p>
     * Overflow: t = r[i+j] + x[i]*y[j] + vaiUm &lt;= (B-1) + (B-1)^2 + (B-1) = B^2 - 1,
     * que cabe em int para B &lt;= 10^4. Também vale vaiUm = t / B &lt;= B - 1.
     */
    protected final InteiroGrande classico(InteiroGrande a, InteiroGrande b) {
        final int base = InteiroGrande.BASE;
        int[] x = a.vetorInterno();
        int[] y = b.vetorInterno();
        int na = x.length;
        int nb = y.length;
        int[] r = new int[na + nb];
        for (int i = 0; i < na; i++) {
            int xi = x[i];
            int vaiUm = 0;
            for (int j = 0; j < nb; j++) {
                int t = r[i + j] + xi * y[j] + vaiUm;   // multiplicação elementar
                r[i + j] = t % base;
                vaiUm = t / base;
            }
            // r[i + nb] ainda não foi escrito por nenhuma linha anterior (a linha
            // i-1 vai no máximo até r[i-1+nb]), então recebe só o vai-um.
            r[i + nb] = vaiUm;
            multiplicacoesElementares += nb;            // nb produtos nesta linha
        }
        return InteiroGrande.envolver(r);
    }

    /**
     * Caso base dos algoritmos recursivos puros: operandos de 1 posição.
     * Uma única multiplicação elementar, contada mesmo quando um dígito é 0,
     * para a contagem seguir a recorrência teórica.
     */
    protected final InteiroGrande produtoDeDigitos(InteiroGrande a, InteiroGrande b) {
        multiplicacoesElementares++;
        return InteiroGrande.deValor(a.digito(0) * b.digito(0)); // < B^2, cabe em int
    }
}
