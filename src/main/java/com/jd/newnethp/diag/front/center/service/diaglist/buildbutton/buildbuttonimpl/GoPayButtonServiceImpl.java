package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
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

import java.util.List;
import java.util.Objects;

/**
 * 问诊单列表去支付按钮
 * author zhangshaodi
 *
 * @date 2023/7/19 20:09
 */
@Slf4j
@Service("goPayButtonService")
public class GoPayButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"goPay", true);
            if(!buttonSwitch){
                log.info("GoPayButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();

            QueryDiagListDTO queryDiagListDTO = (QueryDiagListDTO) paramJsonObj.get("queryDiagListDTO");
            //去支付
            String toPayBackUrl = "undefined";
            if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
                toPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.IMAGE_TEXT_EXPERT_CONSULTATION_TO_PAY_BACK_URL.getKey()),
                        paramJsonObj.toJSONString()
                );
            } else if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.GATE.getId().equals(diagOrderListItemResult.getDiagType())) {
                Long sonDiagId = getSonDiagId(queryDiagListDTO);
                if (Objects.nonNull(sonDiagId)) {
                    paramJsonObj.put("GATE_SonDiagId", sonDiagId);
                    toPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(
                            jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.CARE_TO_PAY_BACK_URL.getKey()),
                            paramJsonObj.toJSONString()
                    );
                }
            }

            DiagListButtonDTO payBack = new DiagListButtonDTO();
            payBack.setSort(buttonBaseConfig.getSort());
            payBack.setButtonName(buttonBaseConfig.getDesc());
            payBack.setType(DiagListButtonTypeEnum.JUMP_URL_FRONT_LOGIC.getType());
            payBack.setDesc(DiagListJumpUrlEnum.TO_PAY_BACK_URL.getDesc());
            payBack.setCode(DiagListJumpUrlEnum.TO_PAY_BACK_URL.getCode());
            payBack.setJumpUrl(toPayBackUrl);
            diagOrderListItemResult.getDiagListButton().add(payBack);

            //小程序支付链接
            DiagListButtonDTO payMiniBack = new DiagListButtonDTO();
            payMiniBack.setSort(buttonBaseConfig.getSort());
            payMiniBack.setType(DiagListButtonTypeEnum.JUMP_URL_FRONT_LOGIC.getType());
            payMiniBack.setButtonName(buttonBaseConfig.getDesc());
            payMiniBack.setDesc(DiagListJumpUrlEnum.TO_PAY_MINI_BACK_URL.getDesc());
            payMiniBack.setCode(DiagListJumpUrlEnum.TO_PAY_MINI_BACK_URL.getCode());

            if (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene())
                    && DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus())
            ) {
                String privateDoctorToPayBackUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.PRIVATE_DOCTOR_TO_PAY_BACK_URL.getKey()),
                        paramJsonObj.toJSONString()
                );
                payMiniBack.setJumpUrl(privateDoctorToPayBackUrl);
            } else {
                payMiniBack.setJumpUrl(toPayBackUrl);
            }
            diagOrderListItemResult.getDiagListButton().add(payMiniBack);
        } catch (Exception e) {
            log.error("GoPayButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GO_PAY_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("GoPayButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }

    }

    private Long getSonDiagId(QueryDiagListDTO queryDiagListDTO) {
        Long sonDiagId = null;
        try {
            if (StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                String skuInfos = jsonObject.getString("skuInfos");
                if (StringUtil.isNotEmpty(skuInfos)) {
                    List<JSONObject> jsonObjects = JsonUtil.parseArray(skuInfos, JSONObject.class);
                    for (JSONObject object : jsonObjects) {
                        sonDiagId = object.getLong("diagId");
                        if (sonDiagId != null) {
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("DiagListBuildButtonAndJumpUrlImpl#getSonDiagId is error", e);
        }
        return sonDiagId;
    }

}
