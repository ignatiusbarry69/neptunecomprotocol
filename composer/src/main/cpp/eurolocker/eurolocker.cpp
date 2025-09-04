#include <jni.h>
#include "comprotocolC.h"
#include <vector>
#include <android/log.h>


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

extern "C"
JNIEXPORT jint JNICALL
Java_id_co_softorb_lib_composer_Composer_parseTLLV(JNIEnv *env, jobject thiz, jobject map, jbyteArray output) {
    // Prepare output buffer
    jbyte* outputBytes = env->GetByteArrayElements(output, nullptr);
    int outputOffset = 0;
  //  int totalLen = env->GetArrayLength(output);

    // Get Map.entrySet()
    jclass mapClass = env->GetObjectClass(map);
    jmethodID entrySetMethod = env->GetMethodID(mapClass, "entrySet", "()Ljava/util/Set;");
    jobject entrySet = env->CallObjectMethod(map, entrySetMethod);

    // Get Set.iterator()
    jclass setClass = env->GetObjectClass(entrySet);
    jmethodID iteratorMethod = env->GetMethodID(setClass, "iterator", "()Ljava/util/Iterator;");
    jobject iterator = env->CallObjectMethod(entrySet, iteratorMethod);

    // Iterator methods
    jclass iteratorClass = env->GetObjectClass(iterator);
    jmethodID hasNextMethod = env->GetMethodID(iteratorClass, "hasNext", "()Z");
    jmethodID nextMethod = env->GetMethodID(iteratorClass, "next", "()Ljava/lang/Object;");

    // Entry methods
    jclass entryClass = nullptr;
    jmethodID getKeyMethod = nullptr;
    jmethodID getValueMethod = nullptr;

    int result = 0;
    while (env->CallBooleanMethod(iterator, hasNextMethod)) {
        jobject entry = env->CallObjectMethod(iterator, nextMethod);
        if (!entryClass) {
            entryClass = env->GetObjectClass(entry);
            getKeyMethod = env->GetMethodID(entryClass, "getKey", "()Ljava/lang/Object;");
            getValueMethod = env->GetMethodID(entryClass, "getValue", "()Ljava/lang/Object;");
        }
        jobject keyObj = env->CallObjectMethod(entry, getKeyMethod);
        jobject valueObj = env->CallObjectMethod(entry, getValueMethod);

        // Extract byte key
        jclass byteClass = env->FindClass("java/lang/Byte");
        jmethodID byteValueMethod = env->GetMethodID(byteClass, "byteValue", "()B");
        jbyte tag = env->CallByteMethod(keyObj, byteValueMethod);

        // Extract byte[] value
        jbyteArray valueArray = (jbyteArray)valueObj;
        jsize valueLen = env->GetArrayLength(valueArray);
        std::vector<jbyte> valueBytes(valueLen);
        env->GetByteArrayRegion(valueArray, 0, valueLen, valueBytes.data());

        // Prepare output for this TLLV
       // int tllvLen = totalLen - outputOffset;
        int tllvOutLen = 0;
        int ret = composeTLLV((unsigned char)tag, (unsigned char*)valueBytes.data(), valueLen, (unsigned char*)(outputBytes + outputOffset), &tllvOutLen);
        if (ret != 0) {
            env->ReleaseByteArrayElements(output, outputBytes, 0);
            return ret; // return error code immediately
        }
        outputOffset += tllvOutLen;
    }

    // Commit output
    env->ReleaseByteArrayElements(output, outputBytes, 0);
    return outputOffset; // return total TLLV length
}

extern "C"
JNIEXPORT jint JNICALL
Java_id_co_softorb_lib_composer_Composer_composeTLLV(JNIEnv *env, jobject thiz, jbyte tag, jbyteArray data, jint dataLen, jbyteArray output, jintArray outputLen) {
    // Get the actual array sizes
    jsize dataArraySize = env->GetArrayLength(data);
    jsize outputArraySize = env->GetArrayLength(output);

    jbyte* dataBytes = env->GetByteArrayElements(data, nullptr);
    jbyte* outputBytes = env->GetByteArrayElements(output, nullptr);
    jint* outputLenElements = env->GetIntArrayElements(outputLen, nullptr);

    // Initialize outputLen with the available buffer size
    *outputLenElements = outputArraySize;

    // Log all relevant sizes and parameters
    __android_log_print(ANDROID_LOG_DEBUG, "ComposeTLLV", "Input validation - tag: 0x%02x, dataLen: %d, actual data array size: %d, output array size: %d, initial outputLen: %d",
        (unsigned char)tag, (int)dataLen, dataArraySize, outputArraySize, *outputLenElements);

    // Print first few bytes of input data if available
    if (dataBytes != nullptr && dataLen > 0) {
        __android_log_print(ANDROID_LOG_DEBUG, "ComposeTLLV", "First bytes of input data: %02x %02x %02x",
            (unsigned char)dataBytes[0],
            dataLen > 1 ? (unsigned char)dataBytes[1] : 0,
            dataLen > 2 ? (unsigned char)dataBytes[2] : 0);
    }

    int result = composeTLLV((unsigned char)tag,
                             reinterpret_cast<const unsigned char*>(dataBytes),
                             static_cast<int>(dataLen),
                             reinterpret_cast<unsigned char*>(outputBytes),
                             reinterpret_cast<int*>(outputLenElements));

    // Log after call
    __android_log_print(ANDROID_LOG_DEBUG, "ComposeTLLV", "After call - result: %d, outputLen: %d", result, *outputLenElements);

    // If result failed, print more debug info
    if (result != 0) {
        __android_log_print(ANDROID_LOG_DEBUG, "ComposeTLLV", "Failed with error code %d. Output buffer size: %d", result, outputArraySize);
    }
    // If success, print first few bytes of output
    else if (outputBytes != nullptr && *outputLenElements > 0) {
        __android_log_print(ANDROID_LOG_DEBUG, "ComposeTLLV", "Success! First bytes of output: %02x %02x %02x",
            (unsigned char)outputBytes[0],
            *outputLenElements > 1 ? (unsigned char)outputBytes[1] : 0,
            *outputLenElements > 2 ? (unsigned char)outputBytes[2] : 0);
    }

    // Commit changes back to Java arrays with proper modes
    env->ReleaseByteArrayElements(output, outputBytes, 0);  // Commit output buffer
    env->ReleaseIntArrayElements(outputLen, outputLenElements, 0);  // Commit length
    env->ReleaseByteArrayElements(data, dataBytes, JNI_ABORT);  // Input only, no need to commit

    return result;
}
