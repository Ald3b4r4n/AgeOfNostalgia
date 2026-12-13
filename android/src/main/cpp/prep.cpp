// Preparo dos dados do jogo no próprio celular.
//
// O app copia os scripts de preparo do OpenAoK (tools/data) para a pasta do jogo e
// chama runPython, que inicializa o Python embutido e executa nostalgia_prepare.py.
// Esse script troca as duas ferramentas externas que o preparo usa no desktop
// (cabextract e dump_dat) por estas funções, chamadas via ctypes:
//   nostalgia_extract_cab(cab, pasta)  -> 0 se extraiu tudo
//   nostalgia_dump_dat(dat, saida)     -> código de saída do dump_dat; JSON em "saida"
// Roda num processo próprio (":prep"), encerrado ao fim, já que o Python só pode
// ser inicializado uma vez por processo.

#include <jni.h>
#include <Python.h>
#include <android/log.h>
#include <mspack.h>

#include <cerrno>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <fcntl.h>
#include <iostream>
#include <string>
#include <sys/stat.h>
#include <unistd.h>
#include <vector>

#define LOG(...) __android_log_print(ANDROID_LOG_INFO, "NostalgiaPrep", __VA_ARGS__)

// main() do tools/data/dump_dat.cpp, renomeado na compilação (CMakeLists.txt).
int nostalgia_dump_dat_main(int argc, char** argv);

namespace {

bool MakeDirs(const std::string& path) {
    std::string cur;
    for (size_t i = 0; i < path.size(); ++i) {
        cur += path[i];
        if ((path[i] == '/' && i > 0) || i + 1 == path.size()) {
            if (mkdir(cur.c_str(), 0755) != 0 && errno != EEXIST) return false;
        }
    }
    return true;
}

} // namespace

extern "C" __attribute__((visibility("default"))) int nostalgia_extract_cab(const char* cab_path, const char* into) {
    mscab_decompressor* cabd = mspack_create_cab_decompressor(nullptr);
    if (cabd == nullptr) return -1;
    mscabd_cabinet* cab = cabd->open(cabd, cab_path);
    if (cab == nullptr) {
        mspack_destroy_cab_decompressor(cabd);
        return -2;
    }
    int failures = 0;
    for (mscabd_file* f = cab->files; f != nullptr; f = f->next) {
        std::string name = f->filename;
        for (char& c : name) {
            if (c == '\\') c = '/';
        }
        if (name.find("..") != std::string::npos || name.empty() || name[0] == '/') {
            ++failures;
            continue;
        }
        const std::string out = std::string(into) + "/" + name;
        const size_t slash = out.find_last_of('/');
        if (slash != std::string::npos) MakeDirs(out.substr(0, slash));
        if (cabd->extract(cabd, f, out.c_str()) != MSPACK_ERR_OK) {
            LOG("falha ao extrair %s", name.c_str());
            ++failures;
        }
    }
    cabd->close(cabd, cab);
    mspack_destroy_cab_decompressor(cabd);
    return failures == 0 ? 0 : -3;
}

extern "C" __attribute__((visibility("default"))) int nostalgia_dump_dat(const char* dat_path, const char* out_path) {
    // O dump_dat imprime o JSON na saída padrão: redireciona para o arquivo.
    fflush(stdout);
    std::cout.flush();
    const int saved = dup(STDOUT_FILENO);
    const int fd = open(out_path, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) return -1;
    dup2(fd, STDOUT_FILENO);
    close(fd);
    std::vector<std::string> args = {"dump_dat", dat_path};
    std::vector<char*> argv;
    for (auto& a : args) argv.push_back(a.data());
    argv.push_back(nullptr);
    int code;
    try {
        code = nostalgia_dump_dat_main(static_cast<int>(args.size()), argv.data());
    } catch (const std::exception& e) {
        LOG("dump_dat: %s", e.what());
        code = 1;
    }
    fflush(stdout);
    std::cout.flush();
    dup2(saved, STDOUT_FILENO);
    close(saved);
    return code;
}

extern "C" JNIEXPORT jint JNICALL
Java_io_github_ald3b4r4n_nostalgia_android_Prep_runPython(JNIEnv* env, jclass, jstring jhome, jstring jscript,
                                                           jobjectArray jargs) {
    const char* home = env->GetStringUTFChars(jhome, nullptr);
    const char* script = env->GetStringUTFChars(jscript, nullptr);

    PyConfig config;
    PyConfig_InitIsolatedConfig(&config);
    config.write_bytecode = 0;
    config.buffered_stdio = 0;
    config.install_signal_handlers = 0;
    PyStatus status = PyConfig_SetBytesString(&config, &config.home, home);
    // sys.argv[0] is the script, as `python script args...` would give.
    std::vector<std::string> args = {script};
    const jsize n = env->GetArrayLength(jargs);
    for (jsize i = 0; i < n; ++i) {
        auto s = static_cast<jstring>(env->GetObjectArrayElement(jargs, i));
        const char* c = env->GetStringUTFChars(s, nullptr);
        args.emplace_back(c);
        env->ReleaseStringUTFChars(s, c);
    }
    std::vector<char*> argv;
    for (auto& a : args) argv.push_back(a.data());
    if (!PyStatus_Exception(status)) {
        status = PyConfig_SetBytesArgv(&config, static_cast<Py_ssize_t>(argv.size()), argv.data());
    }
    // The isolated configuration does not parse argv: without run_filename
    // Py_RunMain would open the interactive prompt on an empty stdin and end
    // with 0 having run nothing.
    if (!PyStatus_Exception(status)) {
        status = PyConfig_SetBytesString(&config, &config.run_filename, script);
    }
    // Whatever Python prints before the script takes over its output (an
    // import that fails, a crash) goes to the log too: args are LIB LOG ...
    if (args.size() >= 3) {
        const int fd = open(args[2].c_str(), O_WRONLY | O_CREAT | O_APPEND, 0644);
        if (fd >= 0) {
            dup2(fd, 1);
            dup2(fd, 2);
            close(fd);
        }
    }
    env->ReleaseStringUTFChars(jhome, home);
    env->ReleaseStringUTFChars(jscript, script);
    if (PyStatus_Exception(status)) {
        LOG("config: %s", status.err_msg ? status.err_msg : "?");
        PyConfig_Clear(&config);
        return -100;
    }
    status = Py_InitializeFromConfig(&config);
    PyConfig_Clear(&config);
    if (PyStatus_Exception(status)) {
        LOG("init: %s", status.err_msg ? status.err_msg : "?");
        return -101;
    }
    return Py_RunMain();
}
