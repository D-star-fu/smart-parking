package com.dstar.smartparking.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ParkingRecordExportVO {
    @ColumnWidth(20)
    @ExcelProperty("车牌号码")
    private String plateNumber;

    @ColumnWidth(25)
    @ExcelProperty("入场时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime entryTime;

    @ColumnWidth(25)
    @ExcelProperty("出场时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime exitTime;

    @ColumnWidth(15)
    @ExcelProperty("停车时长(分钟)")
    private Integer parkingMinutes;

    @ColumnWidth(15)
    @ExcelProperty("停车费用(元)")
    private BigDecimal fee;
}