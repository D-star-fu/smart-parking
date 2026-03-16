package com.dstar.smartparking.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.common.result.Result;
import com.dstar.smartparking.dto.ParkingEntryDTO;
import com.dstar.smartparking.dto.ParkingExitDTO;
import com.dstar.smartparking.dto.ParkingRecordQueryDTO;
import com.dstar.smartparking.entity.ParkingRecord;
import com.dstar.smartparking.service.ParkingRecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parking-record")
public class ParkingRecordController {

    @Resource
    private ParkingRecordService parkingRecordService;

    @GetMapping("/page")
    public Result<Page<ParkingRecord>> page(ParkingRecordQueryDTO queryDTO) {
        return Result.success(parkingRecordService.pageList(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<ParkingRecord> detail(@PathVariable Long id) {
        ParkingRecord record = parkingRecordService.getDetail(id);
        if (record == null) {
            return Result.fail("停车记录不存在");
        }
        return Result.success(record);
    }

    @PostMapping("/entry")
    public Result<Long> entry(@RequestBody ParkingEntryDTO dto) {
        return Result.success(parkingRecordService.entry(dto));
    }

    @PutMapping("/{id}/exit")
    public Result<Boolean> exit(@PathVariable Long id,
                                @RequestBody ParkingExitDTO dto) {
        return Result.success(parkingRecordService.exit(id, dto));
    }
}
