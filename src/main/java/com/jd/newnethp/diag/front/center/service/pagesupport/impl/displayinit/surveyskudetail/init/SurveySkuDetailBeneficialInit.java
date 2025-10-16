package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.terse.UserRightItemStandardDTO;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserRightItemParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 随访模板sku初始化
 *
 * @author wufeifan5
 * @date 2022-09-21 15:17
 */
@Slf4j
@Service("surveySkuDetailBeneficialInit")
public class SurveySkuDetailBeneficialInit implements PageDisplayInitData {

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Map<String,Object> paramMap = pageDisplayContext.getContextParam();
        String userPin = pageDisplayContext.getUserPin();
        if(StringUtil.isBlank(userPin)){
            return;
        }
        //通过用户权益id获取随访模版id
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (SurveyPlanSkuConstants.SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            Object businessUserRightItemId = paramMap.get(SurveyPlanSkuConstants.KEYWORD_BUSINESS_USER_RIGHT_ITEM_ID);
            //entryMode=4（用户权益随访模版场景），用户权益id必传
            if(Objects.isNull(businessUserRightItemId) || StringUtil.isBlank(String.valueOf(businessUserRightItemId))){
                throw new BusinessException(AppBusinessErrorCode.NO_USABLE_RIGHT);
            }
            QueryUserRightItemParam itemParamPO = new QueryUserRightItemParam();
            itemParamPO.setUserPin(userPin);
            itemParamPO.setBusinessUserRightItemId(Long.valueOf(String.valueOf(businessUserRightItemId)));
            UserRightItemStandardDTO userRightItemStandardDTO = userAccountForAppExportServiceRpc.queryStandardUserRightItemInfo(itemParamPO);
            //entryMode=4（用户权益随访模版场景），权益不能为空或随访模版id不能为空，
            if(userRightItemStandardDTO == null || userRightItemStandardDTO.getBusinessBeneficialAttributeId() == null) {
                throw new BusinessException(AppBusinessErrorCode.NO_USABLE_RIGHT);
            }
            paramMap.put("templateId", userRightItemStandardDTO.getBusinessBeneficialAttributeId());
            return;
        }

        Object beneficialIdObj = paramMap.get(SurveyPlanSkuConstants.KEYWORD_BENEFICIAL_ID);
        if(Objects.isNull(beneficialIdObj) || StringUtil.isBlank(String.valueOf(beneficialIdObj))){
            return;
        }

        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(pageDisplayContext.getUserPin(), Long.valueOf(String.valueOf(beneficialIdObj)));

        // 校验权益是否生效
        if(!UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO)){
            paramMap.put(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,false);
            return;
        }
        // 权益给的映射医生服务的属性key
        String propIdsMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFICIAL_MAPPING_DOCTOR_SKUID_KEY,"");
        Map<String,String> doctorAndSku = Maps.newHashMap();
        if(StringUtil.isNotBlank(propIdsMapping)){
            // key-->rightPropsRelationDTO.getPropId(), value:上下文key
            Map<String,String> map = JsonUtil.parseObject(propIdsMapping,new TypeReference<Map<String,String>>(){});
            List<RightPropsRelationDTO> list= userBeneficialDTO.getRightProps();
            if(CollectionUtil.isNotEmpty(list)){
                for(RightPropsRelationDTO rightPropsRelationDTO : list){
                    String key = map.get(String.valueOf(rightPropsRelationDTO.getPropId()));
                    if(StringUtil.isNotBlank(key) && StringUtil.isNotBlank(rightPropsRelationDTO.getPropvalueName())){
                        doctorAndSku.put(key,String.valueOf(rightPropsRelationDTO.getPropvalueName()));
                    }
                }
            }
        }
        if(MapUtils.isEmpty(doctorAndSku)){
            Profiler.businessAlarm(UmpCustomKeyConstant.SURVEY_BENEFICIAL_NO_DOCTOR_SKU, String.format("随访权益无绑定医生skuId,logId:%s,traceId:%s,beneficialId:%s,userPin:%s,调用依赖接口%s",
                    MDC.get(SystemConstant.RX_LOGID), PfinderContext.getInstance().traceId(),beneficialIdObj,pageDisplayContext.getUserPin(),"com.jd.medicine.settlement.purse.export.account.UserAccountExportService.queryBeneficial"));
            // 无绑定医生跳过逻辑
            return;
        }else{
            String skuId = doctorAndSku.get("skuId");
            paramMap.put(SurveyPlanSkuConstants.KEYWORD_BENEFICIAL_SKUID,skuId);
            paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_BENEFICIAL,userBeneficialDTO);
            // 有绑定医生,要看前端给传入skuId没有,如果有已前端传入的为主,防止每次进入都是权益对应sku的页面信息
            Object paramSkuIdObj = paramMap.get(SurveyPlanSkuConstants.KEYWORD_SKUID);
            if(Objects.isNull(paramSkuIdObj) || StringUtil.isBlank(String.valueOf(paramSkuIdObj))){
                paramMap.put(SurveyPlanSkuConstants.KEYWORD_SKUID,skuId);
            }else{
                if(!Objects.equals(String.valueOf(paramSkuIdObj),skuId)){
                    return;
                }
            }
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL,true);
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            log.error("SurveySkuDetailBeneficialInit--> init is error", t);
        }
        return false;
    }
}
