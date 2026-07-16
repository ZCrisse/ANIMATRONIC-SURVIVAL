package com.betafnaf;

// 1. CLASE BASE DE LOS ANIMATRÓNICOS
abstract class AnimatronicoIA {
    protected String nombre;
    protected int[] nivelesPorHora; // Array para guardar los niveles de 12am a 5am
    protected int ubicacionActual;  // Por ahora lo simularemos con números (0 = Show Stage)

    public AnimatronicoIA(String nombre, int[] nivelesPorHora) {
        this.nombre = nombre;
        this.nivelesPorHora = nivelesPorHora;
        this.ubicacionActual = 0; 
    }
    
    // El cerebro: Se ejecuta cada vez que el reloj le da la oportunidad ("Tick")
    public void intentarMoverse(int horaActual) {
        int nivelIA = nivelesPorHora[horaActual];

        // Si el nivel es 0, ni siquiera intentamos calcular, está inactivo
        if (nivelIA == 0) return;

        // Generamos un número aleatorio del 1 al 20
        int numeroAleatorio = (int) (Math.random() * 20) + 1;

        // Si el número es menor o igual a su nivel de IA, ¡Se mueve!
        if (numeroAleatorio <= nivelIA) {
            avanzar();
        }
    }

    protected void avanzar() {
        ubicacionActual++; // Simula avanzar a la siguiente cámara
        System.out.println("¡ " + nombre + " se ha movido! (Nueva ubicación: " + ubicacionActual + ")!");
    }
    
    public String getNombre() { return nombre; }
}