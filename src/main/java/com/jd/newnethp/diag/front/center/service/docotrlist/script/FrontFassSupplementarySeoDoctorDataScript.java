package com.jd.newnethp.diag.front.center.service.docotrlist.script;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FrontHospitalDetailDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * SEO根据条件查询医生无结果补充医生数据脚本
 * @author pengdeman
 */
public class FrontFassSupplementarySeoDoctorDataScript extends SingletonScript {
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Override
    public Object run(Binding binding) {
        try {
            QueryDoctorListParam queryDoctorListParam = (QueryDoctorListParam) binding.getVariable("queryDoctorListParam");
            logger.info("FrontFassSupplementarySeoDoctorDataScript->用户【{}】param={}", queryDoctorListParam.getUserPin(), JsonUtil.toJSONString(queryDoctorListParam));
            DoctorListResultDTO doctorListResult = (DoctorListResultDTO) binding.getVariable("doctorListResult");
            logger.info("FrontFassSupplementarySeoDoctorDataScript->用户【{}】before doctorListResult={}", queryDoctorListParam.getUserPin(), JsonUtil.toJSONString(doctorListResult));
            if (Objects.nonNull(queryDoctorListParam.getHospitalId())) {
                UmpUtil.getInstance().startAndEnd("SEO_hospital_supplementary_doctor_list_count");
                FrontHospitalDetailDTO hospitalDetailDTO = hospitalBaseInfoService.getHospitalDetailByHospitalId(queryDoctorListParam.getHospitalId());
                if (Objects.nonNull(hospitalDetailDTO) && Objects.nonNull(hospitalDetailDTO.getProvinceId())) {
                    queryDoctorListParam.setHospitalId(null);
                    queryDoctorListParam.setProvinceId(Long.parseLong(hospitalDetailDTO.getProvinceId().toString()));
                    DoctorListResultDTO resultDTO = doctorListService.queryDoctorList(queryDoctorListParam);
                    BeanUtil.copyProperties(resultDTO, doctorListResult);
                    logger.info("FrontFassSupplementarySeoDoctorDataScript->用户【{}】after doctorListResult={}", queryDoctorListParam.getUserPin(), JsonUtil.toJSONString(doctorListResult));
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassSupplementarySeoDoctorDataScript run error", e);
        }
        return null;
    }
}
