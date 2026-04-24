package com.dstar.smartparking.controller;

import com.alibaba.excel.EasyExcel;
import com.dstar.smartparking.common.result.Result;
import com.dstar.smartparking.entity.ParkingRecord;
import com.dstar.smartparking.mapper.ParkingRecordMapper;
import com.dstar.smartparking.utils.FinanceUtil;
import com.dstar.smartparking.vo.ParkingRecordExportVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired
    private ParkingRecordMapper parkingRecordMapper;

    // 预览接口升级：返回 VO 对象，并动态计算好每一笔费用
    @GetMapping("/preview")
    public Result<List<ParkingRecordExportVO>> getPreviewData() {
        List<ParkingRecord> list = parkingRecordMapper.selectList(null);
        List<ParkingRecordExportVO> previewList = list.stream().map(record -> {
            ParkingRecordExportVO vo = new ParkingRecordExportVO();
            BeanUtils.copyProperties(record, vo);

            // 页面预览同样调用财务工具计算费用
            BigDecimal fee = FinanceUtil.calculateFee(record.getParkingMinutes());
            vo.setFee(fee);

            return vo;
        }).collect(Collectors.toList());

        return Result.success(previewList);
    }

    // 导出接口保持不变
    @GetMapping("/excel")
    public void exportExcel(HttpServletResponse response) throws IOException {
        List<ParkingRecord> list = parkingRecordMapper.selectList(null);
        List<ParkingRecordExportVO> exportList = list.stream().map(record -> {
            ParkingRecordExportVO vo = new ParkingRecordExportVO();
            BeanUtils.copyProperties(record, vo);

            // 导出计算费用
            BigDecimal fee = FinanceUtil.calculateFee(record.getParkingMinutes());
            vo.setFee(fee);

            return vo;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("停车记录报表", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), ParkingRecordExportVO.class).sheet("记录").doWrite(exportList);
    }
}