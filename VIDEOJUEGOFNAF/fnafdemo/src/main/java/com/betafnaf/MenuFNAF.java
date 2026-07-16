package com.betafnaf; 

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class MenuFNAF extends JFrame {

    private Image fondoMenu;
    private Image estaticaMenu;
    private Image imgNewspaper; 
    private Image imgNight1; 
    private MenuPanel panelPrincipal;
    
    // Canales de audio separados
    private Clip clipFondo; 
    private Clip clipEstatica; 

    // Variables de la cinemática
    private boolean mostrandoNewspaper = false;
    private boolean mostrandoNight1 = false;
    private float opacidadNewspaper = 0.0f;
    private float opacidadNight1 = 0.0f; 
    private int tiempoAnimacion = 0; 

    public MenuFNAF() {
        super("ANIMATRONIC SURVIVAL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setUndecorated(true);
        GraphicsEnvironment gd = GraphicsEnvironment.getLocalGraphicsEnvironment();
        gd.getDefaultScreenDevice().setFullScreenWindow(this);

        Dimension resolucionPantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int anchoPantalla = resolucionPantalla.width;
        int altoPantalla = resolucionPantalla.height;

        // --- CARGA DE IMÁGENES ---
        File archivoAnimacion = new File("menuim.gif"); 
        if (archivoAnimacion.exists()) fondoMenu = new ImageIcon(archivoAnimacion.getAbsolutePath()).getImage();

        File archivoEstaticaGif = new File("estatica.gif"); 
        if (archivoEstaticaGif.exists()) estaticaMenu = new ImageIcon(archivoEstaticaGif.getAbsolutePath()).getImage();

        File archivoNews = new File("newspaper.png"); 
        if (archivoNews.exists()) imgNewspaper = new ImageIcon(archivoNews.getAbsolutePath()).getImage();

        File archivoNight = new File("night1.png"); 
        if (archivoNight.exists()) imgNight1 = new ImageIcon(archivoNight.getAbsolutePath()).getImage();
        // -------------------------

        panelPrincipal = new MenuPanel();
        panelPrincipal.setLayout(null); 
        setContentPane(panelPrincipal);

        crearInterfazMenu(anchoPantalla, altoPantalla);
        reproducirAudios();
    }

    private void reproducirAudios() {
        try {
            // Audio 1: Música ambiental
            File archivoAudio = new File("ambientacion.wav");
            if (archivoAudio.exists()) {
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(archivoAudio);
                clipFondo = AudioSystem.getClip();
                clipFondo.open(audioInput);
                clipFondo.loop(Clip.LOOP_CONTINUOUSLY);
                clipFondo.start();
            }

            // Audio 2: Sonido de la estática
            File archivoEstaticaWav = new File("estatica.wav"); 
            if (archivoEstaticaWav.exists()) {
                AudioInputStream audioInputEst = AudioSystem.getAudioInputStream(archivoEstaticaWav);
                clipEstatica = AudioSystem.getClip();
                clipEstatica.open(audioInputEst);
                clipEstatica.loop(Clip.LOOP_CONTINUOUSLY);
                clipEstatica.start();
            }
        } catch (Exception e) {
            System.err.println("⚠️ ERROR al cargar audios: " + e.getMessage());
        }
    }

    private void crearInterfazMenu(int ancho, int alto) {
        int xBase = ancho / 10;

        JLabel titulo = new JLabel("<html>ANIMATRONIC<br>SURVIVAL<br><br></html>");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Consolas", Font.BOLD, alto / 12)); 
        titulo.setBounds(xBase, alto / 10, ancho / 3, alto / 3); 
        panelPrincipal.add(titulo);

        int yBotones = alto / 2;
        int separacion = alto / 12;

        // Botón: Nuevo Juego (Arranca cinemática completa)
        JButton btnNuevoJuego = crearBotonMenu("New Game", xBase, yBotones, alto / 20);
        btnNuevoJuego.addActionListener(e -> {
            iniciarCinematica(false); // No omitir periódico
        });
        panelPrincipal.add(btnNuevoJuego);

        // Botón: Continuar (¡ACTIVADO! Salta directo a la Noche 1)
        JButton btnContinuar = crearBotonMenu("Continue", xBase, yBotones + separacion, alto / 20);
        btnContinuar.setForeground(Color.WHITE); // Cambiado a Blanco activo
        btnContinuar.addActionListener(e -> {
            iniciarCinematica(true); // Sí omitir periódico
        });
        panelPrincipal.add(btnContinuar);
        
        JButton btnSalir = crearBotonMenu("Exit", xBase, yBotones + (separacion * 2), alto / 20);
        btnSalir.addActionListener(e -> System.exit(0));
        panelPrincipal.add(btnSalir);

        JLabel version = new JLabel("v2.0 - Realizado por Cristian y Juan");
        version.setForeground(Color.DARK_GRAY);
        version.setFont(new Font("Consolas", Font.PLAIN, 16));
        version.setBounds(xBase / 2, alto - 50, 450, 30);
        panelPrincipal.add(version);
    }

    private void iniciarCinematica(boolean omitirPeriodico) {
        panelPrincipal.removeAll();
        
        // Si el jugador eligió "Continuar"
        if (omitirPeriodico) {
            // Detenemos los dos audios del menú INMEDIATAMENTE para evitar solapamientos
            if (clipFondo != null && clipFondo.isRunning()) clipFondo.stop(); 
            if (clipEstatica != null && clipEstatica.isRunning()) clipEstatica.stop(); 
            
            mostrandoNewspaper = false;
            mostrandoNight1 = true; // Activa de inmediato el estado visual de la Noche 1
            opacidadNight1 = 0.0f;  // Empieza negro total para hacer el Fade In
            
            // Avanzamos el reloj directamente al segundo 10, que es donde termina el periódico
            tiempoAnimacion = 10000; 
        } else {
            // Si es "Nuevo Juego", inicia desde el segundo 0 con el periódico
            mostrandoNewspaper = true;
            mostrandoNight1 = false;
            tiempoAnimacion = 0;
        }

        Timer animador = new Timer(50, evt -> {
            tiempoAnimacion += 50;

            // --- SECUENCIA DEL PERIÓDICO (0 a 10 seg) ---
            if (tiempoAnimacion <= 2000) {
                opacidadNewspaper = tiempoAnimacion / 2000f; // Fade In
            } else if (tiempoAnimacion > 2000 && tiempoAnimacion <= 8000) {
                opacidadNewspaper = 1.0f; // Mantiene
            } else if (tiempoAnimacion > 8000 && tiempoAnimacion <= 10000) {
                opacidadNewspaper = 1.0f - ((tiempoAnimacion - 8000) / 2000f); // Fade Out
            } 
            
            // --- CORTE NEGRO Y APAGADO DE AUDIOS (10 a 11 seg) ---
            else if (tiempoAnimacion > 10000 && tiempoAnimacion <= 11000) {
                // Seguridad redundante para apagar audios si vinimos desde New Game
                if (clipFondo != null && clipFondo.isRunning()) clipFondo.stop(); 
                if (clipEstatica != null && clipEstatica.isRunning()) clipEstatica.stop(); 
                
                mostrandoNewspaper = false; 
                mostrandoNight1 = true; 
                opacidadNight1 = 0.0f; 
            }
            
            // --- SECUENCIA DE LA NOCHE 1 (11 a 16 seg) ---
            else if (tiempoAnimacion > 11000 && tiempoAnimacion <= 12000) {
                opacidadNight1 = (tiempoAnimacion - 11000) / 1000f; // Fade In rápido (1 seg)
            } else if (tiempoAnimacion > 12000 && tiempoAnimacion <= 15000) {
                opacidadNight1 = 1.0f; // Mantiene (3 seg)
            } else if (tiempoAnimacion > 15000 && tiempoAnimacion <= 16000) {
                opacidadNight1 = 1.0f - ((tiempoAnimacion - 15000) / 1000f); // Fade Out rápido (1 seg)
            } 
            
            // --- FIN DE LA CINEMÁTICA ---
            else {
                ((Timer)evt.getSource()).stop(); 
                mostrandoNight1 = false; 
                panelPrincipal.repaint(); 
                
                // ¡AQUÍ INSTANCIAMOS LA OFICINA!
                OficinaFNAF oficina = new OficinaFNAF();
                oficina.setVisible(true);
                MenuFNAF.this.dispose(); // Cierra el menú y libera memoria limpiamente
            }

            // Seguridad matemática de opacidades
            if (opacidadNewspaper > 1.0f) opacidadNewspaper = 1.0f;
            if (opacidadNewspaper < 0.0f) opacidadNewspaper = 0.0f;
            if (opacidadNight1 > 1.0f) opacidadNight1 = 1.0f;
            if (opacidadNight1 < 0.0f) opacidadNight1 = 0.0f;

            panelPrincipal.repaint();
        });
        
        animador.start(); 
    }

    private JButton crearBotonMenu(String texto, int x, int y, int tamanoFuente) {
        JButton boton = new JButton(texto);
        boton.setBounds(x, y, 400, tamanoFuente * 2);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Consolas", Font.BOLD, tamanoFuente));
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        boton.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { boton.setText(">> " + texto); }
            @Override public void mouseExited(MouseEvent e) { boton.setText(texto); }
        });

        return boton;
    }

    private class MenuPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            // Fondo negro base SIEMPRE
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // --- FASE: PERIÓDICO ---
            if (mostrandoNewspaper && imgNewspaper != null) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidadNewspaper));
                int nw = (int) (getWidth() * 0.6);
                int nh = (int) (getHeight() * 0.8);
                int nx = (getWidth() - nw) / 2;
                int ny = (getHeight() - nh) / 2;
                g2d.drawImage(imgNewspaper, nx, ny, nw, nh, this);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                return; // Corta aquí para no dibujar el menú abajo
            }

            // --- FASE: PANTALLA NOCHE 1 ---
            if (mostrandoNight1 && imgNight1 != null) {
                // Aplicamos la opacidad variable a la Noche 1
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidadNight1));
                g2d.drawImage(imgNight1, 0, 0, getWidth(), getHeight(), this);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                return; // Corta aquí para no dibujar el menú abajo
            }

            // --- FASE: MENÚ NORMAL ---
            if (fondoMenu != null) {
                int xGif = (int) (getWidth() * 0.40);
                int anchoGif = getWidth() - xGif;
                g2d.drawImage(fondoMenu, xGif, 0, anchoGif, getHeight(), this);
            }
            
            if (estaticaMenu != null) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                g2d.drawImage(estaticaMenu, 0, 0, getWidth(), getHeight(), this);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
            
            g2d.setColor(new Color(255, 255, 255, 12)); 
            for(int i = 0; i < getHeight(); i += 4) {
                g2d.drawLine(0, i, getWidth(), i);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MenuFNAF().setVisible(true);
        });
    }
}