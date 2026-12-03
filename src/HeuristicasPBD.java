import java.io.IOException;
import java.util.function.LongToIntFunction;

/**
 * 8-piece pattern-based heuristics (PBD) for Loopover.
 *
 * Loads the three pattern databases (even, odd, and the L-pattern) from the
 * classpath resources and exposes admissible heuristic functions as
 * LongToIntFunction (operating on the bitboard). The combined heuristic PBD_8
 * returns the maximum of the even and odd values; PBD_8_L adds the L-pattern,
 * which provides more information—by taking the maximum—while remaining admissible.
 *
 * TODO Task 3: Implement the constructor and all methods.
 */
public final class HeuristicasPBD {

    public static final String RECURSO_PARES   = "/pdb8.dat";
    public static final String RECURSO_IMPARES = "/pdb8_impares.dat";
    public static final String RECURSO_L       = "/pdbL.dat";

    /** L-pattern: the first row and the first column (7 pieces). */
    public static final int[] PIEZAS_L = {0, 1, 2, 3, 4, 8, 12};

    public enum Tipo {
        PARES_8,
        IMPARES_8,
        PBD_8,       // max(pares, impares) — admissible
        PBD_8_SUMA,  // pares + impares — Not admissible in Loopover
        PBD_8_L      // max(pares, impares, patron L) — admissible
    }

    private final PBD pares;
    private final PBD impares;
    private final PBD l;

    /**
     * Loads the three PBDs from the classpath.
     * pares   = PBD.desdeRecurso(RECURSO_PARES,   0)
     * impares = PBD.desdeRecurso(RECURSO_IMPARES, 1)
     * l       = PBD.desdeRecurso(RECURSO_L, PIEZAS_L)
     * TODO: implementar.
     */
    public HeuristicasPBD() throws IOException {
        // TODO
        this.pares = PBD.desdeRecurso(RECURSO_PARES, 0);
        this.impares = PBD.desdeRecurso(RECURSO_IMPARES, 1);
        this.l = PBD.desdeRecurso(RECURSO_L, PIEZAS_L);
    }

   /**
     * Returns the heuristic function indicated by the type.
     * TODO: implement the switch based on the type.
     */
    public LongToIntFunction funcion(Tipo tipo) {
        // TODO: switch (tipo) { case PARES_8 → pares::valor; case IMPARES_8 → impares::valor;
        //       case PBD_8 → estado → Math.max(pares.valor(estado), impares.valor(estado));
        //       case PBD_8_SUMA → estado → pares.valor(estado) + impares.valor(estado); }

        switch(tipo)
        {
            case PARES_8: 
                return pares::valor;
                // break; 
            case IMPARES_8: 
                return impares::valor; 
                // break; 
            case PBD_8: 
             /*    PBD
            Estado estado = 
                return Math.max(pares.valor(estado), impares.valor(estado));*/
                break; 
            case PBD_8_SUMA: 
                /* 
                return pares.valor(estado) + impares.valor(estado); */
                break; 
            default: 
                // break; 
                
            throw new UnsupportedOperationException("TODO: Tarea 3 - funcion(Tipo)");

        }
    }

    /** TODO: return pares.valor(estado) */
    public int valorPares(Estado estado) {
        return pares.valor(estado);
    }

    /** TODO: return impares.valor(estado) */
    public int valorImpares(Estado estado) {
        return impares.valor(estado);
    }

    /** max(pares, impares) — admisible. TODO: implementar. */
    public int valorMaximo(Estado estado) {
        return Math.max(pares.valor(estado), impares.valor(estado));
    }

    /** pares + impares — NO admisible. TODO: implementar. */
    public int valorSuma(Estado estado) {
        return pares.valor(estado)+impares.valor(estado); 
    }

    /** patron en L. TODO: return l.valor(estado) */
    public int valorL(Estado estado) {
        return l.valor(estado);
    }

    /** max(pares, impares, patron L) — admisible. TODO: implementar. */
    public int valorMaximoConL(Estado estado) {
        if(pares.valor(estado) < impares.valor(estado))
        {
            return Math.max(l.valor(estado), impares.valor(estado));
        }
        else if(l.valor(estado) < impares.valor(estado))
        {
            return Math.max(pares.valor(estado), impares.valor(estado));
        }
        else
        {
            throw new UnsupportedOperationException("TODO: Tarea 3 - valorMaximoConL");
        }
    }
}
