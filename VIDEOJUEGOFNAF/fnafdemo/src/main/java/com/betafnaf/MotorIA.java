package com.betafnaf;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;
// 3. EL ADMINISTRADOR DEL JUEGO (El Reloj)
public class MotorIA {

    private int horaActual = 0; // 0 = 12 AM, 1 = 1 AM, ..., 5 = 5 AM, 6 = 6 AM (Victoria)
    private List<AnimatronicoIA> animatronicos;
    private Timer relojDelJuego; // Para simular el paso de las horas
    private Timer relojDeMovimiento; // Para los "Ticks" de IA

    public MotorIA() {
        animatronicos = new ArrayList<>();
        animatronicos.add(new BonnieIA());
        animatronicos.add(new ChicaIA());
        animatronicos.add(new FreddyIA());

        iniciarNoche();
    }

    private void iniciarNoche() {
        System.out.println("--- 12:00 AM - INICIA LA NOCHE 1 ---");

        // TICK DE MOVIMIENTO: Se ejecuta cada 1 segundo real para evaluar si se mueven
        relojDeMovimiento = new Timer(1000, e -> {
            for (AnimatronicoIA animatronico : animatronicos) {
                animatronico.intentarMoverse(horaActual);
            }
        });

        // TICK DE HORA: Pasa de 12 AM a 1 AM, 2 AM, etc. (Configurado a 5 segundos reales por hora para probar rápido)
        relojDelJuego = new Timer(5000, e -> {
            horaActual++;
            
            if (horaActual == 6) {
                System.out.println("🎉 ¡Ding Dong! ¡6:00 AM! HAS SOBREVIVIDO A LA NOCHE 1 🎉");
                relojDeMovimiento.stop();
                ((Timer)e.getSource()).stop(); // Detenemos la noche
                System.exit(0);
            } else {
                // Convertir el número (1 al 5) a formato de hora para imprimir
                String textoHora = horaActual + ":00 AM";
                System.out.println("\n--- Son las " + textoHora + " ---");
            }
        });

        relojDeMovimiento.start();
        relojDelJuego.start();
    }

    public static void main(String[] args) {
        // Al ejecutar, solo miraremos la consola para ver qué está pensando la IA
        new MotorIA();
        
        // Un bucle infinito para evitar que el programa se cierre antes de las 6 AM
        while(true) {
            try { Thread.sleep(100); } catch (InterruptedException e) {}
        }
    }
}