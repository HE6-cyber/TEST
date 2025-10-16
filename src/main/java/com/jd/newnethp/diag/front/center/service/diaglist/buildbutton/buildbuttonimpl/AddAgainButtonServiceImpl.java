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
 * 问诊单列表再次加入按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 16:16
 */
@Slf4j
@Service("addAgainButtonService")
public class AddAgainButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"addAgain", true);
            if(!buttonSwitch){
                log.info("AddAgainButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();

            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
//            QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(paramJsonObj.get("queryDiagListDTO")+"", new TypeReference<QueryDiagListDTO>() {});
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

            DiagListButtonDTO addAgainButton = new DiagListButtonDTO();
            addAgainButton.setSort(buttonBaseConfig.getSort());
            addAgainButton.setButtonName(buttonBaseConfig.getDesc());
            addAgainButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
            addAgainButton.setDesc(DiagListJumpUrlEnum.ADD_AGAIN_URL.getDesc());
            addAgainButton.setCode(DiagListJumpUrlEnum.ADD_AGAIN_URL.getCode());
            addAgainButton.setJumpUrl(addAgainUrl);
            diagOrderListItemResult.getDiagListButton().add(addAgainButton);
        } catch (Exception e) {
            log.error("AddAgainButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.ADD_AGAIN_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("AddAgainButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }
}
