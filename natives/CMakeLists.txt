cmake_minimum_required(VERSION 3.15)
project(natives)

if(APPLE AND CMAKE_OSX_ARCHITECTURES STREQUAL "arm64")
    set(CMAKE_SYSTEM_PROCESSOR "aarch64")
    set(OPUS_MAY_HAVE_NEON OFF CACHE BOOL "Disable runtime NEON check on Apple Silicon" FORCE)
    set(OPUS_PRESUME_NEON ON CACHE BOOL "Apple Silicon always supports NEON" FORCE)
elseif(APPLE AND CMAKE_OSX_ARCHITECTURES STREQUAL "x86_64")
    set(CMAKE_SYSTEM_PROCESSOR "x86_64")
elseif(APPLE AND CMAKE_SYSTEM_PROCESSOR MATCHES "(arm64|aarch64)")
    set(OPUS_MAY_HAVE_NEON OFF CACHE BOOL "Disable runtime NEON check on Apple Silicon" FORCE)
    set(OPUS_PRESUME_NEON ON CACHE BOOL "Apple Silicon always supports NEON" FORCE)
endif()

# opus picks its SIMD code by CMAKE_SYSTEM_PROCESSOR, which stays empty when CMake cannot read the
# processor from the environment (seen with MSYS2), so fall back to the compiler's target triple
if(NOT CMAKE_SYSTEM_PROCESSOR)
    execute_process(COMMAND "${CMAKE_C_COMPILER}" -dumpmachine OUTPUT_VARIABLE target_triple OUTPUT_STRIP_TRAILING_WHITESPACE)
    string(REGEX REPLACE "-.*" "" CMAKE_SYSTEM_PROCESSOR "${target_triple}")
    message(STATUS "CMAKE_SYSTEM_PROCESSOR is empty, using ${CMAKE_SYSTEM_PROCESSOR} from ${target_triple}")
endif()

# Force CMP0091 to NEW for all subdirectories to ensure CMAKE_MSVC_RUNTIME_LIBRARY is respected
set(CMAKE_POLICY_DEFAULT_CMP0091 NEW)
# Let dependencies' option() calls take values set via set() below
set(CMAKE_POLICY_DEFAULT_CMP0077 NEW)

# Force MSVC static runtime /MT (and /MTd for debug) across all targets
set(CMAKE_MSVC_RUNTIME_LIBRARY "MultiThreaded$<$<CONFIG:Debug>:Debug>" CACHE STRING "MSVC runtime library" FORCE)

# Force -fPIC on Unix platforms for all compiled targets
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# Pin generic x86-64 baseline (SSE2, no AVX/AVX2) so builds run on older CPUs like Xeon X5670 (x86-64-v2).
# Codec runtime CPUID dispatch (e.g. Opus/mpg123 per-file SIMD flags) remains intact.
if(NOT MSVC AND CMAKE_SYSTEM_PROCESSOR MATCHES "^(x86_64|AMD64|amd64)$")
    if(CMAKE_C_COMPILER_ID MATCHES "GNU|Clang")
        add_compile_options(-march=x86-64 -mtune=generic)
    endif()
endif()

# Replace text in a downloaded dependency source file; fails if the text is gone (e.g. after an update)
function(patch_dependency file from to)
    set(path "${CMAKE_CURRENT_SOURCE_DIR}/${file}")
    file(READ "${path}" content)
    string(FIND "${content}" "${from}" found)
    if(NOT found EQUAL -1)
        string(REPLACE "${from}" "${to}" content "${content}")
        file(WRITE "${path}" "${content}")
    else()
        string(FIND "${content}" "${to}" patched)
        if(patched EQUAL -1)
            message(FATAL_ERROR "'${from}' not found in ${path}, check whether the patch is still needed")
        endif()
    endif()
endfunction()

# Disable Opus programs, tests, and shared library build
set(OPUS_BUILD_SHARED_LIBRARY OFF CACHE BOOL "Build shared library" FORCE)
set(OPUS_BUILD_TESTING OFF CACHE BOOL "Build tests" FORCE)
set(OPUS_BUILD_PROGRAMS OFF CACHE BOOL "Build programs" FORCE)

if(NOT DEFINED OPUS_VERSION)
    set(OPUS_VERSION "1.6.1")
endif()
if(NOT DEFINED VORBIS_VERSION)
    set(VORBIS_VERSION "1.3.7")
endif()
if(NOT DEFINED OGG_VERSION)
    set(OGG_VERSION "1.3.6")
endif()
if(NOT DEFINED MPG123_VERSION)
    set(MPG123_VERSION "1.34.1")
endif()
if(NOT DEFINED SAMPLERATE_VERSION)
    set(SAMPLERATE_VERSION "0.2.2")
endif()
if(NOT DEFINED FDK_AAC_VERSION)
    set(FDK_AAC_VERSION "3.0.0")
endif()

add_subdirectory(opus/opus-${OPUS_VERSION})
if(APPLE AND (CMAKE_OSX_ARCHITECTURES STREQUAL "arm64" OR CMAKE_SYSTEM_PROCESSOR MATCHES "(arm64|aarch64)"))
    if(TARGET opus)
        target_compile_definitions(opus PRIVATE OPUS_ARM_MAY_HAVE_NEON OPUS_ARM_MAY_HAVE_NEON_INTR)
    endif()
endif()

if(WIN32)
    # Build libmpg123 statically from source on Windows so connector.dll does not require libmpg123-0.dll.
    patch_dependency(mp3/mpg123-${MPG123_VERSION}/ports/cmake/src/CMakeLists.txt
        "cmake_host_system_information(RESULT HAVE_FPU QUERY HAS_FPU)" "set(HAVE_FPU 1)")
    patch_dependency(mp3/mpg123-${MPG123_VERSION}/ports/cmake/src/libmpg123/CMakeLists.txt
        "cmake_host_system_information(RESULT HAVE_SSE QUERY HAS_SSE)" "set(HAVE_SSE 1)")

    set(BUILD_SHARED_LIBS OFF)
    set(BUILD_LIBOUT123 OFF)
    set(BUILD_PROGRAMS OFF)
    set(NO_ICY ON)
    set(NO_STRING ON)
    set(NO_ID3V2 ON)
    set(NO_MOREINFO ON)
    set(NO_EQUALIZER ON)
    set(NO_NTOM ON)
    set(NO_DOWNSAMPLE ON)
    set(NO_8BIT ON)
    set(NO_32BIT ON)
    add_subdirectory(mp3/mpg123-${MPG123_VERSION}/ports/cmake EXCLUDE_FROM_ALL)
endif()

add_subdirectory(samplerate)
add_subdirectory(fdk-aac)
add_subdirectory(vorbis)
add_subdirectory(connector)

if (MSVC)
    foreach(tgt opus samplerate fdk-aac vorbis libmpg123 connector)
        if(TARGET ${tgt})
            set_target_properties(${tgt} PROPERTIES
                MSVC_RUNTIME_LIBRARY "MultiThreaded$<$<CONFIG:Debug>:Debug>"
            )
        endif()
    endforeach()
endif()

