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


extern "C"
JNIEXPORT jint JNICALL
Java_id_co_softorb_lib_composer_Composer_parseTLLV(JNIEnv *env, jobject thiz, jbyteArray input,
                                                   jint input_len, jbyteArray tags,
                                                   jobjectArray values, jintArray values_len,
                                                   jintArray tllv_count) {
    // Get input and tags buffers
    jbyte* inputBytes = env->GetByteArrayElements(input, nullptr);
    jbyte* tagsBytes = env->GetByteArrayElements(tags, nullptr);
    jint* tllvCountPtr = env->GetIntArrayElements(tllv_count, nullptr);
    jint* valuesLenPtr = env->GetIntArrayElements(values_len, nullptr);

    // Allocate space for value pointers - we'll use a max of 256 TLLVs
    const int MAX_TLLVS = 256;
    unsigned char* valuePointers[MAX_TLLVS];
    unsigned char valueBuffers[MAX_TLLVS][256];  // Each value can be up to 256 bytes
    int valueLens[MAX_TLLVS];  // Array to store each value's length

    // Initialize each value buffer
    for (int i = 0; i < MAX_TLLVS; i++) {
        valuePointers[i] = valueBuffers[i];
        valueLens[i] = 0;
    }

    // Log input parameters
    __android_log_print(ANDROID_LOG_DEBUG, "ParseTLLV", "Input validation - inputLen: %d", (int)input_len);

    // Call the C function
    int result = parseTLLV(
        reinterpret_cast<const unsigned char*>(inputBytes),
        static_cast<int>(input_len),
        reinterpret_cast<unsigned char*>(tagsBytes),
        valuePointers,
        valueLens,
        tllvCountPtr
    );

    // Log the result and count
    __android_log_print(ANDROID_LOG_DEBUG, "ParseTLLV", "Result: %d, TLLV count: %d", result, *tllvCountPtr);

    if (result == 0 && *tllvCountPtr > 0) {
        // Create byte arrays for each value and set them in the values array
        for (int i = 0; i < *tllvCountPtr; i++) {
            // Get the actual value length for this TLLV
            int valueLen = valueLens[i];
            valuesLenPtr[i] = valueLen;  // Store the length in the Java array

            __android_log_print(ANDROID_LOG_DEBUG, "ParseTLLV",
                "Tag 0x%02x has value length: %d", tagsBytes[i], valueLen);

            // Create new byte array for this value
            jbyteArray valueArray = env->NewByteArray(valueLen);
            env->SetByteArrayRegion(valueArray, 0, valueLen,
                                  reinterpret_cast<jbyte*>(valuePointers[i]));

            // Set this byte array in the values array
            env->SetObjectArrayElement(values, i, valueArray);

            // Debug log the value bytes
            if (valueLen > 0) {
                __android_log_print(ANDROID_LOG_DEBUG, "ParseTLLV", "Value bytes for tag 0x%02x: ", tagsBytes[i]);
                for (int j = 0; j < valueLen && j < 8; j++) {  // Log up to 8 bytes
                    __android_log_print(ANDROID_LOG_DEBUG, "ParseTLLV", "%02x ", valuePointers[i][j]);
                }
            }
        }
    }

    // Release native buffers
    env->ReleaseByteArrayElements(tags, tagsBytes, 0);  // Commit tags back
    env->ReleaseByteArrayElements(input, inputBytes, JNI_ABORT);  // Input only, no need to commit
    env->ReleaseIntArrayElements(tllv_count, tllvCountPtr, 0);  // Commit count back
    env->ReleaseIntArrayElements(values_len, valuesLenPtr, 0);  // Commit lengths back

    return result;
}