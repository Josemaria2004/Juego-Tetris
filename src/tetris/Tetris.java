package tetris;

import java.util.*;
import java.io.*;

public class Tetris {
    private int[][] tablero;
    private int puntuacion;
    private int nivel;
    private int lineasCompletadas;
    private Pieza piezaActual;
    private Pieza siguientePieza;
    private Random random;
    private long tiempoUltimaActualizacion;
    private boolean juegoActivo;
    
    // Constantes del juego
    private static final int FILAS = 20;
    private static final int COLUMNAS = 10;
    private static final int VELOCIDAD_BASE = 1000; // ms
    
    // Definición de las 7 piezas clásicas (Tetriminos)
    private static final int[][][] TETRIMINOS = {
        {{1,1,1,1}},                    // I (cyan)
        {{2,2},{2,2}},                  // O (amarillo)
        {{0,3,0},{3,3,3}},              // T (púrpura)
        {{0,4,4},{4,4,0}},              // S (verde)
        {{5,5,0},{0,5,5}},              // Z (rojo)
        {{6,0,0},{6,6,6}},              // J (azul)
        {{0,0,7},{7,7,7}}               // L (naranja)
    };
    
    public Tetris() {
        tablero = new int[FILAS][COLUMNAS];
        puntuacion = 0;
        nivel = 1;
        lineasCompletadas = 0;
        random = new Random();
        juegoActivo = false;
    }
    
