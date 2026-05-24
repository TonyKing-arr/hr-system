-- ==========================================
-- HR考勤排班模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 班次模板表
CREATE TABLE shifts (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    shift_code      VARCHAR2(100)   NOT NULL,
    shift_name      VARCHAR2(200)   NOT NULL,
    start_time      VARCHAR2(10)    NOT NULL,
    end_time        VARCHAR2(10)    NOT NULL,
    work_hours      NUMBER(5,2),
    rest_start      VARCHAR2(10),
    rest_end        VARCHAR2(10),
    allow_late      NUMBER(5)       DEFAULT 0,
    allow_early     NUMBER(5)       DEFAULT 0,
    flex_flag       NUMBER(1)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_shifts PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_shifts_code ON shifts(tenant_id, shift_code);

COMMENT ON TABLE shifts IS '班次模板表';
COMMENT ON COLUMN shifts.allow_late IS '允许迟到分钟数';
COMMENT ON COLUMN shifts.allow_early IS '允许早退分钟数';
COMMENT ON COLUMN shifts.flex_flag IS '是否弹性工作制';

-- 2. 排班表
CREATE TABLE schedules (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    org_id          NUMBER(20),
    shift_id        NUMBER(20)      NOT NULL,
    schedule_date   DATE            NOT NULL,
    is_holiday      NUMBER(1)       DEFAULT 0,
    holiday_name    VARCHAR2(200),
    remark          VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_schedules PRIMARY KEY (id)
);
CREATE INDEX idx_schedules_person ON schedules(person_id, schedule_date);
CREATE INDEX idx_schedules_date ON schedules(tenant_id, schedule_date);
CREATE UNIQUE INDEX uk_schedules_person_date ON schedules(person_id, schedule_date);

COMMENT ON TABLE schedules IS '排班表';

-- 3. 打卡记录表（按月分区）
CREATE TABLE attendance_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    record_date     DATE            NOT NULL,
    clock_in        TIMESTAMP,
    clock_out       TIMESTAMP,
    clock_in_type   VARCHAR2(20),
    clock_out_type  VARCHAR2(20),
    clock_in_location VARCHAR2(500),
    clock_out_location VARCHAR2(500),
    clock_in_device VARCHAR2(100),
    clock_out_device VARCHAR2(100),
    is_normal       NUMBER(1)       DEFAULT 1,
    remark          VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_attendance_records PRIMARY KEY (id)
) PARTITION BY RANGE (record_date) INTERVAL (NUMTOYMINTERVAL(1, 'MONTH')) (
    PARTITION p_202501 VALUES LESS THAN (TO_DATE('2025-02-01', 'YYYY-MM-DD')),
    PARTITION p_202502 VALUES LESS THAN (TO_DATE('2025-03-01', 'YYYY-MM-DD')),
    PARTITION p_202503 VALUES LESS THAN (TO_DATE('2025-04-01', 'YYYY-MM-DD'))
);
CREATE INDEX idx_ar_person ON attendance_records(person_id, record_date);
CREATE INDEX idx_ar_date ON attendance_records(record_date);

COMMENT ON TABLE attendance_records IS '打卡记录表（按月分区）';

-- 4. 日考勤结果表
CREATE TABLE daily_attendances (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    attendance_date DATE            NOT NULL,
    shift_id        NUMBER(20),
    schedule_start  VARCHAR2(10),
    schedule_end    VARCHAR2(10),
    clock_in        TIMESTAMP,
    clock_out       TIMESTAMP,
    status          VARCHAR2(20)    NOT NULL,
    late_minutes    NUMBER(5)       DEFAULT 0,
    early_minutes   NUMBER(5)       DEFAULT 0,
    overtime_hours  NUMBER(5,2)     DEFAULT 0,
    absence_hours   NUMBER(5,2)     DEFAULT 0,
    calc_status     VARCHAR2(20)    DEFAULT 'PENDING',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_daily_attendances PRIMARY KEY (id)
) PARTITION BY RANGE (attendance_date) INTERVAL (NUMTOYMINTERVAL(1, 'MONTH')) (
    PARTITION p_202501 VALUES LESS THAN (TO_DATE('2025-02-01', 'YYYY-MM-DD')),
    PARTITION p_202502 VALUES LESS THAN (TO_DATE('2025-03-01', 'YYYY-MM-DD'))
);
CREATE INDEX idx_da_person ON daily_attendances(person_id, attendance_date);
CREATE UNIQUE INDEX uk_da_person_date ON daily_attendances(person_id, attendance_date);

COMMENT ON TABLE daily_attendances IS '日考勤结果表（按月分区）';
COMMENT ON COLUMN daily_attendances.status IS '状态:NORMAL/LATE/EARLY/LATE_EARLY/ABSENCE/HOLIDAY/LEAVE';
COMMENT ON COLUMN daily_attendances.calc_status IS '计算状态:PENDING/CALCULATED/LOCKED';

