cmake_minimum_required(VERSION 3.22)
project(AgeOfNostalgia C CXX)

# Duas bibliotecas:
#  - libmain.so: o motor OpenAoK (engine/openaok/src, sem alterações), que o
#    SDLActivity carrega e cujo SDL_main executa, sobre libSDL2.so e FreeType;
#  - libnostalgia_prep.so: o preparo dos dados no próprio celular. Roda o Python
#    embutido (os scripts do OpenAoK), extrai o EMPIRES2.CAB com a libmspack e lê
#    o EMPIRES2.DAT com a genieutils (o dump_dat do OpenAoK).
# ENGINE_DIR e DEPS_DIR vêm do build.gradle.kts, que baixa as dependências.
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

set(SDL_DIR ${DEPS_DIR}/SDL2-2.32.10)
set(FREETYPE_DIR ${DEPS_DIR}/freetype-VER-2-13-3)
set(MSPACK_DIR ${DEPS_DIR}/libmspack-1.11/libmspack/mspack)
set(PYTHON_PREFIX ${DEPS_DIR}/prefix)

# ---------------------------------------------------------------- o motor
set(SDL_SHARED ON CACHE BOOL "" FORCE)
set(SDL_STATIC OFF CACHE BOOL "" FORCE)
set(SDL_TEST OFF CACHE BOOL "" FORCE)
add_subdirectory(${SDL_DIR} SDL2 EXCLUDE_FROM_ALL)

set(FT_DISABLE_ZLIB ON CACHE BOOL "" FORCE)
set(FT_DISABLE_BZIP2 ON CACHE BOOL "" FORCE)
set(FT_DISABLE_PNG ON CACHE BOOL "" FORCE)
set(FT_DISABLE_HARFBUZZ ON CACHE BOOL "" FORCE)
set(FT_DISABLE_BROTLI ON CACHE BOOL "" FORCE)
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
add_subdirectory(${FREETYPE_DIR} freetype EXCLUDE_FROM_ALL)

# O motor inclui <SDL2/SDL.h>, como no desktop.
file(GLOB SDL_HEADERS ${SDL_DIR}/include/*.h)
file(COPY ${SDL_HEADERS} DESTINATION ${CMAKE_BINARY_DIR}/sdl-include/SDL2)

file(GLOB_RECURSE ENGINE_SOURCES CONFIGURE_DEPENDS ${ENGINE_DIR}/src/*.cpp)
add_library(main SHARED ${ENGINE_SOURCES})
target_include_directories(main PRIVATE ${ENGINE_DIR}/src)
target_include_directories(main SYSTEM PRIVATE ${ENGINE_DIR}/third_party ${CMAKE_BINARY_DIR}/sdl-include)
target_compile_options(main PRIVATE -O3 -w)
target_link_libraries(main PRIVATE SDL2 freetype android log m)
include(CheckIPOSupported)
check_ipo_supported(RESULT IPO_SUPPORTED OUTPUT IPO_ERROR)
if(IPO_SUPPORTED)
    set_property(TARGET main PROPERTY INTERPROCEDURAL_OPTIMIZATION TRUE)
endif()

# ---------------------------------------------------------------- o preparo
# genieutils, como o tools/data do OpenAoK a usa (sem ferramentas nem testes).
set(GUTILS_TOOLS OFF CACHE BOOL "" FORCE)
set(GUTILS_TEST OFF CACHE BOOL "" FORCE)
set(GUTILS_STATIC ON CACHE BOOL "" FORCE)
set(GENIEUTILS_DIR ${ENGINE_DIR}/third_party/genieutils)
add_subdirectory(${GENIEUTILS_DIR} genieutils EXCLUDE_FROM_ALL)
# Com a libc++ do NDK, o C++20 instancia std::vector de tipos ainda incompletos
# (TechTree.h); a genieutils vai em C++17. O único trecho de C++20 dela, o
# unordered_map::contains do DatFile.cpp, vira count() numa cópia gerada aqui.
set_target_properties(genieutils PROPERTIES CXX_STANDARD 17)
# Cópias corrigidas de dois arquivos da genieutils (o submódulo fica intacto):
#  DatFile.cpp: unordered_map::contains (C++20) vira count();
#  Utility.cpp: o Android é __linux__, mas não tem wordexp.h.
function(genie_patch rel from to)
    file(READ ${GENIEUTILS_DIR}/${rel} src)
    string(REPLACE "${from}" "${to}" src "${src}")
    get_filename_component(name ${rel} NAME)
    file(WRITE ${CMAKE_CURRENT_BINARY_DIR}/genie_patched/${name} "${src}")
    get_target_property(sources genieutils SOURCES)
    string(REPLACE "." "\\." pattern "${rel}")
    list(TRANSFORM sources REPLACE "^(.*/)?${pattern}$" "${CMAKE_CURRENT_BINARY_DIR}/genie_patched/${name}")
    set_target_properties(genieutils PROPERTIES SOURCES "${sources}")
endfunction()
genie_patch(src/dat/DatFile.cpp ".contains(id)" ".count(id)")
genie_patch(src/util/Utility.cpp "defined(__linux__)" "defined(__linux__) && !defined(__ANDROID__)")
target_include_directories(genieutils PRIVATE ${GENIEUTILS_DIR}/src/util)
target_include_directories(genieutils PRIVATE ${GENIEUTILS_DIR}/src/dat)
target_compile_options(genieutils PRIVATE -w)

add_library(mspack STATIC
    ${MSPACK_DIR}/system.c ${MSPACK_DIR}/cabd.c ${MSPACK_DIR}/lzxd.c ${MSPACK_DIR}/mszipd.c ${MSPACK_DIR}/qtmd.c)
target_include_directories(mspack PUBLIC ${MSPACK_DIR})
target_compile_definitions(mspack PRIVATE HAVE_INTTYPES_H HAVE_LIMITS_H HAVE_STDLIB_H HAVE_STRING_H HAVE_FSEEKO
    HAVE_SYS_TYPES_H HAVE_UNISTD_H)
target_compile_options(mspack PRIVATE -w)

# O dump_dat do OpenAoK, com main renomeado para ser chamado do Python.
add_library(dumpdat STATIC ${ENGINE_DIR}/tools/data/dump_dat.cpp)
target_compile_definitions(dumpdat PRIVATE main=nostalgia_dump_dat_main)
target_include_directories(dumpdat PRIVATE ${GENIEUTILS_DIR}/include)
target_link_libraries(dumpdat PRIVATE genieutils)
target_compile_options(dumpdat PRIVATE -w)
set_target_properties(dumpdat PROPERTIES CXX_STANDARD 17)

add_library(python SHARED IMPORTED)
set_target_properties(python PROPERTIES IMPORTED_LOCATION ${PYTHON_PREFIX}/lib/libpython${PYTHON_VERSION}.so)

add_library(nostalgia_prep SHARED prep.cpp)
target_include_directories(nostalgia_prep PRIVATE ${PYTHON_PREFIX}/include/python${PYTHON_VERSION})
target_link_libraries(nostalgia_prep PRIVATE python mspack dumpdat genieutils log)
