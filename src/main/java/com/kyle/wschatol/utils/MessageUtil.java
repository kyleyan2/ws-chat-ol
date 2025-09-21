package com.kyle.wschatol.utils;

/**
 * @author 25385
 * @version 1.0
 * @since 2025/9/21
 */
public class MessageUtil {

    // 仅演示，实际情况自定义即可
    public static String getMessage(boolean isSystemMsg, String fromName, Object message) {
        return "{\"isSystemMsg\": " + isSystemMsg + ", \"fromName\": \"" + fromName + "\", \"message\": \"" + message + "\"}";
    }

}
