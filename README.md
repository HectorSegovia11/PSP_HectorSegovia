# PSP – Macro-Chuleta Definitiva (UT1 Procesos en C + UT2 Hilos en Java)

Referencia completa de cabeceras, funciones de apoyo, plantillas base y patrones de sincronización para **Programación de Servicios y Procesos (2º DAM)**.

---

# PARTE I: UT1 – Programación Multiproceso en C (Linux)

## 1. Cabeceras estándar

```c
#include <stdio.h>      // printf, scanf, fgets, fopen, fprintf, fclose, fflush
#include <stdlib.h>     // atoi, rand, srand, system
#include <unistd.h>     // fork, pipe, read, write, close, sleep, alarm, pause, getpid, getppid, execl, unlink
#include <sys/types.h>  // pid_t, mode_t
#include <sys/wait.h>   // wait, waitpid
#include <sys/stat.h>   // mkfifo
#include <fcntl.h>      // open, O_RDONLY, O_WRONLY, O_RDWR
#include <signal.h>     // signal, kill, SIGUSR1, SIGUSR2, SIGINT, SIGTERM, SIGALRM, SIG_IGN, SIG_DFL
#include <string.h>     // strcpy, strlen, strcmp, memset, strcspn
#include <time.h>       // time, ctime, localtime, strftime
```

---

## 2. Entrada por teclado, Cadenas y Utilidades

### Lectura por teclado y limpieza de buffer
```c
int num;
scanf("%d", &num); // Entero

char palabra[50];
scanf("%s", palabra); // Cadena sin espacios

while (getchar() != '\n'); // Limpiar '\n' pendiente antes de usar fgets

char frase[100];
fgets(frase, sizeof(frase), stdin);
frase[strcspn(frase, "\n")] = '\0'; // Eliminar salto de línea final
```

### Cadenas (`<string.h>`) y conversiones
* `strlen(cad)`: longitud sin contar `\0` (para enviar por pipe usar `strlen(cad) + 1`).
* `strcpy(destino, origen)`: copia una cadena en otra.
* `strcmp(cad1, cad2) == 0`: devuelve `0` si son iguales.
* `memset(buffer, 0, sizeof(buffer))`: limpia un buffer dejándolo a `\0`.
* `int n = atoi(cadena);`: texto a entero.
* `sprintf(cadena, "%d", n);`: entero a texto.

### Aleatorios, Fechas y DNI
```c
// Aleatorios (una vez al inicio; si hay varios hijos: time(NULL) ^ getpid())
srand((unsigned) time(NULL));
int n1 = rand() % 11;         // 0 a 10
int n2 = (rand() % 50) + 1;   // 1 a 50

// Fecha y hora estándar
time_t hora;
time(&hora);
char *fecha = ctime(&hora);

// Fecha y hora formateada (dd/mm/yyyy hh:mm:ss)
time_t t = time(NULL);
struct tm *tm = localtime(&t);
char buf[30];
strftime(buf, sizeof(buf), "%d/%m/%Y %H:%M:%S", tm);

// Letra DNI
char letras[] = "TRWAGMYFPDXBNJZSQVHLCKE";
char letra_nif = letras[dni % 23];
```

---

## 3. Manejo de Ficheros de Texto (`fopen`, `fprintf`, `fgets`, `fclose`)

### Modos de apertura en `fopen`
* `"w"` (*write*): crea el fichero si no existe o **borra todo su contenido** si ya existía.
* `"a"` (*append*): crea el fichero si no existe o **añade los datos al final** conservando lo anterior.
* `"r"` (*read*): abre el fichero para lectura (devuelve `NULL` si el fichero no existe).

### Escribir en un fichero
```c
FILE *f = fopen("incidencias.txt", "a");
if (f == NULL) {
    perror("Error al abrir el archivo");
    return 1;
}

time_t hora;
time(&hora);
char *fecha = ctime(&hora);
int numero = -5;

fprintf(f, "Incidencia: %d - Fecha: %s", numero, fecha);
fflush(f); // Fuerza el volcado inmediato a disco (imprescindible en bucles o manejadores de señal)
fclose(f);
```

### Leer todas las líneas de un fichero
```c
FILE *f = fopen("incidencias.txt", "r");
if (f == NULL) {
    perror("Error al abrir el archivo");
    return 1;
}

char linea[256];
while (fgets(linea, sizeof(linea), f) != NULL) {
    printf("%s", linea); // fgets conserva el '\n' de cada línea; usar linea[strcspn(linea, "\n")] = '\0' si se quiere quitar
}

fclose(f);
```

---

## 4. Creación y Control de Procesos (`fork`, `wait`, `exec`)

