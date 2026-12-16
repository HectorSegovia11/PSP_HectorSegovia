# PSP – Macro-Chuleta Definitiva (UT1 Procesos en C + UT2 Hilos en Java)

Referencia completa de cabeceras, funciones de apoyo, plantillas base, arquitectura de procesos, gestión de errores y patrones de sincronización para **Programación de Servicios y Procesos (2º DAM)**.

---

# PARTE I: UT1 – Programación Multiproceso en C (Linux)

## 1. Cabeceras estándar y para qué sirve cada una

```c
#include <stdio.h>      // printf, scanf, fgets, fopen, fprintf, fscanf, fread, fwrite, fclose, fflush, perror
#include <stdlib.h>     // atoi, atof, atol, rand, srand, system, malloc, free
#include <unistd.h>     // fork, pipe, read, write, close, sleep, usleep, alarm, pause, getpid, getppid, execl, execlp, execv, execvp, unlink, dup, dup2
#include <sys/types.h>  // pid_t, mode_t, size_t, ssize_t
#include <sys/wait.h>   // wait, waitpid, WIFEXITED, WEXITSTATUS, WIFSIGNALED, WTERMSIG
#include <sys/stat.h>   // mkfifo, stat, chmod
#include <fcntl.h>      // open, O_RDONLY, O_WRONLY, O_RDWR, O_CREAT, O_TRUNC, O_APPEND, O_NONBLOCK
#include <signal.h>     // signal, sigaction, kill, raise, SIGUSR1, SIGUSR2, SIGINT, SIGTERM, SIGALRM, SIGCHLD, SIGPIPE, SIGKILL, SIG_IGN, SIG_DFL
#include <string.h>     // strcpy, strncpy, strcat, strlen, strcmp, strncmp, memset, memcpy, strcspn, strtok, strerror
#include <time.h>       // time, ctime, localtime, gmtime, strftime, difftime
#include <errno.h>      // errno, EINTR, EPIPE
#include <ctype.h>      // toupper, tolower, isdigit, isalpha, isspace
```

---

## 2. Entrada por teclado, Cadenas, Conversiones y Utilidades

### Lectura por teclado y limpieza de buffer
```c
int num;
scanf("%d", &num); // Entero

float decimal;
scanf("%f", &decimal); // Decimal

char palabra[50];
scanf("%s", palabra); // Cadena sin espacios (NO lleva &)

// Limpiar '\n' pendiente antes de usar fgets después de un scanf
int c;
while ((c = getchar()) != '\n' && c != EOF);

char frase[100];
fgets(frase, sizeof(frase), stdin);
frase[strcspn(frase, "\n")] = '\0'; // Eliminar salto de línea final
```

### Funciones de Cadenas (`<string.h>`) y Caracteres (`<ctype.h>`)
* `strlen(cad)`: longitud sin contar `\0` (para enviar por pipe usar `strlen(cad) + 1`).
* `strcpy(destino, origen)`: copia una cadena en otra.
* `strncpy(destino, origen, n)`: copia como máximo `n` caracteres (poner `destino[n-1] = '\0'`).
* `strcat(destino, origen)`: concatena `origen` al final de `destino`.
* `strcmp(cad1, cad2) == 0`: devuelve `0` si son iguales, `< 0` si `cad1 < cad2`, `> 0` si `cad1 > cad2`.
* `memset(buffer, 0, sizeof(buffer))`: limpia un buffer o struct dejándolo a `0` / `\0`.
* `strtok(cadena, ",")`: divide una cadena por delimitadores (CSV).
* `toupper(c)` / `tolower(c)`: convierte un `char` a mayúscula / minúscula.
* `isdigit(c)` / `isalpha(c)`: comprueba si un `char` es dígito o letra.

### Conversiones de Tipos
```c
int n = atoi("123");          // Cadena a int
long l = atol("123456");      // Cadena a long
double d = atof("3.14");      // Cadena a double

char texto[50];
sprintf(texto, "%d", n);      // Int a cadena
sprintf(texto, "PID:%d - Val:%.2f", getpid(), d); // Formateo completo en string
```

