#include <stdio.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>

int main() {
    int pipe1[2], pipe2[2], pipe3[2];
    pid_t pid2, pid3;

    pipe(pipe1);
    pipe(pipe2);
    pipe(pipe3);

    pid2 = fork();
    if (pid2 == 0) {
        pid3 = fork();
        if (pid3 == 0) {
            int n;
            close(pipe1[0]); close(pipe1[1]);
            close(pipe2[1]);
            close(pipe3[0]);

            read(pipe2[0], &n, sizeof(int));
            close(pipe2[0]);

            n += 10;
            write(pipe3[1], &n, sizeof(int));
            close(pipe3[1]);
        } else {
            int n;
            close(pipe1[1]);
            close(pipe2[0]);
            close(pipe3[0]); close(pipe3[1]);

            read(pipe1[0], &n, sizeof(int));
            close(pipe1[0]);

            n = n * n;
            write(pipe2[1], &n, sizeof(int));
            close(pipe2[1]);

            wait(NULL);
        }
    } else {
        int num, res;
        close(pipe1[0]);
        close(pipe2[0]); close(pipe2[1]);
        close(pipe3[1]);

        printf("Introduce numero: ");
        scanf("%d", &num);

        write(pipe1[1], &num, sizeof(int));
        close(pipe1[1]);

        read(pipe3[0], &res, sizeof(int));
        close(pipe3[0]);

        printf("Resultado final: %d\n", res);
        wait(NULL);
    }

    return 0;
}
