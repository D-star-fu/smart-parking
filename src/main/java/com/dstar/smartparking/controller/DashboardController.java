package com.dstar.smartparking.controller;

import com.dstar.smartparking.common.result.Result;
import com.dstar.smartparking.service.DashboardService;
import com.dstar.smartparking.vo.ParkingDistributionVO;
import com.dstar.smartparking.vo.ParkingOverviewVO;
import com.dstar.smartparking.vo.RecordOverviewVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<ParkingOverviewVO> overview() {
        return Result.success(dashboardService.overview());
    }

    @GetMapping("/record-overview")
    public Result<RecordOverviewVO> recordOverview() {
        return Result.success(dashboardService.recordOverview());
    }

    @GetMapping("/area-distribution")
    public Result<List<ParkingDistributionVO>> areaDistribution() {
        return Result.success(dashboardService.areaDistribution());
    }

    @GetMapping("/floor-distribution")
    public Result<List<ParkingDistributionVO>> floorDistribution() {
        return Result.success(dashboardService.floorDistribution());
    }
}