### Aleatorios, Fechas y DNI
```c
// Aleatorios (si hay varios hijos, usar time(NULL) ^ getpid() para que no generen lo mismo)
srand((unsigned) (time(NULL) ^ getpid()));
int n1 = rand() % 11;              // 0 a 10
int n2 = (rand() % 50) + 1;        // 1 a 50
int rango = min + rand() % (max - min + 1); // Entre min y max incluidos

// Fecha y hora estándar (incluye '\n' al final)
time_t hora;
time(&hora);
char *fecha = ctime(&hora);

// Fecha y hora formateada sin '\n' (dd/mm/yyyy hh:mm:ss)
time_t t = time(NULL);
struct tm *tm_info = localtime(&t);
char buf[30];
strftime(buf, sizeof(buf), "%d/%m/%Y %H:%M:%S", tm_info);

// Letra DNI
char letras[] = "TRWAGMYFPDXBNJZSQVHLCKE";
char letra_nif = letras[dni % 23];
```

---

## 3. Manejo de Ficheros (`fopen`, `fprintf`, `fscanf`, `fgets`, `fread`, `fwrite`)

### Modos de apertura en `fopen`
* `"w"` (*write*): crea el fichero si no existe o **borra todo su contenido** si ya existía.
* `"a"` (*append*): crea el fichero si no existe o **añade los datos al final** conservando lo anterior.
* `"r"` (*read*): abre el fichero para lectura (devuelve `NULL` si el fichero no existe).
* `"r+"` / `"w+"` / `"a+"`: lectura y escritura.
* Añadir `"b"` (`"rb"`, `"wb"`, `"ab"`) para ficheros binarios / structs.

### Escribir en un fichero de texto
```c
FILE *f = fopen("incidencias.txt", "a");
if (f == NULL) {
    perror("Error al abrir el archivo");
    return 1;
}

time_t t = time(NULL);
struct tm *tm_info = localtime(&t);
char fecha[30];
strftime(fecha, sizeof(fecha), "%d/%m/%Y %H:%M:%S", tm_info);

int numero = -5;
fprintf(f, "Incidencia: %d - Fecha: %s\n", numero, fecha);
fflush(f); // Fuerza el volcado inmediato a disco (imprescindible en bucles o manejadores de señal)
fclose(f);
```

### Leer líneas de un fichero de texto
```c
FILE *f = fopen("incidencias.txt", "r");
if (f == NULL) {
    perror("Error al abrir el archivo");
    return 1;
}

char linea[256];
while (fgets(linea, sizeof(linea), f) != NULL) {
    linea[strcspn(linea, "\n")] = '\0'; // Quitar salto de línea si hace falta
    printf("Leído: %s\n", linea);
}

fclose(f);
```

### Leer datos formateados de un fichero (`fscanf`)
```c
FILE *f = fopen("datos.txt", "r");
int id;
char nombre[50];
while (fscanf(f, "%d %s", &id, nombre) == 2) {
    printf("ID: %d | Nombre: %s\n", id, nombre);
}
fclose(f);
```

---

## 4. Creación, Control y Jerarquía de Procesos (`fork`, `wait`, `waitpid`, `exec`)

### Funciones clave
* `getpid()`: PID del proceso actual.
* `getppid()`: PID del proceso padre.
* `wait(NULL)`: bloquea al padre hasta que termine **cualquier** hijo directo.
* `wait(&status)`: guarda el estado de salida del hijo.
* `waitpid(pid_hijo, &status, 0)`: espera a un hijo **concreto** (`-1` espera a cualquiera, `WNOHANG` no bloquea).
* Las variables y descriptores se **duplican** tras `fork()`, no se comparten.

### Comprobar cómo terminó un hijo (`status`)
```c
int status;
pid_t pid_terminado = wait(&status);

if (WIFEXITED(status)) {
    printf("Hijo %d terminó normal con código: %d\n", pid_terminado, WEXITSTATUS(status));
} else if (WIFSIGNALED(status)) {
    printf("Hijo %d murió por la señal: %d\n", pid_terminado, WTERMSIG(status));
}
```

