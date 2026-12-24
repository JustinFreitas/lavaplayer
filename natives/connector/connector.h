#pragma once

#include <jni.h>

#ifdef __GNUC__
#define CONNECTOR_EXPORT __attribute__ ((visibility("default"))) JNIEXPORT
#else
#define CONNECTOR_EXPORT JNIEXPORT
#endif

#if defined(_MSC_VER) && !defined(MPG123_STATIC)
#define CONNECTOR_IMPORT __declspec(dllimport)
#else
#define CONNECTOR_IMPORT
#endif
