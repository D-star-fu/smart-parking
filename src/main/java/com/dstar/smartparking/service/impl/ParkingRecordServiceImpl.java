package com.dstar.smartparking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.dto.ParkingEntryDTO;
import com.dstar.smartparking.dto.ParkingExitDTO;
import com.dstar.smartparking.dto.ParkingRecordQueryDTO;
import com.dstar.smartparking.entity.ParkingRecord;
import com.dstar.smartparking.entity.ParkingSpace;
import com.dstar.smartparking.mapper.ParkingRecordMapper;
import com.dstar.smartparking.mapper.ParkingSpaceMapper;
import com.dstar.smartparking.service.ParkingRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ParkingRecordServiceImpl implements ParkingRecordService {

    @Resource
    private ParkingRecordMapper parkingRecordMapper;

    @Resource
    private ParkingSpaceMapper parkingSpaceMapper;

    @Override
    public Page<ParkingRecord> pageList(ParkingRecordQueryDTO queryDTO) {
        Page<ParkingRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<ParkingRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getPlateNumber()), ParkingRecord::getPlateNumber, queryDTO.getPlateNumber())
                .eq(queryDTO.getEntrySpaceId() != null, ParkingRecord::getEntrySpaceId, queryDTO.getEntrySpaceId())
                .eq(queryDTO.getRecordStatus() != null, ParkingRecord::getRecordStatus, queryDTO.getRecordStatus())
                .eq(ParkingRecord::getDeleted, 0)
                .orderByDesc(ParkingRecord::getId);

        return parkingRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public ParkingRecord getDetail(Long id) {
        return parkingRecordMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long entry(ParkingEntryDTO dto) {
        ParkingSpace parkingSpace = parkingSpaceMapper.selectById(dto.getEntrySpaceId());
        if (parkingSpace == null) {
            throw new RuntimeException("车位不存在");
        }
        if (parkingSpace.getSpaceStatus() == null || parkingSpace.getSpaceStatus() != 1) {
            throw new RuntimeException("当前车位不可入场");
        }
        if (parkingSpace.getLockStatus() != null && parkingSpace.getLockStatus() == 1) {
            throw new RuntimeException("当前车位已上锁");
        }
        if (!StringUtils.hasText(dto.getPlateNumber())) {
            throw new RuntimeException("车牌号不能为空");
        }

        ParkingRecord record = new ParkingRecord();
        LocalDateTime now = LocalDateTime.now();

        record.setRecordNo(generateRecordNo());
        record.setPlateNumber(dto.getPlateNumber());
        record.setOwnerName(dto.getOwnerName());
        record.setOwnerPhone(dto.getOwnerPhone());
        record.setEntryTime(now);
        record.setEntryAreaId(parkingSpace.getAreaId());
        record.setEntrySpaceId(dto.getEntrySpaceId());
        record.setRecordStatus(1);
        record.setPayStatus(0);
        record.setRemark(dto.getRemark());
        record.setCreateTime(now);
        record.setUpdateTime(now);
        record.setDeleted(0);

        parkingRecordMapper.insert(record);

        ParkingSpace updateSpace = new ParkingSpace();
        updateSpace.setId(dto.getEntrySpaceId());
        updateSpace.setSpaceStatus(2);
        parkingSpaceMapper.updateById(updateSpace);

        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean exit(Long id, ParkingExitDTO dto) {
        ParkingRecord record = parkingRecordMapper.selectById(id);
        if (record == null || (record.getDeleted() != null && record.getDeleted() == 1)) {
            throw new RuntimeException("停车记录不存在");
        }
        if (record.getRecordStatus() == null || record.getRecordStatus() != 1) {
            throw new RuntimeException("该记录已离场，不能重复结算");
        }

        LocalDateTime now = LocalDateTime.now();
        int parkingMinutes = (int) Duration.between(record.getEntryTime(), now).toMinutes();
        if (parkingMinutes < 1) {
            parkingMinutes = 1;
        }

        ParkingRecord updateRecord = new ParkingRecord();
        updateRecord.setId(id);
        updateRecord.setExitTime(now);
        updateRecord.setExitOperatorId(dto.getExitOperatorId());
        updateRecord.setParkingMinutes(parkingMinutes);
        updateRecord.setRecordStatus(2);
        updateRecord.setPayStatus(dto.getPayStatus() == null ? 1 : dto.getPayStatus());
        updateRecord.setRemark(dto.getRemark());
        updateRecord.setUpdateTime(now);

        parkingRecordMapper.updateById(updateRecord);

        ParkingSpace updateSpace = new ParkingSpace();
        updateSpace.setId(record.getEntrySpaceId());
        updateSpace.setSpaceStatus(1);
        updateSpace.setLockStatus(0);
        parkingSpaceMapper.updateById(updateSpace);

        return true;
    }

    private String generateRecordNo() {
        return "PR" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
}