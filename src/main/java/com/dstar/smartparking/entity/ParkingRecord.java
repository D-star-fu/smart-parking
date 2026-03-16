package com.dstar.smartparking.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("parking_record")
public class ParkingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String recordNo;
    private Long carId;
    private String plateNumber;
    private String ownerName;
    private String ownerPhone;
    private LocalDateTime entryTime;
    private Long entryOperatorId;
    private Long entryAreaId;
    private Long entrySpaceId;
    private LocalDateTime exitTime;
    private Long exitOperatorId;
    private Integer parkingMinutes;
    private Integer recordStatus;
    private Long chargeRuleId;
    private Integer payStatus;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

    public ParkingRecord() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRecordNo() {
        return recordNo;
    }

    public void setRecordNo(String recordNo) {
        this.recordNo = recordNo;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public Long getEntryOperatorId() {
        return entryOperatorId;
    }

    public void setEntryOperatorId(Long entryOperatorId) {
        this.entryOperatorId = entryOperatorId;
    }

    public Long getEntryAreaId() {
        return entryAreaId;
    }

    public void setEntryAreaId(Long entryAreaId) {
        this.entryAreaId = entryAreaId;
    }

    public Long getEntrySpaceId() {
        return entrySpaceId;
    }

    public void setEntrySpaceId(Long entrySpaceId) {
        this.entrySpaceId = entrySpaceId;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public Long getExitOperatorId() {
        return exitOperatorId;
    }

    public void setExitOperatorId(Long exitOperatorId) {
        this.exitOperatorId = exitOperatorId;
    }

    public Integer getParkingMinutes() {
        return parkingMinutes;
    }

    public void setParkingMinutes(Integer parkingMinutes) {
        this.parkingMinutes = parkingMinutes;
    }

    public Integer getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    public Long getChargeRuleId() {
        return chargeRuleId;
    }

    public void setChargeRuleId(Long chargeRuleId) {
        this.chargeRuleId = chargeRuleId;
    }

    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }
}