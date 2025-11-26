package tetris;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TetrisGUI extends JFrame {
    private Tetris juego;
    private PanelJuego panelJuego;
    private PanelInformacion panelInfo;
    private Timer timer;
    private boolean pausado;
    
    private static final int TAMAÑO_CELDA = 30;
    
    public TetrisGUI() {
        juego = new Tetris();
        pausado = false;
        
        configurarVentana();
        inicializarComponentes();
        configurarControles();
        iniciarJuego();
    }
    
    private void configurarVentana() {
        setTitle("🎮 TETRIS - Java Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(30, 30, 40));
    }
    
    private void inicializarComponentes() {
        // Panel principal del juego
        panelJuego = new PanelJuego();
        add(panelJuego, BorderLayout.CENTER);
        
        // Panel de información
        panelInfo = new PanelInformacion();
        add(panelInfo, BorderLayout.EAST);
        
        // Barra de menú
        JMenuBar menuBar = new JMenuBar();
        JMenu menuJuego = new JMenu("Juego");
        
        JMenuItem nuevoJuego = new JMenuItem("Nuevo Juego (N)");
        nuevoJuego.addActionListener(e -> reiniciarJuego());
        
        JMenuItem pausar = new JMenuItem("Pausar (P)");
        pausar.addActionListener(e -> togglePausa());
        
        JMenuItem guardar = new JMenuItem("Guardar (G)");
        guardar.addActionListener(e -> guardarPartida());
        
        JMenuItem cargar = new JMenuItem("Cargar (C)");
        cargar.addActionListener(e -> cargarPartida());
        
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> System.exit(0));
        
        menuJuego.add(nuevoJuego);
        menuJuego.add(pausar);
        menuJuego.addSeparator();
        menuJuego.add(guardar);
        menuJuego.add(cargar);
        menuJuego.addSeparator();
        menuJuego.add(salir);
        
        menuBar.add(menuJuego);
        setJMenuBar(menuBar);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private void configurarControles() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!juego.isJuegoActivo() || pausado) return;
                
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        juego.moverIzquierda();
                        break;
                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        juego.moverDerecha();
                        break;
                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        juego.bajarPieza();
                        break;
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        juego.rotarPieza();
                        break;
                    case KeyEvent.VK_SPACE:
                        juego.caidaRapida();
                        break;
                    case KeyEvent.VK_P:
                        togglePausa();
                        break;
                    case KeyEvent.VK_N:
                        reiniciarJuego();
                        break;
                    case KeyEvent.VK_G:
                        guardarPartida();
                        break;
                    case KeyEvent.VK_C:
                        cargarPartida();
                        break;
                }
                repaint();
            }
        });
    }
    
    private void iniciarJuego() {
        juego.iniciarJuego();
        
        timer = new Timer(50, e -> {
            if (!pausado && juego.isJuegoActivo()) {
                juego.actualizar();
                repaint();
            }
            
            if (juego.gameOver()) {
                timer.stop();
                mostrarGameOver();
            }
        });
        timer.start();
    }
    
    private void reiniciarJuego() {
        if (timer != null) timer.stop();
        juego.iniciarJuego();
        pausado = false;
        timer.start();
        repaint();
    }
    
    private void togglePausa() {
        pausado = !pausado;
        repaint();
    }
    
    private void guardarPartida() {
        pausado = true;
        String nombre = JOptionPane.showInputDialog(this, 
            "Nombre del archivo:", "Guardar Partida", 
            JOptionPane.QUESTION_MESSAGE);
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            juego.guardarPartida(nombre.trim() + ".txt");
            JOptionPane.showMessageDialog(this, 
                "Partida guardada exitosamente", 
                "Guardar", JOptionPane.INFORMATION_MESSAGE);
        }
        pausado = false;
    }
    
    private void cargarPartida() {
        pausado = true;
        String nombre = JOptionPane.showInputDialog(this, 
            "Nombre del archivo:", "Cargar Partida", 
            JOptionPane.QUESTION_MESSAGE);
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            juego.cargarPartida(nombre.trim() + ".txt");
            repaint();
        }
        pausado = false;
    }
    
    private void mostrarGameOver() {
        int respuesta = JOptionPane.showConfirmDialog(this,
            "Game Over!\n\n" +
            "Puntuación: " + juego.getPuntuacion() + "\n" +
            "Nivel: " + juego.getNivel() + "\n" +
            "Líneas: " + juego.getLineasCompletadas() + "\n\n" +
            "¿Jugar de nuevo?",
            "Game Over",
            JOptionPane.YES_NO_OPTION);
        
        if (respuesta == JOptionPane.YES_OPTION) {
            reiniciarJuego();
        } else {
            System.exit(0);
        }
    }
    
    // Panel del tablero principal
    class PanelJuego extends JPanel {
        public PanelJuego() {
            setPreferredSize(new Dimension(TAMAÑO_CELDA * 10 + 20, TAMAÑO_CELDA * 20 + 20));
            setBackground(new Color(20, 20, 30));
            setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int[][] tablero = juego.getTablero();
            Pieza actual = juego.getPiezaActual();
            
            // Dibujar tablero
            for (int i = 0; i < 20; i++) {
                for (int j = 0; j < 10; j++) {
                    int x = 10 + j * TAMAÑO_CELDA;
                    int y = 10 + i * TAMAÑO_CELDA;
                    
                    if (tablero[i][j] != 0) {
                        g2d.setColor(obtenerColor(tablero[i][j]));
                        g2d.fillRect(x, y, TAMAÑO_CELDA - 1, TAMAÑO_CELDA - 1);
                        g2d.setColor(Color.WHITE);
                        g2d.drawRect(x, y, TAMAÑO_CELDA - 1, TAMAÑO_CELDA - 1);
                    } else {
                        g2d.setColor(new Color(40, 40, 50));
                        g2d.fillRect(x, y, TAMAÑO_CELDA - 1, TAMAÑO_CELDA - 1);
                    }
                }
            }
            
            // Dibujar pieza actual
            if (actual != null && juego.isJuegoActivo()) {
                int[][] forma = actual.getForma();
                int px = actual.getX();
                int py = actual.getY();
                int color = actual.getColor();
                
                g2d.setColor(obtenerColor(color));
                for (int i = 0; i < forma.length; i++) {
                    for (int j = 0; j < forma[i].length; j++) {
                        if (forma[i][j] != 0) {
                            int x = 10 + (px + j) * TAMAÑO_CELDA;
                            int y = 10 + (py + i) * TAMAÑO_CELDA;
                            g2d.fillRect(x, y, TAMAÑO_CELDA - 1, TAMAÑO_CELDA - 1);
                            g2d.setColor(Color.WHITE);
                            g2d.drawRect(x, y, TAMAÑO_CELDA - 1, TAMAÑO_CELDA - 1);
                            g2d.setColor(obtenerColor(color));
                        }
                    }
                }
            }
            
            // Mostrar pausa
            if (pausado) {
                g2d.setColor(new Color(0, 0, 0, 180));
                g2d.fillRect(10, 10, TAMAÑO_CELDA * 10, TAMAÑO_CELDA * 20);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 36));
                String texto = "⏸ PAUSADO";
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(texto)) / 2;
                int y = getHeight() / 2;
                g2d.drawString(texto, x, y);
            }
        }
    }
    
    // Panel de información
    class PanelInformacion extends JPanel {
        public PanelInformacion() {
            setPreferredSize(new Dimension(200, TAMAÑO_CELDA * 20 + 20));
            setBackground(new Color(30, 30, 40));
            setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            
            int y = 30;
            g2d.drawString("INFORMACION", 40, y);
            
            y += 40;
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.drawString("Puntos:", 20, y);
            g2d.drawString(String.valueOf(juego.getPuntuacion()), 120, y);
            
            y += 30;
            g2d.drawString("Nivel:", 20, y);
            g2d.drawString(String.valueOf(juego.getNivel()), 120, y);
            
            y += 30;
            g2d.drawString("Lineas:", 20, y);
            g2d.drawString(String.valueOf(juego.getLineasCompletadas()), 120, y);
            
            // Siguiente pieza
            y += 60;
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            g2d.drawString("SIGUIENTE:", 40, y);
            
            if (juego.getSiguientePieza() != null) {
                Pieza siguiente = juego.getSiguientePieza();
                int[][] forma = siguiente.getForma();
                int color = siguiente.getColor();
                
                y += 30;
                g2d.setColor(obtenerColor(color));
                for (int i = 0; i < forma.length; i++) {
                    for (int j = 0; j < forma[i].length; j++) {
                        if (forma[i][j] != 0) {
                            int x = 50 + j * 20;
                            int posY = y + i * 20;
                            g2d.fillRect(x, posY, 19, 19);
                            g2d.setColor(Color.WHITE);
                            g2d.drawRect(x, posY, 19, 19);
                            g2d.setColor(obtenerColor(color));
                        }
                    }
                }
            }
            
            // Controles
            y += 120;
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("CONTROLES:", 40, y);
            
            y += 25;
            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            g2d.drawString("Flechas : Mover", 20, y);
            y += 20;
            g2d.drawString("Arriba : Rotar", 20, y);
            y += 20;
            g2d.drawString("Abajo : Bajar", 20, y);
            y += 20;
            g2d.drawString("ESPACIO : Drop", 20, y);
            y += 20;
            g2d.drawString("P : Pausa", 20, y);
            y += 20;
            g2d.drawString("N : Nuevo", 20, y);
        }
    }
    
    private Color obtenerColor(int numero) {
        switch (numero) {
            case 1: return new Color(0, 240, 240);   // Cyan
            case 2: return new Color(240, 240, 0);   // Amarillo
            case 3: return new Color(160, 0, 240);   // Púrpura
            case 4: return new Color(0, 240, 0);     // Verde
            case 5: return new Color(240, 0, 0);     // Rojo
            case 6: return new Color(0, 0, 240);     // Azul
            case 7: return new Color(240, 160, 0);   // Naranja
            default: return Color.GRAY;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TetrisGUI tetris = new TetrisGUI();
            tetris.setVisible(true);
        });
    }
}