### Plantilla: 1 Padre con $N$ Hijos en paralelo (Abanico)
```c
int N = 3;
pid_t pids[3];

for (int i = 0; i < N; i++) {
    pids[i] = fork();
    if (pids[i] < 0) {
        perror("Error en fork");
        return 1;
    } else if (pids[i] == 0) {
        // CÓDIGO EXCLUSIVO DEL HIJO i
        printf("Soy el hijo %d (PID: %d, Padre: %d)\n", i + 1, getpid(), getppid());
        sleep(1);
        return 0; // OBLIGATORIO terminar el hijo aquí para que no siga el bucle for del padre
    }
}

// CÓDIGO EXCLUSIVO DEL PADRE (espera a los N hijos)
for (int i = 0; i < N; i++) {
    wait(NULL);
}
printf("Todos los hijos han terminado.\n");
```

### Plantilla: Cadena de Procesos (Padre -> Hijo -> Nieto)
```c
pid_t pid_hijo = fork();

if (pid_hijo == 0) {
    // Estamos en el HIJO
    pid_t pid_nieto = fork();
    if (pid_nieto == 0) {
        // Estamos en el NIETO
        printf("Nieto PID=%d, Padre(Hijo)=%d\n", getpid(), getppid());
        return 0;
    } else {
        // Seguimos en el HIJO
        printf("Hijo PID=%d, Padre=%d\n", getpid(), getppid());
        wait(NULL); // El hijo espera al nieto
        return 0;
    }
} else {
    // Estamos en el PADRE
    printf("Padre PID=%d\n", getpid());
    wait(NULL); // El padre espera al hijo
}
```

### Ejecutar programas externos (`system` y familia `exec`)
```c
// system: crea un subproceso, ejecuta el comando y vuelve
system("ls -l");

// exec: REEMPLAZA el proceso actual (si funciona, nunca vuelve a la línea siguiente)
execl("/bin/ls", "ls", "-l", NULL);       // Ruta exacta + argumentos sueltos terminados en NULL
execlp("ls", "ls", "-l", NULL);           // Busca en el PATH + argumentos sueltos terminados en NULL

char *args[] = {"ls", "-l", NULL};
execvp("ls", args);                       // Busca en el PATH + array de argumentos terminado en NULL
perror("Error en exec");                  // Solo se ejecuta si exec falla
```

---

## 5. Pipes Anónimos (`pipe`) y Named Pipes (`mkfifo`)

### Reglas de oro de los Pipes Anónimos
1. `fd[0]` = **lectura** (`read`) | `fd[1]` = **escritura** (`write`).
2. Llamar a `pipe(fd)` **SIEMPRE ANTES** del `fork()`.
3. Si hay comunicación bidireccional, usar **dos pipes** (`fd_ida[2]` y `fd_vuelta[2]`).
4. Cerrar en cada proceso el extremo que no utilice al empezar, y cerrar el extremo usado al terminar.
5. `read()` en un bucle `while (read(fd[0], &dato, sizeof(dato)) > 0)` **se bloquea esperando** mientras haya algún descriptor `fd[1]` abierto, y devuelve `0` (EOF) en cuanto todos los escritores cierran `fd[1]`.

### Plantilla: Comunicación Bidireccional (Padre <-> Hijo con 2 Pipes)
```c
int fd_padre_hijo[2]; // Padre escribe [1], Hijo lee [0]
int fd_hijo_padre[2]; // Hijo escribe [1], Padre lee [0]

pipe(fd_padre_hijo);
pipe(fd_hijo_padre);

if (fork() == 0) {
    // HIJO
    close(fd_padre_hijo[1]); // No escribe en pipe de ida
    close(fd_hijo_padre[0]); // No lee en pipe de vuelta

    int num;
    while (read(fd_padre_hijo[0], &num, sizeof(int)) > 0) {
        int resultado = num * 2;
        write(fd_hijo_padre[1], &resultado, sizeof(int));
    }

    close(fd_padre_hijo[0]);
    close(fd_hijo_padre[1]);
    return 0;
} else {
    // PADRE
    close(fd_padre_hijo[0]); // No lee en pipe de ida
    close(fd_hijo_padre[1]); // No escribe en pipe de vuelta

    int n, resp;
    while (1) {
        printf("Introduce número (0 para salir): ");
        scanf("%d", &n);
        if (n == 0) break;

        write(fd_padre_hijo[1], &n, sizeof(int));
        read(fd_hijo_padre[0], &resp, sizeof(int));
        printf("El hijo respondió: %d\n", resp);
    }

    close(fd_padre_hijo[1]); // Envía EOF al hijo para que salga de su while
    close(fd_hijo_padre[0]);
    wait(NULL);
}
```

