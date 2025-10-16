package com.jd.newnethp.diag.front.center.service.grayscale;

import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;

import java.util.Map;

/**
 * 试金石接口包装
 * @author liucaifu
 * @data 2021年07月26日
 */
public interface ABTestService {

    /**
     * 打标接口
     *
     * @param userInfo        用户信息，支持打标计算分流版本使用
     * @param expId           需要执行的实验ID
     * @param defaultExpLabel 该实验对应的默认实验版本
     * @return 实验版本
     */
    String getExpLabel(UserInfo userInfo, String expId, String defaultExpLabel);


    /**
     *
     * @param userInfo
     * @param expId
     * @param defaultExpLabel
     * @return
     */
    ExpLabel getExpLabelInfo(UserInfo userInfo, String expId, String defaultExpLabel);

    /**
     * 批量打标接口，一个用户要执行多个实验时使用
     *
     * @param userInfo     用户信息，支持打标计算分流版本使用
     * @param expIdInfoMap 实验信息，key为需要执行的实验ID，value为该实验对应的默认实验版本，默认实验版本为托底版本
     * @return 分流结果集合
     */
    Map<String, String> batchGetExpLabel(UserInfo userInfo, Map<String, String> expIdInfoMap);

    /**
     * 获取实验版本Integer类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    Integer getIntParamValue(String expId, String expLabel, String key, Integer defaultValue);

    /**
     * 获取实验版本Double类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    Double getDoubleValue(String expId, String expLabel, String key, Double defaultValue);

    /**
     * 获取实验版本String类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    String getStringValue(String expId, String expLabel, String key, String defaultValue);

    /**
     * 获取实验版本Boolean类型的参数
     *
     * @param expId        实验id
     * @param expLabel     实验版本
     * @param key          参数key
     * @param defaultValue 参数的默认值
     * @return 参数值
     */
    Boolean getBooleanValue(String expId, String expLabel, String key, Boolean defaultValue);

    /**
     * 上报埋点数据
     * @param userInfo
     * @param defaultLabel
     */
    ExpLabel getExpLabelAndReportByLog(UserInfo userInfo, ExpLabel defaultLabel);
}
