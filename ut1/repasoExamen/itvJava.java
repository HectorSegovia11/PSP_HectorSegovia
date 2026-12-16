class EstacionITV {
    private boolean[] lineaslibres = {true,true,true};
    private int totalrevisados = 0;
    private int buscarLineasLibres() {
        for (int i = 0; i < lineaslibres.length; i++){
            if (lineaslibres[i] == true){
                return i;
            }
        }
        return -1;
    }
    public synchronized int entrarLinea(String matricula){
        int linea_libre = buscarLineasLibres();
        while (linea_libre == -1){
            System.out.println(matricula + " esperando su turno todas las lineas ocupadas");
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            linea_libre = buscarLineasLibres();
        }
        lineaslibres[linea_libre] = false;
        System.out.println("El coche " + matricula + " entra en la linea " + (linea_libre+1));
        return linea_libre;
    }
    public synchronized void salirLinea(String matricula, int numlinea){
        lineaslibres[numlinea] = true;
        totalrevisados++;
        System.out.println(matricula + " sale de la linea " + (numlinea+1) + " total de cocher revisados: " + totalrevisados);
        notifyAll();
    }

    public int getTotalrevisados() {
        return totalrevisados;
    }
}

class Vehiculo extends Thread {
    private String nombre;
    private EstacionITV estacion;
    public Vehiculo(String nombre, EstacionITV estacion){
        this.nombre =  nombre;
        this.estacion = estacion;
    }

    @Override
    public void run() {
        int tiempo_itv = 1000 + (int)(Math.random() * 1501);
        int linea_entrada = estacion.entrarLinea(nombre);
        try {
            Thread.sleep(tiempo_itv);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        estacion.salirLinea(nombre,linea_entrada);
    }
}

public class mainITV {
    public static void main(String[] args) throws InterruptedException {
        EstacionITV estacion = new EstacionITV();
        Vehiculo v1 = new Vehiculo("Coche1",estacion);
        Vehiculo v2 = new Vehiculo("Coche2",estacion);
        Vehiculo v3 = new Vehiculo("Coche3",estacion);
        Vehiculo v4 = new Vehiculo("Coche4",estacion);
        Vehiculo v5 = new Vehiculo("Coche5",estacion);
        Vehiculo v6 = new Vehiculo("Coche6",estacion);
        Vehiculo v7 = new Vehiculo("Coche7",estacion);
        Vehiculo v8 = new Vehiculo("Coche8",estacion);
        Vehiculo v9 = new Vehiculo("Coche9",estacion);
        Vehiculo v10 = new Vehiculo("Coche10",estacion);
        v1.start();
        v2.start();
        v3.start();
        v4.start();
        v5.start();
        v6.start();
        v7.start();
        v8.start();
        v9.start();
        v10.start();
        v1.join();
        v2.join();
        v3.join();
        v4.join();
        v5.join();
        v6.join();
        v7.join();
        v8.join();
        v9.join();
        v10.join();

        System.out.println("Estacion cerrada numero de vehiculos procesados: " + estacion.getTotalrevisados());
    }
}
