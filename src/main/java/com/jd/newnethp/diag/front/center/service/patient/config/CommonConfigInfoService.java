package com.jd.newnethp.diag.front.center.service.patient.config;

import java.util.List;

/**
 * 配置信息服务
 *
 * @author madekai
 * @date 2020-01-15 15:54
 */
public interface CommonConfigInfoService {

    /**
     * 获取白名单配置
     *
     * @param source 来源
     * @return List<String>
     */
    List<String> getDomainNamesWhiteList(Integer source);
}
