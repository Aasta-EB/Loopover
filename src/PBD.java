import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Arrays;

/**
 * PBD (Pattern DataBase) for the 4x4 Loopover.
 *
 * Reads a .dat file and allows for querying—given a board represented as a bitboard—
 * the minimum number of moves required to solve the pattern of the tracked pieces.
 *
 * File format (binary, little-endian):
 *   [0..3]  uint32 = number of entries in the table
 *   [4..]   a sequence of bytes, each representing the minimum depth for a given pattern
 *
 * The pattern consists of a list of tracked pieces: the smallest piece is fixed 
 * to its own position, which normalizes the board. Consequently, a table for n 
 * pieces indexes P(15, n-1) patterns (32,432,400 for 8 pieces; 3,603,600 for 7).
 *
 * The query index is a bijective Lehmer code, mapping to the range [0, size).
 *
 * TODO Task 3: Implement all methods marked with TODO.
 */
public final class PBD {

    /** P(15,7) = number of states for the 8-piece pattern after normalization. */
    public static final int TAMANNO = 32_432_400;

    // Lehmer coefficients: P(14,0)=1, P(14,1)=9, P(14,2)=90, ..., P(14,6)=2162160
    // COEFS[i] = descending product (14-i+1)*(14-i)*(...)*(14-6+1)


    // Lehmer coefficients, from the first remaining element to the last:
    // P(14,6)=2162160, P(13,5)=154440, ..., P(9,1)=9, P(8,0)=1
    // COEFS[i] = P(14-i, 6-i): product starting from 14-i downwards, with 6-i factors
    // (for the last element, the product is empty and equals 1)
    static final int[] COEFS = {2_162_160, 154_440, 11_880, 990, 90, 9, 1};

    // SWAR masks for nibble-by-value searching (locatePiece)
    static final long MASCARA_UNOS = 0x1111111111111111L;
    static final long MASCARA_TOPS = 0x8888888888888888L;

    private final byte[] datos;   // depth table
    private final int[] piezas;   // tracked items, in ascending order
    private final int[] resto;    // pieces[1..]: those indexed by Lehmer
    private final int[] coefs;    // Lehmer coefficients, one for each remainder term
    private final int minimo;     // pieces[0]: fixed in its own square

    /**
     * Loads the "every-other-piece" PBD from a classpath resource
     * (e.g., "/pdb8.dat" with a minimum of 0 or 1). Delegates to the version that
     * takes a list of pieces: {minimum, minimum+2, ..., minimum+14}.
     * TODO: construct the array and delegate.
     */
    public static PBD desdeRecurso(String nombreRecurso, int minimo) throws IOException {
        // TODO

        int[] tileArray = new int[8]; 

        for(int i = 0; i < 8; i++)
        {
            tileArray[i] = minimo +2*i; 
        }

        return desdeRecurso(nombreRecurso, tileArray);

        // throw new UnsupportedOperationException("TODO: Tarea 3 - desdeRecurso(String,int)");
    }

    /**
     * Loads the PBD for the specified pattern from a classpath resource
     * (e.g., "/pdbL.dat" for the L-shaped pattern {0,1,2,3,4,8,12}).
     * Use: PBD.class.getResourceAsStream(resourceName)
     * TODO: Open the stream, read all bytes using readAllBytes(), and delegate to PBD(byte[], int[]).
     */
    public static PBD desdeRecurso(String nombreRecurso, int[] piezas) throws IOException {
        // TODO

        try(InputStream input = PBD.class.getResourceAsStream(nombreRecurso)){
            if(input == null)
            {
                throw new IOException("Wrong with reading file in desde recurso");
            }
            byte[] allBytes = input.readAllBytes();
            return new PBD(allBytes, piezas);

        } 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - desdeRecurso(String,int[])");
    }

    /** Number of entries in the table. TODO: return datos.length */
    public int tamanno() {
        return datos.length;
    }

    /** Items tracked in ascending order. TODO: return piezas.clone() */
    public int[] piezas() {
        return piezas.clone();
    }

