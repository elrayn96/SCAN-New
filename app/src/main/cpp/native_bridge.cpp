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
#include "document.hpp"
extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_intellectus_scwn_engine_NativeBridge_detect(JNIEnv* env, jobject, jbyteArray data, jint w, jint h) {
    if (!data || w<20 || h<20 || w>512 || h>512 || env->GetArrayLength(data)<w*h) return nullptr;
    auto* bytes=env->GetByteArrayElements(data,nullptr);
    if(!bytes) return nullptr;
    auto result=scan::detect(reinterpret_cast<uint8_t*>(bytes),w,h);
    env->ReleaseByteArrayElements(data,bytes,JNI_ABORT);
    auto out=env->NewFloatArray(11);
    if(out) {
        float metrics[]={result.confidence,result.light,result.sharpness};
        env->SetFloatArrayRegion(out,0,8,result.corners.data());
        env->SetFloatArrayRegion(out,8,3,metrics);
    }
    return out;
}
