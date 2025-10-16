package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.DiagListButtonShieldConfig;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.List;
import java.util.Objects;

/**
 * 问诊单列表复诊按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("reviewButtonCheckRule")
public class ReviewButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;

    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        log.info("ReviewButtonCheckRuleServiceImpl diagId={},diagOrderListItemResult={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult));
        log.info("ReviewButtonCheckRuleServiceImpl diagId={},queryDiagListDTO={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(queryDiagListDTO));

        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有复诊按钮
        if (!DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            returnResult = buildButtonList(diagOrderListItemResult, queryDiagListDTO);
        }
        log.info("ReviewButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }

    private Boolean buildButtonList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 订单状态（取其他组件重新计算的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // 问诊状态
        Integer diagStatus = diagOrderListItemResult.getDiagStatus();
        // 订单取消状态
        Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
        // 订单场景值
        Integer businessScene = diagOrderListItemResult.getBusinessScene();
        // innerBusinessDataInfo
        InnerBusinessData innerBusinessDataInfo = queryDiagListDTO.getInnerBusinessDataInfo();

        // 6.复诊按钮
        // 进入终态(完成、取消、已退款)的问诊单，且venderId不是安定、河南中医院、南开、卫材，且问诊类型不是家庭医生、专家团队
        // 1.非定向单,如果接诊过显示复诊,如果没有接诊,显示重新提问；一病多问,完成显示重新提问；
        // 2.定向单存在sid或gid显示复诊
        // 3.不是商品三期推荐scene
        // 4.便捷复诊-已取消,并且不是诊中,完成屏蔽复诊按钮
        boolean reviewButtonShieldFlag = FrontConstant.RECOMMENDED_SCENE.contains(businessScene + "")
                || (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST, businessScene + "")
                && (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus))
                && !(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagStatus)
                || DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagStatus)
        ));
        //加号 加号复诊按钮跳医生主页
        boolean addNumOrderFlag = String.valueOf(AddNumDiagStatusEnum.DOCTOR_REJECT.getCode()).equals(orderStatus) ||
                String.valueOf(AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode()).equals(orderStatus) ||
                String.valueOf(AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode()).equals(orderStatus) ||
                String.valueOf(AddNumDiagStatusEnum.PATIENT_CANCEL.getCode()).equals(orderStatus) ||
                String.valueOf(AddNumDiagStatusEnum.SUCCESS_END.getCode()).equals(orderStatus);
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && addNumOrderFlag){
            if (!ListConstants.DIAG_LIST_DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
                if (!reviewButtonShieldFlag) {
                    returnResult = true;
                }
            }
        }
        //加号

        if ((DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus) )
        ) {
            if (!VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())
                    && !VenderIdEnum.WEICAI.getTenantType().equals(queryDiagListDTO.getTenantType())
            ) {
                if (!DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                ) {
                    // 非定向单
                    if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                        // 非一病多问（40025）
                        // 如果接诊过，且医生未注销，显示复诊
                        if (queryDiagListDTO.getReceptionDoctorId() != null) {
                            if (innerBusinessDataInfo != null && (StringUtil.isNotEmpty(innerBusinessDataInfo.getSid()) || StringUtil.isNotEmpty(innerBusinessDataInfo.getGid()))) {
                                if (!ListConstants.DIAG_LIST_DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
                                    if (!reviewButtonShieldFlag) {
//                                        buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                                        returnResult = true;
                                    }
                                }
                            }
                        }
                    }
                    // 定向单
                    else {
                        if (innerBusinessDataInfo != null && (StringUtil.isNotEmpty(innerBusinessDataInfo.getSid()) || StringUtil.isNotEmpty(innerBusinessDataInfo.getGid()))) {
                            // 医生未注销 展示复诊
                            if (!DiagOrderConstants.DOCTOR_CANCEL_STATUS.equals(diagOrderListItemResult.getStatus())) {
                                if (!reviewButtonShieldFlag) {
//                                    buttonList.add(DiagOrderListButtonEnum.REVIEW.getCode());
                                    returnResult = true;
                                }
                            }
                        }
                    }
                }
            }
        }
        // 配置化按钮屏蔽
        if(returnResult && buttonShieldHandle(queryDiagListDTO)){
            returnResult = false;
        }
        log.info("ReviewButtonCheckRuleServiceImpl#buildButtonList -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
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
        // businessData和innerBusinessData转为object，使得jsonpath可以取businessData里面的字段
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
                log.info("ReviewButtonCheckRuleServiceImpl#buttonShieldHandle -> ShieldButtons={}", JsonUtil.toJSONString(config.getShieldButtons()));
                return true;
            }
        }
        return false;
    }
}
