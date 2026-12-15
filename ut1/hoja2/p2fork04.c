#include <stdio.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>

int main() {
    pid_t pid2, pid3, pid4, pid5;
    int acumulado = getpid();

    printf("P1 PID: %d | Acumulado: %d\n", getpid(), acumulado);

    pid2 = fork();
    if (pid2 == 0) {
        if (getpid() % 2 == 0) acumulado += 10;
        else acumulado -= 100;
        printf("P2 PID: %d | PPID: %d | Acumulado: %d\n", getpid(), getppid(), acumulado);

        pid5 = fork();
        if (pid5 == 0) {
            if (getpid() % 2 == 0) acumulado += 10;
            else acumulado -= 100;
            printf("P5 PID: %d | PPID: %d | Acumulado: %d\n", getpid(), getppid(), acumulado);
        } else {
            wait(NULL);
        }
    } else {
        pid3 = fork();
        if (pid3 == 0) {
            if (getpid() % 2 == 0) acumulado += 10;
            else acumulado -= 100;
            printf("P3 PID: %d | PPID: %d | Acumulado: %d\n", getpid(), getppid(), acumulado);

            pid4 = fork();
            if (pid4 == 0) {
                if (getpid() % 2 == 0) acumulado += 10;
                else acumulado -= 100;
                printf("P4 PID: %d | PPID: %d | Acumulado: %d\n", getpid(), getppid(), acumulado);
            } else {
                wait(NULL);
            }
        } else {
            wait(NULL);
            wait(NULL);
        }
    }

    return 0;
}
