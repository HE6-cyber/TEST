package com.jd.newnethp.diag.front.center.service.sessionlist.dto;

import lombok.Data;

/**
 * 会话列表-查询入参实体
 * @author chenweixu3
 * @date 2023/4/24 3:38 PM
 **/
@Data
public class SessionListRequestParam {

    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 租户
     */
    private String tenantType;
    /**
     * 第几页
     */
    private Integer pageNum;
    /**
     * 第几页
     */
    private Integer pageSize;
    /**
     * 纬度
     */
    private Double lat;
    /**
     * 经度
     */
    private Double lon;

}