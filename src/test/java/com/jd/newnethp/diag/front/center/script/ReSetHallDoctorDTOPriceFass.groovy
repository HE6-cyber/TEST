package com.jd.newnethp.diag.front.center.script

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.slf4j.MDC;

/**
 * 重新设置专家在线医生服务价格（去小数点后面的0）
 * 脚本名称：reSetHallDoctorDTOPrice
 * author zhangshaodi
 *
 * @date 2023/5/29 20:27
 */
class ReSetHallDoctorDTOPriceFass extends SingletonScript {
    @Override
    public Object run(Binding binding) {

        logger.info("ReSetHallDoctorDTOPriceFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("ReSetHallDoctorDTOPriceFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;

        Object hallDoctorDTOSInfo = param.get("hallDoctorDTOS");
        if(Objects.isNull(hallDoctorDTOSInfo)){
            logger.error("ReSetHallDoctorDTOPriceFass diagExtendsInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<HallDoctorDTO> hallDoctorDTOS = (List<HallDoctorDTO>)hallDoctorDTOSInfo;
        // 去掉currentPrice的小数点
        hallDoctorDTOS?.each {doctor ->
            doctor.serviceList?.each { service ->
                def currentPrice = service.getCurrentPrice()
                if (currentPrice) {
                    try {
                        service.setCurrentPrice(
                                new BigDecimal(currentPrice)
                                        .stripTrailingZeros()
                                        .toPlainString()
                        )
                    } catch (Exception e) {
                        logger.error("ReSetHallDoctorDTOPriceFass->run,发生错误 doctorId:{}, serviceTypeId:{}, currentPrice:{}", doctor.doctorId, service.serviceTypeId, currentPrice, e);
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_RE_SET_HALL_DOCTOR_DTO_PRICE_ERROR, String.format("ReSetHallDoctorDTOPriceFass->run,处理医生价格发生错误,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                    }
                }
            }
        }
        return hallDoctorDTOS;
    }
}
