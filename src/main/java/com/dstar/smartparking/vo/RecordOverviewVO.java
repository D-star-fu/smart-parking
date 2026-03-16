package com.dstar.smartparking.vo;

public class RecordOverviewVO {

    private Long totalRecordCount;
    private Long parkingCount;
    private Long finishedCount;
    private Long paidCount;
    private Long unpaidCount;
    private Long todayEntryCount;
    private Long todayExitCount;

    public RecordOverviewVO() {
    }

    public Long getTotalRecordCount() {
        return totalRecordCount;
    }

    public void setTotalRecordCount(Long totalRecordCount) {
        this.totalRecordCount = totalRecordCount;
    }

    public Long getParkingCount() {
        return parkingCount;
    }

    public void setParkingCount(Long parkingCount) {
        this.parkingCount = parkingCount;
    }

    public Long getFinishedCount() {
        return finishedCount;
    }

    public void setFinishedCount(Long finishedCount) {
        this.finishedCount = finishedCount;
    }

    public Long getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(Long paidCount) {
        this.paidCount = paidCount;
    }

    public Long getUnpaidCount() {
        return unpaidCount;
    }

    public void setUnpaidCount(Long unpaidCount) {
        this.unpaidCount = unpaidCount;
    }

    public Long getTodayEntryCount() {
        return todayEntryCount;
    }

    public void setTodayEntryCount(Long todayEntryCount) {
        this.todayEntryCount = todayEntryCount;
    }

    public Long getTodayExitCount() {
        return todayExitCount;
    }

    public void setTodayExitCount(Long todayExitCount) {
        this.todayExitCount = todayExitCount;
    }
}