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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 校验参数
 *
 * @author pengdeman
 */
@Slf4j
@Component("validateParamService")
public class ValidateParamServiceImpl implements ValidateParameterService {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public boolean validateParameter(Map map) {
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CHECK_PARAM, "");
        Map<String, String> configMap = JsonUtil.parseObject(config, Map.class);
        if (MapUtils.isEmpty(configMap)) {
            return true;
        }
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            if (Objects.nonNull(map.get(entry.getKey())) && map.get(entry.getKey()).equals(entry.getValue())) {
                return false;
            }
        }
        return true;
    }
}
