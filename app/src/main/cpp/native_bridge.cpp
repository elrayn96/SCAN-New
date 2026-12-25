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

#include <android/bitmap.h>
#include "tone.hpp"

extern "C" JNIEXPORT jboolean JNICALL
Java_com_intellectus_scwn_engine_NativeBridge_process(JNIEnv* env,jobject,jobject bitmap,jintArray args) {
    AndroidBitmapInfo info{};
    if (!bitmap || !args || env->GetArrayLength(args)!=6 ||
        AndroidBitmap_getInfo(env,bitmap,&info)!=ANDROID_BITMAP_RESULT_SUCCESS ||
        info.format!=ANDROID_BITMAP_FORMAT_RGBA_8888) return JNI_FALSE;
    jint a[6];
    env->GetIntArrayRegion(args,0,6,a);
    void* pixels=nullptr;
    if (env->ExceptionCheck() || AndroidBitmap_lockPixels(env,bitmap,&pixels)!=ANDROID_BITMAP_RESULT_SUCCESS)
        return JNI_FALSE;
    bool ok=false;
    try { ok=scan::process(static_cast<uint8_t*>(pixels),info.width,info.height,info.stride,a); }
    catch (...) { ok=false; }
    return AndroidBitmap_unlockPixels(env,bitmap)==ANDROID_BITMAP_RESULT_SUCCESS && ok;
}
