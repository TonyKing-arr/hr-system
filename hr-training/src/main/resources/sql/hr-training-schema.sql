-- ==========================================
-- HR培训·继任·报表模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 课程表
CREATE TABLE courses (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    course_code     VARCHAR2(100)   NOT NULL,
    course_name     VARCHAR2(200)   NOT NULL,
    course_type     VARCHAR2(50)    DEFAULT 'ONLINE',
    category        VARCHAR2(100),
    description     CLOB,
    target_audience VARCHAR2(500),
    duration        NUMBER(5),
    credit          NUMBER(5,2),
    instructor      VARCHAR2(200),
    location        VARCHAR2(500),
    start_date      DATE,
    end_date        DATE,
    max_participants NUMBER(5),
    enrolled_count  NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_courses PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_course_code ON courses(tenant_id, course_code);
CREATE INDEX idx_course_status ON courses(status);

COMMENT ON TABLE courses IS '课程表';
COMMENT ON COLUMN courses.course_type IS '类型:ONLINE/OFFLINE/BLENDED';
COMMENT ON COLUMN courses.status IS '状态:DRAFT/PUBLISHED/IN_PROGRESS/COMPLETED/CANCELLED';

-- 2. 学分记录表
CREATE TABLE credit_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    course_id       NUMBER(20)      NOT NULL,
    credit_type     VARCHAR2(50)    DEFAULT 'TRAINING',
    credit_amount   NUMBER(5,2)     NOT NULL,
    credit_date     DATE            NOT NULL,
    credit_year     NUMBER(4)       NOT NULL,
    remark          VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_credit_records PRIMARY KEY (id)
);
CREATE INDEX idx_credit_person ON credit_records(person_id, credit_year);
CREATE INDEX idx_credit_course ON credit_records(course_id);

COMMENT ON TABLE credit_records IS '学分记录表';
COMMENT ON COLUMN credit_records.credit_type IS '类型:TRAINING/CERTIFICATION/EXPERIENCE';

-- 3. 人才九宫格表
CREATE TABLE talent_matrix (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    matrix_year     NUMBER(4)       NOT NULL,
    performance_level VARCHAR2(20)  NOT NULL,
    potential_level VARCHAR2(20)    NOT NULL,
    matrix_position VARCHAR2(20)    NOT NULL,
    review_date     DATE            NOT NULL,
    reviewer_id     NUMBER(20)      NOT NULL,
    review_notes    CLOB,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_talent_matrix PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_talent_person_year ON talent_matrix(person_id, matrix_year);
CREATE INDEX idx_talent_matrix ON talent_matrix(performance_level, potential_level);

COMMENT ON TABLE talent_matrix IS '人才九宫格表';
COMMENT ON COLUMN talent_matrix.performance_level IS '绩效水平:HIGH/MEDIUM/LOW';
COMMENT ON COLUMN talent_matrix.potential_level IS '潜力水平:HIGH/MEDIUM/LOW';
COMMENT ON COLUMN talent_matrix.matrix_position IS '九宫格位置:A1/A2/A3/B1/B2/B3/C1/C2/C3';

-- 4. 继任计划表
CREATE TABLE succession_plans (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_no         VARCHAR2(100)   NOT NULL,
    plan_name       VARCHAR2(200)   NOT NULL,
    target_position VARCHAR2(200)   NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    critical_level  VARCHAR2(20)    DEFAULT 'MEDIUM',
    successor_count NUMBER(3)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    creator_id      NUMBER(20),
    approval_id     VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_succession_plans PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_succession_plan_no ON succession_plans(plan_no);
CREATE INDEX idx_succession_status ON succession_plans(status);

COMMENT ON TABLE succession_plans IS '继任计划表';
COMMENT ON COLUMN succession_plans.critical_level IS '关键程度:HIGH/MEDIUM/LOW';

-- 5. 继任候选人表
CREATE TABLE succession_candidates (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    plan_id         NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    candidate_order NUMBER(2)       NOT NULL,
    readiness_level VARCHAR2(20)    DEFAULT 'LOW',
    development_plan CLOB,
    expected_ready_date DATE,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_succession_candidates PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_candidate_plan_person ON succession_candidates(plan_id, person_id);
CREATE INDEX idx_candidate_plan ON succession_candidates(plan_id);

COMMENT ON TABLE succession_candidates IS '继任候选人表';
COMMENT ON COLUMN succession_candidates.readiness_level IS '就绪度:HIGH/MEDIUM/LOW';

-- 6. 发展计划表
CREATE TABLE development_plans (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    plan_year       NUMBER(4)       NOT NULL,
    plan_type       VARCHAR2(50)    DEFAULT 'CAREER',
    development_goals CLOB,
    action_items    CLOB,
    start_date      DATE,
    end_date        DATE,
    progress        NUMBER(5,2)     DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    supervisor_id   NUMBER(20),
    approval_id     VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_development_plans PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_development_person_year ON development_plans(person_id, plan_year);
CREATE INDEX idx_development_status ON development_plans(status);

COMMENT ON TABLE development_plans IS '发展计划表';
COMMENT ON COLUMN development_plans.plan_type IS '类型:CAREER/SKILL/PERFORMANCE';

-- 7. 培训需求调研表
CREATE TABLE training_needs (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    survey_no       VARCHAR2(100)   NOT NULL,
    survey_name     VARCHAR2(200)   NOT NULL,
    survey_year     NUMBER(4)       NOT NULL,
    target_orgs     VARCHAR2(1000),
    start_date      DATE,
    end_date        DATE,
    response_count  NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_training_needs PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_training_survey_no ON training_needs(survey_no);

COMMENT ON TABLE training_needs IS '培训需求调研表';

-- 8. 培训评估表
CREATE TABLE training_evaluations (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    course_id       NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    evaluation_date DATE            NOT NULL,
    overall_score   NUMBER(5,2),
    content_score   NUMBER(5,2),
    instructor_score NUMBER(5,2),
    facility_score  NUMBER(5,2),
    feedback        CLOB,
    suggestions     CLOB,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_training_evaluations PRIMARY KEY (id)
);
CREATE INDEX idx_evaluation_course ON training_evaluations(course_id);
CREATE INDEX idx_evaluation_person ON training_evaluations(person_id);

COMMENT ON TABLE training_evaluations IS '培训评估表';

-- 9. 报表定义表
CREATE TABLE report_definitions (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    report_code     VARCHAR2(100)   NOT NULL,
    report_name     VARCHAR2(200)   NOT NULL,
    report_type     VARCHAR2(50)    DEFAULT 'STANDARD',
    category        VARCHAR2(100),
    description     VARCHAR2(1000),
    data_source     CLOB,
    parameters      CLOB,
    schedule_cron   VARCHAR2(100),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_report_definitions PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_report_code ON report_definitions(tenant_id, report_code);

COMMENT ON TABLE report_definitions IS '报表定义表';
COMMENT ON COLUMN report_definitions.report_type IS '类型:STANDARD/ADHOC/REALTIME';

-- 10. 报表执行记录表
CREATE TABLE report_executions (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    report_id       NUMBER(20)      NOT NULL,
    execution_time  TIMESTAMP       NOT NULL,
    parameters      CLOB,
    result_count    NUMBER(10),
    file_path       VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    error_message   VARCHAR2(2000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_report_executions PRIMARY KEY (id)
);
CREATE INDEX idx_execution_report ON report_executions(report_id);
CREATE INDEX idx_execution_status ON report_executions(status);

COMMENT ON TABLE report_executions IS '报表执行记录表';
