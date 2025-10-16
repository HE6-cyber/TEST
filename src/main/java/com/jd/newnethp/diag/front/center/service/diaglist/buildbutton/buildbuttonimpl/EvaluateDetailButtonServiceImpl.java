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
 * 问诊单列表评价详情按钮
 * author zhangshaodi
 *
 * @date 2023/7/20 14:49
 */
@Slf4j
@Service("evaluateDetailButtonService")
public class EvaluateDetailButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"evaluateDetail", true);
            if(!buttonSwitch){
                log.info("EvaluateDetailButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            //评价详情
            String evaluateDetailUrl = null;
            // 卫材
            if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                evaluateDetailUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.DOCTOR_EVALUATE_DETAIL_URL.getKey()),
                        paramJsonObj.toJSONString());
            }
            // 非卫材
            else {
                evaluateDetailUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.EVALUATE_DETAIL_URL.getKey()),
                        paramJsonObj.toJSONString());
            }

            //评价详情
            DiagListButtonDTO evaluateDetailButton = new DiagListButtonDTO();
            evaluateDetailButton.setSort(buttonBaseConfig.getSort());
            evaluateDetailButton.setButtonName(buttonBaseConfig.getDesc());
            evaluateDetailButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
            evaluateDetailButton.setDesc(DiagListJumpUrlEnum.EVALUATE_DETAIL_URL.getDesc());
            evaluateDetailButton.setCode(DiagListJumpUrlEnum.EVALUATE_DETAIL_URL.getCode());
            evaluateDetailButton.setJumpUrl(evaluateDetailUrl);
            diagOrderListItemResult.getDiagListButton().add(evaluateDetailButton);
        } catch (Exception e) {
            log.error("EvaluateDetailButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.EVALUATE_DETAIL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("EvaluateDetailButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }

    }
}
