package id.co.softorb.lib.composer;

public enum ParseResult {
    SUCCESS(Constants.PROTOCOL_SUCCESS),
    ERROR_NULL_POINTER(Constants.PROTOCOL_ERROR_NULL_POINTER),
    ERROR_INVALID_LENGTH(Constants.PROTOCOL_ERROR_INVALID_LENGTH),
    ERROR_INVALID_STX(Constants.PROTOCOL_ERROR_INVALID_STX),
    ERROR_LRC_MISMATCH(Constants.PROTOCOL_ERROR_LRC_MISMATCH),
    ERROR_FRAME_TOO_SHORT(Constants.PROTOCOL_ERROR_FRAME_TOO_SHORT),
    ERROR_FRAME_LENGTH_MISMATCH(Constants.PROTOCOL_ERROR_FRAME_LENGTH_MISMATCH),
    ERROR_P3_MISMATCH(Constants.PROTOCOL_ERROR_P3_MISMATCH),
    ERROR_COMMAND_TOO_SHORT(Constants.PROTOCOL_ERROR_COMMAND_TOO_SHORT),
    // Add more as needed
    UNKNOWN(Integer.MIN_VALUE);

    private final int code;

    ParseResult(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static ParseResult fromCode(int code) {
        for (ParseResult r : values()) {
            if (r.code == code) return r;
        }
        return UNKNOWN;
    }
}

