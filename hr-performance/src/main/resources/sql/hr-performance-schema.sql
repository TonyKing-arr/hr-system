-- ==========================================
-- HR绩效管理模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 绩效计划表
CREATE TABLE performance_plans (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_no         VARCHAR2(100)   NOT NULL,
    plan_name       VARCHAR2(200)   NOT NULL,
    plan_year       NUMBER(4)       NOT NULL,
    plan_cycle      VARCHAR2(20)    DEFAULT 'QUARTERLY',
    start_date      DATE            NOT NULL,
    end_date        DATE            NOT NULL,
    assessment_method VARCHAR2(50)  DEFAULT 'KPI',
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    creator_id      NUMBER(20),
    approval_id     VARCHAR2(100),
    publish_date    DATE,
    close_date      DATE,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_performance_plans PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_plan_no ON performance_plans(plan_no);
CREATE INDEX idx_plan_status ON performance_plans(status);

COMMENT ON TABLE performance_plans IS '绩效计划表';
COMMENT ON COLUMN performance_plans.plan_cycle IS '周期:QUARTERLY/SEMI_ANNUAL/ANNUAL';
COMMENT ON COLUMN performance_plans.assessment_method IS '考核方法:KPI/OKR/360/BSC';

-- 2. KPI指标表
CREATE TABLE kpi_indicators (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    indicator_code  VARCHAR2(100)   NOT NULL,
    indicator_name  VARCHAR2(200)   NOT NULL,
    indicator_type  VARCHAR2(50)    DEFAULT 'QUANTITATIVE',
    unit            VARCHAR2(50),
    target_value    NUMBER(20,2),
    min_value       NUMBER(20,2),
    max_value       NUMBER(20,2),
    weight          NUMBER(5,2),
    data_source     VARCHAR2(500),
    formula         CLOB,
    description     VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_kpi_indicators PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_kpi_code ON kpi_indicators(plan_id, indicator_code);
CREATE INDEX idx_kpi_plan ON kpi_indicators(plan_id);

COMMENT ON TABLE kpi_indicators IS 'KPI指标表';
COMMENT ON COLUMN kpi_indicators.indicator_type IS '类型:QUANTITATIVE/QUALITATIVE';

-- 3. OKR目标表
CREATE TABLE okr_objectives (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    objective_no    VARCHAR2(100)   NOT NULL,
    objective_title VARCHAR2(500)   NOT NULL,
    objective_type  VARCHAR2(50)    DEFAULT 'COMPANY',
    owner_id        NUMBER(20)      NOT NULL,
    parent_id       NUMBER(20),
    confidence      NUMBER(3)       DEFAULT 50,
    progress        NUMBER(5,2)     DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_okr_objectives PRIMARY KEY (id)
);
CREATE INDEX idx_okr_plan ON okr_objectives(plan_id);
CREATE INDEX idx_okr_owner ON okr_objectives(owner_id);

COMMENT ON TABLE okr_objectives IS 'OKR目标表';
COMMENT ON COLUMN okr_objectives.objective_type IS '类型:COMPANY/DEPARTMENT/TEAM/INDIVIDUAL';

-- 4. OKR关键结果表
CREATE TABLE okr_key_results (
    id              NUMBER(20)      NOT NULL,
    objective_id    NUMBER(20)      NOT NULL,
    kr_no           VARCHAR2(100)   NOT NULL,
    kr_description  VARCHAR2(1000)  NOT NULL,
    kr_type         VARCHAR2(50)    DEFAULT 'METRIC',
    target_value    NUMBER(20,2),
    current_value   NUMBER(20,2)    DEFAULT 0,
    unit            VARCHAR2(50),
    weight          NUMBER(5,2),
    confidence      NUMBER(3)       DEFAULT 50,
    progress        NUMBER(5,2)     DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_okr_key_results PRIMARY KEY (id)
);
CREATE INDEX idx_kr_objective ON okr_key_results(objective_id);

COMMENT ON TABLE okr_key_results IS 'OKR关键结果表';

-- 5. 考核结果表
CREATE TABLE assessment_results (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    assessor_id     NUMBER(20)      NOT NULL,
    total_score     NUMBER(5,2),
    grade           VARCHAR2(20),
    level           VARCHAR2(20),
    self_assessment CLOB,
    manager_assessment CLOB,
    peer_assessment CLOB,
    final_assessment CLOB,
    improvement_plan CLOB,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    approval_id     VARCHAR2(100),
    confirm_date    DATE,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_assessment_results PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_assessment_unique ON assessment_results(plan_id, person_id);
CREATE INDEX idx_assessment_plan ON assessment_results(plan_id);
CREATE INDEX idx_assessment_person ON assessment_results(person_id);

COMMENT ON TABLE assessment_results IS '考核结果表';
COMMENT ON COLUMN assessment_results.grade IS '等级:S/A/B/C/D';
COMMENT ON COLUMN assessment_results.level IS '绩效等级:OUTSTANDING/GOOD/AVERAGE/NEEDS_IMPROVEMENT/POOR';

-- 6. 校准记录表
CREATE TABLE calibration_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    calibration_no  VARCHAR2(100)   NOT NULL,
    calibration_name VARCHAR2(200)  NOT NULL,
    calibration_type VARCHAR2(50)   DEFAULT 'FORCE_DISTRIBUTION',
    committee_ids   VARCHAR2(1000),
    meeting_date    DATE,
    meeting_notes   CLOB,
    before_distribution VARCHAR2(1000),
    after_distribution VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_calibration_records PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_calibration_no ON calibration_records(calibration_no);

COMMENT ON TABLE calibration_records IS '校准记录表';
COMMENT ON COLUMN calibration_records.calibration_type IS '类型:FORCE_DISTRIBUTION/PEER_COMPARISON/MANAGER_REVIEW';

-- 7. 绩效结果应用记录表
CREATE TABLE result_applications (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    application_type VARCHAR2(50)   NOT NULL,
    before_value    VARCHAR2(500),
    after_value     VARCHAR2(500),
    application_date DATE,
    approval_id     VARCHAR2(100),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    remark          VARCHAR2(1000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_result_applications PRIMARY KEY (id)
);
CREATE INDEX idx_application_person ON result_applications(person_id);
CREATE INDEX idx_application_type ON result_applications(application_type);

COMMENT ON TABLE result_applications IS '绩效结果应用记录表';
COMMENT ON COLUMN result_applications.application_type IS '类型:SALARY_ADJUSTMENT/PROMOTION/BONUS/TRAINING';

-- 8. 360度评估表
CREATE TABLE assessment_360 (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    assessee_id     NUMBER(20)      NOT NULL,
    assessor_id     NUMBER(20)      NOT NULL,
    relationship    VARCHAR2(50)    NOT NULL,
    questionnaire_id NUMBER(20),
    total_score     NUMBER(5,2),
    feedback        CLOB,
    submit_time     TIMESTAMP,
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_assessment_360 PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_360_unique ON assessment_360(plan_id, assessee_id, assessor_id);
CREATE INDEX idx_360_assessee ON assessment_360(assessee_id);

COMMENT ON TABLE assessment_360 IS '360度评估表';
COMMENT ON COLUMN assessment_360.relationship IS '关系:SELF/SUPERIOR/PEER/SUBORDINATE/CLIENT';

-- 9. 绩效面谈记录表
CREATE TABLE performance_interviews (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    interviewer_id  NUMBER(20)      NOT NULL,
    interview_date  DATE,
    interview_notes CLOB,
    agreed_actions  CLOB,
    next_review_date DATE,
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_performance_interviews PRIMARY KEY (id)
);
CREATE INDEX idx_interview_person ON performance_interviews(person_id);

COMMENT ON TABLE performance_interviews IS '绩效面谈记录表';

-- 10. 绩效申诉表
CREATE TABLE performance_appeals (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    appeal_reason   CLOB            NOT NULL,
    appeal_date     DATE            NOT NULL,
    appeal_status   VARCHAR2(20)    DEFAULT 'PENDING',
    handler_id      NUMBER(20),
    handle_date     DATE,
    handle_result   CLOB,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_performance_appeals PRIMARY KEY (id)
);
CREATE INDEX idx_appeal_person ON performance_appeals(person_id);

COMMENT ON TABLE performance_appeals IS '绩效申诉表';
