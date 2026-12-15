#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/wait.h>

int main() {

    pid_t p2, p3;



    p2 = fork();

    if (p2 == 0) {
        
    }

    p3 = fork();

    if (p3 == 0) {
       
    }

    return 0;
}
