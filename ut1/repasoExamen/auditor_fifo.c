#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <time.h>

int main() {
    mkfifo("FIFO_AUDITORIA", 0666);
    int num = -1;
    int contador = 0;

    int fd = open("FIFO_AUDITORIA", O_RDONLY);
    FILE *f = fopen("incidencias.txt", "a");
    if (f == NULL) {
        perror("Error al abrir el archivo");
        return 1;
    }

    while (1) {
        read(fd, &num, sizeof(int));
        if (num == 0) {
            break;
        }
        contador++;
        time_t hora;
        time(&hora);
        char *fecha = ctime(&hora);
        fprintf(f, "Incidencia: %d - Fecha: %s", num, fecha);
        fflush(f);
    }

    fclose(f);
    close(fd);
    unlink("FIFO_AUDITORIA");
    printf("Total de incidencias registradas: %d\n", contador);

    return 0;
}