### Envío de `struct` y Cadenas por Pipe
```c
// Enviar Struct completo
typedef struct {
    int id;
    char texto[50];
} Mensaje;

Mensaje m = {1, "Hola"};
write(fd[1], &m, sizeof(Mensaje));
read(fd[0], &m, sizeof(Mensaje));

// Enviar Cadena dinámica (siempre longitud + 1 para incluir '\0')
char msg[] = "Mensaje";
int len = strlen(msg) + 1;
write(fd[1], &len, sizeof(int));
write(fd[1], msg, len);

// Leer Cadena dinámica
int len_rec;
char buffer[100];
read(fd[0], &len_rec, sizeof(int));
read(fd[0], buffer, len_rec);
```

### Redirección de Entrada/Salida Estándar con `dup2` (Simular `ls | wc -l`)
```c
int fd[2];
pipe(fd);

if (fork() == 0) {
    close(fd[0]);
    dup2(fd[1], STDOUT_FILENO); // Todo lo que imprima por pantalla va al pipe
    close(fd[1]);
    execlp("ls", "ls", NULL);
} else {
    close(fd[1]);
    dup2(fd[0], STDIN_FILENO);  // Todo lo que lea de teclado viene del pipe
    close(fd[0]);
    execlp("wc", "wc", "-l", NULL);
}
```

### Named Pipes / FIFOs (`mkfifo` – Procesos sin parentesco)
```c
// PROGRAMA 1: ESCRITOR
mkfifo("MI_FIFO", 0666);
int fd = open("MI_FIFO", O_WRONLY); // Se bloquea hasta que alguien abra en O_RDONLY
int num = 10;
write(fd, &num, sizeof(int));
close(fd);

// PROGRAMA 2: LECTOR
mkfifo("MI_FIFO", 0666);
int fd = open("MI_FIFO", O_RDONLY); // Se bloquea hasta que alguien abra en O_WRONLY
int recibido;
while (read(fd, &recibido, sizeof(int)) > 0) {
    printf("Recibido por FIFO: %d\n", recibido);
}
close(fd);
unlink("MI_FIFO"); // Borra el archivo FIFO del sistema al finalizar
```

---

## 6. Señales (`signal`, `sigaction`, `kill`, `alarm`, `pause`)

