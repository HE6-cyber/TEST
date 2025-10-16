package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 随访商详页医生基础信息
 *
 * @author wufeifan5
 * @date 2022-09-21 14:51
 */
@Slf4j
@Service("surveySkuDetailDoctorBaseInfoInit")
public class SurveySkuDetailDoctorBaseInfoInit implements PageDisplayInitData {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailDoctorBaseInfoInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = Integer.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE).toString());
        //entryMode=4（用户权益随访模版场景）此场景下无医生信息。
        if (SurveyPlanSkuConstants.SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            return;
        }
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = null;
        DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
        queryParam.setTenantId(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        // 根据doctorId 或者 医生pin 查询医生信息
        if (paramMap.containsKey("doctorId") && Objects.nonNull(paramMap.get("doctorId"))) {
            queryParam.setDoctorId(Long.valueOf(paramMap.get("doctorId").toString()));
            doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(queryParam, ClientUtil.buildNhpClientInfo(null));
        } else if (paramMap.containsKey("doctorPin") && Objects.nonNull(paramMap.get("doctorPin"))) {
            queryParam.setDoctorPin((String) paramMap.get("doctorPin"));
            doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
        }
        if (Objects.isNull(doctorBaseInfoClientDTO)) {
            log.error("SurveySkuDetailDoctorBaseInfoInit#initData -> 医生信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DOCTOR_NULL);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_DOCTOR_PIN, doctorBaseInfoClientDTO.getPin());
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_DOCTOR_BASE_INFO, doctorBaseInfoClientDTO);
        log.info("SurveySkuDetailDoctorBaseInfoInit#initData -> end doctorPin:{}", doctorBaseInfoClientDTO.getPin());
        log.info("SurveySkuDetailDoctorBaseInfoInit#initData -> end doctorBaseInfo:{}", JsonUtil.toJSONString(doctorBaseInfoClientDTO));
    }

}