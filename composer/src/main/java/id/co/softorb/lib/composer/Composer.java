package id.co.softorb.lib.composer;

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


    logger loghelper = logger.getInstance();

    public void parseCommand(byte[] input) {
        byte[] cla = new byte[1];
        byte[] ins = new byte[1];
        byte[] p1  = new byte[1];
        byte[] p2  = new byte[1];
        byte[] p3  = new byte[1];
        byte[] data = new byte[256];
        int[] dataLen = new int[1];

        int iRet = parseCommand(input, input.length, cla, ins, p1, p2, p3, data, dataLen);

        if (iRet == 0) {
            switch (ins[0] & 0xFF) {
                case 0x80:
                    System.out.println("get device info command");
                    if(!(p1[0] == 0x00 && p2[0] == 0x00)) {
                        loghelper.LogFunction("Device Info Invalid P1 P2");
//                        int jRet = composeResponseGetDeviceInfo(new byte[]{ (byte) 0x6A, (byte) 0x85}, new byte[0]);
                        break;
                    }else if(!(p3[0] == 0x00)){
                        loghelper.LogFunction("Device Info Incorrect P3");
//                        composeResponseGetDeviceInfo()
                    }
                    break;
                case 0x81:

                    break;
                case 0x90:
                    System.out.println("reset command");
                    System.out.println("Data length: " + dataLen[0]);
                    break;
                default:
                    System.out.println("unknown command");
                    break;
            }
        } else {
            System.out.println("parseCommand failed");
        }
    }

    public int composeResponseGetDeviceInfo(byte[] sw1sw2, byte[] data) {
        byte[] output = new byte[256];
        int[] outputLen = new int[1];
        int iRet = composeResponse(sw1sw2, data, data.length, output, outputLen);
        if (iRet == 0) {
            System.out.println("composeResponseGetDeviceInfo success");
            return iRet;

            // handle output as needed
        } else {
            System.out.println("composeResponseGetDeviceInfo failed");
            return iRet;
        }
    }
}
