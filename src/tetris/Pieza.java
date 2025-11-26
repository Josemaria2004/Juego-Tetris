package tetris;

public class Pieza {
    private int[][] forma;
    private int x, y;
    private int color;
    
    // Constructor principal
    public Pieza(int[][] forma, int color) {
        this.forma = copiarMatriz(forma);
        this.color = color;
        this.x = 3; // Posición inicial centrada
        this.y = 0;
    }
    
    // Constructor para cargar desde archivo
    public Pieza(int[][] forma, int color, int x, int y) {
        this.forma = copiarMatriz(forma);
        this.color = color;
        this.x = x;
        this.y = y;
    }
    
    // RT003 - Algoritmo de rotación de matrices (90° horario)
    public void rotar() {
        int filas = forma.length;
        int columnas = forma[0].length;
        int[][] nuevaForma = new int[columnas][filas];
        
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                nuevaForma[j][filas - 1 - i] = forma[i][j];
            }
        }
        
        forma = nuevaForma;
    }
    
    // Obtener forma rotada sin modificar la actual
    public int[][] getFormaRotada() {
        int filas = forma.length;
        int columnas = forma[0].length;
        int[][] nuevaForma = new int[columnas][filas];
        
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                nuevaForma[j][filas - 1 - i] = forma[i][j];
            }
        }
        
        return nuevaForma;
    }
    
    // Movimientos
    public void moverIzquierda() {
        x--;
    }
    
    public void moverDerecha() {
        x++;
    }
    
    public void bajar() {
        y++;
    }
    
    public void subir() {
        y--;
    }
    
    // Método auxiliar para copiar matriz
    private int[][] copiarMatriz(int[][] original) {
        int[][] copia = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copia[i] = original[i].clone();
        }
        return copia;
    }
    
    // Getters
    public int[][] getForma() {
        return forma;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public int getColor() {
        return color;
    }
    
    // Setters (para casos especiales)
    public void setX(int x) {
        this.x = x;
    }
    
    public void setY(int y) {
        this.y = y;
    }
}