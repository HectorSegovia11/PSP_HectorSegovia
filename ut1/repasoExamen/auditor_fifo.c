#include <stdio.h>      // printf, scanf, fgets, fopen, fprintf, fclose, fflush
#include <stdlib.h>     // atoi, rand, srand, system
#include <unistd.h>     // fork, pipe, read, write, close, sleep, alarm, pause, getpid, getppid, execl, unlink
#include <sys/types.h>  // pid_t, mode_t
#include <sys/wait.h>   // wait, waitpid
#include <sys/stat.h>   // mkfifo
#include <fcntl.h>      // open, O_RDONLY, O_WRONLY, O_RDWR
#include <signal.h>     // signal, kill, SIGUSR1, SIGUSR2, SIGINT, SIGTERM, SIGALRM, SIG_IGN, SIG_DFL
#include <string.h>     // strcpy, strlen, strcmp, memset, strcspn
#include <time.h> 

int main() {
mkfifo("FIFO_AUDITORIA", 0666);
int num;
int fd = open("MI_FIFO", O_RDONLY);
read(fd, &num, sizeof(int));
if (num = 0){
  close(fd);
  unlink("FIFO_AUDITORIA");
  FILE *f = fopen("incidencias.txt", "r");
    if (f == NULL) {
        perror("Error al abrir el archivo");
        return 1;
    }

    char linea[256];
    while (fgets(linea, sizeof(linea), f) != NULL) {
        printf("%s", linea);
    }

    fclose(f);
} else {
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
    fflush(f);
    fclose(f);
}

return 0;
}