* `getpid()`: PID del proceso actual.
* `getppid()`: PID del proceso padre.
* `wait(NULL)`: bloquea al padre hasta que termine un hijo directo.
* `waitpid(pid_hijo, NULL, 0)`: espera a un hijo concreto.
* Las variables se **clonan** tras `fork()`, no se comparten.

```c
pid_t pid = fork();

if (pid < 0) {
    perror("Error en fork");
} else if (pid == 0) {
    // Proceso HIJO (fork() devuelve 0)
} else {
    // Proceso PADRE (fork() devuelve PID del hijo > 0)
    wait(NULL);
}

// Comandos del SO
system("ls -l");                    // Crea hijo, ejecuta y vuelve al programa
execl("/bin/ls", "ls", "-l", NULL); // Reemplaza el proceso actual (no vuelve salvo error)
```

---

## 5. Pipes Anónimos (`pipe`) y Named Pipes (`mkfifo`)

### Pipes Anónimos (Procesos emparentados)
* `fd[0]` = **lectura** (`read`) | `fd[1]` = **escritura** (`write`).
* Crear siempre **antes** del `fork()` y cerrar en cada proceso el extremo que no utilice.

```c
int fd[2];
pipe(fd);

if (fork() == 0) {
    int dato;
    close(fd[1]);
    read(fd[0], &dato, sizeof(int));
    // En bucle hasta EOF: while (read(fd[0], &dato, sizeof(int)) > 0) { ... }
    close(fd[0]);
} else {
    int dato = 42;
    close(fd[0]);
    write(fd[1], &dato, sizeof(int));
    close(fd[1]); // Obligatorio cerrar para enviar EOF al lector
    wait(NULL);
}
```

### Named Pipes / FIFOs (Programas independientes)
```c
mkfifo("MI_FIFO", 0666); // Crear fichero FIFO en disco

// Escritor (bloquea hasta que otro abra en O_RDONLY)
int fd = open("MI_FIFO", O_WRONLY);
write(fd, &num, sizeof(int));
close(fd);

// Lector (bloquea hasta que otro abra en O_WRONLY)
int fd = open("MI_FIFO", O_RDONLY);
read(fd, &num, sizeof(int));
close(fd);

unlink("MI_FIFO"); // Eliminar FIFO al terminar
```

---

## 6. Señales (`signal`, `kill`, `alarm`, `pause`)

| Señal | N.º | Descripción |
| :--- | :--- | :--- |
| `SIGINT` | 2 | Interrupción desde teclado (`Ctrl + C`) |
| `SIGKILL` | 9 | Terminación forzosa (no capturable ni ignorable) |
| `SIGUSR1` / `SIGUSR2` | 10 / 12 | Señales libres definidas por el programador |
| `SIGPIPE` | 13 | Escritura en pipe sin lectores |
| `SIGALRM` | 14 | Alarma de temporizador (`alarm()`) |
| `SIGTERM` | 15 | Terminación ordenada (por defecto en `kill`) |
| `SIGCHLD` | 17 | Proceso hijo detenido o terminado |

```c
void manejador(int sig) {
    // Usar variables globales si se necesitan datos aquí dentro
}

int main() {
    signal(SIGUSR1, manejador); // Registrar ANTES del fork() si va al hijo
    signal(SIGINT, SIG_IGN);    // Ignorar señal
    signal(SIGINT, SIG_DFL);    // Restaurar acción por defecto

    kill(pid_destino, SIGUSR1); // Enviar señal
    alarm(5);                   // Programar SIGALRM en 5 segundos
    pause();                    // Esperar señal sin consumir CPU

    return 0;
}
```

---

# PARTE II: UT2 – Programación Multihilo en Java

## 1. Conceptos Clave y Ciclo de Vida
* **Memoria:** Los hilos de un mismo proceso **comparten** código, datos y objetos en memoria (heap), pero cada hilo tiene su propia **pila** y **registros**.
* **Estados de un hilo:** `New` (instanciado) -> `Runnable` (tras `.start()`, listo para ejecutar) -> `Running` (en CPU) -> `Waiting / Timed Waiting` (`sleep()`, `wait()`, `join()`, E/S) -> `Dead / Terminated` (al terminar `run()`).
* **Prioridades:** `hilo.setPriority(Thread.MAX_PRIORITY)` (valores de `1` `MIN_PRIORITY` a `10` `MAX_PRIORITY`, por defecto `5` `NORM_PRIORITY`). `Thread.yield()` cede voluntariamente la CPU.
* **Comprobar estado:** `hilo.isAlive()` devuelve `true` si el hilo ha arrancado y aún no ha muerto.

