package Hoja1;

public class HiloSumasRestasEjecutable {
    public static void main(String[] args) {
        Thread h1A = new Thread(new HiloSumasRestasA(100, "+"), "HiloSuma1");
        Thread h2A = new Thread(new HiloSumasRestasA(100, "-"), "HiloResta2");
        Thread h3A = new Thread(new HiloSumasRestasA(1, "+"), "HiloSuma3");
        Thread h4A = new Thread(new HiloSumasRestasA(1, "-"), "HiloResta4");

        h1A.start();
        h2A.start();
        h3A.start();
        h4A.start();

        try {
            h1A.join();
            h2A.join();
            h3A.join();
            h4A.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Resultado Apartado A: " + HiloSumasRestasA.getNumero());

        Thread h1B = new Thread(new HiloSumasRestasB(100, "+"), "HiloSuma1");
        Thread h2B = new Thread(new HiloSumasRestasB(100, "-"), "HiloResta2");
        Thread h3B = new Thread(new HiloSumasRestasB(1, "+"), "HiloSuma3");
        Thread h4B = new Thread(new HiloSumasRestasB(1, "-"), "HiloResta4");

        h1B.start();
        h2B.start();
        h3B.start();
        h4B.start();

        try {
            h1B.join();
            h2B.join();
            h3B.join();
            h4B.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Resultado Apartado B: " + HiloSumasRestasB.getNumero());
    }
}

class HiloSumasRestasA implements Runnable {
    private static int numero = 1000;
    private int numveces;
    private String operacion;

    public HiloSumasRestasA(int numveces, String operacion) {
        this.numveces = numveces;
        this.operacion = operacion;
    }

    public int incrementar(int numveces) {
        for (int i = 0; i < numveces; i++) {
            numero++;
        }
        return numero;
    }

    public int decrementar(int numveces) {
        for (int i = 0; i < numveces; i++) {
            numero--;
        }
        return numero;
    }

    public static int getNumero() {
        return numero;
    }

    @Override
    public void run() {
        if (operacion.equals("+")) {
            incrementar(numveces);
        } else if (operacion.equals("-")) {
            decrementar(numveces);
        }
    }
}

class HiloSumasRestasB implements Runnable {
    private static int numero = 900;
    private int numveces;
    private String operacion;

    public HiloSumasRestasB(int numveces, String operacion) {
        this.numveces = numveces;
        this.operacion = operacion;
    }

    public static synchronized int incrementar(int numveces) {
        for (int i = 0; i < numveces; i++) {
            numero++;
        }
        return numero;
    }

    public static synchronized int decrementar(int numveces) {
        for (int i = 0; i < numveces; i++) {
            numero--;
        }
        return numero;
    }

    public static int getNumero() {
        return numero;
    }

    @Override
    public void run() {
        if (operacion.equals("+")) {
            incrementar(numveces);
        } else if (operacion.equals("-")) {
            decrementar(numveces);
        }
    }
}
