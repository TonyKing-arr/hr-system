package com.hr.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hr.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 家庭成员
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("person_families")
public class PersonFamily extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long personId;
    private String name;
    private String relationship;
    private String phone;
    private String company;
    private String position;
    private String remark;
}