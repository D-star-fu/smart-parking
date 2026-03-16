package com.dstar.smartparking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dstar.smartparking.entity.ParkingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ParkingRecordMapper extends BaseMapper<ParkingRecord> {

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0")
    Long countTotal();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND record_status = 1")
    Long countParking();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND record_status = 2")
    Long countFinished();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND pay_status = 1")
    Long countPaid();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND pay_status = 0")
    Long countUnpaid();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND DATE(entry_time) = CURDATE()")
    Long countTodayEntry();

    @Select("SELECT COUNT(*) FROM parking_record WHERE deleted = 0 AND exit_time IS NOT NULL AND DATE(exit_time) = CURDATE()")
    Long countTodayExit();
}