-- ==========================================
-- HR招聘管理模块 DDL - 达梦DM8兼容语法
-- ==========================================

-- 1. 招聘需求表
CREATE TABLE recruit_requirements (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    requirement_no  VARCHAR2(100)   NOT NULL,
    title           VARCHAR2(200)   NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    post_id         NUMBER(20),
    headcount       NUMBER(5)       NOT NULL,
    urgency         VARCHAR2(20)    DEFAULT 'NORMAL',
    reason          VARCHAR2(1000),
    required_date   DATE,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    creator_id      NUMBER(20),
    approval_id     VARCHAR2(100),
    approve_time    TIMESTAMP,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_recruit_requirements PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_requirement_no ON recruit_requirements(requirement_no);
CREATE INDEX idx_requirement_status ON recruit_requirements(status);

COMMENT ON TABLE recruit_requirements IS '招聘需求表';
COMMENT ON COLUMN recruit_requirements.urgency IS '紧急程度:NORMAL/URGENT/CRITICAL';
COMMENT ON COLUMN recruit_requirements.status IS '状态:DRAFT/APPROVED/PUBLISHED/CLOSED/CANCELLED';

-- 2. 职位发布表
CREATE TABLE job_postings (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    requirement_id  NUMBER(20)      NOT NULL,
    posting_no      VARCHAR2(100)   NOT NULL,
    title           VARCHAR2(200)   NOT NULL,
    department      VARCHAR2(200),
    location        VARCHAR2(200),
    salary_range    VARCHAR2(100),
    job_description CLOB,
    job_requirements CLOB,
    headcount       NUMBER(5)       NOT NULL,
    hired_count     NUMBER(5)       DEFAULT 0,
    publish_date    DATE,
    expire_date     DATE,
    channels        VARCHAR2(500),
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    creator_id      NUMBER(20),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_job_postings PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_posting_no ON job_postings(posting_no);
CREATE INDEX idx_posting_status ON job_postings(status);

COMMENT ON TABLE job_postings IS '职位发布表';
COMMENT ON COLUMN job_postings.channels IS '渠道:ZHAOPIN/51JOB/BOSS/LINKEDIN等';

-- 3. 简历库表
CREATE TABLE resumes (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    resume_no       VARCHAR2(100)   NOT NULL,
    name            VARCHAR2(100)   NOT NULL,
    gender          VARCHAR2(10),
    birth_date      DATE,
    mobile          VARCHAR2(50),
    email           VARCHAR2(100),
    education       VARCHAR2(50),
    school          VARCHAR2(200),
    major           VARCHAR2(200),
    work_years      NUMBER(3),
    current_company VARCHAR2(200),
    current_position VARCHAR2(200),
    salary_expect   VARCHAR2(100),
    source          VARCHAR2(50),
    source_url      VARCHAR2(500),
    parse_status    VARCHAR2(20)    DEFAULT 'PENDING',
    tags            VARCHAR2(1000),
    duplicate_hash  VARCHAR2(64),
    duplicate_status VARCHAR2(20)   DEFAULT 'UNIQUE',
    status          VARCHAR2(20)    DEFAULT 'NEW',
    owner_id        NUMBER(20),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_resumes PRIMARY KEY (id)
);
CREATE INDEX idx_resume_name ON resumes(name);
CREATE INDEX idx_resume_mobile ON resumes(mobile);
CREATE INDEX idx_resume_hash ON resumes(duplicate_hash);
CREATE INDEX idx_resume_status ON resumes(status);

COMMENT ON TABLE resumes IS '简历库表';
COMMENT ON COLUMN resumes.parse_status IS '解析状态:PENDING/COMPLETED/FAILED';
COMMENT ON COLUMN resumes.duplicate_status IS '查重状态:UNIQUE/POTENTIAL_DUPLICATE/DUPLICATE';
COMMENT ON COLUMN resumes.status IS '状态:NEW/SCREENED/INTERVIEWED/OFFERED/HIRED/REJECTED';

-- 4. 简历附件表
CREATE TABLE resume_attachments (
    id              NUMBER(20)      NOT NULL,
    resume_id       NUMBER(20)      NOT NULL,
    file_name       VARCHAR2(500)   NOT NULL,
    file_path       VARCHAR2(1000)  NOT NULL,
    file_type       VARCHAR2(50),
    file_size       NUMBER(20),
    upload_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_resume_attachments PRIMARY KEY (id)
);

COMMENT ON TABLE resume_attachments IS '简历附件表';

-- 5. 面试安排表
CREATE TABLE interviews (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    resume_id       NUMBER(20)      NOT NULL,
    job_posting_id  NUMBER(20)      NOT NULL,
    interview_no    VARCHAR2(100)   NOT NULL,
    interview_type  VARCHAR2(50)    NOT NULL,
    round           NUMBER(2)       NOT NULL,
    interviewer_ids VARCHAR2(500),
    interview_date  DATE,
    start_time      VARCHAR2(10),
    end_time        VARCHAR2(10),
    location        VARCHAR2(500),
    online_link     VARCHAR2(500),
    status          VARCHAR2(20)    DEFAULT 'SCHEDULED',
    feedback        CLOB,
    score           NUMBER(5,2),
    evaluation      VARCHAR2(50),
    next_action     VARCHAR2(50),
    remind_count    NUMBER(3)       DEFAULT 0,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_interviews PRIMARY KEY (id)
);
CREATE INDEX idx_interview_status ON interviews(status);
CREATE INDEX idx_interview_resume ON interviews(resume_id);

COMMENT ON TABLE interviews IS '面试安排表';
COMMENT ON COLUMN interviews.interview_type IS '类型:PHONE/VIDEO/FACE/CODING/GROUP';
COMMENT ON COLUMN interviews.evaluation IS '评价:EXCELLENT/GOOD/AVERAGE/BELOW/POOR';
COMMENT ON COLUMN interviews.status IS '状态:SCHEDULED/ONGOING/COMPLETED/CANCELLED/NO_SHOW';

-- 6. Offer表
CREATE TABLE offers (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    resume_id       NUMBER(20)      NOT NULL,
    job_posting_id  NUMBER(20)      NOT NULL,
    offer_no        VARCHAR2(100)   NOT NULL,
    candidate_name  VARCHAR2(100)   NOT NULL,
    position        VARCHAR2(200)   NOT NULL,
    org_id          NUMBER(20)      NOT NULL,
    salary_offer    NUMBER(20,2),
    salary_detail   CLOB,
    expected_entry  DATE,
    offer_date      DATE,
    expire_date     DATE,
    status          VARCHAR2(20)    DEFAULT 'DRAFT',
    approval_id     VARCHAR2(100),
    sign_date       DATE,
    reject_reason   VARCHAR2(1000),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_offers PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_offer_no ON offers(offer_no);
CREATE INDEX idx_offer_status ON offers(status);

COMMENT ON TABLE offers IS 'Offer表';
COMMENT ON COLUMN offers.status IS '状态:DRAFT/PENDING_APPROVAL/APPROVED/SENT/SIGNED/REJECTED/EXPIRED';

-- 7. 简历解析记录表
CREATE TABLE resume_parse_logs (
    id              NUMBER(20)      NOT NULL,
    resume_id       NUMBER(20)      NOT NULL,
    parse_time      TIMESTAMP       NOT NULL,
    parse_result    CLOB,
    parse_status    VARCHAR2(20)    NOT NULL,
    error_message   VARCHAR2(2000),
    cost_ms         NUMBER(10),
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_resume_parse_logs PRIMARY KEY (id)
);
CREATE INDEX idx_parse_resume ON resume_parse_logs(resume_id);

COMMENT ON TABLE resume_parse_logs IS '简历解析记录表';

-- 8. 人才库标签表
CREATE TABLE resume_tags (
    id              NUMBER(20)      NOT NULL,
    tenant_id       VARCHAR2(50)    DEFAULT 'DEFAULT' NOT NULL,
    tag_name        VARCHAR2(200)   NOT NULL,
    tag_group       VARCHAR2(100),
    tag_color       VARCHAR2(20),
    usage_count     NUMBER(10)      DEFAULT 0,
    create_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    update_time     TIMESTAMP       DEFAULT SYSTIMESTAMP,
    is_deleted      NUMBER(1)       DEFAULT 0,
    CONSTRAINT pk_resume_tags PRIMARY KEY (id)
);
CREATE UNIQUE INDEX uk_tag_name ON resume_tags(tenant_id, tag_name);

COMMENT ON TABLE resume_tags IS '人才库标签表';
