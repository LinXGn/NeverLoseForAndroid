#include <jni.h>
#include "_cgo_export.h"

JNIEXPORT jlong JNICALL Java_com_neverlose_android_core_XrayBridge_start(
        JNIEnv *env, jobject self, jbyteArray config) {
    jsize len = (*env)->GetArrayLength(env, config);
    jbyte *data = (*env)->GetByteArrayElements(env, config, NULL);
    if (!data) return 0;
    int64_t handle = startXray((char *)data, len);
    (*env)->ReleaseByteArrayElements(env, config, data, JNI_ABORT);
    return handle;
}

JNIEXPORT void JNICALL Java_com_neverlose_android_core_XrayBridge_stop(
        JNIEnv *env, jobject self, jlong handle) {
    stopXray(handle);
}
