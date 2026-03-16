package com.dstar.smartparking.dto;

public class ParkingEntryDTO {

    private String plateNumber;
    private Long entrySpaceId;
    private String ownerName;
    private String ownerPhone;
    private String remark;

    public ParkingEntryDTO() {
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
