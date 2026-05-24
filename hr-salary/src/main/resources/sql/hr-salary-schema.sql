-- ==========================================
-- HR薪酬核算模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 薪资组表
CREATE TABLE salary_groups (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    group_code      VARCHAR2(100)   NOT NULL,
    group_name      VARCHAR2(200)   NOT NULL,
    description     VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    currency        VARCHAR2(10)    DEFAULT 'CNY',
    pay_cycle       VARCHAR2(20)    DEFAULT 'MONTHLY',
    pay_day         VARCHAR2(10),
    tax_policy      VARCHAR2(100),
    social_policy   VARCHAR2(100),
    fund_policy     VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_groups PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_salary_groups_code ON salary_groups(tenant_id, group_code);

COMMENT ON TABLE salary_groups IS '薪资组表';
COMMENT ON COLUMN salary_groups.pay_cycle IS '发薪周期:MONTHLY/BIWEEKLY/WEEKLY';
COMMENT ON COLUMN salary_groups.tax_policy IS '个税政策编码';

-- 2. 薪资项目表
CREATE TABLE salary_items (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    item_code       VARCHAR2(100)   NOT NULL,
    item_name       VARCHAR2(200)   NOT NULL,
    category        VARCHAR2(50)    NOT NULL,
    direction       VARCHAR2(10)    DEFAULT 'ADD',
    data_source     VARCHAR2(50),
    formula         VARCHAR2(1000),
    unit            VARCHAR2(20),
    default_value   NUMBER(20,2),
    is_system       NUMBER(1)       DEFAULT 0,
    is_visible      NUMBER(1)       DEFAULT 1,
    sort_order      NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_items PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_salary_items_code ON salary_items(tenant_id, item_code);
CREATE INDEX idx_salary_items_category ON salary_items(category);

COMMENT ON TABLE salary_items IS '薪资项目表';
COMMENT ON COLUMN salary_items.category IS '类别:BASE/POSITION/PERFORMANCE/ALLOWANCE/BONUS/DEDUCTION';
COMMENT ON COLUMN salary_items.direction IS '方向:ADD/SUBTRACT';

-- 3. 计算公式表
CREATE TABLE salary_formulas (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    formula_code    VARCHAR2(100)   NOT NULL,
    formula_name    VARCHAR2(200)   NOT NULL,
    expression      CLOB            NOT NULL,
    description     VARCHAR2(1000),
    parameters      VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_formulas PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_salary_formulas_code ON salary_formulas(tenant_id, formula_code);

COMMENT ON TABLE salary_formulas IS '计算公式表';

-- 4. 薪资计算结果表（按租户分区）
CREATE TABLE salary_results (
    id                  NUMBER(20)      NOT NULL,
    tenant_id           VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id           NUMBER(20)      NOT NULL,
    salary_group_id     NUMBER(20)      NOT NULL,
    salary_period       VARCHAR2(20)    NOT NULL,
    pay_date            DATE            NOT NULL,
    status              VARCHAR2(20)    DEFAULT 'CALCULATED',
    base_salary         NUMBER(20,2)    DEFAULT 0,
    position_salary     NUMBER(20,2)    DEFAULT 0,
    performance_salary  NUMBER(20,2)    DEFAULT 0,
    allowance           NUMBER(20,2)    DEFAULT 0,
    overtime_pay        NUMBER(20,2)    DEFAULT 0,
    bonus               NUMBER(20,2)    DEFAULT 0,
    deduction           NUMBER(20,2)    DEFAULT 0,
    taxable_income      NUMBER(20,2)    DEFAULT 0,
    tax                 NUMBER(20,2)    DEFAULT 0,
    social_insurance    NUMBER(20,2)    DEFAULT 0,
    housing_fund        NUMBER(20,2)    DEFAULT 0,
    net_salary          NUMBER(20,2)    DEFAULT 0,
    approval_id         VARCHAR2(100),
    remark              VARCHAR2(2000),
    create_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted          NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_results PRIMARY KEY (id)
) PARTITION BY LIST (tenant_id) (
    PARTITION p_default VALUES ('DEFAULT'),
    PARTITION p_tenant1 VALUES ('TENANT1'),
    PARTITION p_tenant2 VALUES ('TENANT2')
);
CREATE INDEX idx_salary_results_person ON salary_results(person_id, salary_period);
CREATE INDEX idx_salary_results_period ON salary_results(tenant_id, salary_period);
CREATE INDEX idx_salary_results_status ON salary_results(status);

COMMENT ON TABLE salary_results IS '薪资计算结果表（按租户分区）';
COMMENT ON COLUMN salary_results.salary_period IS '薪资期间:YYYY-MM';
COMMENT ON COLUMN salary_results.status IS '状态:CALCULATED/APPROVED/PAID';

-- 5. 薪资批处理表
CREATE TABLE salary_batches (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    batch_no        VARCHAR2(100)   NOT NULL,
    salary_period   VARCHAR2(20)    NOT NULL,
    pay_date        DATE            NOT NULL,
    total_count     NUMBER(10)      DEFAULT 0,
    success_count   NUMBER(10)      DEFAULT 0,
    fail_count      NUMBER(10)      DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    operator_id     VARCHAR2(100),
    start_time      TIMESTAMP,
    end_time        TIMESTAMP,
    remark          VARCHAR2(2000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_batches PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_salary_batches_no ON salary_batches(batch_no);

COMMENT ON TABLE salary_batches IS '薪资批处理表';
COMMENT ON COLUMN salary_batches.status IS '状态:PENDING/PROCESSING/COMPLETED/FAILED';

-- 6. 个税累计预扣表
CREATE TABLE tax_cumulative_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    tax_year        NUMBER(4)       NOT NULL,
    cumulative_income NUMBER(20,2)  DEFAULT 0,
    cumulative_deduction NUMBER(20,2) DEFAULT 0,
    cumulative_tax  NUMBER(20,2)    DEFAULT 0,
    last_calc_date  DATE,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_tax_cumulative PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_tax_cumulative_person ON tax_cumulative_records(person_id, tax_year);

COMMENT ON TABLE tax_cumulative_records IS '个税累计预扣表';

-- 7. 社保公积金缴纳记录表
CREATE TABLE social_fund_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    social_period   VARCHAR2(20)    NOT NULL,
    base_amount     NUMBER(20,2)    DEFAULT 0,
    pension_company NUMBER(20,2)    DEFAULT 0,
    pension_personal NUMBER(20,2)   DEFAULT 0,
    medical_company NUMBER(20,2)    DEFAULT 0,
    medical_personal NUMBER(20,2)   DEFAULT 0,
    unemployment_company NUMBER(20,2) DEFAULT 0,
    unemployment_personal NUMBER(20,2) DEFAULT 0,
    injury_company  NUMBER(20,2)    DEFAULT 0,
    maternity_company NUMBER(20,2)  DEFAULT 0,
    fund_company    NUMBER(20,2)    DEFAULT 0,
    fund_personal   NUMBER(20,2)    DEFAULT 0,
    total_company   NUMBER(20,2)    DEFAULT 0,
    total_personal  NUMBER(20,2)    DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_social_fund PRIMARY KEY (id)
);
CREATE INDEX idx_social_person ON social_fund_records(person_id, social_period);

COMMENT ON TABLE social_fund_records IS '社保公积金缴纳记录表';

-- 8. 薪资发放记录表
CREATE TABLE salary_payments (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    salary_period   VARCHAR2(20)    NOT NULL,
    pay_date        DATE            NOT NULL,
    pay_amount      NUMBER(20,2)    NOT NULL,
    pay_method      VARCHAR2(50),
    bank_account    VARCHAR2(100),
    transaction_no  VARCHAR2(100),
    pay_status      VARCHAR2(20)    DEFAULT 'PENDING',
    operator_id     VARCHAR2(100),
    remark          VARCHAR2(2000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_payments PRIMARY KEY (id)
);
CREATE INDEX idx_payment_person ON salary_payments(person_id, salary_period);
CREATE INDEX idx_payment_period ON salary_payments(tenant_id, salary_period);

COMMENT ON TABLE salary_payments IS '薪资发放记录表';

-- 9. 薪资项目明细表
CREATE TABLE salary_item_details (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    salary_period   VARCHAR2(20)    NOT NULL,
    item_code       VARCHAR2(100)   NOT NULL,
    item_value      NUMBER(20,2)    NOT NULL,
    data_source     VARCHAR2(100),
    remark          VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_item_details PRIMARY KEY (id)
);
CREATE INDEX idx_item_detail_person ON salary_item_details(person_id, salary_period);
CREATE INDEX idx_item_detail_item ON salary_item_details(item_code);

COMMENT ON TABLE salary_item_details IS '薪资项目明细表';

-- 10. 薪资调整记录表
CREATE TABLE salary_adjustments (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    adjust_date     DATE            NOT NULL,
    adjust_type     VARCHAR2(50)    NOT NULL,
    before_amount   NUMBER(20,2),
    after_amount    NUMBER(20,2),
    reason          VARCHAR2(1000),
    approval_id     VARCHAR2(100),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    operator_id     VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_salary_adjustments PRIMARY KEY (id)
);
CREATE INDEX idx_adjust_person ON salary_adjustments(person_id, adjust_date);

COMMENT ON TABLE salary_adjustments IS '薪资调整记录表';