-- 5. 月考勤汇总表
CREATE TABLE monthly_attendances (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    attendance_month VARCHAR2(10)   NOT NULL,
    work_days       NUMBER(5)       DEFAULT 0,
    attendance_days NUMBER(5)       DEFAULT 0,
    absence_days    NUMBER(5)       DEFAULT 0,
    leave_days      NUMBER(5)       DEFAULT 0,
    late_count      NUMBER(5)       DEFAULT 0,
    early_count     NUMBER(5)       DEFAULT 0,
    overtime_hours  NUMBER(8,2)     DEFAULT 0,
    annual_leave_used NUMBER(5)     DEFAULT 0,
    sick_leave_used NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    lock_time       TIMESTAMP,
    lock_operator   VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_monthly_attendances PRIMARY KEY (id)
);
CREATE INDEX idx_ma_person ON monthly_attendances(person_id, attendance_month);
CREATE UNIQUE INDEX uk_ma_person_month ON monthly_attendances(person_id, attendance_month);

COMMENT ON TABLE monthly_attendances IS '月考勤汇总表';
COMMENT ON COLUMN monthly_attendances.status IS '状态:PENDING/CALCULATED/LOCKED/SENT_TO_SALARY';

-- 6. 请假申请表
CREATE TABLE leave_requests (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    leave_type      VARCHAR2(50)    NOT NULL,
    start_date      DATE            NOT NULL,
    end_date        DATE            NOT NULL,
    start_time      VARCHAR2(10),
    end_time        VARCHAR2(10),
    leave_days      NUMBER(5,2)     NOT NULL,
    leave_hours     NUMBER(5,2),
    reason          CLOB,
    attachment_urls VARCHAR2(2000),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    approval_id     VARCHAR2(100),
    approver_id     NUMBER(20),
    approve_time    TIMESTAMP,
    approve_comment VARCHAR2(1000),
    cancel_reason   VARCHAR2(1000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_leave_requests PRIMARY KEY (id)
);
CREATE INDEX idx_lr_person ON leave_requests(person_id, start_date);
CREATE INDEX idx_lr_status ON leave_requests(status);

COMMENT ON TABLE leave_requests IS '请假申请表';
COMMENT ON COLUMN leave_requests.leave_type IS '类型:ANNUAL/SICK/AFFAIR/MARRIAGE/MATERNITY/BEREAVEMENT';

-- 7. 加班申请表
CREATE TABLE overtime_requests (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    overtime_date   DATE            NOT NULL,
    start_time      VARCHAR2(10)    NOT NULL,
    end_time        VARCHAR2(10)    NOT NULL,
    overtime_hours  NUMBER(5,2)     NOT NULL,
    overtime_type   VARCHAR2(50)    NOT NULL,
    reason          VARCHAR2(2000),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    approval_id     VARCHAR2(100),
    approve_time    TIMESTAMP,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_overtime_requests PRIMARY KEY (id)
);
CREATE INDEX idx_or_person ON overtime_requests(person_id, overtime_date);

COMMENT ON TABLE overtime_requests IS '加班申请表';
COMMENT ON COLUMN overtime_requests.overtime_type IS '类型:WEEKDAY/WEEKEND/HOLIDAY';

-- 8. 假期额度表
CREATE TABLE leave_quotas (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    leave_type      VARCHAR2(50)    NOT NULL,
    quota_year      NUMBER(4)       NOT NULL,
    total_days      NUMBER(5,2)     NOT NULL,
    used_days       NUMBER(5,2)     DEFAULT 0,
    remaining_days  NUMBER(5,2)     NOT NULL,
    frozen_days     NUMBER(5,2)     DEFAULT 0,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_leave_quotas PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_lq_person_type ON leave_quotas(person_id, leave_type, quota_year);

COMMENT ON TABLE leave_quotas IS '假期额度表';

-- 9. 考勤规则配置表
CREATE TABLE attendance_rules (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    rule_code       VARCHAR2(100)   NOT NULL,
    rule_name       VARCHAR2(200)   NOT NULL,
    rule_type       VARCHAR2(50)    NOT NULL,
    rule_value      VARCHAR2(500)   NOT NULL,
    org_id          NUMBER(20),
    effective_date  DATE            NOT NULL,
    expiry_date     DATE,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_attendance_rules PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_rules_code ON attendance_rules(tenant_id, rule_code);

COMMENT ON TABLE attendance_rules IS '考勤规则配置表';
COMMENT ON COLUMN attendance_rules.rule_type IS '类型:LATE/EARLY/ABSENCE/OVERTIME/LEAVE';

-- 10. 补打卡申请表
CREATE TABLE makeup_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id       NUMBER(20)      NOT NULL,
    record_date     DATE            NOT NULL,
    makeup_type     VARCHAR2(20)    NOT NULL,
    makeup_time     TIMESTAMP       NOT NULL,
    reason          VARCHAR2(2000),
    status          VARCHAR2(20)    DEFAULT 'PENDING',
    approval_id     VARCHAR2(100),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_makeup_records PRIMARY KEY (id)
);
CREATE INDEX idx_mr_person ON makeup_records(person_id, record_date);

COMMENT ON TABLE makeup_records IS '补打卡申请表';
COMMENT ON COLUMN makeup_records.makeup_type IS '类型:CLOCK_IN/CLOCK_OUT';
