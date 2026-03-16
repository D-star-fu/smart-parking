package com.dstar.smartparking.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.common.result.Result;
import com.dstar.smartparking.dto.ParkingSpaceQueryDTO;
import com.dstar.smartparking.dto.ParkingSpaceSaveDTO;
import com.dstar.smartparking.dto.ParkingSpaceStatusUpdateDTO;
import com.dstar.smartparking.entity.ParkingSpace;
import com.dstar.smartparking.service.ParkingSpaceService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking-space")
public class ParkingSpaceController {

    @Resource
    private ParkingSpaceService parkingSpaceService;

    @GetMapping("/page")
    public Result<Page<ParkingSpace>> page(ParkingSpaceQueryDTO queryDTO) {
        return Result.success(parkingSpaceService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<ParkingSpace> detail(@PathVariable Long id) {
        ParkingSpace parkingSpace = parkingSpaceService.getDetail(id);
        if (parkingSpace == null) {
            return Result.fail("车位不存在");
        }
        return Result.success(parkingSpace);
    }

    @GetMapping("/recommend")
    public Result<List<ParkingSpace>> recommend(@RequestParam(required = false) Long areaId,
                                                @RequestParam(required = false) String floorNo,
                                                @RequestParam(defaultValue = "5") Integer limit) {
        return Result.success(parkingSpaceService.recommend(areaId, floorNo, limit));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody ParkingSpaceSaveDTO dto) {
        return Result.success(parkingSpaceService.saveSpace(dto));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id,
                                  @RequestBody ParkingSpaceSaveDTO dto) {
        boolean updated = parkingSpaceService.updateSpace(id, dto);
        if (!updated) {
            return Result.fail("更新失败，车位不存在");
        }
        return Result.success(updated);
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id,
                                        @RequestBody ParkingSpaceStatusUpdateDTO dto) {
        boolean updated = parkingSpaceService.updateStatus(id, dto);
        if (!updated) {
            return Result.fail("更新失败，车位不存在或没有可更新字段");
        }
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = parkingSpaceService.deleteById(id);
        if (!deleted) {
            return Result.fail("删除失败，车位不存在");
        }
        return Result.success(deleted);
    }
}