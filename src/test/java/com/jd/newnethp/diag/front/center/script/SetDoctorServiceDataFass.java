package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 从业年限
 * author zhangshaodi
 *
 * @date 2023/6/1 16:23
 */
public class SetDoctorServiceDataFass extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {

        logger.info("SetDoctorServiceDataFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("SetDoctorServiceDataFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> param = (Map<String, Object>)paramObj;

        Object doctorDetailObject = param.get("doctorDetail");
        if(Objects.isNull(doctorDetailObject)){
            logger.error("SetDoctorServiceDataFass doctorDetailObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO)doctorDetailObject;

        Object doctorDetailHeadConfigObject = param.get("doctorDetailHeadConfig");
        if(Objects.isNull(doctorDetailHeadConfigObject)){
            logger.error("SetDoctorServiceDataFass doctorDetailHeadConfigObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = (DoctorDetailHeadConfig)doctorDetailHeadConfigObject;

        Object doctorServiceDataListObject = param.get("doctorServiceDataList");
        if(Objects.isNull(doctorServiceDataListObject)){
            logger.error("SetDoctorServiceDataFass doctorServiceDataListObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List< DoctorServiceDataDTO > doctorServiceDataList = (List< DoctorServiceDataDTO >)doctorServiceDataListObject;

        //构建从业年限
        setPracticeTime(doctorDetail,doctorServiceDataList);
        return null;
    }

    /**
     * 构建从业年限
     * @return
     */
    private void setPracticeTime(DoctorInfoDetailClientDTO doctorDetail,List<DoctorServiceDataDTO> doctorServiceDataList) {
        Boolean preDiagTypeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRE_DIAG_TYPE_SWITCH, true);
        if (!Boolean.TRUE.equals(preDiagTypeSwitch)) {
            return;
        }
        Date practiceTime = doctorDetail.getPracticeTime();
        if (Objects.isNull(practiceTime)) {
            logger.info("SetDoctorServiceDataFass->setPracticeTime practiceTime={}",practiceTime);
            return;
        }
        try {
            // 天
            Long days = TimeUtil.daysDifference(practiceTime);
            DoctorServiceDataDTO doctorServiceDataDTO = new DoctorServiceDataDTO();
            doctorServiceDataDTO.setTitle("从业年限");
            if (days < TimeUtil.DAYS_PER_MONTH) {
                doctorServiceDataDTO.setContent("1");
                doctorServiceDataDTO.setUnit("个月");
            } else if (TimeUtil.DAYS_PER_MONTH <= days && days < TimeUtil.DAYS_PER_YEAR) {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(TimeUtil.DAYS_PER_MONTH), RoundingMode.DOWN);
                doctorServiceDataDTO.setContent(bigDecimal.toPlainString());
                doctorServiceDataDTO.setUnit("个月");
            } else {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(TimeUtil.DAYS_PER_YEAR), RoundingMode.DOWN);
                doctorServiceDataDTO.setContent(bigDecimal.toPlainString());
                doctorServiceDataDTO.setUnit("年");
            }
            logger.info("SetDoctorServiceDataFass->setPracticeTime doctorServiceDataDTO={}", JsonUtil.toJSONString(doctorServiceDataDTO));
            doctorServiceDataList.add(doctorServiceDataDTO);
        } catch (Exception e) {
            logger.error("SetDoctorServiceDataFass-->buildPracticeTime, error:{}", e.getMessage());
            e.printStackTrace();
        }
    }
}