| Señal | N.º | Descripción |
| :--- | :--- | :--- |
| `SIGINT` | 2 | Interrupción desde teclado (`Ctrl + C`) |
| `SIGQUIT` | 3 | Salida desde teclado (`Ctrl + \`) |
| `SIGKILL` | 9 | Terminación forzosa (NO se puede capturar ni ignorar) |
| `SIGUSR1` / `SIGUSR2` | 10 / 12 | Señales libres definidas por el programador |
| `SIGPIPE` | 13 | Escritura en un pipe que no tiene lectores abiertos |
| `SIGALRM` | 14 | Temporizador vencido (`alarm()`) |
| `SIGTERM` | 15 | Terminación ordenada (señal por defecto de `kill`) |
| `SIGCHLD` | 17 | Enviada al padre cuando un hijo termina o se detiene |
| `SIGSTOP` / `SIGCONT` | 19 / 18 | Pausar / reanudar un proceso |

### Plantilla: Comunicación Padre-Hijo con Señales + Pipes (Variables Globales)
```c
int fd[2];          // GLOBAL si se usa dentro del manejador
pid_t pid_hijo;     // GLOBAL si se usa dentro del manejador
volatile sig_atomic_t bandera = 0; // Tipo seguro para flags modificados en señales

void manejador_hijo(int sig) {
    int dato;
    if (read(fd[0], &dato, sizeof(int)) > 0) {
        printf("Hijo recibió señal %d y leyó: %d\n", sig, dato);
    }
}

void manejador_alarma(int sig) {
    printf("¡Tiempo agotado!\n");
    bandera = 1;
}

int main() {
    pipe(fd);
    signal(SIGUSR1, manejador_hijo); // Registrar ANTES del fork()
    signal(SIGALRM, manejador_alarma);

    pid_hijo = fork();
    if (pid_hijo == 0) {
        close(fd[1]);
        while (1) {
            pause(); // Duerme sin gastar CPU hasta recibir señal
        }
    } else {
        close(fd[0]);
        int x = 99;
        write(fd[1], &x, sizeof(int));
        kill(pid_hijo, SIGUSR1); // Avisar al hijo
        sleep(1);
        kill(pid_hijo, SIGTERM); // Terminar hijo ordenado
        close(fd[1]);
        wait(NULL);
    }
    return 0;
}
```

### Alternativa moderna con `sigaction` (por si lo piden explícitamente)
```c
struct sigaction sa;
memset(&sa, 0, sizeof(sa));
sa.sa_handler = manejador_hijo;
sigemptyset(&sa.sa_mask);
sa.sa_flags = SA_RESTART; // Evita que read/scanf fallen con EINTR al llegar una señal
sigaction(SIGUSR1, &sa, NULL);
```

---

# PARTE II: UT2 – Programación Multihilo en Java

## 1. Conceptos Clave, Métodos de `Thread` y Ciclo de Vida

* **Memoria:** Los hilos de un mismo proceso **comparten** el código, las variables estáticas y los objetos del *Heap* (memoria dinámica), pero cada hilo tiene su propia **pila de ejecución** (variables locales) y sus propios **registros**.
* **Estados de un hilo (`Thread.State`):**
  1. `NEW`: creado con `new Thread(...)`, aún no se ha llamado a `.start()`.
  2. `RUNNABLE`: tras `.start()`, ejecutándose o listo en la cola de CPU esperando turno.
  3. `BLOCKED`: esperando para entrar en un bloque o método `synchronized` ocupado por otro hilo.
  4. `WAITING`: dormido indefinidamente esperando notificación (`wait()`, `join()`).
  5. `TIMED_WAITING`: dormido durante un tiempo límite (`Thread.sleep(ms)`, `wait(ms)`, `join(ms)`).
  6. `TERMINATED`: ha finalizado su método `run()` o lanzó una excepción no capturada.

### Métodos esenciales de la clase `Thread`
* `hilo.start()`: arranca el hilo en paralelo llamando internamente a `run()`. (**Nunca llamar a `hilo.run()` directamente**).
* `hilo.join()` / `hilo.join(ms)`: bloquea el hilo actual hasta que `hilo` termine.
* `Thread.sleep(ms)`: duerme el hilo actual `ms` milisegundos (no suelta cerrojos `synchronized`).
* `Thread.currentThread()`: devuelve la referencia al hilo que se está ejecutando en ese instante.
* `hilo.getName()` / `hilo.setName("Nombre")`: obtiene o cambia el nombre del hilo.
* `hilo.getId()` / `hilo.threadId()`: devuelve el identificador numérico único del hilo.
* `hilo.isAlive()`: devuelve `true` si el hilo está vivo (`RUNNABLE`, `BLOCKED` o `WAITING`).
* `hilo.setPriority(p)`: asigna prioridad de `1` (`Thread.MIN_PRIORITY`) a `10` (`Thread.MAX_PRIORITY`), por defecto `5` (`Thread.NORM_PRIORITY`).
* `hilo.setDaemon(true)`: marca el hilo como demonio (se muere automáticamente cuando terminan todos los hilos normales). Debe llamarse **antes** de `.start()`.
* `Thread.yield()`: sugiere al planificador ceder la CPU a otros hilos de igual prioridad.
* `hilo.interrupt()` / `Thread.interrupted()` / `hilo.isInterrupted()`: solicita interrupción de un hilo (hace saltar `InterruptedException` si está en `sleep`, `wait` o `join`).

---

## 2. Creación y Ejecución de Hilos (3 Formas)

### Forma A: Heredando de `Thread`
```java
public class MiHilo extends Thread {
    private String nombre;

    public MiHilo(String nombre) {
        super(nombre); // Opcional: asigna nombre interno al Thread
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(nombre + " - iteración " + i);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                System.out.println(nombre + " interrumpido.");
                return;
            }
        }
    }
}

