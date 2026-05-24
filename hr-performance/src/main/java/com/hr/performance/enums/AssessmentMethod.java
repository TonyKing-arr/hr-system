package com.hr.performance.enums;

import lombok.Getter;

@Getter
public enum AssessmentMethod {
    KPI("KPI", "关键绩效指标"),
    OKR("OKR", "目标与关键成果"),
    ASSESSMENT_360("360", "360度评估"),
    BSC("BSC", "平衡计分卡"),
    COMPETENCY("COMPETENCY", "能力素质模型");

    private final String code;
    private final String description;

    AssessmentMethod(String code, String description) {
        this.code = code;
        this.description = description;
    }
}