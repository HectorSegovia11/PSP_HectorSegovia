#include <stdio.h>
#include <unistd.h>
#include <fcntl.h>
#include <sys/stat.h>
#include <sys/types.h>

int main() {
    int fd, num, fact = 1;

    fd = open("PIPE02", O_RDONLY);
    read(fd, &num, sizeof(int));
    close(fd);

    for (int i = 1; i <= num; i++) {
        fact *= i;
    }

    fd = open("PIPE02", O_WRONLY);
    write(fd, &fact, sizeof(int));
    close(fd);

    return 0;
}
