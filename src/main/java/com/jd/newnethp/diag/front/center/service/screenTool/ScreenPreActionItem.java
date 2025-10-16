package com.jd.newnethp.diag.front.center.service.screenTool;

import lombok.Data;

import java.util.Map;

/**
 * 检查项
 * @author kuankuan
 * @date 2023/10/223:48 下午
 */
@Data
public class ScreenPreActionItem {
    /**
     * 检查脚本
     */
    private String script;
    /**
     * actionName
     */
    private String actionName;
    /**
     * 入参
     */
    private Map<String,Object> scriptInputMap;

    /**
     * 脚本输出Map
     */
    private Map<String,Object> scriptOutputMap;

}
