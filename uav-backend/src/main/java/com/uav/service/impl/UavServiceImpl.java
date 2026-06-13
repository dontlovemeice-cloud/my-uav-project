package com.uav.service.impl;

import com.uav.common.BusinessException;
import com.uav.common.PageResult;
import com.uav.dto.UavDTO;
import com.uav.dto.UavQueryDTO;
import com.uav.entity.Uav;
import com.uav.mapper.UavMapper;
import com.uav.service.UavService;
import com.uav.vo.UavVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UavServiceImpl implements UavService {

    private final UavMapper uavMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${uav.cache.list-key}")
    private String listCacheKeyPrefix;

    @Value("${uav.cache.ttl-seconds}")
    private long cacheTtlSeconds;

    @Override
    @SuppressWarnings("unchecked")
    public PageResult<UavVO> list(UavQueryDTO query) {
        // 缓存键
        String cacheKey = buildListCacheKey(query);
        // 缓存命中
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        // 缓存未命中
        if (cached instanceof PageResult<?> pageResult) {
            return (PageResult<UavVO>) pageResult;
        }
        // 查询数据库
        long total = uavMapper.countList(query);
        List<UavVO> records = uavMapper.findList(query).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        // 写入缓存
        PageResult<UavVO> result = new PageResult<>(total, records, query.getPageNum(), query.getPageSize());
        redisTemplate.opsForValue().set(cacheKey, result, cacheTtlSeconds, TimeUnit.SECONDS);
        return result;
    }

    @Override
    public UavVO getById(Long id) {
        Uav uav = uavMapper.findById(id);
        if (uav == null) {
            throw new BusinessException("无人机信息不存在");
        }
        return toVO(uav);
    }

    @Override
    public Long create(UavDTO dto) {
        Uav uav = toEntity(dto);
        if (uav.getStatus() == null) {
            uav.setStatus(1);
        }
        uavMapper.insert(uav);
        clearListCache();
        return uav.getId();
    }

    @Override
    public void update(UavDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("ID不能为空");
        }
        Uav existing = uavMapper.findById(dto.getId());
        if (existing == null) {
            throw new BusinessException("无人机信息不存在");
        }
        Uav uav = toEntity(dto);
        uavMapper.update(uav);
        clearListCache();
    }

    @Override
    public void delete(Long id) {
        Uav existing = uavMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("无人机信息不存在");
        }
        uavMapper.deleteById(id);
        clearListCache();
    }

    @Override
    public UavDTO generateAiAttributes(String model) {
        String normalized = model.trim().toLowerCase();
        UavDTO dto = new UavDTO();
        dto.setModel(model.trim());
        dto.setStatus(1);

        if (normalized.contains("mavic")) {
            dto.setManufacturer("大疆创新");
            dto.setEndurance(46);
            dto.setMaxPayload(new BigDecimal("0.90"));
            dto.setWindResistance(5);
            dto.setMaxSpeed(new BigDecimal("75.00"));
            dto.setMaxAltitude(6000);
            dto.setBatteryCapacity(5000);
            dto.setRemark("AI根据型号 Mavic 系列自动生成的技术参数");
        } else if (normalized.contains("mini")) {
            dto.setManufacturer("大疆创新");
            dto.setEndurance(34);
            dto.setMaxPayload(new BigDecimal("0.25"));
            dto.setWindResistance(4);
            dto.setMaxSpeed(new BigDecimal("57.00"));
            dto.setMaxAltitude(4000);
            dto.setBatteryCapacity(2453);
            dto.setRemark("AI根据型号 Mini 系列自动生成的技术参数");
        } else if (normalized.contains("evo")) {
            dto.setManufacturer("道通智能");
            dto.setEndurance(40);
            dto.setMaxPayload(new BigDecimal("0.80"));
            dto.setWindResistance(5);
            dto.setMaxSpeed(new BigDecimal("72.00"));
            dto.setMaxAltitude(7000);
            dto.setBatteryCapacity(7100);
            dto.setRemark("AI根据型号 EVO 系列自动生成的技术参数");
        } else if (normalized.contains("phantom")) {
            dto.setManufacturer("大疆创新");
            dto.setEndurance(28);
            dto.setMaxPayload(new BigDecimal("1.00"));
            dto.setWindResistance(5);
            dto.setMaxSpeed(new BigDecimal("65.00"));
            dto.setMaxAltitude(5000);
            dto.setBatteryCapacity(4480);
            dto.setRemark("AI根据型号 Phantom 系列自动生成的技术参数");
        } else {
            int hash = Math.abs(model.hashCode());
            dto.setManufacturer("通用厂商");
            dto.setEndurance(30 + hash % 30);
            dto.setMaxPayload(new BigDecimal(String.format("%.2f", 0.5 + (hash % 50) / 100.0)));
            dto.setWindResistance(3 + hash % 3);
            dto.setMaxSpeed(new BigDecimal(String.format("%.2f", 50.0 + hash % 30)));
            dto.setMaxAltitude(3000 + hash % 4000);
            dto.setBatteryCapacity(3000 + hash % 5000);
            dto.setRemark("AI根据型号智能推断的通用技术参数，建议人工复核");
        }
        return dto;
    }

    @Override
    public void clearListCache() {
        var keys = redisTemplate.keys(listCacheKeyPrefix + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    private String buildListCacheKey(UavQueryDTO query) {
        String raw = query.getModel() + "|" + query.getManufacturer() + "|" + query.getStatus()
                + "|" + query.getPageNum() + "|" + query.getPageSize();
        return listCacheKeyPrefix + DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }

    private UavVO toVO(Uav uav) {
        UavVO vo = new UavVO();
        BeanUtils.copyProperties(uav, vo);
        return vo;
    }

    private Uav toEntity(UavDTO dto) {
        Uav uav = new Uav();
        BeanUtils.copyProperties(dto, uav);
        return uav;
    }
}
