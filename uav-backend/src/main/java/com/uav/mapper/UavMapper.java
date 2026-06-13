package com.uav.mapper;

import com.uav.dto.UavQueryDTO;
import com.uav.entity.Uav;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UavMapper {

    Uav findById(@Param("id") Long id);

    List<Uav> findList(UavQueryDTO query);

    long countList(UavQueryDTO query);

    int insert(Uav uav);

    int update(Uav uav);

    int deleteById(@Param("id") Long id);
}
