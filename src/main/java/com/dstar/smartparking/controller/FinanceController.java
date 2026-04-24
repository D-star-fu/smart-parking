package com.dstar.smartparking.controller;

import com.dstar.smartparking.common.result.Result;
import com.dstar.smartparking.entity.ParkingRecord;
import com.dstar.smartparking.mapper.ParkingRecordMapper;
import com.dstar.smartparking.utils.FinanceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @Autowired
    private ParkingRecordMapper parkingRecordMapper;

    @GetMapping("/report")
    public Result<Map<String, Object>> getFinanceReport() {
        List<ParkingRecord> allRecords = parkingRecordMapper.selectList(null);
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalOrders = 0;
        int unpaidOrders = 0;

        Map<String, BigDecimal> trendMap = new TreeMap<>();
        Map<String, BigDecimal> categoryMap = new HashMap<>();

        for (ParkingRecord record : allRecords) {
            // 筛选已完成记录
            if (record.getRecordStatus() != null && record.getRecordStatus() == 2) {
                totalOrders++;
                BigDecimal fee = FinanceUtil.calculateFee(record.getParkingMinutes());
                totalRevenue = totalRevenue.add(fee);

                if (record.getPayStatus() != null && record.getPayStatus() == 0) {
                    unpaidOrders++;
                }

                if (record.getExitTime() != null) {
                    String date = record.getExitTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                    trendMap.put(date, trendMap.getOrDefault(date, BigDecimal.ZERO).add(fee));
                }

                // 剔除虚假的月卡逻辑，全部使用严格的计时收费。
                // 为了保证饼状图的分析价值，我们将纯计时收费按时长阶梯进行分布统计
                String cat;
                if (record.getParkingMinutes() <= 60) {
                    cat = "首小时短停收费";
                } else if (fee.compareTo(new BigDecimal("40.00")) >= 0) {
                    cat = "长时封顶收费";
                } else {
                    cat = "超时递增收费";
                }
                categoryMap.put(cat, categoryMap.getOrDefault(cat, BigDecimal.ZERO).add(fee));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalRevenue", totalRevenue);
        result.put("totalOrders", totalOrders);
        result.put("unpaidOrders", unpaidOrders);
        result.put("trendData", trendMap);
        result.put("categoryData", categoryMap);

        return Result.success(result);
    }
}