cmake_minimum_required(VERSION 3.22)
project(AgeOfNostalgiaEngine C CXX)

# O motor OpenAoK para Windows, a partir do código do submódulo com os patches
# do Age of Nostalgia (engine/patches), e o SDL2 e o FreeType baixados pelo
# desktop/build.gradle.kts. Compila com o clang-cl do NDK (o motor usa __int128,
# que o cl do MSVC não tem) sobre as bibliotecas do MSVC (Build Tools). Sai
# OpenAoK.exe com o SDL2.dll ao lado, como na release oficial do OpenAoK.
# ENGINE_DIR e DEPS_DIR vêm do Gradle.
set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_MSVC_RUNTIME_LIBRARY "MultiThreaded$<$<CONFIG:Debug>:Debug>")

set(SDL_DIR ${DEPS_DIR}/SDL2-2.32.10)
set(FREETYPE_DIR ${DEPS_DIR}/freetype-VER-2-13-3)

set(SDL_SHARED ON CACHE BOOL "" FORCE)
set(SDL_STATIC OFF CACHE BOOL "" FORCE)
set(SDL_TEST OFF CACHE BOOL "" FORCE)
set(SDL_FORCE_STATIC_VCRT ON CACHE BOOL "" FORCE)
# Com o clang-cl, o SDL sem a biblioteca C deixa strlen e wcslen sem definição.
set(SDL_LIBC ON CACHE BOOL "" FORCE)
add_subdirectory(${SDL_DIR} SDL2 EXCLUDE_FROM_ALL)

set(FT_DISABLE_ZLIB ON CACHE BOOL "" FORCE)
set(FT_DISABLE_BZIP2 ON CACHE BOOL "" FORCE)
set(FT_DISABLE_PNG ON CACHE BOOL "" FORCE)
set(FT_DISABLE_HARFBUZZ ON CACHE BOOL "" FORCE)
set(FT_DISABLE_BROTLI ON CACHE BOOL "" FORCE)
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
add_subdirectory(${FREETYPE_DIR} freetype EXCLUDE_FROM_ALL)

# O motor inclui <SDL2/SDL.h>.
file(GLOB SDL_HEADERS ${SDL_DIR}/include/*.h)
file(COPY ${SDL_HEADERS} DESTINATION ${CMAKE_BINARY_DIR}/sdl-include/SDL2)

file(GLOB_RECURSE ENGINE_SOURCES CONFIGURE_DEPENDS ${ENGINE_DIR}/src/*.cpp)
add_executable(OpenAoK WIN32 ${ENGINE_SOURCES} compat/int128.c nostalgia.rc)
target_include_directories(OpenAoK PRIVATE ${ENGINE_DIR}/src)
target_include_directories(OpenAoK SYSTEM PRIVATE ${ENGINE_DIR}/third_party ${CMAKE_BINARY_DIR}/sdl-include
    ${CMAKE_CURRENT_SOURCE_DIR}/compat)
target_compile_definitions(OpenAoK PRIVATE NOMINMAX WIN32_LEAN_AND_MEAN _CRT_SECURE_NO_WARNINGS _USE_MATH_DEFINES)
target_compile_options(OpenAoK PRIVATE /O2 /W0 /utf-8 /Zc:__cplusplus /bigobj)
target_link_libraries(OpenAoK PRIVATE SDL2::SDL2main SDL2::SDL2 freetype ws2_32)
