package com.dstar.smartparking.dto;

public class ParkingRecordQueryDTO {

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String plateNumber;
    private Long entrySpaceId;
    private Integer recordStatus;

    public ParkingRecordQueryDTO() {
    }

    public Integer getPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public Long getEntrySpaceId() {
        return entrySpaceId;
    }

    public void setEntrySpaceId(Long entrySpaceId) {
        this.entrySpaceId = entrySpaceId;
    }

    public Integer getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }
}
