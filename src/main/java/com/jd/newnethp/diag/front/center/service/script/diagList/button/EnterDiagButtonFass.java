package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author xuheng
 * @Classname EnterDiagButtonFass
 * @Description 问诊单列表-进入问诊按钮
 * @Date 2025/9/11 17:54
 */
public class EnterDiagButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 根据诊断订单信息和查询结果数据，生成跳转链接。
     * @param binding 绑定对象，包含查询bean和上下文信息。
     * @return 跳转链接字符串。
     */
    @Override
    public Object run(Binding binding) {
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
                return null;
            }
            for (DiagOrderListItemResult diagOrderListItemResult : processDataList) {
                if (checkDiag(diagOrderListItemResult,queryDataMap.get(diagOrderListItemResult.getDiagId()+""))){
                    String jumpUrl = "https://im.healthjd.com/im/?diagId=" + diagOrderListItemResult.getDiagId();
                    QueryDiagListDTO queryDiagListDTO = queryDataMap.get(diagOrderListItemResult.getDiagId() + "");
                    if ((ListConstants.TRIAGESCHEDULE_2.equals(diagOrderListItemResult.getTriageSchedule()) && !DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus()))
                            || (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene()) && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus()))
                    ){
                        Integer businessStatus = queryDiagListDTO.getBusinessStatus();
                        if (businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)) {
                            //患者信息需要补全
                            jumpUrl = "https://m.healthjd.com/s/preInquiry?inquiryType=private_doctor&diagId="+diagOrderListItemResult.getDiagId();
                            if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
                                jumpUrl = "https://m.healthjd.com/s/preInquiryNew?doctorId="+diagOrderListItemResult.getDoctorId()+"&inquiryGuideScene=94&serviceTypeId=1&skuId="+queryDiagListDTO.getSkuId()+"&inDiagId="+diagOrderListItemResult.getDiagId()+"&orderId="+diagOrderListItemResult.getOrderId();
                            }
                            if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType()) && !PayStatusEnum.PAID.getPayStatus().equals(queryDiagListDTO.getPayStatus())){
                                jumpUrl = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId="+diagOrderListItemResult.getDoctorId();
                            }
                        }else {
                            // 卫材
                            if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                                // 卫材非复诊续方 https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=xxxxxx
                                if (!BusinessSceneEnum.WEICAI_FZXF_OLD.getType().equals(diagOrderListItemResult.getBusinessScene())
                                        && !BusinessSceneEnum.WEICAI_FZXF_NEW.getType().equals(diagOrderListItemResult.getBusinessScene())
                                ) {
                                    jumpUrl = "https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=" + diagOrderListItemResult.getDiagId();
                                } else {
                                    jumpUrl = "https://im.healthjd.com/im/?diagId=" + diagOrderListItemResult.getDiagId();
                                }
                            } else {
                                Integer businessScene = queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene();
                                if(Objects.equals(businessScene,648)){
                                    jumpUrl = "https://im.healthjd.com/im/?diagId=" + queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId();
                                } else if(Objects.equals(businessScene,649)){
                                    Long receptionDoctorId = queryDiagListDTO.getReceptionDoctorId();
                                    if(Objects.isNull(receptionDoctorId)){
                                        jumpUrl = "https://m.healthjd.com/s/quickinquirybeforeaccept?diagId="+queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId();
                                    }else{
                                        jumpUrl = "https://im.healthjd.com/im/?diagId="+queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId();
                                    }
                                }else {
                                    jumpUrl = "https://im.healthjd.com/im/?diagId=${diagOrderListItemResult.diagId}" + diagOrderListItemResult.getDiagId();
                                }
                            }
                        }
                    }

                    Integer businessScene = queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene();
                    if(Objects.equals(businessScene,14)){
                        // 待接诊
                        boolean waitReply = Objects.equals(PayStatusEnum.PAID.getPayStatus(), diagOrderListItemResult.getPayStatus())
                                && (Objects.equals(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus(), diagOrderListItemResult.getDiagnoseStatus())
                                || Objects.equals(DiagStatusEnum.WAIT_DOCTOR_ASSIGNED.getDiagnoseStatus(), diagOrderListItemResult.getDiagnoseStatus()))
                                && Objects.equals(CancelStatusEnum.DEFAULT.getCancelStatus(), diagOrderListItemResult.getCancelStatus());
                        if (waitReply) {
                            // 专家团队支付完成后跳待接诊页，待接诊页链接特殊处理
                            boolean jumpToSpecialWaitReplyPage = false;
                            if (StringUtil.isNotBlank(queryDiagListDTO.getBusinessData())) {
                                JSONObject businessDataJson = JSONObject.parseObject(queryDiagListDTO.getBusinessData());
                                if (businessDataJson.containsKey("orderTags")) {
                                    JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
                                    if (Objects.equals(orderTagsJson.get("multipleTeams"), "1")) {
                                        // 是需要医生分派的问诊单，返回特殊的待接诊页链接
                                        jumpToSpecialWaitReplyPage = true;
                                    }
                                }
                            }
                            if (jumpToSpecialWaitReplyPage) {
                                jumpUrl = "https://m.healthjd.com/s/quickinquirybeforeaccept?testTeam=testTeamList&diagId=" + queryDiagListDTO.getInnerBusinessDataInfo().getBusinessParentDiagId() + "&orderId=" + queryDiagListDTO.getOrderId() + "&sourceId=" + queryDiagListDTO.getSubsystemDiagSource();
                            }
                        }
                    }

                    // 添加进入问诊按钮
                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("进入问诊");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("进入问诊");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.ENTER_DIAG.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.ENTER_DIAG.getCode());
                    diagOrderListItemResult.getExtendInfo().put("afterPayUrl",jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单是否可以进入问诊页面。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表DTO对象。
     * @return 如果订单状态是待诊、在诊或在初诊医生处理中，并且是图文类或特定业务场景的订单，则返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())
                || DiagOrderStatusEnum.IN_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())
                || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(diagOrderListItemResult.getOrderStatus())
        ) {
            // 图文类的可以进入问诊 会诊单不可进入IM页
            if ((ServiceTypeEnum.IMAGE_TEXT.getId().equals(diagOrderListItemResult.getDiagType())
                    && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) ||
                    Objects.equals(diagOrderListItemResult.getBusinessScene(),649) || Objects.equals(diagOrderListItemResult.getBusinessScene(),648)
                    || Objects.equals(diagOrderListItemResult.getBusinessScene(), 680)
            ) {
                return true;
            }
        }
        return false;
    }
}
