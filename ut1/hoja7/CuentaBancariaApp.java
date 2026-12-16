class CuentaBancaria {
    private int saldo;

    public CuentaBancaria(int saldoInicial) {
        this.saldo = saldoInicial;
    }

    public synchronized void ingresar(String persona, int cantidad) {
        saldo += cantidad;
        System.out.println("[+] " + persona + " ingresa " + cantidad + "€ | Saldo actual: " + saldo + "€");
        notifyAll(); // Despierta a los que esperaban saldo para sacar dinero
    }

    // Versión con ESPERA (wait) hasta que haya dinero suficiente
    public synchronized void retirarConEspera(String persona, int cantidad) {
        while (saldo < cantidad) {
            try {
                System.out.println("[!] " + persona + " quiere sacar " + cantidad + "€ pero solo hay " + saldo + "€. Esperando...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        saldo -= cantidad;
        System.out.println("[-] " + persona + " retira " + cantidad + "€ | Saldo actual: " + saldo + "€");
    }

    // Versión SIN ESPERA (if) por si el enunciado pide rechazar la operación si no hay saldo
    public synchronized void retirarSinEspera(String persona, int cantidad) {
        if (saldo >= cantidad) {
            saldo -= cantidad;
            System.out.println("[-] " + persona + " retira " + cantidad + "€ | Saldo actual: " + saldo + "€");
        } else {
            System.out.println("[X] " + persona + " NO puede retirar " + cantidad + "€ (Saldo insuficiente: " + saldo + "€)");
        }
    }
}

class OperacionCliente extends Thread {
    private CuentaBancaria cuenta;
    private String nombre;
    private boolean esIngreso;
    private int cantidad;

    public OperacionCliente(CuentaBancaria cuenta, String nombre, boolean esIngreso, int cantidad) {
        this.cuenta = cuenta;
        this.nombre = nombre;
        this.esIngreso = esIngreso;
        this.cantidad = cantidad;
    }

    @Override
    public void run() {
        if (esIngreso) {
            cuenta.ingresar(nombre, cantidad);
        } else {
            cuenta.retirarConEspera(nombre, cantidad);
        }
    }
}

public class CuentaBancariaApp {
    public static void main(String[] args) throws InterruptedException {
        CuentaBancaria cuenta = new CuentaBancaria(100);

        Thread h1 = new OperacionCliente(cuenta, "Ana", false, 150);
        Thread h2 = new OperacionCliente(cuenta, "Luis", false, 80);
        Thread h3 = new OperacionCliente(cuenta, "Carlos (Nómina)", true, 200);

        h1.start();
        h2.start();
        Thread.sleep(1000);
        h3.start();

        h1.join();
        h2.join();
        h3.join();

        System.out.println("Operaciones finalizadas.");
    }
}
