package org.example.ainust.mapper;

import org.example.ainust.entity.Organization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface OrganizationMapper {

    List<Organization> selectAll();

    Organization selectById(@Param("id") String id);

} 