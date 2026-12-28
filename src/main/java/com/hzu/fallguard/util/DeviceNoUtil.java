package com.hzu.fallguard.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.util.Date;

/**
 * 设备编号与时间处理工具。
 */
public class DeviceNoUtil {

    public static final String DEVICE_NO_PATTERN = "^RD-[A-Z]{2}-\\d{3}$";
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private DeviceNoUtil() {
    }

    public static boolean isValidDeviceNo(String deviceNo) {
        return StringUtils.isNotBlank(deviceNo) && deviceNo.matches(DEVICE_NO_PATTERN);
    }

    public static String normalize(String deviceNo) {
        return StringUtils.upperCase(StringUtils.trimToEmpty(deviceNo));
    }

    public static String formatDateTime(Date date) {
        return date == null ? StringUtils.EMPTY : DateFormatUtils.format(date, DATETIME_PATTERN);
    }

    public static Date parseDateTime(String text) throws ParseException {
        return StringUtils.isBlank(text) ? null : DateUtils.parseDate(text, DATETIME_PATTERN);
    }
}
