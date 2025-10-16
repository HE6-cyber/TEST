package com.jd.newnethp.diag.front.center.service.validate.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.validate.ValidateParameterService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component("validateRequestService")
public class ValidateRequestServiceImpl implements ValidateParameterService {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public boolean validateParameter(Map map) {
        String interfaceMethod = map.get("interfaceMethod").toString();
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "check_request_config", "");
        Map<String, Object> configMap = JsonUtil.parseObject(config, Map.class);
        if (MapUtils.isEmpty(configMap)) {
            return true;
        }
        Map<String, List<String>> excludeConfig = (Map<String, List<String>>) configMap.get(interfaceMethod);
        for (Map.Entry<String, List<String>> entry : excludeConfig.entrySet()) {
            if (Objects.nonNull(map.get(entry.getKey()))
                    && Objects.nonNull(entry.getValue())
                    && entry.getValue().contains(map.get(entry.getKey()))) {
                return false;
            }
        }
        return true;
    }
}
