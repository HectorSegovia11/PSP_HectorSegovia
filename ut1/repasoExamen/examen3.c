#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <signal.h>
#include <time.h>

int contador = 0;
int max_seg = 0;
int activo = 1;
FILE *f;

void manejador_alarma(int sig) {
    time_t hora;
    time(&hora);
    contador++;
    fprintf(f, "Segundo %d - %s", contador, ctime(&hora));
    fflush(f);

    if (contador >= max_seg) {
        fprintf(f, "COMPLETADO\n");
        activo = 0;
    } else {
        alarm(1);
    }
}

void manejador_int(int sig) {
    printf("\nInterrumpido por el usuario en el segundo %d\n", contador);
    fprintf(f, "ABORTADO\n");
    activo = 0;
}

int main() {
    printf("Segundos maximos: ");
    scanf("%d", &max_seg);

    f = fopen("registro.txt", "w");
    signal(SIGALRM, manejador_alarma);
    signal(SIGINT, manejador_int);

    alarm(1);
    while (activo) {
        pause();
    }

    fclose(f);
    return 0;
}
