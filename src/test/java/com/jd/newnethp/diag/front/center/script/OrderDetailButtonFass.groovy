package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper
import com.jd.newnethp.diag.front.center.service.patient.order.JumpLinkReplacementService
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.ArrayUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC

/**
 * 主站订单详情页 部分按钮信息
 * author zhangshaodi
 * @date 2023/3/27 10:35
 */
class OrderDetailButtonFass extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {
        logger.info("OrderDetailButtonFass-->buildOrderDetailInfo inter");
        try{
            Binding binding = this.getBinding();
            logger.info("OrderDetailButtonFass param:{}", binding.getVariable("param"));

            Object paramObj = binding.getVariable("param");
            if(Objects.isNull(paramObj)){
                logger.error("OrderDetailButtonFass paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
            OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
            logger.info("OrderDetailButtonFass orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            MainOrderDetailDTO result = orderDetailContextDTO.getResult();

            //补充场景值
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);
            result.setBusinessScene(Objects.isNull(innerBusinessData) ?  null : innerBusinessData.getBusinessScene());

            //判断按钮类型
            String sceneValue = "JD8888____";//查看聊天记录
            String text = "";
            //租户_businessscene_showtype_servicetype_diagnoseStatus_diagType
            int[] arr = new int[]{390,391,392,393,394,395,396};//一病多问场景值
            if(nethpDiagInfo.getInnerBusinessDataInfo() != null
                    && nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene()!= null
                    && ArrayUtils.contains(arr,nethpDiagInfo.getInnerBusinessDataInfo().getBusinessScene())){
                text ='JD8888__${businessScene}__';
                sceneValue = FrontParseParamterUtil.findParamAndReplace(text, JsonUtil.toJSONString(result));
            }
            logger.info("OrderDetailButtonFass sceneValue:{}", sceneValue);
            //ducc获取配置
            DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.Tenant_Scene, "");
            if(!StringUtil.isBlank(stringConfig)) {
                JSONObject configJson = JSONObject.parseObject(stringConfig);
                JSONObject sceneValueObject = configJson.getJSONObject(sceneValue);
                logger.info("OrderDetailButtonFass sceneValueObject:{}", sceneValueObject);
                if (sceneValueObject != null) {
                    String button = sceneValueObject.getString("button");
                    String url = sceneValueObject.getString("url");
                    String ruleName = sceneValueObject.getString("ruleName");
                    JumpLinkReplacementService jumpLinkReplacementService = (JumpLinkReplacementService) ApplicationContextHelper.getBean(ruleName);
                    String jsonString = jumpLinkReplacementService.replacementRule(nethpDiagInfo);
                    String drumpurl = FrontParseParamterUtil.findParamAndReplace(url, jsonString);
                    DiagButtonDTO diagButtonDTO = new DiagButtonDTO();
                    diagButtonDTO.setButtonString(button);
                    diagButtonDTO.setUrl(drumpurl);
                    result.setDiagButtonDTO(diagButtonDTO);
                }
            }
        }catch (Exception e){
            logger.error("OrderDetailButtonFass#buildOrderDetailInfo error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILBUTTONSERVICEIMPL_BUILDORDERDETAILINFO_ERROR, String.format("OrderDetailButtonServiceImpl buildOrderDetailInfo error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
    }
}
