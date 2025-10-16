package com.jd.newnethp.diag.front.center.service.patient.toutiao.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.toutiao.DiagAbilityService;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 头条-问诊能力service
 *
 * @author madekai
 * @date 2020-01-29 15:50
 */
@Service
public class DiagAbilityServiceImpl implements DiagAbilityService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private JimRedisService jimRedisService;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public Integer getDiagAbilityStatus() {
        String num = jimRedisService.get("byte_dance_wait_doctor_reply_num");
        if(StringUtil.isBlank(num)){
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        logger.info("DiagAbilityServiceImpl-->getDiagAbilityStatus,num:{}", num);
        int limit = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "byte_dance_wait_doctor_reply_limit");
        if (Integer.parseInt(num) > limit) {
            return 1;
        }
        return 0;
    }
}
