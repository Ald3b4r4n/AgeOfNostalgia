/* Divisão de inteiros de 128 bits para o clang-cl.
 *
 * O motor faz contas de ponto fixo em __int128 (core/FixedPoint.h). O Clang
 * transforma as divisões em chamadas a __divti3 e companhia, que vêm do
 * compiler-rt; no Windows com as bibliotecas do MSVC elas não existem. Aqui
 * estão as quatro, com o resultado exato da divisão do C (trunca em direção ao
 * zero, o resto com o sinal do dividendo): as partidas são deterministas e
 * precisam dar o mesmo resultado em todas as plataformas. */
#include <stdint.h>

typedef unsigned __int128 tu;
typedef __int128 ti;

static tu udivmod(tu n, tu d, tu *rem) {
    if (d == 0) __builtin_trap();
    /* O caso comum: os dois cabem em 64 bits. */
    if ((n >> 64) == 0 && (d >> 64) == 0) {
        const uint64_t a = (uint64_t)n, b = (uint64_t)d;
        if (rem) *rem = a % b;
        return a / b;
    }
    if (n < d) {
        if (rem) *rem = n;
        return 0;
    }
    /* Divisão longa, bit a bit, a partir do bit mais alto do quociente. */
    const int nhz = (n >> 64) ? __builtin_clzll((uint64_t)(n >> 64)) : 64 + __builtin_clzll((uint64_t)n);
    const int dhz = (d >> 64) ? __builtin_clzll((uint64_t)(d >> 64)) : 64 + __builtin_clzll((uint64_t)d);
    int shift = dhz - nhz;
    tu q = 0, r = n, s = d << shift;
    for (; shift >= 0; --shift, s >>= 1) {
        q <<= 1;
        if (r >= s) {
            r -= s;
            q |= 1;
        }
    }
    if (rem) *rem = r;
    return q;
}

tu __udivti3(tu a, tu b) { return udivmod(a, b, 0); }

tu __umodti3(tu a, tu b) {
    tu r;
    udivmod(a, b, &r);
    return r;
}

ti __divti3(ti a, ti b) {
    const int neg = (a < 0) != (b < 0);
    const tu q = udivmod(a < 0 ? -(tu)a : (tu)a, b < 0 ? -(tu)b : (tu)b, 0);
    return neg ? -(ti)q : (ti)q;
}

ti __modti3(ti a, ti b) {
    tu r;
    udivmod(a < 0 ? -(tu)a : (tu)a, b < 0 ? -(tu)b : (tu)b, &r);
    return a < 0 ? -(ti)r : (ti)r;
}
