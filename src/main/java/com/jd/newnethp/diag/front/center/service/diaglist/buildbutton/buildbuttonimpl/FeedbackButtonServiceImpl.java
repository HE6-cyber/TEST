package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列服务反馈按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 16:50
 */
@Slf4j
@Service("feedbackButtonService")
public class FeedbackButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"feedback", true);
            if(!buttonSwitch){
                log.info("FeedbackButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }

            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            log.info("FeedbackButtonServiceImpl diagID={},diagOrderListItemResult={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult));
            log.info("FeedbackButtonServiceImpl diagID={},buttonBaseConfig={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(buttonBaseConfig));
            log.info("FeedbackButtonServiceImpl diagID={},jumpUrlConfigJson={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(jumpUrlConfigJson));
            log.info("FeedbackButtonServiceImpl diagID={},paramJsonObj={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(paramJsonObj));
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
//            QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(paramJsonObj.get("queryDiagListDTO")+"", new TypeReference<QueryDiagListDTO>() {});
            // 7.随访（服务反馈）
            String feedbackUrl = null;
            if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())) {
                Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
                String orderStatus = diagOrderListItemResult.getOrderStatus();

                if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                        && !CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                ) {
                    // 已完成且手动终止
                    if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus) && !DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(queryDiagListDTO.getDiagnoseEndCode())) {
                        feedbackUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FEED_BACK_URL.getKey()),
                                paramJsonObj.toJSONString());
                    }
                }

                DiagListButtonDTO feedbackButton = new DiagListButtonDTO();
                feedbackButton.setSort(buttonBaseConfig.getSort());
                feedbackButton.setButtonName(buttonBaseConfig.getDesc());
                feedbackButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                feedbackButton.setDesc(DiagListJumpUrlEnum.FEED_BACK_URL.getDesc());
                feedbackButton.setCode(DiagListJumpUrlEnum.FEED_BACK_URL.getCode());
                feedbackButton.setJumpUrl(feedbackUrl);
                diagOrderListItemResult.getDiagListButton().add(feedbackButton);
            }
        } catch (Exception e) {
            log.error("FeedbackButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.FEED_BACK_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("FeedbackButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
