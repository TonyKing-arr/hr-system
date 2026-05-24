package com.hr.person.dto;

import lombok.Data;

@Data
public class PersonUpdateDTO {
    private String mobile;
    private String email;
    private Long orgId;
    private Long postId;
    private Long superiorId;
    private String status;
    private String remark;
}