package com.betafnaf;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.HashMap;
import java.util.ArrayList;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class OficinaFNAF extends JFrame {

    // --- ASSETS GENERALES ---
    private Image imgOficina, gifVentilador, imgBotonesIzq, imgBotonesDer, imgMuteCall;
    private Image imgBonniePuerta, imgChicaPuerta; 
    private Image gifPuertaIzqCerrando, imgPuertaIzqCerrada;
    private Image gifPuertaDerCerrando, imgPuertaDerCerrada;
    private Image imgMapa, imgBotonMonitor;
    private Image gifMonitorSube, gifMonitorBaja, gifEstatica;
    private HashMap<String, Image> imagenesCamaras; 

    // --- ASSETS DE LA IA Y ESTADOS ---
    private Image imgCamBonnie, imgCamChica, imgCamFreddy; 
    private Image imgCamA1BFC, imgCamA1FC, imgCamA1BF, imgCamA1F;
    private Image imgCam1BB, imgCam1BC, imgCam1BF;
    private Image imgCam5B_far, imgCam5B_close;
    private Image imgCam3B;
    private Image imgCam7C;
    private Image imgCam2AB;
    private Image gifCam2BB;
    private Image imgCam4AC;
    private Image gifCam4BC;

    // ¡NUEVO! Asset de Ambos Animatrónicos Iluminados en la Oficina
    private Image imgAmbosPuerta;

    private Image gifJumpscareBonnie, gifJumpscareChica, gifJumpscareFreddy;
    private Image imgGameOver; 
    
    private PanelOficina renderPanel;
    private ArrayList<JButton> botonesMapa; 

    // --- ESTADOS DEL JUEGO ---
    private int estadoPuertaIzq = 0; 
    private int estadoPuertaDer = 0; 
    private boolean luzIzquierda = false;
    private boolean luzDerecha = false;
    
    private boolean viendoCamaras = false;
    private int estadoAnimacionMonitor = 0; 
    private boolean bloqueoMonitor = false; 
    private String camaraActual = "1A";

    private double bateria = 100.0;
    private int horaActual = 12; 
    private int nivelUso = 1; 
    private boolean energiaAgotada = false;
    private boolean gameOver = false;
    private boolean mostrarPantallaGameOver = false; 
    private Image jumpscareActivo = null; 

    // --- VARIABLES DE LA INTELIGENCIA ARTIFICIAL ---
    private String[] rutaBonnie = {"1A", "1B", "5", "2A", "2B", "3", "puerta_izq"};
    private String[] rutaChica = {"1A", "1B", "7", "4A", "4B", "puerta_der"};
    
    private int indiceBonnie = 0; 
    private int indiceChica = 0;  
    private int tiempoEnPuertaBonnie = 0;
    private int tiempoEnPuertaChica = 0;
    private boolean bonnieCercaCam5 = false; 

    // ¡NUEVO! Banderas de control de audio para el susto de la ventana
    private boolean sonoAlertaBonnie = false;
    private boolean sonoAlertaChica = false;
    private boolean sonoAlertaAmbos = false;

    private Timer timerHora, timerBateria, timerIA, timerPuertas;
    private Clip clipPhoneGuy;

    public OficinaFNAF() {
        super("Five Nights at Freddy's - Motor Avanzado");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(this);
        Dimension resolucion = Toolkit.getDefaultToolkit().getScreenSize();

        // --- CARGA DE ASSETS ---
        imgOficina = cargarImagen("image_56445f.jpg");
        gifVentilador = cargarImagen("ventilador.gif"); 
        imgBotonesIzq = cargarImagen("botones_izq.png");
        imgBotonesDer = cargarImagen("botones_der.png");
        imgMuteCall = cargarImagen("mute.png");
        
        imgBonniePuerta = cargarImagen("image_55b1db.png");
        imgChicaPuerta = cargarImagen("image_55b4fd.png");
        
        gifPuertaIzqCerrando = cargarImagen("puerta_izq.gif");  
        imgPuertaIzqCerrada = cargarImagen("puerta_izq_cerrada.png"); 
        gifPuertaDerCerrando = cargarImagen("puerta_der.gif");  
        imgPuertaDerCerrada = cargarImagen("puerta_der_cerrada.png"); 

        imgMapa = cargarImagen("mapa.png");
        imgBotonMonitor = cargarImagen("boton_monitor.png");
        gifMonitorSube = cargarImagen("monitor_sube.gif");
        gifMonitorBaja = cargarImagen("monitor_baja.gif");
        gifEstatica = cargarImagen("estatica.gif");
        
        imagenesCamaras = new HashMap<>();
        String[] nombresCams = {"1A", "1B", "2A", "2B", "3", "4A", "4B", "5", "7"};
        for (String cam : nombresCams) imagenesCamaras.put(cam, cargarImagen("cam" + cam + ".png"));

        imgCamBonnie = cargarImagen("bonnie.png");
        imgCamChica = cargarImagen("chica.png");
        imgCamFreddy = cargarImagen("freddy.png");
        
        imgCamA1BFC = cargarImagen("camA1BFC.png");
        imgCamA1FC = cargarImagen("camA1FC.png");
        imgCamA1BF = cargarImagen("camA1BF.png");
        imgCamA1F = cargarImagen("camA1F.png");

        imgCam1BB = cargarImagen("cam1BB.png");
        imgCam1BC = cargarImagen("cam1BC.png");
        imgCam1BF = cargarImagen("cam1BF.png");

        imgCam5B_far = cargarImagen("cam5B_far.png");
        imgCam5B_close = cargarImagen("cam5B_close.png");

        imgCam3B = cargarImagen("cam3B.png");
        imgCam7C = cargarImagen("cam7C.png");

        imgCam2AB = cargarImagen("cam2AB.png");
        gifCam2BB = cargarImagen("cam2BB.gif");
        imgCam4AC = cargarImagen("cam4AC.png");
        gifCam4BC = cargarImagen("cam4BC.gif");

        // ¡NUEVO! Carga de la imagen compartida de ambos iluminados
        imgAmbosPuerta = cargarImagen("ambos_iluminados.png");

        gifJumpscareBonnie = cargarImagen("jumpscare_bonnie.gif");
        gifJumpscareChica = cargarImagen("jumpscare_chica.gif");
        gifJumpscareFreddy = cargarImagen("jumpscare_freddy.gif");
        imgGameOver = cargarImagen("gameover.png"); 

        renderPanel = new PanelOficina();
        renderPanel.setLayout(null); 
        setContentPane(renderPanel);

        botonesMapa = new ArrayList<>();
        crearHitboxes(resolucion.width, resolucion.height);
        
        reproducirPhoneGuy();
        iniciarRelojes(); 
        iniciarInteligenciaArtificial(); 
    }

    private Image cargarImagen(String nombre) {
        File a = new File(nombre);
        return a.exists() ? new ImageIcon(a.getAbsolutePath()).getImage() : null;
    }

    // ¡NUEVO! Reproductor universal para efectos de sonido rápidos (No en bucle)
    private void reproducirEfecto(String nombreArchivo) {
        try {
            File f = new File(nombreArchivo);
            if (f.exists()) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(f);
                Clip c = AudioSystem.getClip();
                c.open(ais);
                c.start();
            }
        } catch (Exception e) {}
    }

    private void reproducirPhoneGuy() {
        try {
            File audioFile = new File("phoneguy.wav");
            if (audioFile.exists()) {
                AudioInputStream ai = AudioSystem.getAudioInputStream(audioFile);
                clipPhoneGuy = AudioSystem.getClip();
                clipPhoneGuy.open(ai);
                clipPhoneGuy.start(); 
            }
        } catch (Exception e) {}
    }

    private void iniciarInteligenciaArtificial() {
        timerIA = new Timer(5000, e -> {
            if (energiaAgotada || gameOver) return;

            int iaBonnie = (horaActual >= 2) ? (horaActual - 1) : 0; 
            if (horaActual >= 4) iaBonnie = 3;
            if (Math.random() * 20 <= iaBonnie && indiceBonnie < rutaBonnie.length - 1) {
                indiceBonnie++; 
                // ¡NUEVO! Sonido al cambiar de sala
                reproducirEfecto("movimiento.wav"); 
                
                // Si Bonnie se va de la puerta, reiniciamos las banderas de su sonido de alerta
                if (!rutaBonnie[indiceBonnie].equals("puerta_izq")) {
                    sonoAlertaBonnie = false;
                    sonoAlertaAmbos = false;
                }
                if (rutaBonnie[indiceBonnie].equals("5")) bonnieCercaCam5 = Math.random() > 0.5;
            }

            int iaChica = (horaActual >= 3) ? (horaActual - 2) : 0;
            if (Math.random() * 20 <= iaChica && indiceChica < rutaChica.length - 1) {
                indiceChica++;
                // ¡NUEVO! Sonido al cambiar de sala
                reproducirEfecto("movimiento.wav"); 
                
                // Si Chica se va de la puerta, reiniciamos las banderas de su sonido de alerta
                if (!rutaChica[indiceChica].equals("puerta_der")) {
                    sonoAlertaChica = false;
                    sonoAlertaAmbos = false;
                }
            }
            renderPanel.repaint(); 
        });
        timerIA.start();

        timerPuertas = new Timer(1000, e -> {
            if (energiaAgotada || gameOver) return;

            // Al estar la luz encendida, verificamos constantemente si llegan mientras se ilumina
            verificarAudioAlertaPuerta();

            // ¡MODIFICADO! Bonnie espera 13 segundos antes de atacar
            if (rutaBonnie[indiceBonnie].equals("puerta_izq")) {
                tiempoEnPuertaBonnie++;
                if (tiempoEnPuertaBonnie >= 13) {
                    if (estadoPuertaIzq == 2) { 
                        indiceBonnie = 1; tiempoEnPuertaBonnie = 0; sonoAlertaBonnie = false; sonoAlertaAmbos = false;
                    } else { activarJumpscare(gifJumpscareBonnie); }
                }
            }

            // ¡MODIFICADO! Chica espera 13 segundos antes de atacar
            if (rutaChica[indiceChica].equals("puerta_der")) {
                tiempoEnPuertaChica++;
                if (tiempoEnPuertaChica >= 13) {
                    if (estadoPuertaDer == 2) { 
                        indiceChica = 1; tiempoEnPuertaChica = 0; sonoAlertaChica = false; sonoAlertaAmbos = false;
                    } else { activarJumpscare(gifJumpscareChica); }
                }
            }
        });
        timerPuertas.start();
    }

    // ¡NUEVO! Controlador lógico para reproducir el susto de impresión UNA sola vez
    private void verificarAudioAlertaPuerta() {
        if (energiaAgotada || gameOver) return;

        boolean bonnieEnPuerta = rutaBonnie[indiceBonnie].equals("puerta_izq");
        boolean chicaEnPuerta = rutaChica[indiceChica].equals("puerta_der");

        // Caso 1: Ambos están en sus respectivas puertas y ambas luces están activadas
        if (bonnieEnPuerta && chicaEnPuerta && luzIzquierda && luzDerecha) {
            if (!sonoAlertaAmbos) {
                reproducirEfecto("alerta_puerta.wav");
                sonoAlertaAmbos = true;
                sonoAlertaBonnie = true; // Sella individuales para que no se duplique el sonido
                sonoAlertaChica = true;
            }
        } 
        // Caso 2: Solo Bonnie está en la puerta izquierda y se enciende su luz
        else if (bonnieEnPuerta && luzIzquierda) {
            if (!sonoAlertaBonnie) {
                reproducirEfecto("alerta_puerta.wav");
                sonoAlertaBonnie = true;
            }
        } 
        // Caso 3: Solo Chica está en la puerta derecha y se enciende su luz
        else if (chicaEnPuerta && luzDerecha) {
            if (!sonoAlertaChica) {
                reproducirEfecto("alerta_puerta.wav");
                sonoAlertaChica = true;
            }
        }
    }

    private void activarJumpscare(Image gifAtaque) {
        gameOver = true; jumpscareActivo = gifAtaque; viendoCamaras = false; 
        toggleBotonesMapa(false); renderPanel.removeAll(); renderPanel.repaint();
        if (timerHora != null) timerHora.stop(); if (timerBateria != null) timerBateria.stop();
        if (timerIA != null) timerIA.stop(); if (timerPuertas != null) timerPuertas.stop();
        if (clipPhoneGuy != null && clipPhoneGuy.isRunning()) clipPhoneGuy.stop();

        Timer tJumpscare = new Timer(5000, e -> {
            jumpscareActivo = null; mostrarPantallaGameOver = true; renderPanel.repaint(); ((Timer)e.getSource()).stop();
            Timer tCierre = new Timer(4000, evt -> System.exit(0)); tCierre.setRepeats(false); tCierre.start();
        }); tJumpscare.setRepeats(false); tJumpscare.start();
    }

    private void iniciarRelojes() {
        timerHora = new Timer(86000, e -> {
            if (energiaAgotada || gameOver) return;
            if (horaActual == 12) horaActual = 1; else horaActual++;
            if (horaActual == 6) {
                ((Timer)e.getSource()).stop(); timerBateria.stop(); timerIA.stop(); timerPuertas.stop();
                JOptionPane.showMessageDialog(this, "¡6:00 AM! ¡Sobreviviste a la Noche 1!"); System.exit(0);
            }
            renderPanel.repaint();
        }); timerHora.start();

        timerBateria = new Timer(1000, e -> {
            if (energiaAgotada || gameOver) return;
            nivelUso = 1; 
            if (estadoPuertaIzq > 0) nivelUso++; if (estadoPuertaDer > 0) nivelUso++;
            if (luzIzquierda) nivelUso++; if (luzDerecha) nivelUso++;
            if (viendoCamaras || estadoAnimacionMonitor > 0) nivelUso++;
            if (nivelUso > 5) nivelUso = 5;
            double[] drenaje = {0.0, 0.104, 0.208, 0.312, 0.416, 0.526};
            bateria -= drenaje[nivelUso];
            if (bateria <= 0) { bateria = 0; apagon(); }
            renderPanel.repaint();
        }); timerBateria.start();
    }

    private void apagon() {
        energiaAgotada = true; luzIzquierda = false; luzDerecha = false;
        estadoPuertaIzq = 0; estadoPuertaDer = 0; viendoCamaras = false;
        estadoAnimacionMonitor = 0; toggleBotonesMapa(false);
        if (clipPhoneGuy != null && clipPhoneGuy.isRunning()) clipPhoneGuy.stop();
        if (timerIA != null) timerIA.stop(); if (timerPuertas != null) timerPuertas.stop();
        renderPanel.repaint();
        Timer tF = new Timer(5000, e -> { activarJumpscare(gifJumpscareFreddy); ((Timer)e.getSource()).stop(); }); tF.start();
    }

    private void crearHitboxes(int ancho, int alto) {
        int xBotonesIzq = (int)(ancho * 0.02); int xBotonesDer = (int)(ancho * 0.94);
        int yPanelBotones = (int)(alto * 0.45); int anchoHitbox = (int)(ancho * 0.04); int altoHitbox = (int)(alto * 0.08);

        JButton btnMute = new JButton(); btnMute.setBounds((int)(ancho * 0.05), (int)(alto * 0.05), (int)(ancho * 0.1), (int)(alto * 0.05));
        hacerBotonInvisible(btnMute);
        btnMute.addActionListener(e -> { if (clipPhoneGuy != null) { clipPhoneGuy.stop(); btnMute.setVisible(false); renderPanel.repaint(); }});
        renderPanel.add(btnMute);

        JButton btnPuertaIzq = new JButton(); btnPuertaIzq.setBounds(xBotonesIzq, yPanelBotones, anchoHitbox, altoHitbox);
        hacerBotonInvisible(btnPuertaIzq);
        btnPuertaIzq.addActionListener(e -> {
            if(!viendoCamaras && estadoAnimacionMonitor == 0 && !energiaAgotada && !gameOver) {
                if (estadoPuertaIzq == 0) {
                    estadoPuertaIzq = 1; renderPanel.repaint();
                    Timer t = new Timer(300, evt -> { estadoPuertaIzq = 2; renderPanel.repaint(); ((Timer)evt.getSource()).stop(); }); t.start();
                } else if (estadoPuertaIzq == 2) { estadoPuertaIzq = 0; renderPanel.repaint(); }
            }
        });
        renderPanel.add(btnPuertaIzq);

        JButton btnLuzIzq = new JButton(); btnLuzIzq.setBounds(xBotonesIzq, yPanelBotones + altoHitbox, anchoHitbox, altoHitbox);
        hacerBotonInvisible(btnLuzIzq);
        btnLuzIzq.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { 
                if(!viendoCamaras && !energiaAgotada && !gameOver) { 
                    luzIzquierda = true; 
                    verificarAudioAlertaPuerta(); // ¡Comprobar sonido inmediatamente!
                    renderPanel.repaint(); 
                } 
            }
            @Override public void mouseReleased(MouseEvent e) { luzIzquierda = false; renderPanel.repaint(); }
        });
        renderPanel.add(btnLuzIzq);

        JButton btnPuertaDer = new JButton(); btnPuertaDer.setBounds(xBotonesDer, yPanelBotones, anchoHitbox, altoHitbox);
        hacerBotonInvisible(btnPuertaDer);
        btnPuertaDer.addActionListener(e -> {
            if(!viendoCamaras && estadoAnimacionMonitor == 0 && !energiaAgotada && !gameOver) {
                if (estadoPuertaDer == 0) {
                    estadoPuertaDer = 1; renderPanel.repaint();
                    Timer t = new Timer(300, evt -> { estadoPuertaDer = 2; renderPanel.repaint(); ((Timer)evt.getSource()).stop(); }); t.start();
                } else if (estadoPuertaDer == 2) { estadoPuertaDer = 0; renderPanel.repaint(); }
            }
        });
        renderPanel.add(btnPuertaDer);

        JButton btnLuzDer = new JButton(); btnLuzDer.setBounds(xBotonesDer, yPanelBotones + altoHitbox, anchoHitbox, altoHitbox);
        hacerBotonInvisible(btnLuzDer);
        btnLuzDer.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { 
                if(!viendoCamaras && !energiaAgotada && !gameOver) { 
                    luzDerecha = true; 
                    verificarAudioAlertaPuerta(); // ¡Comprobar sonido inmediatamente!
                    renderPanel.repaint(); 
                } 
            }
            @Override public void mouseReleased(MouseEvent e) { luzDerecha = false; renderPanel.repaint(); }
        });
        renderPanel.add(btnLuzDer);

        JButton btnMonitor = new JButton(); int wBtnMon = (int)(ancho * 0.3); int hBtnMon = (int)(alto * 0.08);
        btnMonitor.setBounds(ancho / 2 - (wBtnMon / 2), alto - hBtnMon, wBtnMon, hBtnMon);
        hacerBotonInvisible(btnMonitor);
        btnMonitor.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (bloqueoMonitor || energiaAgotada || gameOver) return;
                bloqueoMonitor = true; luzIzquierda = false; luzDerecha = false; 
                if (!viendoCamaras) {
                    estadoAnimacionMonitor = 1; btnMute.setVisible(false); renderPanel.repaint();
                    Timer t = new Timer(300, evt -> { 
                        viendoCamaras = true; estadoAnimacionMonitor = 0; toggleBotonesMapa(true); bloqueoMonitor = false; renderPanel.repaint(); ((Timer)evt.getSource()).stop();
                    }); t.start();
                } else {
                    toggleBotonesMapa(false); viendoCamaras = false; estadoAnimacionMonitor = 2; renderPanel.repaint();
                    Timer t = new Timer(300, evt -> {
                        estadoAnimacionMonitor = 0; bloqueoMonitor = false;
                        if(clipPhoneGuy != null && clipPhoneGuy.isRunning()) btnMute.setVisible(true); renderPanel.repaint(); ((Timer)evt.getSource()).stop();
                    }); t.start();
                }
            }
        });
        renderPanel.add(btnMonitor);

        int xMapa = (int)(ancho * 0.60); int yMapa = (int)(alto * 0.40); int wMapa = (int)(ancho * 0.35); int hMapa = (int)(alto * 0.50);
        crearBotonCamara("1A", xMapa + (int)(wMapa * 0.45), yMapa + (int)(hMapa * 0.1), ancho, alto);
        crearBotonCamara("1B", xMapa + (int)(wMapa * 0.40), yMapa + (int)(hMapa * 0.25), ancho, alto);
        crearBotonCamara("5", xMapa + (int)(wMapa * 0.15), yMapa + (int)(hMapa * 0.35), ancho, alto);
        crearBotonCamara("7", xMapa + (int)(wMapa * 0.85), yMapa + (int)(hMapa * 0.40), ancho, alto);
        crearBotonCamara("2A", xMapa + (int)(wMapa * 0.40), yMapa + (int)(hMapa * 0.65), ancho, alto);
        crearBotonCamara("2B", xMapa + (int)(wMapa * 0.40), yMapa + (int)(hMapa * 0.80), ancho, alto);
        crearBotonCamara("3", xMapa + (int)(wMapa * 0.20), yMapa + (int)(hMapa * 0.75), ancho, alto);
        crearBotonCamara("4A", xMapa + (int)(wMapa * 0.70), yMapa + (int)(hMapa * 0.65), ancho, alto);
        crearBotonCamara("4B", xMapa + (int)(wMapa * 0.70), yMapa + (int)(hMapa * 0.80), ancho, alto);

        JButton btnSalir = new JButton("X Salir"); btnSalir.setBounds(10, 10, 80, 30);
        btnSalir.addActionListener(e -> System.exit(0)); renderPanel.add(btnSalir);
    }

    private void hacerBotonInvisible(JButton boton) { boton.setOpaque(false); boton.setContentAreaFilled(false); boton.setBorderPainted(false); boton.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
    private void crearBotonCamara(String idCamara, int x, int y, int anchoP, int altoP) {
        JButton btn = new JButton("CAM " + idCamara); btn.setBounds(x, y, (int)(anchoP * 0.04), (int)(altoP * 0.05));
        btn.setBackground(Color.DARK_GRAY); btn.setForeground(Color.WHITE); btn.setFont(new Font("Arial", Font.BOLD, altoP / 70));
        btn.setFocusPainted(false); btn.setVisible(false); 
        btn.addActionListener(e -> { camaraActual = idCamara; renderPanel.repaint(); });
        botonesMapa.add(btn); renderPanel.add(btn);
    }
    private void toggleBotonesMapa(boolean visible) { for (JButton btn : botonesMapa) btn.setVisible(visible); }

    private class PanelOficina extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int ancho = getWidth(); int alto = getHeight();

            if (mostrarPantallaGameOver) {
                if (imgGameOver != null) g2d.drawImage(imgGameOver, 0, 0, ancho, alto, this);
                else { g2d.setColor(Color.BLACK); g2d.fillRect(0, 0, ancho, alto); }
                return; 
            }

            if (gameOver && jumpscareActivo != null) {
                g2d.drawImage(jumpscareActivo, 0, 0, ancho, alto, this);
                return; 
            }

            if (energiaAgotada) {
                g2d.setColor(Color.BLACK); g2d.fillRect(0, 0, ancho, alto); 
                dibujarUI(g2d, ancho, alto); 
                return;
            }

            if (estadoAnimacionMonitor == 1 && gifMonitorSube != null) {
                if (imgOficina != null) g2d.drawImage(imgOficina, 0, 0, ancho, alto, this);
                g2d.drawImage(gifMonitorSube, 0, 0, ancho, alto, this); return; 
            }
            if (estadoAnimacionMonitor == 2 && gifMonitorBaja != null) {
                Image camImg = imagenesCamaras.get(camaraActual);
                if (camImg != null) g2d.drawImage(camImg, 0, 0, ancho, alto, this);
                g2d.drawImage(gifMonitorBaja, 0, 0, ancho, alto, this); return;
            }

            if (viendoCamaras) {
                Image camImg = imagenesCamaras.get(camaraActual);
                if (camImg != null) g2d.drawImage(camImg, 0, 0, ancho, alto, this);
                else { g2d.setColor(Color.BLACK); g2d.fillRect(0, 0, ancho, alto); }

                if (camaraActual.equals("1A")) {
                    if (indiceBonnie == 0 && indiceChica == 0) { if (imgCamA1BFC != null) g2d.drawImage(imgCamA1BFC, 0, 0, ancho, alto, this); }
                    else if (indiceBonnie > 0 && indiceChica == 0) { if (imgCamA1FC != null) g2d.drawImage(imgCamA1FC, 0, 0, ancho, alto, this); }
                    else if (indiceBonnie == 0 && indiceChica > 0) { if (imgCamA1BF != null) g2d.drawImage(imgCamA1BF, 0, 0, ancho, alto, this); }
                    else { if (imgCamA1F != null) g2d.drawImage(imgCamA1F, 0, 0, ancho, alto, this); }
                } 
                else if (camaraActual.equals("1B")) {
                    if (indiceBonnie == 1 && imgCam1BB != null) g2d.drawImage(imgCam1BB, 0, 0, ancho, alto, this);
                    else if (indiceChica == 1 && imgCam1BC != null) g2d.drawImage(imgCam1BC, 0, 0, ancho, alto, this);
                }
                else if (camaraActual.equals("5")) {
                    if (indiceBonnie < rutaBonnie.length && rutaBonnie[indiceBonnie].equals("5")) {
                        if (bonnieCercaCam5 && imgCam5B_close != null) g2d.drawImage(imgCam5B_close, 0, 0, ancho, alto, this);
                        else if (!bonnieCercaCam5 && imgCam5B_far != null) g2d.drawImage(imgCam5B_far, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("3")) {
                    if (indiceBonnie < rutaBonnie.length && rutaBonnie[indiceBonnie].equals("3") && imgCam3B != null) {
                        g2d.drawImage(imgCam3B, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("7")) {
                    if (indiceChica < rutaChica.length && rutaChica[indiceChica].equals("7") && imgCam7C != null) {
                        g2d.drawImage(imgCam7C, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("2A")) {
                    if (indiceBonnie < rutaBonnie.length && rutaBonnie[indiceBonnie].equals("2A") && imgCam2AB != null) {
                        g2d.drawImage(imgCam2AB, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("2B")) {
                    if (indiceBonnie < rutaBonnie.length && rutaBonnie[indiceBonnie].equals("2B") && gifCam2BB != null) {
                        g2d.drawImage(gifCam2BB, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("4A")) {
                    if (indiceChica < rutaChica.length && rutaChica[indiceChica].equals("4A") && imgCam4AC != null) {
                        g2d.drawImage(imgCam4AC, 0, 0, ancho, alto, this);
                    }
                }
                else if (camaraActual.equals("4B")) {
                    if (indiceChica < rutaChica.length && rutaChica[indiceChica].equals("4B") && gifCam4BC != null) {
                        g2d.drawImage(gifCam4BC, 0, 0, ancho, alto, this);
                    }
                }
                else {
                    int wCamAni = (int)(ancho * 0.25); int hCamAni = (int)(alto * 0.65); int yCamAni = (int)(alto * 0.25);
                    if (imgCamBonnie != null && rutaBonnie[indiceBonnie].equals(camaraActual)) g2d.drawImage(imgCamBonnie, (int)(ancho * 0.15), yCamAni, wCamAni, hCamAni, this);
                    if (imgCamChica != null && rutaChica[indiceChica].equals(camaraActual)) g2d.drawImage(imgCamChica, (int)(ancho * 0.55), yCamAni, wCamAni, hCamAni, this);
                }

                if (gifEstatica != null) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.drawImage(gifEstatica, 0, 0, ancho, alto, this);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); 
                }

                g2d.setColor(Color.WHITE); g2d.setFont(new Font("Consolas", Font.BOLD, 30)); g2d.drawString(camaraActual, ancho - 150, 100);
                g2d.setColor(Color.RED); g2d.fillOval(50, 50, 20, 20); g2d.setColor(Color.WHITE); g2d.drawString("REC", 80, 70);
                if (imgMapa != null) g2d.drawImage(imgMapa, (int)(ancho * 0.60), (int)(alto * 0.40), (int)(ancho * 0.35), (int)(alto * 0.50), this);
            } 
            // ========================================================
            // MODIFICADO: RENDERIZADO VISUAL CON PRIORIDAD DE INTERSECCIÓN
            // ========================================================
            else {
                boolean bonnieEnPuerta = rutaBonnie[indiceBonnie].equals("puerta_izq");
                boolean chicaEnPuerta = rutaChica[indiceChica].equals("puerta_der");

                // ¡NUEVA CAPA EXCLUSIVA! Si ambos están presentes y ambas luces encendidas
                if (bonnieEnPuerta && chicaEnPuerta && luzIzquierda && luzDerecha && imgAmbosPuerta != null) {
                    g2d.drawImage(imgAmbosPuerta, 0, 0, ancho, alto, this);
                } 
                // Renderizado condicional tradicional
                else {
                    if (imgOficina != null) g2d.drawImage(imgOficina, 0, 0, ancho, alto, this);
                    
                    int wAni = ancho / 3;
                    
                    // Lado Izquierdo
                    if (luzIzquierda) { 
                        if (imgBonniePuerta != null && bonnieEnPuerta) g2d.drawImage(imgBonniePuerta, -50, 50, wAni, alto, this); 
                    } else { 
                        g2d.setColor(new Color(0, 0, 0, 220)); g2d.fillRect(0, 0, (int)(ancho * 0.22), alto); 
                    }

                    // Lado Derecho
                    if (luzDerecha) { 
                        if (imgChicaPuerta != null && chicaEnPuerta) g2d.drawImage(imgChicaPuerta, ancho - wAni + 50, 100, wAni, (int)(alto*0.9), this); 
                    } else { 
                        g2d.setColor(new Color(0, 0, 0, 220)); g2d.fillRect((int)(ancho * 0.78), 0, (int)(ancho * 0.22), alto); 
                    }
                }

                // Renderizado decorativo (Ventilador y botones de la oficina)
                if (gifVentilador != null && !luzIzquierda && !luzDerecha) {
                    int aO = gifVentilador.getWidth(this); int hO = gifVentilador.getHeight(this);
                    if (aO > 0) g2d.drawImage(gifVentilador, (int)(ancho * 0.48), (int)(alto * 0.44), (int)(ancho * 0.10), ((int)(ancho * 0.10) * hO) / aO, this);
                }

                int wPuerta = (int)(ancho * 0.22);
                if (estadoPuertaIzq == 1 && gifPuertaIzqCerrando != null) g2d.drawImage(gifPuertaIzqCerrando, 0, 0, wPuerta, alto, this);
                else if (estadoPuertaIzq == 2 && imgPuertaIzqCerrada != null) g2d.drawImage(imgPuertaIzqCerrada, 0, 0, wPuerta, alto, this);
                if (estadoPuertaDer == 1 && gifPuertaDerCerrando != null) g2d.drawImage(gifPuertaDerCerrando, ancho - wPuerta, 0, wPuerta, alto, this);
                else if (estadoPuertaDer == 2 && imgPuertaDerCerrada != null) g2d.drawImage(imgPuertaDerCerrada, ancho - wPuerta, 0, wPuerta, alto, this);

                int wBoton = (int)(ancho * 0.05); int hBoton = (int)(alto * 0.16); int yBoton = (int)(alto * 0.45);
                if (imgBotonesIzq != null) g2d.drawImage(imgBotonesIzq, (int)(ancho * 0.01), yBoton, wBoton, hBoton, this);
                if (imgBotonesDer != null) g2d.drawImage(imgBotonesDer, (int)(ancho * 0.94), yBoton, wBoton, hBoton, this);
                if (clipPhoneGuy != null && clipPhoneGuy.isRunning() && imgMuteCall != null) g2d.drawImage(imgMuteCall, (int)(ancho * 0.05), (int)(alto * 0.05), (int)(ancho * 0.1), (int)(alto * 0.05), this);
            }

            if (imgBotonMonitor != null && !viendoCamaras && !energiaAgotada) {
                int wBtnMon = (int)(ancho * 0.3); int hBtnMon = (int)(alto * 0.08);
                g2d.drawImage(imgBotonMonitor, ancho / 2 - (wBtnMon / 2), alto - hBtnMon, wBtnMon, hBtnMon, this);
            }
            dibujarUI(g2d, ancho, alto);
        }

        private void dibujarUI(Graphics2D g2d, int ancho, int alto) {
            g2d.setColor(Color.WHITE); g2d.setFont(new Font("Consolas", Font.BOLD, 40)); g2d.drawString(horaActual + " AM", ancho - 140, 60);
            g2d.setFont(new Font("Consolas", Font.BOLD, 20)); g2d.drawString("Night 1", ancho - 130, 90);
            g2d.setFont(new Font("Consolas", Font.BOLD, 28)); g2d.drawString("Power left: " + (int)bateria + "%", 40, alto - 80);
            g2d.drawString("Usage: ", 40, alto - 40);
            int xBarra = 150; int anchoBarra = 20; int altoBarra = 30;
            Color[] coloresUso = { Color.GREEN, Color.GREEN, Color.YELLOW, Color.ORANGE, Color.RED };
            for (int i = 0; i < nivelUso; i++) {
                g2d.setColor(coloresUso[i]); g2d.fillRect(xBarra + (i * (anchoBarra + 5)), alto - 65, anchoBarra, altoBarra);
            }
        }
    }
}