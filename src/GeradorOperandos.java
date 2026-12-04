import java.util.Random;

/**
 * Gera operandos aleatórios com exatamente n dígitos decimais. O dígito mais
 * significativo nunca é zero.
 * <p>
 * A semente é fixa, para os experimentos serem reproduzíveis: rodando de novo,
 * os pares são os mesmos.
 */
public final class GeradorOperandos {

    private final Random rnd;

    public GeradorOperandos(long semente) {
        this.rnd = new Random(semente);
    }

    /** Inteiro aleatório com exatamente nDigitos dígitos decimais. */
    public InteiroGrande aleatorio(int nDigitos) {
        return InteiroGrande.deString(stringAleatoria(nDigitos));
    }

    /** String decimal aleatória com exatamente nDigitos dígitos (o primeiro de 1 a 9). */
    public String stringAleatoria(int nDigitos) {
        if (nDigitos < 1) {
            throw new IllegalArgumentException("nDigitos deve ser >= 1");
        }
        StringBuilder sb = new StringBuilder(nDigitos);
        sb.append((char) ('1' + rnd.nextInt(9)));
        for (int i = 1; i < nDigitos; i++) {
            sb.append((char) ('0' + rnd.nextInt(10)));
        }
        return sb.toString();
    }

    /**
     * Gera 'quantidade' pares (a, b), cada um com nDigitos dígitos decimais.
     * pares[i][0] é a e pares[i][1] é b. Todas as versões recebem estes MESMOS pares.
     */
    public InteiroGrande[][] pares(int nDigitos, int quantidade) {
        InteiroGrande[][] p = new InteiroGrande[quantidade][2];
        for (int i = 0; i < quantidade; i++) {
            p[i][0] = aleatorio(nDigitos);
            p[i][1] = aleatorio(nDigitos);
        }
        return p;
    }

    /** Inteiro aleatório entre 0 e limite-1 (para os testes). */
    public int inteiro(int limite) {
        return rnd.nextInt(limite);
    }
}
