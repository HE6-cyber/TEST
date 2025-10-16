package com.jd.newnethp.diag.front.center.script.pagesupport

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.springframework.beans.factory.annotation.Autowired

/**
 * IM页底部我要康复按钮
 * pageSupportLatestSessionFass
 * author zhangshaodi
 * @date 2023/7/4 14:04
 */
class PageSupportLatestSessionFass extends SingletonScript{
    @Autowired
    private PatientHealthFileService patientHealthFileService;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    Object run(Binding binding) {

        Map resultMap = new HashMap();
        /**
         * 开关，为了便于线上控制
         */
        Boolean sfFirstOrderLimitSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "sfFirstOrderLimitSwitch",false);
        logger.info("CheckLatestSessionImpl->imServiceCheckRule->sfFirstOrderLimitSwitch={}", sfFirstOrderLimitSwitch);
        if (!sfFirstOrderLimitSwitch) {
            resultMap.put("haveLatestSession",true);
            return resultMap;
        }

        Object paramObj = binding.getVariable("param");
        logger.info("PageSupportLatestSessionFass paramObj:{}", paramObj);

        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        logger.info("PageSupportLatestSessionFass-->diagId:{}", diagInfo.getPlatformDiagId());
        logger.info("PageSupportLatestSessionFass-->diagInfo:{}", JsonUtil.toJSONString(diagInfo));
        Long doctorId = diagInfo.getReceptionDoctorId() == null ? diagInfo.getDoctorId() : diagInfo.getReceptionDoctorId();
        String userPin = diagInfo.getUserPin();

        PidDpinNewDTO pidDpinNewDTO = patientHealthFileService.queryLatestSession(doctorId, userPin);
        logger.info("PageSupportLatestSessionFass-->doctorId={},pidDpinNewDTO:{}", doctorId,JsonUtil.toJSONString(pidDpinNewDTO));
        /**
         * 这样做是因为会话的接口会返回对象，所以要再判断下pidDpinNewDTO.getPid()是否为null
         */
        resultMap.put("haveLatestSession",pidDpinNewDTO != null && pidDpinNewDTO.getPid() != null);
        return resultMap;
    }
}
