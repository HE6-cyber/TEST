package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijingyi30
 * @date 2023-07-06 10:06
 * 主站订单详情页拓展信息 问诊记录
 */
public class FrontFassDiagRecordButton extends SingletonScript {

    @Override
    public Object run(Binding binding){
        logger.info("FrontFassDiagRecordButton -> run");
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariable("param");
        if (MapUtils.isEmpty(param)) {
            logger.info("FrontFassDiagRecordButton#run -> 组件缺少上下文信息param");
            return null;
        }
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) param.get("orderDetailContextDTO");
        if (Objects.isNull(orderDetailContextDTO)
                || Objects.isNull(orderDetailContextDTO.getNethpDiagInfo())
                || Objects.isNull(orderDetailContextDTO.getResult())
                || Objects.isNull(orderDetailContextDTO.getOrderDetailParam())
        ) {
            logger.info("FrontFassDiagRecordButton#run -> 组件缺少上下文信息orderDetailContextDTO");
            return null;
        }
        logger.info("FrontFassDiagRecordButton -> run,orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        //加号订单不展示 查看问诊记录
        Integer diagType = orderDetailContextDTO.getNethpDiagInfo().getDiagType();
        logger.info("FrontFassDiagRecordButton-{},{}",diagType,DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType));
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            return null;
        }
        //加号订单不展示 查看问诊记录

        HashMap<String,Object> diagRecordButton = new HashMap<>();
        diagRecordButton.put("text","查看问诊记录");
        if("JD1000".equals(orderDetailContextDTO.getNethpDiagInfo().getTenantType())){
            diagRecordButton.put("url","https://m.healthjd.com/s/addorderdetail?orderId="+orderDetailContextDTO.getNethpDiagInfo().getOrderId()+"&hy_entry=HistoryInquiries_Card");
        }else if("JD8888".equals(orderDetailContextDTO.getNethpDiagInfo().getTenantType())){
            diagRecordButton.put("url","https://m.healthjd.com/s/addorderdetail?orderId="+orderDetailContextDTO.getNethpDiagInfo().getOrderId());
        }
        logger.info("FrontFassDiagRecordButton -> diagRecordButton={}",diagRecordButton);
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        Map<String, Object> resultExtendMap = result.getExtendMap();
        resultExtendMap.put("diagRecordButton",diagRecordButton);
        HashMap<String,Object> inDiagButton = getInDiagButton(orderDetailContextDTO.getNethpDiagInfo());
        if (MapUtils.isNotEmpty(inDiagButton)){
            resultExtendMap.put("inDiagButton",inDiagButton);
        }
        return null;
    }

    private HashMap<String, Object> getInDiagButton(NethpDiagInfo diagInfoDTO) {
        if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(diagInfoDTO.getDiagType()) && diagInfoDTO.getBusinessStatus() != null && diagInfoDTO.getBusinessStatus() != 0){
            HashMap<String,Object> inDiagButton = new HashMap<>();
            inDiagButton.put("text","进入问诊");
            inDiagButton.put("url","https://m.healthjd.com/s/preInquiryNew?doctorId="+diagInfoDTO.getDoctorId()+"&inquiryGuideScene=94&serviceTypeId=1&skuId="+diagInfoDTO.getSkuId()+"&inDiagId="+diagInfoDTO.getPlatformDiagId()+"&orderId="+diagInfoDTO.getOrderId());
            return inDiagButton;
        }
        return null;
    }
}