---

## 2. Creación y Ejecución de Hilos (2 Formas)

### Forma A: Heredando de `Thread`
```java
public class MiHilo extends Thread {
    private String nombre;

    public MiHilo(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            System.out.println(nombre + " ejecutando: " + i);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}

// Ejecución en main:
MiHilo h1 = new MiHilo("Hilo-1");
h1.start(); // NUNCA llamar a run() directamente
```

### Forma B: Implementando `Runnable` (Recomendada)
```java
public class MiTarea implements Runnable {
    @Override
    public void run() {
        System.out.println("Ejecutando en hilo: " + Thread.currentThread().getName());
    }
}

// Ejecución en main:
Thread t1 = new Thread(new MiTarea(), "NombreHilo");
t1.start();
```

---

## 3. Esperar a que terminen los hilos (`join`)

```java
Thread h1 = new Thread(new MiTarea());
Thread h2 = new Thread(new MiTarea());

h1.start();
h2.start();

try {
    h1.join(); // El hilo actual se bloquea hasta que h1 termine
    h2.join(); // Se bloquea hasta que h2 termine
} catch (InterruptedException e) {
    e.printStackTrace();
}

System.out.println("Todos los hilos han terminado.");
```

---

## 4. Sincronización y Exclusión Mutua (`synchronized`)

### Opción A: Método `synchronized`
```java
class CuentaBancaria {
    private int saldo = 1000;

    public synchronized void ingresarDinero(String nombre, int importe) {
        saldo += importe;
        System.out.println(nombre + " ingresó " + importe + "€ | Saldo: " + saldo + "€");
    }

    public synchronized void sacarDinero(String nombre, int importe) {
        if (saldo >= importe) {
            saldo -= importe;
            System.out.println(nombre + " sacó " + importe + "€ | Saldo: " + saldo + "€");
        } else {
            System.out.println(nombre + " no puede sacar " + importe + "€ -> SIN SALDO");
        }
    }
}
```

### Opción B: Bloque `synchronized` sobre objeto compartido
```java
public class ContadorCompartido implements Runnable {
    private static int contador = 0;
    private static final Object cerrojo = new Object();

    @Override
    public void run() {
        synchronized (cerrojo) {
            contador++;
        }
    }
}
```

---

## 5. Coordinación Productor/Consumidor y Control de Aforo (`wait` y `notifyAll`)

* `wait()`, `notify()` y `notifyAll()` **SOLO** se pueden llamar dentro de un método o bloque **`synchronized`**.
* La comprobación de espera va siempre en un bucle **`while`**, nunca en un `if`.
* Al ejecutar `wait()`, el hilo se duerme y libera automáticamente el cerrojo hasta que otro hilo llama a `notifyAll()`.

### Plantilla maestra: Control de Aforo / Cajas
```java
class SalaGimnasio {
    private int personasDentro = 0;
    private final int AFORO_MAX = 5;

    public synchronized void entrar(String cliente) {
        while (personasDentro >= AFORO_MAX) {
            try {
                System.out.println(cliente + " esperando en la puerta (Sala llena)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        personasDentro++;
        System.out.println("--> " + cliente + " ENTRA. Aforo actual: " + personasDentro + "/" + AFORO_MAX);
    }

    public synchronized void salir(String cliente) {
        personasDentro--;
        System.out.println("<-- " + cliente + " SALE. Aforo actual: " + personasDentro + "/" + AFORO_MAX);
        notifyAll();
    }
}

class ClienteGimnasio extends Thread {
    private SalaGimnasio sala;
    private String nombre;

    public ClienteGimnasio(SalaGimnasio sala, String nombre) {
        this.sala = sala;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        sala.entrar(nombre);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        sala.salir(nombre);
    }
}

public class MainGimnasio {
    public static void main(String[] args) throws InterruptedException {
        SalaGimnasio sala = new SalaGimnasio();
        Thread[] clientes = new Thread[20];

        for (int i = 0; i < 20; i++) {
            clientes[i] = new ClienteGimnasio(sala, "Cliente " + (i + 1));
            clientes[i].start();
        }

        for (int i = 0; i < 20; i++) {
            clientes[i].join();
        }

        System.out.println("Gimnasio cerrado.");
    }
}
```

---

## 6. Comandos útiles en Terminal Linux

```bash
gcc programa.c -o programa -Wall   # Compilar C con warnings
ps -ef | grep ./programa           # Ver procesos C activos
kill -9 <PID>                      # Matar proceso C bloqueado

javac *.java                       # Compilar clases Java
java NombreClasePrincipal          # Ejecutar clase Java
```
