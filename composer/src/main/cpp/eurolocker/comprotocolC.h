#ifndef COMPROTOCOL_C_H
#define COMPROTOCOL_C_H

#ifdef __cplusplus
extern "C" {
#endif

int parseCommand(const unsigned char* input, int inputLen,
                 unsigned char* cla, unsigned char* ins,
                 unsigned char* p1, unsigned char* p2, unsigned char* p3,
                 unsigned char* data, int* dataLen);

int composeResponse(const unsigned char* sw1sw2,
                    const unsigned char* data, int dataLen,
                    unsigned char* output, int* outputLen);


int parseResponse(const unsigned char* input, int inputLen,
                  unsigned char* sw1sw2,
                  unsigned char* data, int* dataLen);

int composeCommand(unsigned char cla, unsigned char ins,
                   unsigned char p1, unsigned char p2,
                   const unsigned char* data, int dataLen,
                   unsigned char* output, int* outputLen);

int composeTLLV(unsigned char tag,
                const unsigned char* data, int dataLen,
                unsigned char* output, int* outputLen);

int parseTLLV(const unsigned char* input, int inputLen,
              unsigned char* tags,
              unsigned char** values,
              int* valueLens,
              int* tllvCount);
#ifdef __cplusplus
}
#endif

#endif // COMPROTOCOL_C_H
