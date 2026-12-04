package com.gcc.hrms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gcc.hrms.entity.Employee;
import org.apache.ibatis.annotations.Select;

public interface EmployeeMapper extends BaseMapper<Employee> {

    @Select("SELECT COALESCE(MAX(id), 0) FROM employee")
    long maxId();
}
