package com.hr.common.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * 雪花ID生成器 - 基于Hutool
 */
public class SnowflakeIdGenerator {

    private static final Snowflake SNOWFLAKE;

    static {
        long workerId = Long.parseLong(
                System.getProperty("snowflake.workerId", "1"));
        long datacenterId = Long.parseLong(
                System.getProperty("snowflake.datacenterId", "1"));
        SNOWFLAKE = IdUtil.getSnowflake(workerId, datacenterId);
    }

    public static long nextId() {
        return SNOWFLAKE.nextId();
    }

    public static String nextIdStr() {
        return SNOWFLAKE.nextIdStr();
    }
}