#include <jni.h>
#include "comprotocolC.h"


extern "C"
JNIEXPORT jint JNICALL
Java_id_co_softorb_lib_composer_Composer_parseCommand(JNIEnv *env, jobject thiz,
                                                      jbyteArray input, jint input_len,
                                                      jbyteArray cla, jbyteArray ins,
                                                      jbyteArray p1, jbyteArray p2,
                                                      jbyteArray p3, jbyteArray data,
                                                      jintArray data_len) {
    // Get input buffer
    jbyte* inputBytes = env->GetByteArrayElements(input, nullptr);

    // Prepare output single-byte buffers
    jbyte* claBytes = env->GetByteArrayElements(cla, nullptr);
    jbyte* insBytes = env->GetByteArrayElements(ins, nullptr);
    jbyte* p1Bytes  = env->GetByteArrayElements(p1, nullptr);
    jbyte* p2Bytes  = env->GetByteArrayElements(p2, nullptr);
    jbyte* p3Bytes  = env->GetByteArrayElements(p3, nullptr);

    // Prepare output data buffer
    jbyte* dataBytes = env->GetByteArrayElements(data, nullptr);

    // Prepare data_len pointer
    jint* dataLenElements = env->GetIntArrayElements(data_len, nullptr);

    // Call your C API
    int result = parseCommand(
            reinterpret_cast<const unsigned char*>(inputBytes),
            static_cast<int>(input_len),
            reinterpret_cast<unsigned char*>(claBytes),
            reinterpret_cast<unsigned char*>(insBytes),
            reinterpret_cast<unsigned char*>(p1Bytes),
            reinterpret_cast<unsigned char*>(p2Bytes),
            reinterpret_cast<unsigned char*>(p3Bytes),
            reinterpret_cast<unsigned char*>(dataBytes),
            reinterpret_cast<int*>(dataLenElements)
    );

    // Commit changes back to Java arrays
    env->ReleaseByteArrayElements(cla, claBytes, 0);
    env->ReleaseByteArrayElements(ins, insBytes, 0);
    env->ReleaseByteArrayElements(p1, p1Bytes, 0);
    env->ReleaseByteArrayElements(p2, p2Bytes, 0);
    env->ReleaseByteArrayElements(p3, p3Bytes, 0);
    env->ReleaseByteArrayElements(data, dataBytes, 0);
    env->ReleaseIntArrayElements(data_len, dataLenElements, 0);

    // Clean up input (no need to commit back, since it's input only)
    env->ReleaseByteArrayElements(input, inputBytes, JNI_ABORT);

    return result;
}

extern "C"
JNIEXPORT jint JNICALL
Java_id_co_softorb_lib_composer_Composer_composeResponse(JNIEnv *env, jobject thiz,
                                                        jbyteArray sw1sw2, jbyteArray data, jint dataLen,
                                                        jbyteArray output, jintArray outputLen) {
    // Get input buffers
    jbyte* sw1sw2Bytes = env->GetByteArrayElements(sw1sw2, nullptr);
    jbyte* dataBytes = env->GetByteArrayElements(data, nullptr);
    jbyte* outputBytes = env->GetByteArrayElements(output, nullptr);
    jint* outputLenElements = env->GetIntArrayElements(outputLen, nullptr);

    // Call the C API
    int result = composeResponse(
        reinterpret_cast<const unsigned char*>(sw1sw2Bytes),
        reinterpret_cast<const unsigned char*>(dataBytes),
        static_cast<int>(dataLen),
        reinterpret_cast<unsigned char*>(outputBytes),
        reinterpret_cast<int*>(outputLenElements)
    );

    // Commit changes back to Java arrays
    env->ReleaseByteArrayElements(output, outputBytes, 0);
    env->ReleaseIntArrayElements(outputLen, outputLenElements, 0);
    env->ReleaseByteArrayElements(sw1sw2, sw1sw2Bytes, JNI_ABORT);
    env->ReleaseByteArrayElements(data, dataBytes, JNI_ABORT);

    return result;
}
