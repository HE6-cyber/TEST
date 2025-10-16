package com.jd.newnethp.diag.front.center.service.fass;

import java.util.List;
import java.util.Map;

/**
 * 多函数脚本执行业务
 *
 * @author pengdeman
 */
public interface FassExecuteService {
    /**
     * scriptScene
     */
    String SCRIPT_SCENE = "scriptScene";

    /**
     * 执行函数脚本
     * 脚本名字要加前缀FrontFass
     *
     * @param param
     * @return
     */
    Map executeFaasScript(Map<String, Object> param);
    /**
     * 执行函数脚本
     *
     * @param param
     * @return
     */
    Map executeFaasScriptList(Map<String, Object> param, List<String> scriptList);

    /**
     * 脚本校验工具
     * @param param
     * @param scriptList
     * @return true false
     */
    boolean checkFaasScriptList(Map<String, Object> param, List<String> scriptList);
}
