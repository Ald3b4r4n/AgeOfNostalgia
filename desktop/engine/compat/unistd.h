// O pouco de <unistd.h> que o motor usa fora das plataformas POSIX: getpid,
// nas verificações (src/verify). O MSVC não tem este cabeçalho.
#pragma once
#include <process.h>
#define getpid _getpid
