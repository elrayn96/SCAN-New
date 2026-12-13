#include <jni.h>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_intellectus_scwn_engine_NativeBridge_getEngineVersion(
    JNIEnv* env,
    jobject
) {
    return env->NewStringUTF("0.0.1-alpha");
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_intellectus_scwn_engine_NativeBridge_add(
    JNIEnv*,
    jobject,
    jint first,
    jint second
) {
    return first + second;
}