// Arranque en main:
MiHilo h1 = new MiHilo("Hilo-1");
h1.start();
```

### Forma B: Implementando `Runnable` (Recomendada si heredas de otra clase)
```java
public class MiTarea implements Runnable {
    @Override
    public void run() {
        System.out.println("Ejecutando en: " + Thread.currentThread().getName());
    }
}

// Arranque en main:
Thread t1 = new Thread(new MiTarea(), "Trabajador-1");
t1.start();
```

### Forma C: Expresión Lambda (Java 8+)
```java
Thread t = new Thread(() -> {
    System.out.println("Hilo rápido: " + Thread.currentThread().getName());
}, "Hilo-Lambda");
t.start();
```

---

## 3. Lanzamiento Masivo y Espera (`start` + `join` en Arrays)

**Regla crítica:** Usar siempre **dos bucles separados** (uno para `.start()` y otro para `.join()`). Si se ponen en el mismo bucle, los hilos se ejecutarán secuencialmente uno tras otro en vez de en paralelo.

```java
public class LanzadorMultiple {
    public static void main(String[] args) {
        int numHilos = 10;
        Thread[] hilos = new Thread[numHilos];

        // 1. Crear y arrancar todos en paralelo
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = new MiHilo("Hilo-" + (i + 1));
            hilos[i].start();
        }

        // 2. Esperar a que todos finalicen
        for (int i = 0; i < hilos.length; i++) {
            try {
                hilos[i].join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Todos los hilos han finalizado.");
    }
}
```

---

## 4. Exclusión Mutua y Condiciones de Carrera (`synchronized`)

Cuando varios hilos modifican una variable o estructura compartida a la vez, se produce una **condición de carrera** (*race condition*). La sección crítica debe protegerse con `synchronized`.

### Opción A: Métodos `synchronized` (Bloquea sobre `this`)
```java
class CuentaBancaria {
    private int saldo;

    public CuentaBancaria(int saldoInicial) {
        this.saldo = saldoInicial;
    }

    public synchronized void ingresar(String cliente, int cantidad) {
        saldo += cantidad;
        System.out.println("[+] " + cliente + " ingresa " + cantidad + "€ | Saldo: " + saldo + "€");
    }

    public synchronized void retirar(String cliente, int cantidad) {
        if (saldo >= cantidad) {
            saldo -= cantidad;
            System.out.println("[-] " + cliente + " retira " + cantidad + "€ | Saldo: " + saldo + "€");
        } else {
            System.out.println("[X] " + cliente + " sin saldo para retirar " + cantidad + "€ (Saldo: " + saldo + "€)");
        }
    }

    public synchronized int getSaldo() {
        return saldo;
    }
}
```

### Opción B: Bloque `synchronized` sobre un objeto cerrojo
```java
class ContadorSeguro {
    private int cuenta = 0;
    private final Object cerrojo = new Object();

    public void incrementar() {
        // Código fuera de sección crítica (ejecutable en paralelo)
        synchronized (cerrojo) {
            // Sección crítica (solo 1 hilo a la vez)
            cuenta++;
        }
    }
}
```

---

## 5. Coordinación entre Hilos (`wait`, `notify`, `notifyAll`)

### Las 4 Reglas Obligatorias
1. `wait()`, `notify()` y `notifyAll()` **SOLO** se pueden invocar dentro de un método o bloque **`synchronized`** (de lo contrario lanza `IllegalMonitorStateException`).
2. La condición de espera debe ir **SIEMPRE en un bucle `while`**, nunca en un `if` (evita despertares espurios y que otro hilo se adelante al despertar).
3. Al llamar a `wait()`, el hilo se duerme y **libera automáticamente el cerrojo** para que otros hilos puedan entrar a modificar el estado.
4. Usar preferentemente **`notifyAll()`** frente a `notify()` para despertar a todos los hilos en espera y evitar interbloqueos (*deadlocks*).

---

## 6. Plantillas Maestras de Examen (UT2)

### Plantilla 1: Control de Aforo / Capacidad General (`int` contador)
*Válida para: gimnasio, parking sin plazas numeradas, puente de un carril, sala de espera.*

```java
class SalaAforo {
    private int dentro = 0;
    private final int AFORO_MAX = 5;

