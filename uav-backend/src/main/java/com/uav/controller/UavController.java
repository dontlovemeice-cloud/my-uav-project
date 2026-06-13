package com.uav.controller;

import com.uav.common.PageResult;
import com.uav.common.Result;
import com.uav.dto.AiGenerateRequest;
import com.uav.dto.UavDTO;
import com.uav.dto.UavQueryDTO;
import com.uav.service.UavService;
import com.uav.vo.UavVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "无人机管理模块")
@RestController
@RequestMapping("/uav")
@RequiredArgsConstructor
public class UavController {

    private final UavService uavService;

    @Operation(summary = "分页查询无人机列表")
    @GetMapping("/list")
    public Result<PageResult<UavVO>> list(UavQueryDTO query) {
        return Result.success(uavService.list(query));
    }

    @Operation(summary = "根据ID查询无人机详情")
    @GetMapping("/{id}")
    public Result<UavVO> getById(
            @Parameter(description = "无人机ID") @PathVariable Long id) {
        return Result.success(uavService.getById(id));
    }

    @Operation(summary = "新增无人机")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody UavDTO dto) {
        return Result.success("新增成功", uavService.create(dto));
    }

    @Operation(summary = "修改无人机")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody UavDTO dto) {
        uavService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除无人机")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "无人机ID") @PathVariable Long id) {
        uavService.delete(id);
        return Result.success();
    }

    @Operation(summary = "AI自动生成无人机属性")
    @PostMapping("/ai-generate")
    public Result<UavDTO> aiGenerate(@Valid @RequestBody AiGenerateRequest request) {
        return Result.success(uavService.generateAiAttributes(request.getModel()));
    }
}
