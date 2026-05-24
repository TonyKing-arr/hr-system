package com.hr.person.enums;

import lombok.Getter;

/**
 * 人员异动类型枚举（10种）
 */
@Getter
public enum ChangeType {

    ONBOARDING("ONBOARDING", "入职"),
    RESIGNATION("RESIGNATION", "离职"),
    TRANSFER("TRANSFER", "调动"),
    PROMOTION("PROMOTION", "晋升"),
    DEMOTION("DEMOTION", "降级"),
    SECONDMENT("SECONDMENT", "借调"),
    PROBATION("PROBATION", "转正"),
    CONTRACT_RENEW("CONTRACT_RENEW", "合同续签"),
    SALARY_ADJUST("SALARY_ADJUST", "调薪"),
    STATUS_CHANGE("STATUS_CHANGE", "状态变更");

    private final String code;
    private final String description;

    ChangeType(String code, String description) {
        this.code = code;
        this.description = description;
    }
}