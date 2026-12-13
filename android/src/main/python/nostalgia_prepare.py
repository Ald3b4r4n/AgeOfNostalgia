"""Prepara os dados do jogo no próprio celular (Age of Nostalgia).

Executa o prepare_data.py do OpenAoK, sem alterá-lo, dentro do Python embutido.
No desktop ele chama três programas externos; aqui eles são trocados por funções
da libnostalgia_prep.so (via ctypes) e pelo próprio interpretador:

  cabextract  -> nostalgia_extract_cab (libmspack)
  dump_dat    -> nostalgia_dump_dat (genieutils)
  python X.py -> runpy, no mesmo processo

Uso: nostalgia_prepare.py LIB LOG [--force]
  LIB  caminho da libnostalgia_prep.so
  LOG  arquivo onde cada linha de progresso é gravada (o app acompanha por ele)
"""
import contextlib
import ctypes
import io
import os
import runpy
import shutil
import subprocess
import sys
import tempfile
import traceback

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

LIB_PATH, LOG_PATH = sys.argv[1], sys.argv[2]
EXTRA = sys.argv[3:]
lib = ctypes.CDLL(LIB_PATH)
lib.nostalgia_extract_cab.argtypes = [ctypes.c_char_p, ctypes.c_char_p]
lib.nostalgia_dump_dat.argtypes = [ctypes.c_char_p, ctypes.c_char_p]

log = open(LOG_PATH, 'a', encoding='utf-8', buffering=1)


class Tee(io.TextIOBase):
    def write(self, s):
        log.write(s)
        return len(s)

    def flush(self):
        log.flush()


sys.stdout = Tee()
sys.stderr = Tee()

_real_run = subprocess.run
_real_which = shutil.which


def _which(cmd, *args, **kwargs):
    if cmd == 'cabextract':
        return 'cabextract'
    if cmd in ('extrac32', 'expand', 'tar'):
        return None
    return _real_which(cmd, *args, **kwargs)


def _completed(args, code, out, kwargs):
    text = kwargs.get('encoding') or kwargs.get('text') or kwargs.get('universal_newlines')
    if not text and isinstance(out, str):
        out = out.encode('utf-8')
    result = subprocess.CompletedProcess(args, code, out, None)
    if kwargs.get('check') and code != 0:
        raise subprocess.CalledProcessError(code, args, out)
    return result


def _run(args, *rest, **kwargs):
    args = list(args)
    name = os.path.basename(str(args[0]))
    if name == 'cabextract':
        into, cab = args[args.index('-d') + 1], args[-1]
        code = lib.nostalgia_extract_cab(cab.encode(), into.encode())
        return _completed(args, 0 if code == 0 else 1, '', kwargs)
    if name.startswith('dump_dat'):
        fd, out = tempfile.mkstemp(suffix='.json')
        os.close(fd)
        try:
            code = lib.nostalgia_dump_dat(str(args[1]).encode(), out.encode())
            with open(out, encoding='utf-8', errors='replace') as fh:
                data = fh.read()
        finally:
            os.remove(out)
        return _completed(args, code, data, kwargs)
    if args[0] == sys.executable:
        buffer = io.StringIO()
        saved = sys.argv
        sys.argv = [args[1]] + [str(a) for a in args[2:]]
        code = 0
        try:
            with contextlib.redirect_stdout(buffer), contextlib.redirect_stderr(buffer):
                runpy.run_path(args[1], run_name='__main__')
        except SystemExit as e:
            code = e.code if isinstance(e.code, int) else (0 if e.code is None else 1)
            if not isinstance(e.code, int) and e.code is not None:
                buffer.write(str(e.code) + '\n')
        except Exception:
            buffer.write(traceback.format_exc())
            code = 1
        finally:
            sys.argv = saved
        return _completed(args, code, buffer.getvalue(), kwargs)
    return _real_run(args, *rest, **kwargs)


subprocess.run = _run
shutil.which = _which
subprocess.call = lambda args, *a, **k: _run(args, *a, **k).returncode

import datfile  # noqa: E402

# O dump_dat não é um programa aqui: um arquivo no lugar dele satisfaz o datfile,
# que só o recompila quando acha o código-fonte (não incluído).
os.makedirs(os.path.dirname(datfile.DUMPER), exist_ok=True)
open(datfile.DUMPER, 'a').close()

import prepare_data  # noqa: E402

sys.argv = ['prepare_data.py'] + EXTRA
try:
    prepare_data.main()
    print('NOSTALGIA_OK')
except SystemExit as e:
    if e.code not in (None, 0):
        print('NOSTALGIA_FAIL %s' % e.code)
        raise
    print('NOSTALGIA_OK')
except Exception:
    traceback.print_exc()
    print('NOSTALGIA_FAIL exceção')
    sys.exit(1)
