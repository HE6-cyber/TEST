package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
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
 * @Classname GoPayButtonFass
 * @Description 问诊单列表-去支付按钮
 * @Date 2025/9/15 18:03
 */
public class GoPayButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断列表中添加评价按钮，根据订单ID和医生ID生成跳转URL。
     * @param binding 绑定对象，包含查询Bean和上下文信息。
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
                    String extendKey = "toPayBackUrl";
                    String jumpUrl = "https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId="+diagOrderListItemResult.getOrderId();
                    if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagOrderListItemResult.getDiagType())) {
                        jumpUrl = "https://m.healthjd.com/s/gradedConsultation?diagId="+diagOrderListItemResult.getDiagId();
                    }else if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.GATE.getId().equals(diagOrderListItemResult.getDiagType()) || Objects.equals(40039,diagOrderListItemResult.getDiagType())) {
                        Long sonDiagId = getSonDiagId(queryDataMap.get(diagOrderListItemResult.getDiagId()+""));
                        if (Objects.nonNull(sonDiagId)) {
                            //parentDiagType  20003 是极速视频 10010是京医速诊
                            if (Objects.equals(20003,getParentDiagType(queryDataMap.get(diagOrderListItemResult.getDiagId()+"")))) {
                                jumpUrl = "https://im.healthjd.com/im/waitVideo?diagId="+sonDiagId;
                            } else {
                                jumpUrl = "https://m.healthjd.com/s/paysuccess?diagId="+sonDiagId;
                            }

                        }
                    } else if (Integer.valueOf(675).equals(diagOrderListItemResult.getBusinessScene())) {
                        jumpUrl = "https://im.healthjd.com/im/waitVideo?diagId="+diagOrderListItemResult.getDiagId()+"&orderId="+diagOrderListItemResult.getOrderId();
                    }

                    if (BusinessSceneEnum.PRIVATE_DOCTOR.getType().equals(diagOrderListItemResult.getBusinessScene())
                            && DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus())
                    ){
                        String s = "https://m.healthjd.com/s/paysuccess?diagId=" + diagOrderListItemResult.getDiagId() + "&orderId=" + diagOrderListItemResult.getOrderId();
                        diagOrderListItemResult.getExtendInfo().put("toPayMiniBackUrl", s);
                    }

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("去支付");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL_FRONT_LOGIC.getType());
                    button.setDesc("去支付");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.GO_PAY.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.GO_PAY.getCode());
                    if (StringUtil.isNotBlank(extendKey)){
                        diagOrderListItemResult.getExtendInfo().put(extendKey, jumpUrl);
                        diagOrderListItemResult.getExtendInfo().put("toPayMiniBackUrl", jumpUrl);
                    }
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    private Integer getParentDiagType(QueryDiagListDTO queryDiagListDTO) {
        try {
            if (StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                if (jsonObject != null && jsonObject.containsKey("parentDiagType")) {
                    return (Integer) jsonObject.get("parentDiagType");
                }
            }
        } catch (Exception e) {
            logger.error("GoPayButtonFass#getParentDiagType is error", e);
        }
        return null;
    }

    private Long getSonDiagId(QueryDiagListDTO queryDiagListDTO) {
        Long sonDiagId = null;
        try {
            if (StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                String skuInfos = jsonObject.getString("skuInfos");
                if (StringUtil.isNotEmpty(skuInfos)){
                    List<JSONObject> jsonObjects = JsonUtil.parseArray(skuInfos, JSONObject.class);
                    for (JSONObject object : jsonObjects) {
                        sonDiagId = object.getLong("diagId");
                        if (sonDiagId != null){
                            break;
                        }
                    }
                    for (JSONObject object : jsonObjects) {
                        if (object.containsKey("consultation") && "1".equals(object.getString("consultation"))) {
                            sonDiagId = object.getLong("diagId");
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("GoPayButtonFass#getSonDiagId is error", e);
        }
        return sonDiagId;
    }

    /**
     * 检查诊断订单是否处于待支付状态。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表的DTO对象。
     * @return 如果订单状态为待支付则返回true，否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus())) {
            return true;
        }
        return false;
    }
}