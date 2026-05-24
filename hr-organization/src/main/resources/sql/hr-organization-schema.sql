-- ==========================================
-- HR组织架构模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 组织单元表（时态表）
CREATE TABLE org_units (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    org_code        VARCHAR2(100)   NOT NULL,
    org_name        VARCHAR2(200)   NOT NULL,
    org_type        VARCHAR2(20)    NOT NULL,
    parent_id       NUMBER(20),
    org_level       NUMBER(3),
    full_path       VARCHAR2(2000),
    manager_id      NUMBER(20),
    headcount       NUMBER(5)       DEFAULT 0,
    sort_order      NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    effective_date  DATE            NOT NULL,
    expiry_date     DATE            DEFAULT TO_DATE('9999-12-31','YYYY-MM-DD'),
    is_current      NUMBER(1)       DEFAULT 1,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_units PRIMARY KEY (id)
);
CREATE INDEX idx_org_units_tenant ON org_units(tenant_id, org_code);
CREATE INDEX idx_org_units_parent ON org_units(parent_id);
CREATE INDEX idx_org_units_eff_date ON org_units(effective_date, expiry_date);
CREATE INDEX idx_org_units_current ON org_units(tenant_id, is_current);

COMMENT ON TABLE org_units IS '组织单元表（时态表）';
COMMENT ON COLUMN org_units.id IS '主键ID';
COMMENT ON COLUMN org_units.tenant_id IS '租户ID';
COMMENT ON COLUMN org_units.org_code IS '组织编码';
COMMENT ON COLUMN org_units.org_name IS '组织名称';
COMMENT ON COLUMN org_units.org_type IS '组织类型:COMPANY/DEPT/CENTER/GROUP';
COMMENT ON COLUMN org_units.effective_date IS '生效日期';
COMMENT ON COLUMN org_units.expiry_date IS '失效日期';
COMMENT ON COLUMN org_units.is_current IS '是否当前版本:1是 0否';

-- 2. 岗位表（时态表）
CREATE TABLE org_posts (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    post_code       VARCHAR2(100)   NOT NULL,
    post_name       VARCHAR2(200)   NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    post_category   VARCHAR2(10),
    post_level      VARCHAR2(20),
    grade_range     VARCHAR2(50),
    standard_quota  NUMBER(5)       DEFAULT 1,
    responsibility  CLOB,
    qualification   CLOB,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    effective_date  DATE            NOT NULL,
    expiry_date     DATE            DEFAULT TO_DATE('9999-12-31','YYYY-MM-DD'),
    is_current      NUMBER(1)       DEFAULT 1,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_posts PRIMARY KEY (id)
);
CREATE INDEX idx_org_posts_tenant ON org_posts(tenant_id, post_code);
CREATE INDEX idx_org_posts_org ON org_posts(org_id);
CREATE INDEX idx_org_posts_eff_date ON org_posts(effective_date, expiry_date);
CREATE INDEX idx_org_posts_current ON org_posts(tenant_id, is_current);

COMMENT ON TABLE org_posts IS '岗位表（时态表）';
COMMENT ON COLUMN org_posts.post_category IS '岗位序列:M管理/P专业/A行政/T技术';

-- 3. 汇报关系表（时态表）
CREATE TABLE org_relations (
    id                  NUMBER(20)      NOT NULL,
    tenant_id           VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    person_id           NUMBER(20)      NOT NULL,
    post_id             NUMBER(20)      NOT NULL,
    org_id              NUMBER(20)      NOT NULL,
    superior_post_id    NUMBER(20),
    superior_person_id  NUMBER(20),
    relation_type       VARCHAR2(20)    DEFAULT 'PRIMARY',
    is_primary          NUMBER(1)       DEFAULT 1,
    sort_order          NUMBER(5)       DEFAULT 0,
    effective_date      DATE            NOT NULL,
    expiry_date         DATE            DEFAULT TO_DATE('9999-12-31','YYYY-MM-DD'),
    is_current          NUMBER(1)       DEFAULT 1,
    create_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time         TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted          NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_relations PRIMARY KEY (id)
);
CREATE INDEX idx_org_rel_person ON org_relations(person_id, is_current);
CREATE INDEX idx_org_rel_post ON org_relations(post_id, is_current);
CREATE INDEX idx_org_rel_superior ON org_relations(superior_person_id);
CREATE INDEX idx_org_rel_eff_date ON org_relations(effective_date, expiry_date);

COMMENT ON TABLE org_relations IS '汇报关系表（时态表）';
COMMENT ON COLUMN org_relations.relation_type IS '关系类型:PRIMARY主岗/DIAGONAL斜线/FUNCTIONAL职能';

