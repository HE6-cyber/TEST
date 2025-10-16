package com.jd.newnethp.diag.front.center.service.screenTool;

import lombok.Data;

import java.util.List;

/**
 * 检测前置检查配置
 * @author kuankuan
 * @date 2023/10/223:46 下午
 */
@Data
public class ScreenPreActionConfig {
    /**
     * 待检查队列
     */
    private List<ScreenPreActionItem> checkQueue;
}
