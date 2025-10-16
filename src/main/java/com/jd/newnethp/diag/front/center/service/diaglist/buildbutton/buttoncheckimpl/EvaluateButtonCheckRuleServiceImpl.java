package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.DiagListButtonShieldConfig;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 问诊单列表评价按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("evaluateButtonCheckRule")
public class EvaluateButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;

    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;

        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有评价按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            // 未评价 展示评价按钮
            if (!AnalysisBusinessIdentification.getIsEvaluatedIndex(queryDiagListDTO.getBusinessIdentification())) {
                // 在问诊单完成状态下，除去家庭医生和专家团队 展示评价按钮
                if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                        && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                ) {
                    returnResult = true;
                    if (returnResult & buttonShieldHandle(queryDiagListDTO)) {
                        returnResult = false;
                    }
                }
            }
        }

        log.info("EvaluateButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }

    /**
     * 按钮屏蔽服务
     */
    private Boolean buttonShieldHandle(QueryDiagListDTO queryDiagListDTO) {
        if (Objects.isNull(queryDiagListDTO)) {
            return false;
        }
        // 获取DUCC配置，需要屏蔽的场景及屏蔽类型
        List<DiagListButtonShieldConfig> buttonShieldConfigs = listDuccConfigManager.getButtonShieldConfigs();
        if (CollectionUtils.isEmpty(buttonShieldConfigs)) {
            return false;
        }
        String businessData = queryDiagListDTO.getBusinessData();
        String innerBusinessData = queryDiagListDTO.getInnerBusinessData();
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(queryDiagListDTO));
        if (StringUtil.isNotBlank(businessData)) {
            jsonObject.put("businessData", JsonUtil.parseObject(businessData));
        }
        if (StringUtil.isNotBlank(innerBusinessData)) {
            jsonObject.put("innerBusinessData", JsonUtil.parseObject(innerBusinessData));
        }
        BusinessConfig diagInfoJson = new JsonObjectConfig(JsonUtil.toJSONString(jsonObject));
        for (DiagListButtonShieldConfig config : buttonShieldConfigs) {
            if (StringUtil.isBlank(config.getShieldKeyPath()) || CollectionUtil.isEmpty(config.getShieldIndicators()) || CollectionUtil.isEmpty(config.getShieldButtons())) {
                continue;
            }
            // 获取问诊单屏蔽指标，如果获取不到该指标则不进行屏蔽
            String shieldIndicator = diagInfoJson.getString(config.getShieldKeyPath());
            if (config.getShieldIndicators().contains(shieldIndicator)) {
                log.info("DiagListBuildButtonAndJumpUrlImpl#buttonShieldHandle -> ShieldButtons={}", JsonUtil.toJSONString(config.getShieldButtons()));
                return true;
            }
        }
        return false;
    }
}
