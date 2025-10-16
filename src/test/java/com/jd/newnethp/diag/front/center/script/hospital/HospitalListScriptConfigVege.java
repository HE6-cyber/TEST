package com.jd.newnethp.diag.front.center.script.hospital;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname HospitalListScriptConfigVege
 * @Description 解析param参数 获取配置信息
 * @Date 2023/6/9 3:53 下午
 * @Created by xuheng
 */
public class HospitalListScriptConfigVege extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        logger.info("HospitalListScriptConfigVege-->inter");
        Map scriptConfig = new HashMap();
        try {
            Object paramObj = binding.getVariable("param");
            if (Objects.isNull(paramObj)) {
                logger.error("HospitalListScriptConfigVege paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            HospitalListParam param = (HospitalListParam) paramObj;
            logger.info("HospitalListScriptConfigVege param:{}", JsonUtil.toJSONString(param));
            if (StringUtil.isNotEmpty(param.getMapId()) && (TenantTypeEnum.JD_WEICAI.getCode().equals(param.getTenantId()) || TenantTypeEnum.JD_JD.getCode().equals(param.getTenantId()))){
                scriptConfig.put("hospitalSource","HospitalListSourceForWeiCaiMapVege");
                scriptConfig.put("hospitalExtendInfo", Arrays.asList("HospitalBuildDoctorListVega"));
            }
        } catch (Exception e) {
            logger.error("HospitalListScriptConfigVege#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_HOSPITALLISTSCRIPTCONFIGVEGE_ERROR, String.format("HospitalListScriptConfigVege error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return scriptConfig;
    }
}
