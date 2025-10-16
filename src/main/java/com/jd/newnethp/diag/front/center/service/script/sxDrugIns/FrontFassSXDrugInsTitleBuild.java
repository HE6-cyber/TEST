package com.jd.newnethp.diag.front.center.service.script.sxDrugIns;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 处理商详用药指导标题
 * @author lijingyi30
 * @date 2024-03-28 17:09
 * 2025年01月05日和荆一确认一废弃，迁移到复诊
 */
@Deprecated
public class FrontFassSXDrugInsTitleBuild extends SingletonScript {
    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Autowired
    private UserInfoSDKService userInfoService;
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired

    private  final boolean plusFreeTitleSwitch = true;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSXDrugInsTitleBuild->run,binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> resultMap = new HashMap();
        if(!binding.hasVariable("material") || !binding.hasVariable("configType") ||  !binding.hasVariable("channel")){
            logger.info("FrontFassSXDrugInsTitleBuild->run,resultMap={}",resultMap);
            return resultMap;
        }
        String material = (String) binding.getVariable("material");
        Integer channel = (Integer) binding.getVariable("channel");
        String pin = (String) binding.getVariable("pin");
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        try {
            adviceParamDTO.setMaterial(material);
            adviceParamDTO.setConfigType((Integer) binding.getVariable("configType"));
            adviceParamDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            adviceParamDTO.setChannel(channel);
            adviceParamDTO.setPin(pin);
        }catch (Exception e){
            logger.error("FrontFassSXDrugInsTitleBuild,run,error",e);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(adviceParamDTO);
        if(!ObjectUtils.isEmpty(adviceAssociateDTO) && plusFreeTitleSwitch){
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            for (AdviceCardDTO card : cardList) {
                if(card.getCardType() == 1 && isFreeTimes(adviceParamDTO.getPin())){
                    card.setTitle("PLUS免费 问医生");
                }
            }
        }
        JSONObject configJson = JsonUtil.parseObject(JsonUtil.toJSONString(adviceAssociateDTO));
        resultMap = (Map) CovertResultUtil.getFinalResult(configJson);
        logger.info("FrontFassSXDrugInsTitleBuild->run,resultMap={}", JsonUtil.toJSONString(resultMap));
        return resultMap;
    }

    private Boolean isFreeTimes(String userPin) {
        try {
//            boolean plus = userInfoService.isPlus(userPin);
//            if(!plus){
//                return false;
//            }
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            return Objects.nonNull(userBeneficialDTO);
        } catch (Exception e) {
            logger.error("PageDisplayPlusBeneficialInit-->initData error",e);
        }
        return false;
    }
}
