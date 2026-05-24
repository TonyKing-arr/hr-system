package com.hr.common.config;

import com.alibaba.druid.pool.DruidDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源配置
 */
@Slf4j
public class DynamicDataSourceConfig extends AbstractRoutingDataSource {

    private static final ThreadLocal<String> CONTEXT_HOLDER = new ThreadLocal<>();

    public DynamicDataSourceConfig(DataSource defaultDataSource, Map<String, DataSource> targetDataSources) {
        Map<Object, Object> dataSourceMap = new HashMap<>(targetDataSources);
        super.setDefaultTargetDataSource(defaultDataSource);
        super.setTargetDataSources(dataSourceMap);
        super.afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String ds = CONTEXT_HOLDER.get();
        return ds != null ? ds : "primary";
    }

    public static void setDataSource(String ds) {
        CONTEXT_HOLDER.set(ds);
    }

    public static void clearDataSource() {
        CONTEXT_HOLDER.remove();
    }
}