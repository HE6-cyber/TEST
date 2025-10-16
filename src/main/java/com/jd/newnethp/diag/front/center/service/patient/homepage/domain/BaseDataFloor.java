package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import java.util.Date;

/**
 * 楼层信息
 *
 * @author dupenglun
 * @date 2021-07-01 10:09
 */
public class BaseDataFloor {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 楼层id
     */
    private Long floorId;

    /**
     * 楼层顺序 从1开始
     */
    private Integer floorOrder;

    /**
     * 1-疾病词 2-医生词 3-科室词 4-医院词
     */
    private int wordType;

    /**
     * 模块id
     */
    private Long moduleId;

    /**
     * 模块名称
     */
    private String moduleName;

    /**
     * 环境标识 1-测试 2-预发 3-线上
     */
    private int envType;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    /**
     * 状态 0-无效 1-有效
     */
    private int status;

    /**
     * 楼层标识
     */
    private String floorName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFloorId() {
        return floorId;
    }

    public void setFloorId(Long floorId) {
        this.floorId = floorId;
    }

    public Integer getFloorOrder() {
        return floorOrder;
    }

    public void setFloorOrder(Integer floorOrder) {
        this.floorOrder = floorOrder;
    }

    public int getWordType() {
        return wordType;
    }

    public void setWordType(int wordType) {
        this.wordType = wordType;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public int getEnvType() {
        return envType;
    }

    public void setEnvType(int envType) {
        this.envType = envType;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getFloorName() {
        return floorName;
    }

    public void setFloorName(String floorName) {
        this.floorName = floorName;
    }
}
