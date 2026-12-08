import java.io.IOException;

/**
 * Admissible heuristics for the 4x4 Loopover puzzle based on toroidal geometry.
 *
 * TODO Task 3: Implement the three versions that take a bitboard as input, along with
 * their private helper methods. The versions that take an `Estado` (State) object are
 * already implemented; they simply delegate to the bitboard-based versions. To read a
 * cell from a bitboard, use `Estado.ficha(bitboard, casilla)`—do not construct an `Estado` object.
 */
public final class Heuristicas {

    private Heuristicas() {}

    /** Version con Estado de {@link #heuristicaManhattanToroidal(long)}. */
    public static int heuristicaManhattanToroidal(Estado estado) {
        return heuristicaManhattanToroidal(estado.bitboard());
    }

    /**
     * Sum of toroidal Manhattan distances from each tile to its target square.
     * For tile v at square i: d_row = min(|fi-fv|, 4-|fi-fv|); the same applies to the column.
     * It is not admissible (a single action moves 8 tiles), but it is informative.
     * TODO: implement.
     */
    public static int heuristicaManhattanToroidal(long bitboard) {
        // TODO: iterate through the 16 squares using Estado.ficha(bitboard, square),
        //       calculate the toroidal distance for the row and column, and sum them up
        int totalDistance = 0; 
        for(int i = 0; i < 16; i++)
        {
            int tile = (int) ((bitboard >>> (4 * i)) & 0xF);
            int currentRowPos = i / 4; 
            int currentColumnPos = i % 4;
            int goalRow = tile / 4;
            int goalColumn = tile % 4; 

            int rowDistance = Math.abs(currentRowPos - goalRow);
            int columnDistance = Math.abs(currentColumnPos - goalColumn);
            int toroidalColumn = Math.min(columnDistance, 4 - columnDistance);
            int toroidalRow = Math.min(rowDistance, 4 - rowDistance);

            totalDistance += toroidalColumn + toroidalRow;
        }

        return totalDistance;

        // throw new UnsupportedOperationException("TODO: Tarea 3 - heuristicaManhattanToroidal");
    }

    /** Version con Estado de {@link #heuristicaManhattanAdmisible(long)}. */
    public static int heuristicaManhattanAdmisible(Estado estado) {

        return heuristicaManhattanAdmisible(estado.bitboard());
    }

    /**
     * Admissible Manhattan distance: max(ceil(rowSum/4), ceil(colSum/4)).
     * A single chained action can reduce row distances by at most 4 and column distances by at most 4.
     * Since both improvements occur within the same action, the bound is the maximum of the two quotients.
     * TODO: implement.
     */
    public static int heuristicaManhattanAdmisible(long bitboard) {
        // TODO: accumulate `sumaFila` and `sumaCol` (toroidal row and column distances, separately)
        //       return Math.max((sumaFila + LADO - 1) / LADO, (sumaCol + LADO - 1) / LADO)
        int sumRowDistance = 0; 
        int sumColumnDistance = 0; 
        for(int i = 0; i < 16; i++)
        {
            int tile = (int) ((bitboard >>> (4 * i)) & 0xF);
            int currentRowPos = i / 4; 
            int currentColumnPos = i % 4;
            int goalRow = tile / 4;
            int goalColumn = tile % 4; 

            int rowDistance = Math.abs(currentRowPos - goalRow);
            int columnDistance = Math.abs(currentColumnPos - goalColumn);
            int toroidalColumn = Math.min(columnDistance, 4 - columnDistance);
            int toroidalRow = Math.min(rowDistance, 4 - rowDistance);

            sumRowDistance += toroidalRow;
            sumColumnDistance += toroidalColumn;
        }

        return Math.max((sumRowDistance + Estado.LADO - 1) / Estado.LADO, (sumColumnDistance + Estado.LADO - 1) / Estado.LADO);
        // throw new UnsupportedOperationException("TODO: Tarea 3 - heuristicaManhattanAdmisible");
    }

    /** Version con Estado de {@link #heuristicaPermutaciones(long)}. */
    public static int heuristicaPermutaciones(Estado estado) {
        return heuristicaPermutaciones(estado.bitboard());
    }

    /**
     * Row and column permutation heuristic (NOT admissible).
     * Combines the positional cost (moving tiles to their correct row/column) with the
     * internal ordering cost (rotating tiles within their target row/column).
     * It takes the maximum of both components because each action advances both the row and the column.
     *
     * NOTE: The ordering component is NOT a lower bound (a tile could leave its
     * row/column and return already correctly aligned); therefore, the heuristic
     * may overestimate and does NOT guarantee optimality in A*. Counterexample: 00011404120906071310150308050211
     * has an optimal value of <= 7, but this heuristic returns 8. For optimality, use
     * MANHATTAN_ADMISIBLE, PARES_8, IMPARES_8, or PBD_8.
     * TODO: Implement.
     */
    public static int heuristicaPermutaciones(long bitboard) {
        // TODO: calculate posFilas, posCols, ordFilas (costeOrdenFilas), and ordCols (costeOrdenColumnas)
        //       return Math.max(Math.max(posFilas, posCols), Math.max(ordFilas, ordCols))
        // STILL NEED TO FIGURE OUT posFilas and posCols ___________________________________________________________________________________________________________________
        int posFilasColumnas = heuristicaManhattanAdmisible(bitboard);
        int ordFilas = costeOrdenFilas(bitboard);
        int ordCols = costeOrdenColumnas(bitboard); 
        return Math.max(posFilasColumnas, Math.max(ordFilas, ordCols));

        // throw new UnsupportedOperationException("TODO: Tarea 3 - heuristicaPermutaciones");
    }

