package com.dstar.smartparking.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dstar.smartparking.dto.ParkingSpaceQueryDTO;
import com.dstar.smartparking.dto.ParkingSpaceSaveDTO;
import com.dstar.smartparking.dto.ParkingSpaceStatusUpdateDTO;
import com.dstar.smartparking.entity.ParkingSpace;

import java.util.List;

public interface ParkingSpaceService {

    Page<ParkingSpace> pageList(ParkingSpaceQueryDTO queryDTO);

    ParkingSpace getDetail(Long id);

    List<ParkingSpace> recommend(Long areaId, String floorNo, Integer limit);

    boolean saveSpace(ParkingSpaceSaveDTO dto);

    boolean updateSpace(Long id, ParkingSpaceSaveDTO dto);

    boolean updateStatus(Long id, ParkingSpaceStatusUpdateDTO dto);

    boolean deleteById(Long id);
}