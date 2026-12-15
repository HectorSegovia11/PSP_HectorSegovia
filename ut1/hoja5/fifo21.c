#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <time.h>

int main() {
    int fd, num, resultado;
    srand((unsigned) time(NULL));

    mkfifo("PIPE02", 0666);

    fd = open("PIPE02", O_WRONLY);
    num = rand() % 11;
    write(fd, &num, sizeof(int));
    close(fd);

    fd = open("PIPE02", O_RDONLY);
    read(fd, &resultado, sizeof(int));
    printf("Factorial de %d = %d\n", num, resultado);
    close(fd);

    unlink("PIPE02");

    return 0;
}
