package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import java.util.Map;

/**
 * 金刚位楼层配置信息-主数据
 *
 * @author dupenglun
 * @date 2021-07-01 09:52
 */
public class BaseDataFloorConfig {

    /**
     * 楼层标识
     */
    private Map<String, String> floorElementService;

    /**
     * 词类型
     */
    private Integer wordType;

    /**
     * 楼层类型
     */
    private String floorType;

    /**
     * 缓存版本号
     */
    private Integer version;

    /**
     * 缓存key
     */
    private String cacheKey;

    public Map<String, String> getFloorElementService() {
        return floorElementService;
    }

    public void setFloorElementService(Map<String, String> floorElementService) {
        this.floorElementService = floorElementService;
    }

    public Integer getWordType() {
        return wordType;
    }

    public void setWordType(Integer wordType) {
        this.wordType = wordType;
    }

    public String getFloorType() {
        return floorType;
    }

    public void setFloorType(String floorType) {
        this.floorType = floorType;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getCacheKey() {
        return cacheKey;
    }

    public void setCacheKey(String cacheKey) {
        this.cacheKey = cacheKey;
    }

    @Override
    public String toString() {
        return "BaseDataFloorConfig{" +
                "floorElementService=" + floorElementService +
                ", wordType=" + wordType +
                ", floorType='" + floorType + '\'' +
                ", version=" + version +
                ", cacheKey='" + cacheKey + '\'' +
                '}';
    }
}
