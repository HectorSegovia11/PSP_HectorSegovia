#include <stdio.h>
#include <unistd.h>
#include <signal.h>
#include <sys/types.h>
#include <sys/wait.h>

int fd[2];

void manejador_hijo(int sig) {
    int num, es_primo = 1;
    read(fd[0], &num, sizeof(int));

    if (num <= 1) es_primo = 0;
    for (int i = 2; i <= num / 2; i++) {
        if (num % i == 0) {
            es_primo = 0;
            break;
        }
    }

    if (es_primo) printf("Hijo (%d): %d es primo\n", getpid(), num);
    else printf("Hijo (%d): %d no es primo\n", getpid(), num);

    kill(getppid(), SIGUSR2);
}

void manejador_padre(int sig) {
}

int main() {
    pid_t pid;
    pipe(fd);

    pid = fork();
    if (pid == 0) {
        close(fd[1]);
        signal(SIGUSR1, manejador_hijo);
        while (1) {
            pause();
        }
    } else {
        int num;
        close(fd[0]);
        signal(SIGUSR2, manejador_padre);
        sleep(1);

        for (int i = 0; i < 5; i++) {
            printf("Introduce numero %d: ", i + 1);
            scanf("%d", &num);
            write(fd[1], &num, sizeof(int));
            kill(pid, SIGUSR1);
            pause();
        }

        close(fd[1]);
        kill(pid, SIGTERM);
        wait(NULL);
    }

    return 0;
}
