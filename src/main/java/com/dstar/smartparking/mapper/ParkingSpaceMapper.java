package com.dstar.smartparking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dstar.smartparking.entity.ParkingSpace;
import com.dstar.smartparking.vo.ParkingDistributionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ParkingSpaceMapper extends BaseMapper<ParkingSpace> {

    @Select("SELECT COUNT(*) FROM parking_space")
    Long countTotal();

    @Select("SELECT COUNT(*) FROM parking_space WHERE space_status = 1")
    Long countAvailable();

    @Select("SELECT COUNT(*) FROM parking_space WHERE space_status = 2")
    Long countOccupied();

    @Select("SELECT COUNT(*) FROM parking_space WHERE lock_status = 1")
    Long countLocked();

    @Select("SELECT COUNT(*) FROM parking_space WHERE space_status = 1 AND lock_status = 0")
    Long countRecommendable();

    @Select("""
            SELECT CONCAT('区域', IFNULL(area_id, 0)) AS name, COUNT(*) AS value
            FROM parking_space
            GROUP BY area_id
            ORDER BY area_id
            """)
    List<ParkingDistributionVO> countByArea();

    @Select("""
            SELECT IFNULL(floor_no, '未标注楼层') AS name, COUNT(*) AS value
            FROM parking_space
            GROUP BY floor_no
            ORDER BY floor_no
            """)
    List<ParkingDistributionVO> countByFloor();
}