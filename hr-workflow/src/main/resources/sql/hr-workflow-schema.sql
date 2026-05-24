-- ==========================================
-- HR工作流引擎模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 流程定义表
CREATE TABLE workflow_definitions (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    process_key     VARCHAR2(100)   NOT NULL,
    process_name    VARCHAR2(200)   NOT NULL,
    process_category VARCHAR2(100),
    process_description CLOB,
    bpmn_xml        CLOB,
    version         NUMBER(10)      NOT NULL,
    is_latest       NUMBER(1)       DEFAULT 1,
    deploy_time     TIMESTAMP,
    form_config     CLOB,
    business_key_prefix VARCHAR2(50),
    process_type    VARCHAR2(50),
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_workflow_definitions PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_workflow_version ON workflow_definitions(process_key, version);
CREATE INDEX idx_wf_status ON workflow_definitions(status);

COMMENT ON TABLE workflow_definitions IS '流程定义表';
COMMENT ON COLUMN workflow_definitions.process_type IS '类型:ORGANIZATION_CHANGE/PERSON_CHANGE/SALARY/PURCHASE';

-- 2. 流程实例表
CREATE TABLE workflow_instances (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    definition_id   NUMBER(20)      NOT NULL,
    process_key     VARCHAR2(100)   NOT NULL,
    instance_no     VARCHAR2(100)   NOT NULL,
    business_key    VARCHAR2(200)   NOT NULL,
    business_type   VARCHAR2(50),
    title           VARCHAR2(500)   NOT NULL,
    initiator_id    VARCHAR2(100)   NOT NULL,
    initiator_name  VARCHAR2(200),
    current_node    VARCHAR2(200),
    current_approvers VARCHAR2(1000),
    start_time      TIMESTAMP       NOT NULL,
    end_time        TIMESTAMP,
    duration_ms     NUMBER(20),
    status          VARCHAR2(20)    DEFAULT 'RUNNING',
    variables_json  CLOB,
    suspend_reason  VARCHAR2(1000),
    cancel_reason   VARCHAR2(1000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_workflow_instances PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_wf_instance_no ON workflow_instances(instance_no);
CREATE INDEX idx_wf_instance_business ON workflow_instances(business_key);
CREATE INDEX idx_wf_instance_initiator ON workflow_instances(initiator_id);
CREATE INDEX idx_wf_instance_status ON workflow_instances(status);

COMMENT ON TABLE workflow_instances IS '流程实例表';
COMMENT ON COLUMN workflow_instances.status IS '状态:RUNNING/COMPLETED/SUSPENDED/CANCELLED/TERMINATED';

-- 3. 审批节点表
CREATE TABLE approval_nodes (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    definition_id   NUMBER(20)      NOT NULL,
    node_key        VARCHAR2(100)   NOT NULL,
    node_name       VARCHAR2(200)   NOT NULL,
    node_type       VARCHAR2(50)    NOT NULL,
    approve_type    VARCHAR2(50)    DEFAULT 'SINGLE',
    approver_expression VARCHAR2(1000),
    approver_role   VARCHAR2(200),
    approver_level  VARCHAR2(50),
    timeout_hours   NUMBER(5),
    timeout_action  VARCHAR2(50)    DEFAULT 'REMIND',
    auto_pass_condition VARCHAR2(500),
    sort_order      NUMBER(5)       DEFAULT 0,
    condition_expression VARCHAR2(1000),
    skip_expression VARCHAR2(1000),
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_approval_nodes PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_node_key ON approval_nodes(definition_id, node_key);
CREATE INDEX idx_node_def ON approval_nodes(definition_id);

COMMENT ON TABLE approval_nodes IS '审批节点表';
COMMENT ON COLUMN approval_nodes.node_type IS '类型:APPROVAL/CC/ROUTING/END';
COMMENT ON COLUMN approval_nodes.approve_type IS '审批类型:SINGLE/COUNTERSIGN/OR_SIGN';
COMMENT ON COLUMN approval_nodes.timeout_action IS '超时动作:REMIND/AUTO_PASS/AUTO_REJECT/ESCALATE';

-- 4. 审批记录表
CREATE TABLE approval_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    instance_id     NUMBER(20)      NOT NULL,
    node_id         NUMBER(20)      NOT NULL,
    node_key        VARCHAR2(100)   NOT NULL,
    node_name       VARCHAR2(200)   NOT NULL,
    approver_id     VARCHAR2(100)   NOT NULL,
    approver_name   VARCHAR2(200),
    action          VARCHAR2(50)    NOT NULL,
    comment         CLOB,
    approve_time    TIMESTAMP,
    duration_ms     NUMBER(20),
    action_source   VARCHAR2(50)    DEFAULT 'MANUAL',
    delegate_from   VARCHAR2(100),
    add_sign_type   VARCHAR2(20),
    add_sign_reason VARCHAR2(500),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_approval_records PRIMARY KEY (id)
);
CREATE INDEX idx_ar_instance ON approval_records(instance_id);
CREATE INDEX idx_ar_approver ON approval_records(approver_id);

COMMENT ON TABLE approval_records IS '审批记录表';
COMMENT ON COLUMN approval_records.action IS '动作:APPROVE/REJECT/RETURN/TRANSFER/ADD_SIGN/URGE/AUTO_PASS/AUTO_REJECT';
COMMENT ON COLUMN approval_records.action_source IS '来源:MANUAL/AUTO/DELEGATE/ESCALATION';

-- 5. 审批委托规则表
CREATE TABLE approval_delegation_rules (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    delegator_id    VARCHAR2(100)   NOT NULL,
    delegate_id     VARCHAR2(100)   NOT NULL,
    process_keys    VARCHAR2(1000),
    start_date      DATE            NOT NULL,
    end_date        DATE            NOT NULL,
    is_permanent    NUMBER(1)       DEFAULT 0,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_delegation_rules PRIMARY KEY (id)
);
CREATE INDEX idx_delegation_delegator ON approval_delegation_rules(delegator_id);
CREATE INDEX idx_delegation_date ON approval_delegation_rules(start_date, end_date);

COMMENT ON TABLE approval_delegation_rules IS '审批委托规则表';

-- 6. 催办记录表
CREATE TABLE urge_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    instance_id     NUMBER(20)      NOT NULL,
    node_id         NUMBER(20)      NOT NULL,
    target_id       VARCHAR2(100)   NOT NULL,
    urge_count      NUMBER(3)       DEFAULT 1,
    urge_time       TIMESTAMP       NOT NULL,
    urge_method     VARCHAR2(50)    DEFAULT 'SYSTEM',
    urge_message    VARCHAR2(1000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_urge_records PRIMARY KEY (id)
);
CREATE INDEX idx_urge_instance ON urge_records(instance_id);

COMMENT ON TABLE urge_records IS '催办记录表';

-- 7. 流程表单模板表
CREATE TABLE workflow_form_templates (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    template_code   VARCHAR2(100)   NOT NULL,
    template_name   VARCHAR2(200)   NOT NULL,
    form_type       VARCHAR2(50)    NOT NULL,
    form_schema     CLOB,
    form_config     CLOB,
    display_template CLOB,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE',
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_form_templates PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_form_template_code ON workflow_form_templates(tenant_id, template_code);

COMMENT ON TABLE workflow_form_templates IS '流程表单模板表';

-- 8. 流程抄送表
CREATE TABLE workflow_cc_records (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    instance_id     NUMBER(20)      NOT NULL,
    cc_user_id      VARCHAR2(100)   NOT NULL,
    cc_user_name    VARCHAR2(200),
    cc_reason       VARCHAR2(500),
    read_flag       NUMBER(1)       DEFAULT 0,
    read_time       TIMESTAMP,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_cc_records PRIMARY KEY (id)
);
CREATE INDEX idx_cc_instance ON workflow_cc_records(instance_id);
CREATE INDEX idx_cc_user ON workflow_cc_records(cc_user_id);

COMMENT ON TABLE workflow_cc_records IS '流程抄送表';