    // =========================================================================
    // Private helpers for heuristicPermutations — TODO Task 3
    // =========================================================================


   /** Cost of ordering the pieces within each row (this is NOT a lower bound; see above). */
    private static int costeOrdenFilas(long bitboard) {

        int rowCost = 0; 
        for(int row = 0; row < 4; row++)
        {

            int[] tiles = new int[4];
            int n = 0; 
            for(int i = 0; i < 4; i++)
            {
                int tile = (int) ((bitboard >>> ((row * 4 + i)*4)) & 0xF); 
                if(tile/4 == row)
                {
                    tiles[n++] = tile; 
                }
            }

            int cost = minimoRotaciones(tiles, n, row, bitboard);
            if(cost > rowCost)
            {
                rowCost = cost;
            }
        }

        return rowCost; 
        // throw new UnsupportedOperationException("TODO: Tarea 3");
    }

    /** Cost of ordering the pieces within each column (this is NOT a lower bound; see above). */
    private static int costeOrdenColumnas(long bitboard) {

        int columnCost = 0; 
        for(int column = 0; column < 4; column++)
        {

            int[] tiles = new int[4];
            int n = 0; 
            for(int i = 0; i < 4; i++)
            {
                int tile = (int) ((bitboard >>> ((i * 4 + column)*4)) & 0xF); 
                if(tile%4 == column)
                {
                    tiles[n++] = tile; 
                }
            }

            int cost = minimoRotacionesColumna(tiles, n, column, bitboard);
            if(cost > columnCost)
            {
                columnCost = cost;
            }
        }

        return columnCost; 
        // throw new UnsupportedOperationException("TODO: Tarea 3");
    }

    /**
     * Minimum rotations of the given row to align the homing pieces with their target column.
     * Test the 4 possible shifts and choose the one that maximizes the number of aligned pieces.
     */
    private static int minimoRotaciones(int[] fichas, int n, int fila, long bitboard) {

        int count = -1; 
        int bestShift = 0; 

        if(n == 0){ return 0; }

        if(fichas.length < n)
        {
            throw new IllegalArgumentException("Wrong input, fichas is longer in minimoRotaciones");
        }

        for(int k = 0; k < 4; k++)
        {
            
            int newCount = 0; 

            for(int i = 0; i < n; i ++)
            {
                int currentColumn = localizarEnFila(bitboard, fila, fichas[i]); 
                int goalColumn = fichas[i] % 4; 

                if((currentColumn + k)%4 == goalColumn)
                {
                    newCount++; 
                }
            }
      
            if(count < newCount)
            {
                count = newCount; 
                bestShift = k;
            }
        }

        return bestShift;

        // throw new UnsupportedOperationException("TODO: Tarea 3");
    }

    /** Minimum rotations of the given column to align the homing pieces with their target row. */
    private static int minimoRotacionesColumna(int[] fichas, int n, int col, long bitboard) {

        int count = -1; 
        int bestShift = 0; 

        if(n == 0){ return 0; }

        if(fichas.length < n)
        {
            throw new IllegalArgumentException("Wrong input, fichas is longer in minimoRotaciones");
        }

        for(int k = 0; k < 4; k++)
        {
            
            int newCount = 0; 

            for(int i = 0; i < n; i ++)
            {
                int currentRow = localizarEnColumna(bitboard, fichas[i], col); 
                int goalRow = fichas[i] / 4; 

                if((currentRow + k)%4 == goalRow)
                {
                    newCount++; 
                }
            }
      
            if(count < newCount)
            {
                count = newCount; 
                bestShift = k;
            }
        }

        return bestShift;


        // throw new UnsupportedOperationException("TODO: Tarea 3");
    }

    /** Column (0..3) where the game piece is located in the given row. */
    private static int localizarEnFila(long bitboard, int fila, int ficha) {


        for(int i = 0; i < 4; i++)
        {
            int findingValue = (int) ((bitboard >>> ((fila * 4 + i)*4)) & 0xF); 
            if(findingValue == ficha)
            {
                return i; 
            }
        }

        throw new UnsupportedOperationException("TODO: Tarea 3");
    }

    /** Row (0..3) where the game piece is located in the given column. */
    private static int localizarEnColumna(long bitboard, int ficha, int col) {

        for(int i = 0; i < 4; i++)
        {
            int findingValue = (int) ((bitboard >>> ((i * 4 + col)*4)) & 0xF); 
            if(findingValue == ficha)
            {
                return i; 
            }
        }


        throw new UnsupportedOperationException("TODO: Tarea 3");
    }
}