-- 4. 组织变更日志表
CREATE TABLE org_change_logs (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    change_type     VARCHAR2(20)    NOT NULL,
    target_type     VARCHAR2(20)    NOT NULL,
    target_id       NUMBER(20)      NOT NULL,
    before_snapshot CLOB,
    after_snapshot  CLOB,
    change_reason   VARCHAR2(1000),
    change_date     DATE            NOT NULL,
    approval_id     NUMBER(20),
    operator_id     NUMBER(20),
    operate_time    TIMESTAMP       DEFAULT SYSTIMESTAMP,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_change_logs PRIMARY KEY (id)
);
CREATE INDEX idx_org_change_tenant ON org_change_logs(tenant_id, change_date);
CREATE INDEX idx_org_change_target ON org_change_logs(target_type, target_id);

COMMENT ON TABLE org_change_logs IS '组织变更日志表';
COMMENT ON COLUMN org_change_logs.change_type IS '变更类型:CREATE/MODIFY/MERGE/SPLIT/DISSOLVE';

-- 5. 组织类型字典表
CREATE TABLE org_dict_types (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    dict_code       VARCHAR2(50)    NOT NULL,
    dict_name       VARCHAR2(200)   NOT NULL,
    dict_value      VARCHAR2(500)   NOT NULL,
    parent_code     VARCHAR2(50),
    sort_order      NUMBER(5)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_dict_types PRIMARY KEY (id)
);
CREATE INDEX idx_org_dict_code ON org_dict_types(tenant_id, dict_code);

COMMENT ON TABLE org_dict_types IS '组织类型字典表';

-- 6. 组织版本快照表
CREATE TABLE org_version_snapshots (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    snapshot_date   DATE            NOT NULL,
    snapshot_data   CLOB            NOT NULL,
    summary         VARCHAR2(1000),
    creator_id      NUMBER(20),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_versions PRIMARY KEY (id)
);
CREATE INDEX idx_org_ver_tenant ON org_version_snapshots(tenant_id, snapshot_date);

COMMENT ON TABLE org_version_snapshots IS '组织版本快照表（支持历史回溯）';

-- 7. 岗位编制表
CREATE TABLE org_post_quotas (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    post_id         NUMBER(20)      NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    plan_quota      NUMBER(5)       DEFAULT 0,
    actual_count    NUMBER(5)       DEFAULT 0,
    quota_year      NUMBER(4)       NOT NULL,
    quota_month     NUMBER(2),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_quotas PRIMARY KEY (id)
);
CREATE INDEX idx_org_quota_post ON org_post_quotas(post_id, quota_year);

COMMENT ON TABLE org_post_quotas IS '岗位编制表';

-- 8. 组织成本中心映射表
CREATE TABLE org_cost_centers (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    cost_center_code VARCHAR2(100)  NOT NULL,
    cost_center_name VARCHAR2(200),
    effective_date  DATE            NOT NULL,
    expiry_date     DATE            DEFAULT TO_DATE('9999-12-31','YYYY-MM-DD'),
    is_current      NUMBER(1)       DEFAULT 1,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_org_cost_centers PRIMARY KEY (id)
);
CREATE INDEX idx_org_cc_org ON org_cost_centers(org_id, is_current);

COMMENT ON TABLE org_cost_centers IS '组织成本中心映射表';

-- 9. 组织层级关系视图
CREATE VIEW v_org_hierarchy AS
SELECT
    ou.id,
    ou.org_code,
    ou.org_name,
    ou.org_type,
    ou.parent_id,
    ou.org_level,
    ou.full_path,
    ou.manager_id,
    ou.status,
    ou.effective_date,
    ou.expiry_date,
    ou.tenant_id,
    LEVEL AS hierarchy_level,
    SYS_CONNECT_BY_PATH(ou.org_name, '/') AS hierarchy_path
FROM org_units ou
WHERE ou.is_deleted = 0
  AND ou.is_current = 1
START WITH ou.parent_id IS NULL
CONNECT BY PRIOR ou.id = ou.parent_id;

-- 10. 当前活跃组织单元视图
CREATE VIEW v_current_org_units AS
SELECT * FROM org_units
WHERE is_deleted = 0 AND is_current = 1 AND status = 'ACTIVE';

-- 11. 当前活跃岗位视图
CREATE VIEW v_current_org_posts AS
SELECT * FROM org_posts
WHERE is_deleted = 0 AND is_current = 1 AND status = 'ACTIVE';
