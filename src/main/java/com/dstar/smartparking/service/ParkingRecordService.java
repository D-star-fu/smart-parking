package com.dstar.smartparking.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.dto.ParkingEntryDTO;
import com.dstar.smartparking.dto.ParkingExitDTO;
import com.dstar.smartparking.dto.ParkingRecordQueryDTO;
import com.dstar.smartparking.entity.ParkingRecord;

public interface ParkingRecordService {

    Page<ParkingRecord> pageList(ParkingRecordQueryDTO queryDTO);

    ParkingRecord getDetail(Long id);

    Long entry(ParkingEntryDTO dto);

    boolean exit(Long id, ParkingExitDTO dto);
}