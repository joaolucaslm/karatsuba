/**
 * Versão 1: multiplicação clássica ("método escolar"), dígito a dígito.
 * <p>
 * Faz exatamente |a| * |b| multiplicações elementares: Theta(n^2) para dois
 * operandos de n posições. A rotina está em {@link Multiplicador#classico},
 * porque o Karatsuba híbrido também a usa.
 */
public class MultiplicacaoClassica extends Multiplicador {

    @Override
    public String nome() {
        return "classica";
    }

    @Override
    protected InteiroGrande multiplicarRec(InteiroGrande a, InteiroGrande b) {
        return classico(a, b);
    }
}
