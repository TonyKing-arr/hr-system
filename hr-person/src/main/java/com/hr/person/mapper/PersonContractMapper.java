package com.hr.person.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hr.person.entity.PersonContract;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PersonContractMapper extends BaseMapper<PersonContract> {
}