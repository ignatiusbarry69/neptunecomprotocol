package id.co.softorb.lib.composer;

import static id.co.softorb.lib.composer.Constants.EUROLOCKER_DVC_INFO_CORRECT;
import static id.co.softorb.lib.composer.Constants.EUROLOCKER_DVC_INFO_INCORRECT_P1P2;
import static id.co.softorb.lib.composer.Constants.EUROLOCKER_DVC_SETTING_PARAM_CORRECT;
import static id.co.softorb.lib.composer.Constants.EUROLOCKER_DVC_SETTING_PARAM_INCORRECT_P1P2;
import static id.co.softorb.lib.composer.Constants.EUROLOCKER_UNKNOWN;
import static id.co.softorb.lib.composer.Constants.PROTOCOL_SUCCESS;

import java.util.Map;

import id.co.softorb.library.helper.logger;


public class Composer {
    static {
        System.loadLibrary("eurolocker");
    }
    private native int parseCommand(byte[] input, int inputLen,
                                    byte[] cla, byte[] ins,
                                    byte[] p1, byte[] p2, byte[] p3,
                                    byte[] data, int[] dataLen);


    private native int composeResponse(byte[] sw1sw2, byte[] data, int dataLen, byte[] output, int[] outputLen);
    private native int composeTLLV(byte tag, byte[] data, int dataLen, byte[] output, int[] outputLen);

    private static Composer instance;

    private Composer() {
        // private constructor to prevent instantiation
    }

    public static Composer getInstance() {
        if (instance == null) {
            synchronized (Composer.class) {
                if (instance == null) {
                    instance = new Composer();
                }
            }
        }
        return instance;
    }

    public int parseCommandComProtocol(byte[] input, int inputLen,
                                  byte[] cla, byte[] ins,
                                  byte[] p1, byte[] p2, byte[] p3,
                                  byte[] data, int[] dataLen) {
        return parseCommand(input, inputLen, cla, ins, p1, p2, p3, data, dataLen);
    }

    public int composeResponseComProtocol(byte[] sw1sw2, byte[] data, int dataLen, byte[] output, int[] outputLen) {
        return composeResponse(sw1sw2, data, dataLen, output, outputLen);
    }

    public int getTllvList(Map<Byte, byte[]> input, byte[] output) {
        int totalLen = 0;

        for (Map.Entry<Byte, byte[]> entry : input.entrySet()) {
            byte tag = entry.getKey();
            byte[] data = entry.getValue();

            int[] outLen = new int[1];
            byte[] temp = new byte[output.length]; // temp buffer

            int res = composeTLLV(tag, data, data.length, temp, outLen);
            if (res != 0) {
                return res; // error
            }

            System.arraycopy(temp, 0, output, totalLen, outLen[0]);
            totalLen += outLen[0];
        }

        return totalLen;
    }


    public int composeTLLVComProtocol(byte tag, byte[] data, int dataLen, byte[] output, int[] outputLen){
        return composeTLLV(tag, data, dataLen, output, outputLen);
    }


}