    /**
     * Primary private constructor: validates the format of the .dat file and
     * initializes datos[], piezas[], resto[], coefs[], and minimo.
     *
     * Validation:
     *   - piezas: between 2 and 10 elements, unique, within the range 0–15 (sorted)
     *   - tamanno = P(15, piezas.length - 1); completo.length == 4 + tamanno
     *   - Read a little-endian uint32 from bytes [0–3] and compare it with tamanno
     * Initialization:
     *   - datos = a copy of completo[4..]
     *   - resto = piezas[1..]; coefs[i] = P(14-i, resto.length-1-i)
     */
    private PBD(byte[] completo, int[] piezas) throws IOException {
        // TODO: validate, sort, and calculate size, remainder, and coefficients
        
        
        if(!(piezas.length >= 2) || !(piezas.length <= 10))
        { 
            throw new IOException("Wrong strcuture of input in PBD constructor");
        }
       
        for(int i = 0; i < piezas.length; i++)
        {
            if((piezas[i] < 0) || (piezas[i] > 15))
            {
                throw new IOException("Not correct value for piezas in PBD");
            }
            for(int j = i+1; j < piezas.length; j++)
            {
                if(piezas[i] == piezas[j])
                {
                    throw new IOException("Not correct value for piezas in PBD");
                }
            }
        }

            
        int[] copyOfPiezas = Arrays.copyOf(piezas, piezas.length);
        Arrays.sort(copyOfPiezas);

        this.piezas = copyOfPiezas; 

        long tamano = 1;
        int value = 15; 
        for(int i = 0; i < piezas.length -1; i++)
        {
            tamano *= value;
            value--; 
        }
        if(!(completo.length == 4 + tamano))
        {
            throw new IOException("Not correct length input in PBD constructor");
        }

        long header = 0; 

        for(int i = 0; i < 4; i++)
        {
            header |= (long) (completo[i] & 0xFF) << (8 * i);
        }

        if(header != tamano)
        {
            throw new IOException("Wrong file use for this board");
        }
        
        this.datos = Arrays.copyOfRange(completo, 4, completo.length);
        this.resto = Arrays.copyOfRange(this.piezas, 1, this.piezas.length);
        int coefs[] = new int[resto.length]; 
        for(int i = 0; i < resto.length; i++)
        {
            int j = 14; 
            int sum = 1; 
            for(int k = 0; k < resto.length - 1 - i; k++)
            {
                sum *= (j-i); 
                j--;
            }
            coefs[i] = sum;
        }
        this.coefs = coefs;
        this.minimo = copyOfPiezas[0];
        
        // throw new UnsupportedOperationException("TODO: Tarea 3 - PBD(byte[], int[])");
    }

    // =========================================================================
    // Consulta principal — TODO Tarea 3
    // =========================================================================

    /**
     * Returns the minimum number of moves for the board configuration.
     * Steps: normalize(board) → calculateIndex(normalized) → data[index] & 0xFF
     */
    public int valor(long tablero) {
        // TODO
        long normalized = normalizar(tablero);
        int index = calcularIndice(normalized);

        return datos[index] & 0xFF; 

        // throw new UnsupportedOperationException("TODO: Tarea 3 - valor(long)");
    }

    public int valor(Estado estado) {
        return valor(estado.bitboard());
    }

    // =========================================================================
    // Normalization — TODO Task 3
    // =========================================================================

    /**
    * Shift the board so that the smallest piece ends up on its target square.
     * Calcular dr = (fila_objetivo - fila_actual + 4) % 4
     *         dc = (col_objetivo  - col_actual  + 4) % 4
     * Llamar a trasladar(e, dr, dc).
     */
    long normalizar(long e) {
        // TODO
        int cell = localizarPieza(e, minimo);

        int cellRow = cell/4;
        int cellColumn = cell%4;

        int targetRow = minimo/4;
        int targetColumn = minimo%4; 

        int dr = (targetRow - cellRow + 4) % 4;
        int dc = (targetColumn - cellColumn + 4) % 4;

        return trasladar(e, dr, dc);
        // throw new UnsupportedOperationException("TODO: Tarea 3 - normalizar");
    }

