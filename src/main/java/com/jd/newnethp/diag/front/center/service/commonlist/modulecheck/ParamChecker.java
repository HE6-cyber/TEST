package com.jd.newnethp.diag.front.center.service.commonlist.modulecheck;

import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleCheckConfig;

/**
 * 参数校验
 * @author chenweixu3
 * @date 2023/3/21 9:19 PM
 **/
public interface ParamChecker {

    /**
     * 参数校验
     * @param moduleCheckConfig 校验组件配置
     * @param context 上下文
     */
    void checkParam(ModuleCheckConfig moduleCheckConfig, ListBaseContext context);

}