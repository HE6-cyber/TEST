package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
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
import com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 问诊单列表重新提问按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 15:47
 */
@Slf4j
@Service("reAskButtonService")
public class ReAskButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"reAsk", true);
            if(!buttonSwitch){
                log.info("ReAskButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            String askAgainUrl = null;
            if (OrderSourceEnum.FINANCIAL_MEMBER.getId().equals(diagOrderListItemResult.getSource())) {
                askAgainUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.FINANCIAL_MEMBER_ASK_AGAIN_URL.getKey()),
                        paramJsonObj.toJSONString());
            } else if (Objects.nonNull(queryDiagListDTO.getDiagType()) && Objects.equals(queryDiagListDTO.getDiagType(), 40025)) {
                askAgainUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ASK_AGAIN_URL_YBDW.getKey()),
                        paramJsonObj.toJSONString());
            } else {
                askAgainUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.ASK_AGAIN_URL.getKey()),
                        paramJsonObj.toJSONString());
            }

            DiagListButtonDTO reAskButton = new DiagListButtonDTO();
            reAskButton.setSort(buttonBaseConfig.getSort());
            reAskButton.setButtonName(buttonBaseConfig.getDesc());
            reAskButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
            reAskButton.setDesc(DiagListJumpUrlEnum.ASK_AGAIN_URL.getDesc());
            reAskButton.setCode(DiagListJumpUrlEnum.ASK_AGAIN_URL.getCode());
            reAskButton.setJumpUrl(askAgainUrl);
            log.info("ReAskButtonServiceImpl diagId={},reAskButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(reAskButton));
            diagOrderListItemResult.getDiagListButton().add(reAskButton);
        } catch (Exception e) {
            log.error("ReAskButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.RE_ASK_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("ReAskButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }

    }
}
