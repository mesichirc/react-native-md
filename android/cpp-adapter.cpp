#include <jni.h>
#include "react-native-md.h"
#include <string>

extern "C" void parse_cb(void *ud, md::byte_code bc) {
    JNIEnv *env = (JNIEnv*) ud;
    jclass jmd = env->FindClass("com/md/MdModule");
    jmethodID mid = env->GetStaticMethodID(jmd, "addMsg",
                           "(Ljava/lang/String;[Ljava/lang/String;Ljava/nio/ByteBuffer;)V");
    jobjectArray strs = env->NewObjectArray(bc.strings.size, env->FindClass("java/lang/String"), env->NewStringUTF(""));

    size_t size = bc.strings.size;
    for (int i = 0; i < size; i++) {
        char* data = (char*) alloca(sizeof(char) * (bc.strings.data[i].len + 1));
        memcpy(data, bc.strings.data[i].buf, bc.strings.data[i].len);
        data[bc.strings.data[i].len] = '\0';
        env->SetObjectArrayElement(strs, i, env->NewStringUTF(data));
    }
    env->CallStaticVoidMethod(jmd, mid, env->NewStringUTF(bc.id), strs, env->NewDirectByteBuffer(bc.buf, bc.len));
}

extern "C"
JNIEXPORT void JNICALL
Java_com_md_MdModule_nativeParse(JNIEnv *env, jclass type, jstring id, jstring src) {
    jboolean isCopyId;
    jboolean isCopySrc;
    const char* idstr = (env)->GetStringUTFChars(id, &isCopyId);
    const char* srcstr = (env)->GetStringUTFChars(src, &isCopySrc);
    uint32_t len = (env)->GetStringUTFLength(src);

    md::parse(idstr, srcstr, len, (void*)env, parse_cb);
}

extern "C"
JNIEXPORT void JNICALL
Java_com_md_MdModule_nativeFree(JNIEnv *env, jclass type, jobject barr) {
    void* ptr = env->GetDirectBufferAddress(barr);
    free(ptr);

    //free(env->GetDirectBufferAddress(barr));
}
