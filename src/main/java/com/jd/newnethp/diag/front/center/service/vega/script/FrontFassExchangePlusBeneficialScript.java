package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 兑换plus权益
 *
 * @author zhangyafeng1
 * @date 2024-12-23 16:58
 */
public class FrontFassExchangePlusBeneficialScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassExchangePlusBeneficialScript.class);

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;

    @Override
    public Object run(Binding binding) {
        String userPin = (String) binding.getVariable("pin");
        if (StringUtil.isBlank(userPin)) {
            return new HashMap();
        }

        Map<String, Object> resMap = new HashMap();
        UserServicePackageDTO packageDTO = rightsInfoExportRpc.exchangeRealPlusRight(userPin);
        if (Objects.nonNull(packageDTO)) {
            resMap.put("recordId", packageDTO.getRecordId());
        }
        return resMap;

    }
}
