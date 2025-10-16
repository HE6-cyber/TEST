package com.jd.newnethp.diag.front.center.service.commonlist.handler;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleCheckConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 参数校验模板
 * @author chenweixu3
 * @date 2023/3/21 9:39 PM
 **/
@Slf4j
@Component
public class ParamCheckTemplate extends ExecuteHandler {

    public void paramCheck(ListBaseContext context, List<ModuleCheckConfig> moduleCheckConfigList) {
        if (Objects.isNull(context) || CollectionUtil.isEmpty(moduleCheckConfigList)) {
            return;
        }
        for (ModuleCheckConfig moduleCheckConfig : moduleCheckConfigList) {
            if (super.paramCheckerMap.containsKey(moduleCheckConfig.getBean().getBeanName())) {
                super.paramCheckerMap.get(moduleCheckConfig.getBean().getBeanName()).checkParam(moduleCheckConfig, context);
            }
        }
    }

}