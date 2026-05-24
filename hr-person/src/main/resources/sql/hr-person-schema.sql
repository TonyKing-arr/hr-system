-- ==========================================
-- HR人员信息模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 人员基本信息表
CREATE TABLE persons (
    id                  NUMBER(20)      NOT NULL,
    tenant_id           VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    employee_no         VARCHAR2(50)    NOT NULL,
    name                VARCHAR2(100)   NOT NULL,
    former_name         VARCHAR2(100),
    gender              VARCHAR2(2),
    birth_date          DATE,
    id_card_no          VARCHAR2(18),
    ethnicity           VARCHAR2(50),
    native_place        VARCHAR2(200),
    political_status    VARCHAR2(50),
    marital_status      VARCHAR2(20),
    mobile              VARCHAR2(20),
    email               VARCHAR2(200),
    highest_education   VARCHAR2(50),
    graduate_school     VARCHAR2(200),
    major               VARCHAR2(200),
    entry_date          DATE,
    regular_date        DATE,
    resign_date         DATE,
    status              VARCHAR2(20)    DEFAULT 'ONBOARDING',
    org_id              NUMBER(20),
    post_id             NUMBER(20),
    superior_id         NUMBER(20),
    employee_type       VARCHAR2(20),
    contract_type       VARCHAR2(20),
    contract_end_date   DATE,
    probation_months    NUMBER(2),
    emergency_contact   VARCHAR2(100),
    emergency_phone     VARCHAR2(20),
    remark              VARCHAR2(2000),
    create_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted          NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_persons PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_persons_emp_no ON persons(tenant_id, employee_no);
CREATE INDEX idx_persons_org ON persons(org_id);
CREATE INDEX idx_persons_status ON persons(tenant_id, status);
CREATE INDEX idx_persons_name ON persons(name);
CREATE INDEX idx_persons_mobile ON persons(mobile);

COMMENT ON TABLE persons IS '人员基本信息表';
COMMENT ON COLUMN persons.status IS '状态:ONBOARDING/ACTIVE/SUSPENDED/RESIGNED';
COMMENT ON COLUMN persons.employee_type IS '员工类型:REGULAR/CONTRACT/INTERN/OUTSOURCE';

-- 2. 教育经历表
CREATE TABLE person_educations (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    school_name     VARCHAR2(200)   NOT NULL,
    major           VARCHAR2(200),
    degree          VARCHAR2(50),
    education_type  VARCHAR2(20),
    start_date      DATE,
    end_date        DATE,
    is_highest      NUMBER(1)       DEFAULT 0,
    certificate_no  VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_educations PRIMARY KEY (id)
);
CREATE INDEX idx_edu_person ON person_educations(person_id);

COMMENT ON TABLE person_educations IS '教育经历表';

-- 3. 工作经历表
CREATE TABLE person_work_exps (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    company_name    VARCHAR2(200)   NOT NULL,
    position        VARCHAR2(100),
    department      VARCHAR2(200),
    start_date      DATE,
    end_date        DATE,
    reference_name  VARCHAR2(100),
    reference_phone VARCHAR2(20),
    resign_reason   VARCHAR2(500),
    description     CLOB,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_work_exps PRIMARY KEY (id)
);
CREATE INDEX idx_work_person ON person_work_exps(person_id);

COMMENT ON TABLE person_work_exps IS '工作经历表';

-- 4. 家庭成员表
CREATE TABLE person_families (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    name            VARCHAR2(100)   NOT NULL,
    relationship    VARCHAR2(50),
    phone           VARCHAR2(20),
    company         VARCHAR2(200),
    position        VARCHAR2(100),
    remark          VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_families PRIMARY KEY (id)
);
CREATE INDEX idx_family_person ON person_families(person_id);

COMMENT ON TABLE person_families IS '家庭成员表';

-- 5. 人员异动记录表
CREATE TABLE person_changes (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    change_type     VARCHAR2(30)    NOT NULL,
    from_org_id     NUMBER(20),
    to_org_id       NUMBER(20),
    from_post_id    NUMBER(20),
    to_post_id      NUMBER(20),
    from_grade      VARCHAR2(20),
    to_grade        VARCHAR2(20),
    effective_date  DATE            NOT NULL,
    reason          VARCHAR2(1000),
    approval_id     VARCHAR2(100),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    operator_id     NUMBER(20),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_changes PRIMARY KEY (id)
);
CREATE INDEX idx_change_person ON person_changes(person_id, effective_date);
CREATE INDEX idx_change_type ON person_changes(tenant_id, change_type);

COMMENT ON TABLE person_changes IS '人员异动记录表';
COMMENT ON COLUMN person_changes.change_type IS '异动类型:ONBOARDING/RESIGNATION/TRANSFER/PROMOTION/DEMOTION/SECONDMENT/PROBATION/CONTRACT_RENEW/SALARY_ADJUST/STATUS_CHANGE';

-- 6. 合同信息表
CREATE TABLE person_contracts (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    contract_no     VARCHAR2(100)   NOT NULL,
    contract_type   VARCHAR2(20),
    start_date      DATE            NOT NULL,
    end_date        DATE,
    sign_date       DATE,
    contract_term   NUMBER(4,1),
    is_unlimited    NUMBER(1)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    attachment_path VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_contracts PRIMARY KEY (id)
);
CREATE INDEX idx_contract_person ON person_contracts(person_id);

COMMENT ON TABLE person_contracts IS '合同信息表';

-- 7. 证书/资质表
CREATE TABLE person_certificates (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    cert_name       VARCHAR2(200)   NOT NULL,
    cert_type       VARCHAR2(50),
    issuing_authority VARCHAR2(200),
    cert_no         VARCHAR2(100),
    issue_date      DATE,
    expiry_date     DATE,
    attachment_path VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_person_certs PRIMARY KEY (id)
);
CREATE INDEX idx_cert_person ON person_certificates(person_id);

COMMENT ON TABLE person_certificates IS '证书/资质表';

-- 8. 入职流程表
CREATE TABLE onboarding_processes (
    id              NUMBER(20)      NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    process_status  VARCHAR2(30)    DEFAULT 'INFO_COLLECT',
    current_step    VARCHAR2(50),
    step_results    CLOB,
    expected_date   DATE,
    actual_date     DATE,
    handler_id      NUMBER(20),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_onboarding PRIMARY KEY (id)
);
CREATE INDEX idx_onboard_person ON onboarding_processes(person_id);

COMMENT ON TABLE onboarding_processes IS '入职流程表';
COMMENT ON COLUMN onboarding_processes.process_status IS '流程状态:INFO_COLLECT/APPROVAL/ACCOUNT_SETUP/EQUIPMENT/ONBOARDED';
