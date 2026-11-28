import java.util.ArrayList;
import java.util.List;

public class puzzle8 {
    private static final int[][] MOVIMIENTOS ={
        {1, 3},
        {0, 2, 4},
        {1, 5},
        {0, 4, 6},
        {1, 7, 3, 5},
        {2, 4, 8},
        {3, 7},
        {4, 6, 8},
        {5, 7}
    };    
    public static List<String> vecinos(String tablero){
        List<String> resultado= new ArrayList<>();
        int hueco= tablero.indexOf(' ');

        for (int destino: MOVIMIENTOS[hueco]){
            char[] copia= tablero.toCharArray();
            copia[hueco]= copia[destino];
            copia[destino]= ' ';
            resultado.add(new String(copia));
        }
        return resultado;
    }
}
