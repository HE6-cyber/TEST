package com.jd.newnethp.diag.front.center.service.screenTool.strategy;

import com.jd.newnethp.diag.front.center.common.enums.robot.RobotCreateServiceStrategyEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author lijinzhao6
 * @description: 机器人创建服务策略工厂
 * @date 2024/5/22 10:56
 */
@Component
public class RobotCreateStrategyFactory {

    /**
     * 创建服务策略map
     */
    @Autowired
    private final Map<String, RobotCreateServiceStrategy> CREATE_COMPONENT_MAP = new ConcurrentHashMap<>();


    /**
     * 根据配置名称获取策略实现类
     *
     * @param strategyName
     * @return
     */
    public RobotCreateServiceStrategy getStrategyByName(String strategyName) {
        final String component = RobotCreateServiceStrategyEnum.getStrategyComponentByConfigName(strategyName);
        return CREATE_COMPONENT_MAP.get(component);
    }

}