    /**
     * Cyclically shifts the board: `dr` rows down and `dc` columns to the right.
     * Call `rotarColumna(e, true)` `dr` times and `rotarFila(e, true)` `dc` times.
     */
    private static long trasladar(long e, int dr, int dc) {
        for(int i = 0; i < dr; i++)
        {
            e = rotarColumna(e, true); 
        }
        for(int j = 0; j < dc; j++)
        {
            e = rotarFila(e, true);
        }

        return e; 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - trasladar");
    }

    /** Rotates all rows one cell to the right (right=true) or to the left. */
    private static long rotarFila(long e, boolean derecha) {

        long rotated;
        if(derecha)
        {
            long rowMaskRight = 0x0FFF0FFF0FFF00FFFL;
            long wrapMaskRight = 0xF000F000F000F000L;
            rotated = ((e & rowMaskRight) << 4)|((e & wrapMaskRight) >>> 12);
        }
        else
        {
            long rowMaskLeft = 0xFFF0FFF0FFF0FFF0L;
            long wrapMaskLeft = 0x000F000F000F000FL;
             rotated = ((e & rowMaskLeft) >>> 4)|((e & wrapMaskLeft) << 12);
        }
   
        return rotated; 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - rotarFila");
    }

    /** Rotates all columns one cell downward (down=true) or upward. */
    private static long rotarColumna(long e, boolean abajo) {
        long rotated;
        if(abajo)
        {
            rotated = Long.rotateLeft(e, 16);
        }
        else
        {
            rotated = Long.rotateRight(e, 16);
        }
   
        return rotated; 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - rotarColumna");
    }

    // =========================================================================
    // SWAR: locate item by value — TODO Task 3
    // =========================================================================

    /**
     * Locate the cell containing piece v using SWAR without a loop.
     *
     * Technique:
     *   long y = e ^ (MASCARA_UNOS * v)   // XOR: pone a 0 el nibble con valor v
     *   long anySet = (y | (y<<1) | (y<<2) | (y<<3)) & MASCARA_TOPS
     *   long zero   = (~anySet) & MASCARA_TOPS   // bit 3 del nibble 0 = el que buscamos
     *   return Long.numberOfTrailingZeros(zero) / 4
     */
    static int localizarPieza(long e, int v) {
        // TODO
        long y = e^(MASCARA_UNOS * v); 
        long anySet = (y | (y<<1) | (y<<2) | (y<<3)) & MASCARA_TOPS;
        long zero = (~anySet) & MASCARA_TOPS; 
        return Long.numberOfTrailingZeros(zero)/4;

        // throw new UnsupportedOperationException("TODO: Tarea 3 - localizarPieza");
    }

    // =========================================================================
    // Lehmer code — TODO Task 3
    // =========================================================================

    /**
     * Relative position of the cell among the 15 available spaces (excluding the one with the minimum value).
     * If cell < minimum → return cell; otherwise → return cell - 1.
     */
    private int rangoLibre(int celda) {
        // TODO
        if(celda < minimo)
        {
            return celda; 
        }

        return celda - 1; 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - rangoLibre");
    }

   /**
     * Calculates the Lehmer code of the normalized pattern.
     *
     * Para cada pieza del array resto[] (en orden):
     *   celda = localizarPieza(e, resto[i])
     *   rango = rangoLibre(celda) - Integer.bitCount(usadas & ((1 << celda) - 1))
     *   idx  += rango * COEFS[i]
     *   usadas |= (1 << celda)
     *
    * "used" is a bitmask of the positions already processed; it is used to count
     * how many positions with a value lower than the current one have already been used (Lehmer inversions).
     */
    int calcularIndice(long e) {
        // TODO

        int celda;
        int range;
        int idx =0; 
        int used = 0; 

        for(int i = 0; i < resto.length; i++)
        {
           celda = localizarPieza(e, resto[i]);
           range = rangoLibre(celda) - Integer.bitCount(used & ((1 << celda) - 1));
           idx += range * COEFS[i];
           used |= (1 << celda); 
        }

        return idx; 
        // throw new UnsupportedOperationException("TODO: Tarea 3 - calcularIndice");
    }
}
