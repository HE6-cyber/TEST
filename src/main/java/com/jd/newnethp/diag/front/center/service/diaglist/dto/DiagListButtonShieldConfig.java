package com.jd.newnethp.diag.front.center.service.diaglist.dto;

import lombok.Data;

import java.util.Set;

/**
 * 问诊单列表-按钮屏蔽服务配置实体
 * @author chenweixu3
 * @date 2023/3/14 4:50 PM
 **/
@Data
public class DiagListButtonShieldConfig {

    /**
     * 需要根据问诊单来进行屏蔽按照的字段路径
     */
    private String shieldKeyPath;
    /**
     * 满足屏蔽的值集合
     */
    private Set<String> shieldIndicators;
    /**
     * 需要屏蔽的button
     */
    private Set<String> shieldButtons;

}