package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.tool.BusinessStatusUtil;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 问诊单列表复诊按钮
 *
 * 复诊按钮和进入问诊逻辑一样  所以进入问诊按钮也用该组件
 * author zhangshaodi
 *
 * @date 2023/7/21 11:00
 */
@Slf4j
@Service("reviewButtonService")
public class ReviewButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"review", true);
            if(!buttonSwitch){
                log.info("ReviewButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            DiagOrderListParam requestParam = buildButtonParam.getRequestParam();
            log.info("ReviewButtonServiceImpl diagID={},diagOrderListItemResult={},buttonBaseConfig={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult),JsonUtil.toJSONString(buttonBaseConfig));
            log.info("ReviewButtonServiceImpl diagID={},jumpUrlConfigJson={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(jumpUrlConfigJson));
            log.info("ReviewButtonServiceImpl diagID={},paramJsonObj={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(paramJsonObj));

            Integer diagType = diagOrderListItemResult.getDiagType();
            Integer businessScene = diagOrderListItemResult.getBusinessScene();
            Integer diagStatus = diagOrderListItemResult.getDiagStatus();
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            Integer serviceType = diagOrderListItemResult.getServiceType();

            /**
             * 以下if的顺序是从前端迁过来的，没有十足把握不要擅自更改顺序
             */
            if (DiagTypeEnum.CARE.getId().equals(diagType)) {
                log.info("ReviewButtonServiceImpl ,关爱卡 return diagID={}",diagOrderListItemResult.getDiagId());
                return;
            }

            DiagListButtonDTO reviewButton = new DiagListButtonDTO();
            reviewButton.setSort(buttonBaseConfig.getSort());
            reviewButton.setButtonName(buttonBaseConfig.getDesc());
            reviewButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
//            if(Objects.equals(businessScene,648) || Objects.equals(businessScene,649)){
//                reviewButton.setDesc(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getDesc());
//                reviewButton.setCode(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getCode());
//                Long diagId = paramJsonObj.getJSONObject("innerBusinessData").getLong("businessParentDiagId");
//                diagOrderListItemResult.getDiagListButton().add(reviewButton);
//                if(Objects.equals(businessScene,649)){
//                    if(Objects.equals(DiagOrderStatusEnum.WAIT_DIAG.getCode(),orderStatus)){
//                        reviewButton.setJumpUrl("https://m.healthjd.com/s/quickinquirybeforeaccept?diagId="+diagId);
//                    }else{
//                        reviewButton.setJumpUrl("https://im.healthjd.com/im/?diagId=?diagId="+diagId);
//                    }
//                }else{
//                    reviewButton.setJumpUrl("https://im.healthjd.com/im/?diagId=?diagId="+diagId);
//                }
//                return;
//            }
            if(BusinessSceneEnum.SURVEY_SKU.getType().equals(businessScene) || BusinessSceneEnum.SURVEY_SKU_BENEFITS.getType().equals(businessScene)){
                if(DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagStatus) || diagStatus == 5 ){
                    log.info("ReviewButtonServiceImpl getAddAgainButton diagId={}",diagOrderListItemResult.getDiagId());
                    getAddAgainButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                    return;
                }
                log.info("ReviewButtonServiceImpl getEnterServiceButton diagId={}",diagOrderListItemResult.getDiagId());
                getEnterServiceButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)) {
                log.info("ReviewButtonServiceImpl getReviewDiagTypeButton diagId={}",diagOrderListItemResult.getDiagId());
                getReviewDiagTypeButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)) {
                if(DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)){
                    log.info("ReviewButtonServiceImpl diagId={} diagType={} orderStatus={}",diagOrderListItemResult.getDiagId(),diagType,orderStatus);
                    return;
                }

                log.info("ReviewButtonServiceImpl getAnswerDetailButton diagId={}",diagOrderListItemResult.getDiagId());
                getAnswerDetailButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            /**
             * 11 代表京东健康APP
             * 2 代表京东APP
             */
            Integer queryChannel = requestParam.getQueryChannel();
            if (DiagTypeEnum.VIDEO_FAST_DIAG.getId().equals(diagType) && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)) {
                if(queryChannel != null && (queryChannel == 11 || queryChannel == 2)){
                    log.info("ReviewButtonServiceImpl diagId={} diagType={} orderStatus={}",diagOrderListItemResult.getDiagId(),diagType,orderStatus);
                    return;
                }
            }

            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceType)) {
                log.info("ReviewButtonServiceImpl getReviewServiceTypeButton diagId={}",diagOrderListItemResult.getDiagId());
                getReviewServiceTypeButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagOrderListItemResult.getCancelStatus())
                    && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagStatus)
                    && BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(businessScene)
                    && StringUtil.isBlank(diagOrderListItemResult.getPatientAge())
            ){
                log.info("ReviewButtonServiceImpl diagId={} cancelStatus={} diagStatus={},businessScene={}",diagOrderListItemResult.getDiagId(),diagOrderListItemResult.getCancelStatus(),diagStatus,businessScene);
                return;
            }

            if(TriageScheduleEnum.RECEPTION_DOCTOR_CONFIRMED.getCode().equals(diagOrderListItemResult.getTriageSchedule())
                    && !DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)){
                log.info("ReviewButtonServiceImpl getAfterPayButton diagId={} orderStatus={}",diagOrderListItemResult.getDiagId(),orderStatus);
                getAfterPayButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if(BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(businessScene)
                    && DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)){
                log.info("ReviewButtonServiceImpl getAfterPayButton businessScene={},diagId={}",businessScene,diagOrderListItemResult.getDiagId());
                getAfterPayButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if(TriageScheduleEnum.RECEPTION_DOCTOR_UN_CONFIRM.getCode().equals(diagOrderListItemResult.getTriageSchedule())
                    && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)){
                log.info("ReviewButtonServiceImpl getTriageScheduleButton diagId={}",diagOrderListItemResult.getDiagId());
                getTriageScheduleButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

        }catch (Exception e){
            log.error("ReviewButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ReAskButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 获取再次加入按钮
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     */
    public void getAddAgainButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            // 7.随访 再次加入
            String addAgainUrl = null;
            if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())) {
                Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
                String orderStatus = diagOrderListItemResult.getOrderStatus();
                // 已取消
                if (CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                        || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                ) {
                    addAgainUrl = ContentReplaceUtil.getReplaceCompletedContent(
                            jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()),
                            paramJsonObj.toJSONString());

                }
                // 未取消
                else {
                    // 待支付或已完成
                    if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus) || DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
                        addAgainUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ADD_AGAIN_URL.getKey()),
                                paramJsonObj.toJSONString());
                    }

                }
            }

            reviewButton.setDesc(DiagListJumpUrlEnum.ADD_AGAIN_URL.getDesc());
            reviewButton.setCode(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode());
            reviewButton.setJumpUrl(addAgainUrl);
            log.info("ReviewButtonServiceImpl return button diagId={},addAgainButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
            diagOrderListItemResult.getDiagListButton().add(reviewButton);
        } catch (Exception e) {
            log.error("ReviewButtonServiceImpl getAddAgainButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_ADD_AGAIN_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getAddAgainButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 进入服务按钮
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getEnterServiceButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            // 7.随访（进入服务）
            if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())) {
                Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
                String orderStatus = diagOrderListItemResult.getOrderStatus();

                if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                        && !CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                ) {
                    String enterServiceUrl = null;
                    // 进行中
                    if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    ) {

                        enterServiceUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ENTER_SERVICE_URL.getKey()),
                                paramJsonObj.toJSONString());

                        reviewButton.setDesc(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getDesc());
                        reviewButton.setCode(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode());
                        reviewButton.setJumpUrl(enterServiceUrl);
                        log.info("ReviewButtonServiceImpl return button diagId={},enterServiceButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                        diagOrderListItemResult.getDiagListButton().add(reviewButton);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ReviewButtonServiceImpl getEnterServiceButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_ENTER_SERVICE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getEnterServiceButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getReviewDiagTypeButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            // 6.复诊
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
                String reviewDiagTypeUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_DIAG_TYPE_URL.getKey()),
                        paramJsonObj.toJSONString());
                reviewButton.setDesc(DiagListJumpUrlEnum.REVIEW_DIAG_TYPE_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.REVIEW_DIAG_TYPE_URL.getCode());
                reviewButton.setJumpUrl(reviewDiagTypeUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},reviewButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                diagOrderListItemResult.getDiagListButton().add(reviewButton);
            }
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getReviewDiagTypeButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_REVIEW_DIAG_TYPE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getReviewDiagTypeButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 获取复诊医生首页按钮
     * @param diagOrderListItemResult 诊断订单列表项结果
     * @param jumpUrlConfigJson 跳转URL配置JSON
     * @param paramJsonObj 参数JSON对象
     * @param reviewButton 复诊按钮DTO
     */
    public void getReviewDoctorHomeButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            // 6.复诊
                String reviewDiagTypeUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_DOCTOR_HOME_URL.getKey()),
                        paramJsonObj.toJSONString());
                reviewButton.setDesc(DiagListJumpUrlEnum.REVIEW_DOCTOR_HOME_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.REVIEW_DOCTOR_HOME_URL.getCode());
                reviewButton.setJumpUrl(reviewDiagTypeUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},reviewButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                diagOrderListItemResult.getDiagListButton().add(reviewButton);
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getReviewDoctorHomeButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_REVIEW_DIAG_TYPE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getReviewDiagTypeButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getAnswerDetailButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        DiagListButtonDTO answerDetailButton = new DiagListButtonDTO();
        try {
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            if (Objects.nonNull(queryDiagListDTO.getDiagType()) && Objects.equals(queryDiagListDTO.getDiagType(), 40025)){
                String answerDetailUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ANSWER_DETAIL_URL.getKey()),
                        paramJsonObj.toJSONString());
                reviewButton.setDesc(DiagListJumpUrlEnum.ANSWER_DETAIL_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.ANSWER_DETAIL_URL.getCode());
                reviewButton.setJumpUrl(answerDetailUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},answerDetailButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(answerDetailButton));
                diagOrderListItemResult.getDiagListButton().add(answerDetailButton);
            }
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getAnswerDetailButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_ANSWER_DETAIL_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getAnswerDetailButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getReviewServiceTypeButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            //加号订单 复诊跳医生首页
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(diagOrderListItemResult.getServiceType()) && DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagOrderListItemResult.getDiagType())) {
                log.info("ReviewButtonServiceImpl getReviewDoctorHomeButton diagId={}",diagOrderListItemResult.getDiagId());
                getReviewDoctorHomeButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,reviewButton);
                return;
            }

            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(diagOrderListItemResult.getServiceType())) {
                String reviewServiceTypeUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.REVIEW_SERVICE_TYPE_URL.getKey()),
                        paramJsonObj.toJSONString());
                reviewButton.setDesc(DiagListJumpUrlEnum.REVIEW_SERVICE_TYPE_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.REVIEW_SERVICE_TYPE_URL.getCode());
                reviewButton.setJumpUrl(reviewServiceTypeUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},reviewServiceTypeButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                diagOrderListItemResult.getDiagListButton().add(reviewButton);
            }
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getReviewServiceTypeButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_REVIEW_SERVICE_TYPE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getReviewServiceTypeButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 支付完成后跳转地址
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getAfterPayButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
//            QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(paramJsonObj.get("queryDiagListDTO")+"", new TypeReference<QueryDiagListDTO>() {});
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            // 8.获取支付完成后跳转页面
            if ((ListConstants.TRIAGESCHEDULE_2.equals(diagOrderListItemResult.getTriageSchedule()) && !DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus()))
                    || (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene()) && DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus()))
            ) {
                reviewButton.setDesc(DiagListJumpUrlEnum.AFTER_PAY_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.AFTER_PAY_URL.getCode());

                String afterPayUrl = null;
                Integer businessStatus = queryDiagListDTO.getBusinessStatus();
                if (businessStatus != null && BusinessStatusUtil.getPatientStatusFressze(businessStatus)) {
                    // 患者信息需要补全
                    afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(
                            jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.AFTER_PAY_URL.getKey()),
                            paramJsonObj.toJSONString());
                } else {
                    // 卫材
                    if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                        // 卫材非复诊续方 https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=xxxxxx
                        if (!BusinessSceneEnum.WEICAI_FZXF_OLD.getType().equals(diagOrderListItemResult.getBusinessScene())
                                && !BusinessSceneEnum.WEICAI_FZXF_NEW.getType().equals(diagOrderListItemResult.getBusinessScene())
                        ) {
                            afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                    jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.WC_AFTER_PAY_URL.getKey()),
                                    paramJsonObj.toJSONString());
                        } else {
                            afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                    jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FZ_AFTER_PAY_URL.getKey()),
                                    paramJsonObj.toJSONString());
                        }
                    } else {
                        afterPayUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NO_WC_FZ_AFTER_PAY_URL.getKey()),
                                paramJsonObj.toJSONString());
                    }
                }
                reviewButton.setJumpUrl(afterPayUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},afterPayButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                diagOrderListItemResult.getDiagListButton().add(reviewButton);
            }
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getAfterPayButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_AFTER_PAY_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getAfterPayButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     *
     * @param diagOrderListItemResult
     * @param jumpUrlConfigJson
     * @param paramJsonObj
     * @param reviewButton
     * @return
     */
    public void getTriageScheduleButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO reviewButton) {
        try {
            String businessSceneStr = diagOrderListItemResult.getBusinessScene() != null ? String.valueOf(diagOrderListItemResult.getBusinessScene()) : "";
            if (ListConstants.TRIAGESCHEDULE_1.equals(diagOrderListItemResult.getTriageSchedule())
                    && DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(diagOrderListItemResult.getOrderStatus())
            ) {
                reviewButton.setDesc(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getDesc());
                reviewButton.setCode(DiagListJumpUrlEnum.TRIAGE_SCHEDULE_URL.getCode());
                String triageScheduleUrl = null;
                boolean flag = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_JUMP_URL_CONFIG, businessSceneStr);
                if (flag) {
                    triageScheduleUrl = ContentReplaceUtil.getReplaceCompletedContent(
                            jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DRUG_TRIAGE_SCHEDULE_URL.getKey()),
                            paramJsonObj.toJSONString());

                } else {
                    if (diagOrderListItemResult.getBusinessScene().equals(BusinessSceneEnum.NIGHT_FAST_DIAG.getType())) {
                        triageScheduleUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NIGHT_FAST_DIAG_TRIAGE_SCHEDULE_URL.getKey()),
                                paramJsonObj.toJSONString());
                    } else {
                        triageScheduleUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.QUICK_TRIAGE_SCHEDULE_URL.getKey()),
                                paramJsonObj.toJSONString());
                    }
                }
                reviewButton.setJumpUrl(triageScheduleUrl);
                log.info("ReviewButtonServiceImpl return button diagId={},triageScheduleButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reviewButton));
                diagOrderListItemResult.getDiagListButton().add(reviewButton);
            }
        }catch (Exception e){
            log.error("ReviewButtonServiceImpl getTriageScheduleButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_TRIAGE_SCHEDULE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getTriageScheduleButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
