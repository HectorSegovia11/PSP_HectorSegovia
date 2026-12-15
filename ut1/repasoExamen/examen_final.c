#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <signal.h>

int pipe1[2], pipe2[2], pipe3[2], pipe4[2], pipe5[2];
pid_t p2, p3, p4;

void factorial(int sig) {
    int num;
    int temporal = 1;
    read(pipe1[0], &num, sizeof(int));
    if (num > 10) {
        num = 10;
    }
    for (int i = num; i > 0; i--) {
        temporal *= i;
    }
    write(pipe2[1], &temporal, sizeof(int));
}

void suma(int sig) {
    int num;
    read(pipe3[0], &num, sizeof(int));
    num += 100;
    write(pipe4[1], &num, sizeof(int));
    kill(p4, SIGUSR1);
}

void multiplo(int sig) {
    int num;
    int resultado;
    read(pipe4[0], &num, sizeof(int));
    if (num % 5 == 0) {
        resultado = 1;
    } else {
        resultado = 0;
    }
    write(pipe5[1], &resultado, sizeof(int));
}

int main() {
    pipe(pipe1);
    pipe(pipe2);
    pipe(pipe3);
    pipe(pipe4);
    pipe(pipe5);

    int num = -1;
    int resultado;
    mkfifo("FIFO_AUDITORIA", 0666);

    signal(SIGUSR1, factorial);
    signal(SIGUSR2, suma);

    printf("Soy P1 mi PID es %d y el de mi padre es %d\n", getpid(), getppid());
    p2 = fork();

    if (p2 == 0) {
        printf("Soy P2 mi PID es %d y el de mi padre es %d\n", getpid(), getppid());
        close(pipe1[1]);
        close(pipe2[0]);
        close(pipe3[1]); close(pipe3[0]);
        close(pipe4[0]); close(pipe4[1]);
        close(pipe5[1]); close(pipe5[0]);
        while (1) {
            pause();
        }
    } else {
        p3 = fork();
        if (p3 == 0) {
            signal(SIGUSR1, multiplo);
            p4 = fork();
            if (p4 == 0) {
                printf("Soy P4 mi PID es %d y el de mi padre es %d\n", getpid(), getppid());
                close(pipe1[1]); close(pipe1[0]);
                close(pipe2[1]); close(pipe2[0]);
                close(pipe3[1]); close(pipe3[0]);
                close(pipe4[1]);
                close(pipe5[0]);
                while (1) {
                    pause();
                }
            } else {
                printf("Soy P3 mi PID es %d y el de mi padre es %d\n", getpid(), getppid());
                close(pipe1[1]); close(pipe1[0]);
                close(pipe2[1]); close(pipe2[0]);
                close(pipe3[1]);
                close(pipe4[0]);
                close(pipe5[1]); close(pipe5[0]);
                while (1) {
                    pause();
                }
            }
        } else {
            signal(SIGINT, SIG_IGN);
            close(pipe1[0]);
            close(pipe2[1]);
            close(pipe3[0]);
            close(pipe4[0]); close(pipe4[1]);
            close(pipe5[1]);

            int fd = open("FIFO_AUDITORIA", O_WRONLY);

            while (num != 0) {
                printf("Introduce numero (0 para salir): ");
                scanf("%d", &num);

                if (num > 0) {
                    if (num % 2 == 0) {
                        write(pipe1[1], &num, sizeof(int));
                        kill(p2, SIGUSR1);
                        read(pipe2[0], &resultado, sizeof(int));
                        printf("El factorial de %d es %d\n", num, resultado);
                    } else {
                        write(pipe3[1], &num, sizeof(int));
                        kill(p3, SIGUSR2);
                        read(pipe5[0], &resultado, sizeof(int));
                        if (resultado == 1) {
                            printf("Es multiplo de 5\n");
                        } else {
                            printf("No es multiplo de 5\n");
                        }
                    }
                } else if (num < 0) {
                    write(fd, &num, sizeof(int));
                }
            }

            write(fd, &num, sizeof(int));
            close(fd);

            close(pipe1[1]);
            close(pipe2[0]);
            close(pipe3[1]);
            close(pipe5[0]);

            kill(p2, SIGTERM);
            kill(p3, SIGTERM);
            wait(NULL);
            wait(NULL);
        }
    }

    return 0;
}
