package com.hr.workflow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hr.workflow.entity.WorkflowDefinition;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkflowDefinitionMapper extends BaseMapper<WorkflowDefinition> {
}