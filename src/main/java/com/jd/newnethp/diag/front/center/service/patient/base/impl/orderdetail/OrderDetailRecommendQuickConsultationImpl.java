package com.jd.newnethp.diag.front.center.service.patient.base.impl.orderdetail;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.JmiBusinessOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.OrderDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 推荐极速问诊 暂时未用
 * author zhangshaodi
 *
 * @date 2023/1/5 15:24
 */
@Slf4j
@Service("orderDetailRecommendQuickConsultation2")
public class OrderDetailRecommendQuickConsultationImpl implements OrderDetailServiceUnit {
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    @Override
    public void buildOrderDetailInfo(OrderDetailContextDTO orderDetailContextDTO) {
        log.info("OrderDetailRecommendQuickConsultationImpl-->buildOrderDetailInfo inter");
        try {
            NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
            OrderDetailModuleDTO orderDetailModuleDTO = orderDetailContextDTO.getOrderDetailModuleDTO();
            if(JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus().equals(nethpDiagInfo.getDiagnoseStatus())){
                Long diagId = nethpDiagInfo.getPlatformDiagId();
                String doctorPin = nethpDiagInfo.getDoctorPin();
                List<RxInfoDTO> rxInfoList = rxCenterDoctorExportServiceRpc.findRxInfoListByDiagId(diagId, doctorPin);
                if(CollectionUtil.isNotEmpty(rxInfoList)){
                    RxInfoDTO rxInfoDTO = rxInfoList.get(0);
                    String diagResult = rxInfoDTO.getDiagResult();
                    Object recommendQuickConsultation = orderDetailModuleDTO.getOrderDetailConfig().get("recommendQuickConsultation");
                    Map<String,String> quickConsultation=(Map<String,String>)recommendQuickConsultation;
                    if(StringUtil.isNotBlank(diagResult)){
                        String defaultTitle = quickConsultation.get("defaultTitle");
                        String title = defaultTitle.replace("{diagResult}",diagResult);
                        quickConsultation.put("title",title);

                    }else {
                        String defaultTitle = quickConsultation.get("defaultTitle");
                        quickConsultation.put("title",defaultTitle);
                    }

                    MainOrderDetailDTO result = orderDetailContextDTO.getResult();
                    if(result.getExtendMap() == null){
                        Map<String, Object> getExtendMap = new ConcurrentHashMap<>();
                        getExtendMap.put("recommendQuickConsultation",quickConsultation);
                        result.setExtendMap(getExtendMap);
                    }else {
                        result.getExtendMap().put("recommendQuickConsultation",quickConsultation);
                    }
                }
            }
        }catch (Exception e){
          log.error("OrderDetailRecommendQuickConsultationImpl#buildOrderDetailInfo error",e);
          Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ORDERDETAILRECOMMENDQUICKCONSULTATIONIMPLL_BUILDORDERDETAILINFO_ERROR, String.format("OrderDetailOrderInfoImpl buildOrderDetailInfo error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
    }
}
