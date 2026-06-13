package com.uav.service;

import com.uav.common.PageResult;
import com.uav.dto.UavDTO;
import com.uav.dto.UavQueryDTO;
import com.uav.vo.UavVO;

public interface UavService {

    PageResult<UavVO> list(UavQueryDTO query);

    UavVO getById(Long id);

    Long create(UavDTO dto);

    void update(UavDTO dto);

    void delete(Long id);

    UavDTO generateAiAttributes(String model);

    void clearListCache();
}
