package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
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
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表评价按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 13:50
 */
@Slf4j
@Service("evaluateButtonService")
public class EvaluateButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {

        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"evaluate", true);
            if(!buttonSwitch){
                log.info("EvaluateButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            //评价
            String evaluateUrl = null;
            // 卫材
            if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                evaluateUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DOCTOR_EVALUATE_URL.getKey()),
                        paramJsonObj.toJSONString());
            }
            // 非卫材
            else {
                evaluateUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.EVALUATE_URL.getKey()),
                        paramJsonObj.toJSONString());
            }

            //评价
            DiagListButtonDTO evaluateButton = new DiagListButtonDTO();
            evaluateButton.setSort(buttonBaseConfig.getSort());
            evaluateButton.setButtonName(buttonBaseConfig.getDesc());
            evaluateButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
            evaluateButton.setDesc(DiagListJumpUrlEnum.EVALUATE_URL.getDesc());
            evaluateButton.setCode(DiagListJumpUrlEnum.EVALUATE_URL.getCode());
            evaluateButton.setJumpUrl(evaluateUrl);
            diagOrderListItemResult.getDiagListButton().add(evaluateButton);
        } catch (Exception e) {
            log.error("EvaluateButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.EVALUATE_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("EvaluateButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
