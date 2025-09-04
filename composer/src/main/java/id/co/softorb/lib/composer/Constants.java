package id.co.softorb.lib.composer;

public class Constants {
// Error codes shared between C++ and C interfaces
    public static final int PROTOCOL_SUCCESS = 0;

// Generic errors (-1 to -9)
    public static final int PROTOCOL_ERROR_NULL_POINTER = -1;
    public static final int PROTOCOL_ERROR_INVALID_LENGTH = -2;

// Frame validation errors (-10 to -19)
    public static final int PROTOCOL_ERROR_INVALID_STX = -10;
    public static final int PROTOCOL_ERROR_LRC_MISMATCH = -11;
    public static final int PROTOCOL_ERROR_FRAME_TOO_SHORT = -12;
    public static final int PROTOCOL_ERROR_FRAME_LENGTH_MISMATCH = -13;

// Command specific errors (-20 to -29)
    public static final int PROTOCOL_ERROR_P3_MISMATCH = -20;
    public static final int PROTOCOL_ERROR_COMMAND_TOO_SHORT = -21;

// Response specific errors (-30 to -39)
    public static final int PROTOCOL_ERROR_RESPONSE_TOO_SHORT = -30;
    public static final int PROTOCOL_ERROR_RESPONSE_INCOMPLETE_TLLV = -31;
    public static final int PROTOCOL_ERROR_RESPONSE_TLLV_EXCEEDS_BOUNDS = -32;
    public static final int PROTOCOL_ERROR_RESPONSE_INCOMPLETE_TLV = -33;
    public static final int PROTOCOL_ERROR_RESPONSE_TLV_EXCEEDS_BOUNDS = -34;

// TLV/TLLV errors (-40 to -49)
    public static final int PROTOCOL_ERROR_TLV_TOO_SHORT = -40;
    public static final int PROTOCOL_ERROR_TLV_LENGTH_MISMATCH = -41;
    public static final int PROTOCOL_ERROR_TLV_VALUE_TOO_LONG = -42;
    public static final int PROTOCOL_ERROR_TLV_DATA_TOO_SHORT = -43;
    public static final int PROTOCOL_ERROR_TLV_VALUE_TOO_SHORT = -44;
    public static final int PROTOCOL_ERROR_TLLV_TOO_SHORT = -45;
    public static final int PROTOCOL_ERROR_TLLV_LENGTH_MISMATCH = -46;
    public static final int PROTOCOL_ERROR_TLLV_DATA_TOO_SHORT = -47;
    public static final int PROTOCOL_ERROR_TLLV_VALUE_TOO_SHORT = -48;

// Unknown/Unexpected errors
    public static final int PROTOCOL_ERROR_UNKNOWN = -99;



    public static final int EUROLOCKER_UNKNOWN = 999;
    public static final int EUROLOCKER_DVC_INFO_CORRECT = 1000;
    public static final int EUROLOCKER_DVC_INFO_INCORRECT_P1P2 = -1001;
    public static final int EUROLOCKER_DVC_SETTING_PARAM_CORRECT = -1002;
    public static final int EUROLOCKER_DVC_SETTING_PARAM_INCORRECT_P1P2 = -1003;
}
