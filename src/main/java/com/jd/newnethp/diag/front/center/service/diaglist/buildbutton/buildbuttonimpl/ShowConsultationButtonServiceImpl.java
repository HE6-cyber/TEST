package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListBuildButtonService;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlKeyEnum;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看报告按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 16:04
 */
@Slf4j
@Service("showConsultationButtonService")
public class ShowConsultationButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"showConsultation", true);
            if(!buttonSwitch){
                log.info("ShowConsultationButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            String viewReportUrl = ContentReplaceUtil.getReplaceCompletedContent(
                    jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.VIEW_REPORT_URL.getKey()),
                    paramJsonObj.toJSONString());
            DiagListButtonDTO showConsultationButton = new DiagListButtonDTO();
            showConsultationButton.setSort(buttonBaseConfig.getSort());
            showConsultationButton.setButtonName(buttonBaseConfig.getDesc());
            showConsultationButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
            showConsultationButton.setDesc(DiagListJumpUrlEnum.VIEW_REPORT_URL.getDesc());
            showConsultationButton.setCode(DiagListJumpUrlEnum.VIEW_REPORT_URL.getCode());
            showConsultationButton.setJumpUrl(viewReportUrl);
            buildButtonParam.getDiagOrderListItemResult().getDiagListButton().add(showConsultationButton);
        } catch (Exception e) {
            log.error("ShowConsultationButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.SHOW_CONSULTATION_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ShowConsultationButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }

    }
}
