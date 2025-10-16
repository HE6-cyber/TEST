package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.TemplateSkuDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SortedTemplatePaySkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.param.SortedPaySkusParam;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;

/**
 * 医生付费随访服务查询
 *
 * @author wufeifan5
 * @date 2022-09-21 14:28
 */
@Slf4j
@Service("surveySkuDetailTemplatePaySkuInit")
public class SurveySkuDetailTemplatePaySkuInit implements PageDisplayInitData {

    @Autowired
    public SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTemplatePaySkuInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        //entryMode=4-权益随访模版模式下无sku,不需要组装sku信息-b端合作博瑞二期添加
        if (SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE))) {
            return;
        }
        SortedPaySkusParam skusParam = new SortedPaySkusParam();
        skusParam.setEntryMode(Integer.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE).toString()));
        skusParam.setBusinessLine(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE) ? Integer.parseInt(paramMap.get(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE).toString()) : 1);
        skusParam.setTenantId(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        skusParam.setDoctorId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_DOCTOR_ID).toString()));
        skusParam.setSkuId(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_SKUID) ? Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_SKUID).toString()) : null);
        skusParam.setTaskGroupId(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TASK_GROUP_ID) ? Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TASK_GROUP_ID).toString()) : null);
        skusParam.setUserPin(pageDisplayContext.getUserPin());
        // 如果skuid && taskGroupId 全部为空，设置entryMode 为未指定任何任务
        if (Objects.isNull(skusParam.getSkuId()) && Objects.isNull(skusParam.getTaskGroupId())) {
            log.info("SurveySkuDetailTemplatePaySkuInit#initData -> set entryMode unknown");
            skusParam.setEntryMode(SurveyDataTypeEnum.UNKNOWN.getCode());
        }
        List<SortedTemplatePaySkuDTO> templatePaySku = surveyPlanRpcService.getSortedTemplatePaySkus(skusParam);
        if (CollectionUtils.isEmpty(templatePaySku)) {
            log.info("SurveySkuDetailTemplatePaySkuInit#initData -> templatePaySku is empty");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PAY_SERVICE_IS_EMPTY);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_TEMPLATE_PAY_SKU, templatePaySku);
        log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end templatePaySku:{}", JsonUtil.toJSONString(templatePaySku));
        // 重新指定选中sku 或者 taskGroupId
        for (SortedTemplatePaySkuDTO paySku : templatePaySku) {
            if (!paySku.getSelected()) {
                continue;
            }
            if (SurveyDataTypeEnum.SKU.getCode().equals(paySku.getDataType())) {
                paramMap.put(SurveyPlanSkuConstants.KEYWORD_SKUID, paySku.getSkuId());
                paramMap.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, SurveyDataTypeEnum.SKU.getCode());
                log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end skuId:{}", paySku.getSkuId());
                log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end entryMode:{}", SurveyDataTypeEnum.SKU.getCode());
            } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(paySku.getDataType())) {
                paramMap.put(SurveyPlanSkuConstants.KEYWORD_TASK_GROUP_ID, paySku.getTaskGroupId());
                paramMap.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, SurveyDataTypeEnum.TASK_GROUP.getCode());
                log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end taskGroupId:{}", paySku.getTaskGroupId());
                log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end entryMode:{}", SurveyDataTypeEnum.TASK_GROUP.getCode());
            }
            log.info("put templateId==============");
            paramMap.put(SurveyPlanSkuConstants.KEYWORD_TEMPLATEID,paySku.getTemplateId());
            paramMap.put(SurveyPlanSkuConstants.KEYWORD_MATCHED,paySku.getMatched());
            log.info("SurveySkuDetailTemplatePaySkuInit#initData -> end templateId:{}", paySku.getTemplateId());
        }
    }

}