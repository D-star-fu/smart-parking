package com.dstar.smartparking.service;

import com.dstar.smartparking.vo.ParkingDistributionVO;
import com.dstar.smartparking.vo.ParkingOverviewVO;
import com.dstar.smartparking.vo.RecordOverviewVO;

import java.util.List;

public interface DashboardService {

    ParkingOverviewVO overview();

    RecordOverviewVO recordOverview();

    List<ParkingDistributionVO> areaDistribution();

    List<ParkingDistributionVO> floorDistribution();
}