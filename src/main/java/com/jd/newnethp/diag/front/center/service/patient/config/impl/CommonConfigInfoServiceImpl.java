package com.jd.newnethp.diag.front.center.service.patient.config.impl;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DomainConfigEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.service.patient.config.CommonConfigInfoService;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 配置信息服务
 *
 * @author madekai
 * @date 2020-01-15 16:00
 */
@Service
public class CommonConfigInfoServiceImpl implements CommonConfigInfoService {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public List<String> getDomainNamesWhiteList(Integer source) {
        DomainConfigEnum domainConfigEnum = DomainConfigEnum.fromSource(source);
        String domainNames = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, domainConfigEnum == null ? DomainConfigEnum.APP.getDuccKey() : domainConfigEnum.getDuccKey());
        if(StringUtil.isBlank(domainNames)){
            return null;
        }
        String[] domainNameArray = domainNames.split("\n");
        return Arrays.asList(domainNameArray);
    }
}