    // RF001 - Inicialización del tablero vacío
    public void iniciarJuego() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                tablero[i][j] = 0;
            }
        }
        puntuacion = 0;
        nivel = 1;
        lineasCompletadas = 0;
        piezaActual = generarPiezaAleatoria();
        siguientePieza = generarPiezaAleatoria();
        tiempoUltimaActualizacion = System.currentTimeMillis();
        juegoActivo = true;
    }
    
    // RT007 - Generación aleatoria de piezas
    private Pieza generarPiezaAleatoria() {
        int tipo = random.nextInt(TETRIMINOS.length);
        return new Pieza(TETRIMINOS[tipo], tipo + 1);
    }
    
    // RF003 - Movimiento lateral izquierda
    public boolean moverIzquierda() {
        if (!juegoActivo) return false;
        piezaActual.moverIzquierda();
        if (verificarColision()) {
            piezaActual.moverDerecha();
            return false;
        }
        return true;
    }
    
    // RF003 - Movimiento lateral derecha
    public boolean moverDerecha() {
        if (!juegoActivo) return false;
        piezaActual.moverDerecha();
        if (verificarColision()) {
            piezaActual.moverIzquierda();
            return false;
        }
        return true;
    }
    
    // RF004 - Rotación de pieza
    public boolean rotarPieza() {
        if (!juegoActivo) return false;
        piezaActual.rotar();
        if (verificarColision()) {
            // Deshacer rotación
            piezaActual.rotar();
            piezaActual.rotar();
            piezaActual.rotar();
            return false;
        }
        return true;
    }
    
    // RF005 - Caída automática
    public boolean bajarPieza() {
        if (!juegoActivo) return false;
        piezaActual.bajar();
        if (verificarColision()) {
            piezaActual.subir();
            fijarPieza();
            return false;
        }
        return true;
    }
    
    // RF006 - Caída rápida manual
    public void caidaRapida() {
        if (!juegoActivo) return;
        while (bajarPieza()) {
            puntuacion += 2; // Bonus por caída rápida
        }
    }
    
    // RF007 - RT004 - Detección de colisiones
    public boolean verificarColision() {
        int[][] forma = piezaActual.getForma();
        int x = piezaActual.getX();
        int y = piezaActual.getY();
        
        for (int i = 0; i < forma.length; i++) {
            for (int j = 0; j < forma[i].length; j++) {
                if (forma[i][j] != 0) {
                    int tableroY = y + i;
                    int tableroX = x + j;
                    
                    // Verificar límites
                    if (tableroX < 0 || tableroX >= COLUMNAS || 
                        tableroY < 0 || tableroY >= FILAS) {
                        return true;
                    }
                    
                    // Verificar colisión con piezas existentes
                    if (tablero[tableroY][tableroX] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    // Fijar pieza al tablero
    private void fijarPieza() {
        int[][] forma = piezaActual.getForma();
        int x = piezaActual.getX();
        int y = piezaActual.getY();
        int color = piezaActual.getColor();
        
        for (int i = 0; i < forma.length; i++) {
            for (int j = 0; j < forma[i].length; j++) {
                if (forma[i][j] != 0) {
                    tablero[y + i][x + j] = color;
                }
            }
        }
        
        eliminarLineasCompletas();
        piezaActual = siguientePieza;
        siguientePieza = generarPiezaAleatoria();
        
        // RF011 - Verificar Game Over
        if (verificarColision()) {
            juegoActivo = false;
        }
    }
    
    // RF008 - RT005 - Eliminación de líneas completas
    public void eliminarLineasCompletas() {
        int lineasEliminadas = 0;
        
        for (int i = FILAS - 1; i >= 0; i--) {
            boolean lineaCompleta = true;
            for (int j = 0; j < COLUMNAS; j++) {
                if (tablero[i][j] == 0) {
                    lineaCompleta = false;
                    break;
                }
            }
            
            if (lineaCompleta) {
                lineasEliminadas++;
                // RT006 - Compactación del tablero
                for (int k = i; k > 0; k--) {
                    tablero[k] = tablero[k - 1].clone();
                }
                tablero[0] = new int[COLUMNAS];
                i++; // Revisar la misma línea de nuevo
            }
        }
        
        if (lineasEliminadas > 0) {
            // RF009 - Sistema de puntuación
            calcularPuntuacion(lineasEliminadas);
            lineasCompletadas += lineasEliminadas;
            
            // RF010 - Sistema de niveles
            nivel = (lineasCompletadas / 10) + 1;
        }
    }
    
    // RF009 - Cálculo de puntuación
    private void calcularPuntuacion(int lineas) {
        switch (lineas) {
            case 1: puntuacion += 100 * nivel; break;
            case 2: puntuacion += 300 * nivel; break;
            case 3: puntuacion += 500 * nivel; break;
            case 4: puntuacion += 800 * nivel; break;
        }
    }
    
    // RF012 - Guardar partida
    public void guardarPartida(String archivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(archivo))) {
            writer.println(puntuacion);
            writer.println(nivel);
            writer.println(lineasCompletadas);
            
            // Guardar tablero
            for (int i = 0; i < FILAS; i++) {
                for (int j = 0; j < COLUMNAS; j++) {
                    writer.print(tablero[i][j] + " ");
                }
                writer.println();
            }
            
            // Guardar pieza actual
            guardarPieza(writer, piezaActual);
            
            // Guardar siguiente pieza
            guardarPieza(writer, siguientePieza);
            
            System.out.println("Partida guardada exitosamente en: " + archivo);
        } catch (IOException e) {
            System.err.println("Error al guardar partida: " + e.getMessage());
        }
    }
    
    private void guardarPieza(PrintWriter writer, Pieza pieza) {
        int[][] forma = pieza.getForma();
        writer.println(forma.length + " " + forma[0].length);
        for (int[] fila : forma) {
            for (int celda : fila) {
                writer.print(celda + " ");
            }
            writer.println();
        }
        writer.println(pieza.getX() + " " + pieza.getY() + " " + pieza.getColor());
    }
    
    // RF013 - Cargar partida
    public void cargarPartida(String archivo) {
        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            puntuacion = Integer.parseInt(reader.readLine());
            nivel = Integer.parseInt(reader.readLine());
            lineasCompletadas = Integer.parseInt(reader.readLine());
            
            // Cargar tablero
            for (int i = 0; i < FILAS; i++) {
                String[] valores = reader.readLine().trim().split("\\s+");
                for (int j = 0; j < COLUMNAS; j++) {
                    tablero[i][j] = Integer.parseInt(valores[j]);
                }
            }
            
            // Cargar piezas
            piezaActual = cargarPieza(reader);
            siguientePieza = cargarPieza(reader);
            
            juegoActivo = true;
            System.out.println("Partida cargada exitosamente desde: " + archivo);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar partida: " + e.getMessage());
        }
    }
    
    private Pieza cargarPieza(BufferedReader reader) throws IOException {
        String[] dimensiones = reader.readLine().trim().split("\\s+");
        int filas = Integer.parseInt(dimensiones[0]);
        int cols = Integer.parseInt(dimensiones[1]);
        
        int[][] forma = new int[filas][cols];
        for (int i = 0; i < filas; i++) {
            String[] valores = reader.readLine().trim().split("\\s+");
            for (int j = 0; j < cols; j++) {
                forma[i][j] = Integer.parseInt(valores[j]);
            }
        }
        
        String[] posicion = reader.readLine().trim().split("\\s+");
        int x = Integer.parseInt(posicion[0]);
        int y = Integer.parseInt(posicion[1]);
        int color = Integer.parseInt(posicion[2]);
        
        return new Pieza(forma, color, x, y);
    }
    
    // RF011 - Game Over
    public boolean gameOver() {
        return !juegoActivo;
    }
    
    // Actualización del juego
    public void actualizar() {
        if (!juegoActivo) return;
        
        long tiempoActual = System.currentTimeMillis();
        int velocidad = VELOCIDAD_BASE - (nivel * 50);
        if (velocidad < 100) velocidad = 100;
        
        if (tiempoActual - tiempoUltimaActualizacion > velocidad) {
            bajarPieza();
            tiempoUltimaActualizacion = tiempoActual;
        }
    }
    
    // Getters
    public int[][] getTablero() { return tablero; }
    public int getPuntuacion() { return puntuacion; }
    public int getNivel() { return nivel; }
    public int getLineasCompletadas() { return lineasCompletadas; }
    public Pieza getPiezaActual() { return piezaActual; }
    public Pieza getSiguientePieza() { return siguientePieza; }
    public boolean isJuegoActivo() { return juegoActivo; }
}