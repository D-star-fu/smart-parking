package com.dstar.smartparking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.dto.ParkingSpaceQueryDTO;
import com.dstar.smartparking.dto.ParkingSpaceSaveDTO;
import com.dstar.smartparking.dto.ParkingSpaceStatusUpdateDTO;
import com.dstar.smartparking.entity.ParkingSpace;
import com.dstar.smartparking.mapper.ParkingSpaceMapper;
import com.dstar.smartparking.service.ParkingSpaceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ParkingSpaceServiceImpl implements ParkingSpaceService {

    @Resource
    private ParkingSpaceMapper parkingSpaceMapper;

    @Override
    public Page<ParkingSpace> pageList(ParkingSpaceQueryDTO queryDTO) {
        Page<ParkingSpace> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<ParkingSpace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getAreaId() != null, ParkingSpace::getAreaId, queryDTO.getAreaId())
                .like(StringUtils.hasText(queryDTO.getSpaceCode()), ParkingSpace::getSpaceCode, queryDTO.getSpaceCode())
                .eq(queryDTO.getSpaceType() != null, ParkingSpace::getSpaceType, queryDTO.getSpaceType())
                .eq(queryDTO.getSpaceStatus() != null, ParkingSpace::getSpaceStatus, queryDTO.getSpaceStatus())
                .eq(queryDTO.getLockStatus() != null, ParkingSpace::getLockStatus, queryDTO.getLockStatus())
                .eq(queryDTO.getDistanceLevel() != null, ParkingSpace::getDistanceLevel, queryDTO.getDistanceLevel())
                .eq(StringUtils.hasText(queryDTO.getFloorNo()), ParkingSpace::getFloorNo, queryDTO.getFloorNo())
                .orderByDesc(ParkingSpace::getRecommendWeight)
                .orderByAsc(ParkingSpace::getDistanceLevel)
                .orderByAsc(ParkingSpace::getId);

        return parkingSpaceMapper.selectPage(page, wrapper);
    }

    @Override
    public ParkingSpace getDetail(Long id) {
        return parkingSpaceMapper.selectById(id);
    }

    @Override
    public List<ParkingSpace> recommend(Long areaId, String floorNo, Integer limit) {
        int safeLimit = (limit == null || limit < 1) ? 5 : Math.min(limit, 20);

        LambdaQueryWrapper<ParkingSpace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(areaId != null, ParkingSpace::getAreaId, areaId)
                .eq(StringUtils.hasText(floorNo), ParkingSpace::getFloorNo, floorNo)
                .eq(ParkingSpace::getSpaceStatus, 1)
                .eq(ParkingSpace::getLockStatus, 0)
                .orderByDesc(ParkingSpace::getRecommendWeight)
                .orderByAsc(ParkingSpace::getDistanceLevel)
                .orderByAsc(ParkingSpace::getId)
                .last("limit " + safeLimit);

        return parkingSpaceMapper.selectList(wrapper);
    }

    @Override
    public boolean saveSpace(ParkingSpaceSaveDTO dto) {
        ParkingSpace parkingSpace = new ParkingSpace();
        fillBasicFields(parkingSpace, dto);

        if (parkingSpace.getSpaceStatus() == null) {
            parkingSpace.setSpaceStatus(1);
        }
        if (parkingSpace.getLockStatus() == null) {
            parkingSpace.setLockStatus(0);
        }
        if (parkingSpace.getRecommendWeight() == null) {
            parkingSpace.setRecommendWeight(0);
        }

        return parkingSpaceMapper.insert(parkingSpace) > 0;
    }

    @Override
    public boolean updateSpace(Long id, ParkingSpaceSaveDTO dto) {
        ParkingSpace existed = parkingSpaceMapper.selectById(id);
        if (existed == null) {
            return false;
        }

        ParkingSpace parkingSpace = new ParkingSpace();
        parkingSpace.setId(id);
        fillBasicFields(parkingSpace, dto);

        return parkingSpaceMapper.updateById(parkingSpace) > 0;
    }

    @Override
    public boolean updateStatus(Long id, ParkingSpaceStatusUpdateDTO dto) {
        ParkingSpace parkingSpace = new ParkingSpace();
        parkingSpace.setId(id);

        if (dto.getSpaceStatus() != null) {
            parkingSpace.setSpaceStatus(dto.getSpaceStatus());
        }
        if (dto.getLockStatus() != null) {
            parkingSpace.setLockStatus(dto.getLockStatus());
        }

        return parkingSpaceMapper.updateById(parkingSpace) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return parkingSpaceMapper.deleteById(id) > 0;
    }

    private void fillBasicFields(ParkingSpace parkingSpace, ParkingSpaceSaveDTO dto) {
        parkingSpace.setAreaId(dto.getAreaId());
        parkingSpace.setSpaceCode(dto.getSpaceCode());
        parkingSpace.setSpaceType(dto.getSpaceType());
        parkingSpace.setSpaceStatus(dto.getSpaceStatus());
        parkingSpace.setLockStatus(dto.getLockStatus());
        parkingSpace.setDistanceLevel(dto.getDistanceLevel());
        parkingSpace.setRecommendWeight(dto.getRecommendWeight());
        parkingSpace.setFloorNo(dto.getFloorNo());
    }
}