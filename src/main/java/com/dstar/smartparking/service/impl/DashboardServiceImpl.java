package com.dstar.smartparking.service.impl;

import com.dstar.smartparking.mapper.ParkingRecordMapper;
import com.dstar.smartparking.mapper.ParkingSpaceMapper;
import com.dstar.smartparking.service.DashboardService;
import com.dstar.smartparking.vo.ParkingDistributionVO;
import com.dstar.smartparking.vo.ParkingOverviewVO;
import com.dstar.smartparking.vo.RecordOverviewVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Resource
    private ParkingSpaceMapper parkingSpaceMapper;

    @Resource
    private ParkingRecordMapper parkingRecordMapper;

    @Override
    public ParkingOverviewVO overview() {
        ParkingOverviewVO vo = new ParkingOverviewVO();
        vo.setTotalCount(defaultZero(parkingSpaceMapper.countTotal()));
        vo.setAvailableCount(defaultZero(parkingSpaceMapper.countAvailable()));
        vo.setOccupiedCount(defaultZero(parkingSpaceMapper.countOccupied()));
        vo.setLockedCount(defaultZero(parkingSpaceMapper.countLocked()));
        vo.setRecommendableCount(defaultZero(parkingSpaceMapper.countRecommendable()));
        return vo;
    }

    @Override
    public RecordOverviewVO recordOverview() {
        RecordOverviewVO vo = new RecordOverviewVO();
        vo.setTotalRecordCount(defaultZero(parkingRecordMapper.countTotal()));
        vo.setParkingCount(defaultZero(parkingRecordMapper.countParking()));
        vo.setFinishedCount(defaultZero(parkingRecordMapper.countFinished()));
        vo.setPaidCount(defaultZero(parkingRecordMapper.countPaid()));
        vo.setUnpaidCount(defaultZero(parkingRecordMapper.countUnpaid()));
        vo.setTodayEntryCount(defaultZero(parkingRecordMapper.countTodayEntry()));
        vo.setTodayExitCount(defaultZero(parkingRecordMapper.countTodayExit()));
        return vo;
    }

    @Override
    public List<ParkingDistributionVO> areaDistribution() {
        return parkingSpaceMapper.countByArea();
    }

    @Override
    public List<ParkingDistributionVO> floorDistribution() {
        return parkingSpaceMapper.countByFloor();
    }

    private Long defaultZero(Long value) {
        return value == null ? 0L : value;
    }
}