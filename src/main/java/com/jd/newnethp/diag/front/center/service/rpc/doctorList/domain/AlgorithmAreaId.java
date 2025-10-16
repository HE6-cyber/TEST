package com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain;

/**
 * @Author liliting1
 * @Date 2024/2/1
 * @Description:
 * @Version 1.0
 */
public class AlgorithmAreaId {

    private String provinceId;
    private String cityId;
    private String countyId;
    private String townId;

    public String getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(String provinceId) {
        this.provinceId = provinceId;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    public String getCountyId() {
        return countyId;
    }

    public void setCountyId(String countyId) {
        this.countyId = countyId;
    }

    public String getTownId() {
        return townId;
    }

    public void setTownId(String townId) {
        this.townId = townId;
    }
}
