package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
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
 * 问诊单列表进入服务按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 18:28
 */
@Slf4j
@Service("enterServiceButtonService")
public class EnterServiceButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"enterService", true);
            if(!buttonSwitch){
                log.info("EnterServiceButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }

            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            log.info("EnterServiceButtonServiceImpl diagID={},diagOrderListItemResult={},buttonBaseConfig={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult),JsonUtil.toJSONString(buttonBaseConfig));
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            // 7.随访（再次加入、进入服务、服务反馈）
            if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())) {
                Integer cancelStatus = diagOrderListItemResult.getCancelStatus();
                String orderStatus = diagOrderListItemResult.getOrderStatus();

                if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)
                        && !CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                ) {
                    // 进行中
                    if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                            || DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    ) {
                        String enterServiceUrl = ContentReplaceUtil.getReplaceCompletedContent(
                                jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ENTER_SERVICE_URL.getKey()),
                                paramJsonObj.toJSONString());

                        DiagListButtonDTO enterServiceButton = new DiagListButtonDTO();
                        enterServiceButton.setSort(buttonBaseConfig.getSort());
                        enterServiceButton.setButtonName(buttonBaseConfig.getDesc());
                        enterServiceButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                        enterServiceButton.setDesc(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getDesc());
                        enterServiceButton.setCode(DiagListJumpUrlEnum.ENTER_SERVICE_URL.getCode());
                        enterServiceButton.setJumpUrl(enterServiceUrl);
                        log.info("EnterServiceButtonServiceImpl diagId={},enterServiceButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(enterServiceButton));
                        diagOrderListItemResult.getDiagListButton().add(enterServiceButton);
                    }
                }
            }
        } catch (Exception e) {
            log.error("EnterServiceButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.ENTER_SERVICE_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("EnterServiceButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