    public synchronized void entrar(String nombre) {
        while (dentro >= AFORO_MAX) {
            try {
                System.out.println(nombre + " espera en la puerta (Aforo completo)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        dentro++;
        System.out.println("--> " + nombre + " ENTRA. Ocupación: " + dentro + "/" + AFORO_MAX);
    }

    public synchronized void salir(String nombre) {
        dentro--;
        System.out.println("<-- " + nombre + " SALE. Ocupación: " + dentro + "/" + AFORO_MAX);
        notifyAll();
    }
}
```

---

### Plantilla 2: Gestión de Puestos / Cajas / Líneas Numeradas (`boolean[]`)
*Válida para: supermercado con N cajas, estación ITV con N líneas, parking con plazas numeradas.*

```java
class GestorPuestos {
    // true = puesto libre, false = puesto ocupado
    private boolean[] puestosLibres = {true, true, true};
    private int totalAtendidos = 0;

    private int buscarPuestoLibre() {
        for (int i = 0; i < puestosLibres.length; i++) {
            if (puestosLibres[i]) {
                return i;
            }
        }
        return -1;
    }

    public synchronized int ocuparPuesto(String usuario) {
        int puesto = buscarPuestoLibre();
        while (puesto == -1) {
            try {
                System.out.println(usuario + " esperando puesto libre...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            puesto = buscarPuestoLibre(); // OBLIGATORIO volver a buscar al despertar
        }
        puestosLibres[puesto] = false;
        System.out.println("--> " + usuario + " ocupa el PUESTO " + (puesto + 1));
        return puesto;
    }

    public synchronized void liberarPuesto(String usuario, int numPuesto) {
        puestosLibres[numPuesto] = true;
        totalAtendidos++;
        System.out.println("<-- " + usuario + " libera PUESTO " + (numPuesto + 1) + " (Atendidos: " + totalAtendidos + ")");
        notifyAll();
    }

    public synchronized int getTotalAtendidos() {
        return totalAtendidos;
    }
}
```

---

### Plantilla 3: Productor – Consumidor con Stock (`int`)
*Válida para: panadería con cesta máxima, fábrica con almacén, buffer limitado de unidades.*

```java
class Almacen {
    private int stock = 0;
    private final int CAPACIDAD_MAX = 5;

    public synchronized void producir(String productor) {
        while (stock >= CAPACIDAD_MAX) {
            try {
                System.out.println(productor + " espera (Almacén lleno)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        stock++;
        System.out.println("[+] " + productor + " produce 1 | Stock: " + stock + "/" + CAPACIDAD_MAX);
        notifyAll();
    }

    public synchronized void consumir(String consumidor) {
        while (stock == 0) {
            try {
                System.out.println(consumidor + " espera (Almacén vacío)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        stock--;
        System.out.println("[-] " + consumidor + " consume 1 | Stock: " + stock + "/" + CAPACIDAD_MAX);
        notifyAll();
    }
}
```

---

### Plantilla 4: Productor – Consumidor con Buffer de Datos (`int[]`)
*Válida para: pasar números, IDs o datos concretos entre productores y consumidores.*

```java
class BufferCircular {
    private int[] buffer = new int[5];
    private int contador = 0;

    public synchronized void poner(int dato, String productor) {
        while (contador >= buffer.length) {
            try {
                System.out.println(productor + " espera (Buffer lleno)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        buffer[contador] = dato;
        contador++;
        System.out.println("[+] " + productor + " guarda: " + dato + " (" + contador + "/" + buffer.length + ")");
        notifyAll();
    }

    public synchronized int sacar(String consumidor) {
        while (contador == 0) {
            try {
                System.out.println(consumidor + " espera (Buffer vacío)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        contador--;
        int dato = buffer[contador];
        System.out.println("[-] " + consumidor + " extrae: " + dato + " (" + contador + "/" + buffer.length + ")");
        notifyAll();
        return dato;
    }
}
```

---

### Plantilla 5: Cuenta Bancaria con Espera de Saldo (`wait` + `notifyAll`)
*Válida para: cajero donde el hilo que retira espera a que alguien ingrese dinero si no hay saldo suficiente.*

```java
class CuentaConEspera {
    private int saldo;

    public CuentaConEspera(int saldoInicial) {
        this.saldo = saldoInicial;
    }

    public synchronized void ingresar(String nombre, int cantidad) {
        saldo += cantidad;
        System.out.println("[+] " + nombre + " ingresa " + cantidad + "€ | Saldo: " + saldo + "€");
        notifyAll();
    }

    public synchronized void retirar(String nombre, int cantidad) {
        while (saldo < cantidad) {
            try {
                System.out.println("[!] " + nombre + " espera saldo para sacar " + cantidad + "€ (Actual: " + saldo + "€)...");
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        saldo -= cantidad;
        System.out.println("[-] " + nombre + " retira " + cantidad + "€ | Saldo: " + saldo + "€");
    }
}
```

---

### Plantilla 6: Turnos Estrictos entre Hilos (Ping-Pong / TIC-TAC / 1-2-3)
*Válida para: ejercicios donde los hilos deben ejecutarse en un orden fijo alternado.*

```java
class ControlTurnos {
    private int turno = 1; // Empieza el hilo 1

    public synchronized void ejecutarTurno1() {
        while (turno != 1) {
            try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        System.out.println("TIC (Hilo 1)");
        turno = 2;
        notifyAll();
    }

    public synchronized void ejecutarTurno2() {
        while (turno != 2) {
            try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        System.out.println("TAC (Hilo 2)");
        turno = 1;
        notifyAll();
    }
}
```

---

### Plantilla 7: Lectores – Escritores (Varios lectores simultáneos, 1 escritor exclusivo)
*Válida para: base de datos, fichero o tablero donde muchos pueden leer a la vez si nadie escribe, pero escribir requiere exclusividad total.*

```java
class RecursoLecturaEscritura {
    private int lectoresActivos = 0;
    private boolean escribiendo = false;

    public synchronized void empezarLeer(String lector) {
        while (escribiendo) {
            try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        lectoresActivos++;
        System.out.println(lector + " leyendo (Lectores activos: " + lectoresActivos + ")");
    }

    public synchronized void terminarLeer(String lector) {
        lectoresActivos--;
        System.out.println(lector + " termina de leer (Lectores activos: " + lectoresActivos + ")");
        if (lectoresActivos == 0) {
            notifyAll(); // Avisa a los escritores en espera
        }
    }

    public synchronized void empezarEscribir(String escritor) {
        while (escribiendo || lectoresActivos > 0) {
            try { wait(); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        escribiendo = true;
        System.out.println(">>> " + escritor + " ESCRIBIENDO...");
    }

    public synchronized void terminarEscribir(String escritor) {
        escribiendo = false;
        System.out.println("<<< " + escritor + " termina de escribir.");
        notifyAll(); // Avisa a todos los lectores y escritores en espera
    }
}
```

---

### Snippets Rápidos de Java para el Examen
```java
// Aleatorio entero entre MIN y MAX (ambos incluidos)
int aleatorio = MIN + (int) (Math.random() * (MAX - MIN + 1));

// Aleatorio con clase Random entre MIN y MAX (ambos incluidos)
int aleatorio2 = new java.util.Random().nextInt(MAX - MIN + 1) + MIN;

// Medir tiempo de ejecución en milisegundos
long inicio = System.currentTimeMillis();
// ... código ...
long fin = System.currentTimeMillis();
System.out.println("Tiempo total: " + (fin - inicio) + " ms");
```

---

## 7. Comandos útiles en Terminal Linux

```bash
# C (Procesos)
gcc programa.c -o programa -Wall         # Compilar mostrando todos los avisos
gcc programa.c -o programa -Wall -Wextra # Compilar con avisos extra
./programa                               # Ejecutar
ps -ef | grep ./programa                 # Ver procesos activos y sus PIDs/PPIDs
pstree -p <PID>                          # Ver árbol de procesos hijos
ipcs                                     # Ver recursos IPC activos
kill -9 <PID>                            # Matar proceso bloqueado o huérfano
kill -SIGUSR1 <PID>                      # Enviar señal manual desde terminal
rm -f MI_FIFO                            # Eliminar FIFO huérfano si quedó creado

# Java (Hilos)
javac *.java                             # Compilar todas las clases del directorio
java NombreClasePrincipal                # Ejecutar clase que contiene el main
jps                                      # Ver procesos Java activos
```
