package com.hr.person.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hr.person.entity.Person;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PersonMapper extends BaseMapper<Person> {
}