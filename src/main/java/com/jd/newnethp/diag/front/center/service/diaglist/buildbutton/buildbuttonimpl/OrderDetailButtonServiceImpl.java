package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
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
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看详情按钮
 *
 *
 * author guoyi11
 *
 * @date 2023/7/21 11:00
 */
@Slf4j
@Service("orderDetailButtonService")
public class OrderDetailButtonServiceImpl implements DiagListBuildButtonService {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public void buildButton(BuildButtonParam buildButtonParam) {
        try {
            //降级开关
            Boolean buttonSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTON_SWITCH+"orderDetail", true);
            if(!buttonSwitch){
                log.info("OrderDetailButtonServiceImpl buildButton buttonSwitch=false");
                return;
            }
            ButtonBaseConfig buttonBaseConfig = buildButtonParam.getButtonBaseConfig();
            JSONObject jumpUrlConfigJson = buildButtonParam.getJumpUrlConfigJson();
            JSONObject paramJsonObj = buildButtonParam.getParamJsonObj();
            DiagOrderListItemResult diagOrderListItemResult = buildButtonParam.getDiagOrderListItemResult();
            log.info("OrderDetailButtonServiceImpl diagID={},diagOrderListItemResult={},buttonBaseConfig={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult),JsonUtil.toJSONString(buttonBaseConfig));
            log.info("OrderDetailButtonServiceImpl diagID={},jumpUrlConfigJson={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(jumpUrlConfigJson));
            log.info("OrderDetailButtonServiceImpl diagID={},paramJsonObj={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(paramJsonObj));

            Integer diagType = diagOrderListItemResult.getDiagType();

            DiagListButtonDTO orderDetailButton = new DiagListButtonDTO();
            orderDetailButton.setSort(buttonBaseConfig.getSort());
            orderDetailButton.setButtonName(buttonBaseConfig.getDesc());
            orderDetailButton.setType(DiagListButtonTypeEnum.JUMP_URL.getType());

            if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
                log.info("OrderDetailButtonServiceImpl getOrderDetailButton diagId={}",diagOrderListItemResult.getDiagId());
                if(TenantTypeEnum.JD_WEICAI.getCode().equals(diagOrderListItemResult.getTenantType())){
                    getWeicaiOrderDetailButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,orderDetailButton);
                }else{
                    getNormalOrderDetailButton(diagOrderListItemResult,jumpUrlConfigJson,paramJsonObj,orderDetailButton);
                }
            }
        }catch (Exception e){
            log.error("OrderDetailButtonServiceImpl buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format("OrderDetailButtonServiceImpl buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 获取普通订单详情按钮
     * @param diagOrderListItemResult 诊断订单列表项结果
     * @param jumpUrlConfigJson 跳转URL配置JSON对象
     * @param paramJsonObj 参数JSON对象
     * @param orderDetailButton 订单详情按钮DTO
     */
    public void getNormalOrderDetailButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO orderDetailButton) {
        try {
            // 6.复诊
                String orderDetailUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.NORMAL_ORDER_DETAIL_URL.getKey()),
                        paramJsonObj.toJSONString());
                orderDetailButton.setDesc(DiagListJumpUrlEnum.NORMAL_ORDER_DETAIL_URL.getDesc());
                orderDetailButton.setCode(DiagListJumpUrlEnum.NORMAL_ORDER_DETAIL_URL.getCode());
                orderDetailButton.setJumpUrl(orderDetailUrl);
                log.info("OrderDetailButtonServiceImpl return button diagId={},reviewButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(orderDetailButton));
                diagOrderListItemResult.getDiagListButton().add(orderDetailButton);
        }catch (Exception e){
            log.error("OrderDetailButtonServiceImpl getOrderDetailButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_REVIEW_DIAG_TYPE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getReviewDiagTypeButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 获取卫材订单详情按钮
     * @param diagOrderListItemResult 诊断订单列表项结果
     * @param jumpUrlConfigJson 跳转URL配置JSON对象
     * @param paramJsonObj 参数JSON对象
     * @param orderDetailButton 订单详情按钮DTO
     */
    public void getWeicaiOrderDetailButton(DiagOrderListItemResult diagOrderListItemResult, JSONObject jumpUrlConfigJson, JSONObject paramJsonObj,DiagListButtonDTO orderDetailButton) {
        try {
            // 6.复诊
                String orderDetailUrl = ContentReplaceUtil.getReplaceCompletedContent(
                        jumpUrlConfigJson.getString(DiagListJumpUrlKeyEnum.WEICAI_ORDER_DETAIL_URL.getKey()),
                        paramJsonObj.toJSONString());
                orderDetailButton.setDesc(DiagListJumpUrlEnum.WEICAI_ORDER_DETAIL_URL.getDesc());
                orderDetailButton.setCode(DiagListJumpUrlEnum.WEICAI_ORDER_DETAIL_URL.getCode());
                orderDetailButton.setJumpUrl(orderDetailUrl);
                log.info("OrderDetailButtonServiceImpl return button diagId={},reviewButton={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(orderDetailButton));
                diagOrderListItemResult.getDiagListButton().add(orderDetailButton);
        }catch (Exception e){
            log.error("OrderDetailButtonServiceImpl getOrderDetailButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.REVIEW_BUTTON_GET_REVIEW_DIAG_TYPE_BUTTON_ERROR, String.format("ReviewButtonServiceImpl getReviewDiagTypeButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

}
