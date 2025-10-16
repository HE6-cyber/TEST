package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommendQuery;
import com.jd.health.recommend.export.domain.RecommendDoctorInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Classname RecommendDoctorFloorElementService
 * @Description 推荐医生楼层
 * @Date 2021/4/13 7:53 PM
 * @Created by xuheng
 */
@Service("recommendDoctorFloorStrategy01")
public class RecommendDoctorFloorStrategy01Service implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorRecommendRpc doctorRecommendRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RecommendDoctorFloorStrategy01Service.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {

        String pin = (String)map.get("pin");
        Object firstDepartmentId = map.get("firstDepartmentId");
        Long departId = null;
        if (firstDepartmentId != null){
            departId = Long.valueOf(firstDepartmentId.toString());
        }
        Integer doctorNum = (Integer)map.get("doctorNum");
        DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery = new DepartmentDoctorRecommendQuery();
        departmentDoctorRecommendQuery.setPin(pin);
        departmentDoctorRecommendQuery.setDepartId(departId);
        departmentDoctorRecommendQuery.setDoctorNum(doctorNum);

        DepartmentDoctorRecommend departmentDoctorRecommend = doctorRecommendRpc.getDepartmentDoctorRecommend(departmentDoctorRecommendQuery);
        if(null == departmentDoctorRecommend || CollectionUtil.isEmpty(departmentDoctorRecommend.getDoctorList())){
            return null;
        }
        List<RecommendDoctorInfo> doctorList = departmentDoctorRecommend.getDoctorList();
        List<DoctorBaseDTO> dtos = new ArrayList<>(doctorList.size());
        for (RecommendDoctorInfo dto : doctorList) {
            if (dto != null){
                dtos.add(transitionDoctorBaseDTO(dto));
            }
        }


        return dtos;
    }

    private DoctorBaseDTO transitionDoctorBaseDTO(RecommendDoctorInfo dto) {
        DoctorBaseDTO doctorBaseDTO = new DoctorBaseDTO();
        doctorBaseDTO.setHospitalGradeName(dto.getHospitalGradeName());
        doctorBaseDTO.setDocId(dto.getDoctorId());
        doctorBaseDTO.setDocHeadPic(dto.getDoctorHeadPic());
        doctorBaseDTO.setDocName(dto.getDoctorName());
        doctorBaseDTO.setProvince(dto.getProvince());
        doctorBaseDTO.setCity(dto.getCity());
        doctorBaseDTO.setProvinceId(dto.getProvinceId());
        doctorBaseDTO.setCityId(dto.getCityId());
        doctorBaseDTO.setHospitalName(dto.getHospitalName());
        doctorBaseDTO.setHospitalId(dto.getHospitalId());
        doctorBaseDTO.setHospitalGrade(dto.getHospitalGradeId());
        doctorBaseDTO.setDepartId(dto.getDepartmentId());
        doctorBaseDTO.setDepartName(dto.getDepartmentName());
        doctorBaseDTO.setSecondDepartId(dto.getSecondDepartId());
        doctorBaseDTO.setSecondDepartName(dto.getSecondDepartName());
        doctorBaseDTO.setDocIntro(dto.getDoctorIntro());
        doctorBaseDTO.setDocGoodAt(dto.getDoctorGoodAt());
        doctorBaseDTO.setIsFamous((dto.getFamous() != null && dto.getFamous()) ? 1 : 0);
        doctorBaseDTO.setDocTitle(dto.getDoctorTitleId());
        doctorBaseDTO.setOperationalOpenRxStatus((dto.getFastRx() != null && dto.getFastRx())? 1 : 0);
        doctorBaseDTO.setIsTest((dto.getTest() != null && dto.getTest())? 1 : 0);
        doctorBaseDTO.setSortScoreDepart(0.0D);
        doctorBaseDTO.setSortScoreFamous(0.0D);
        doctorBaseDTO.setSortFastDiag(0.0D);
        doctorBaseDTO.setFictitiousSign(0);
        doctorBaseDTO.setDocTitleName(dto.getDoctorTitleName());
        doctorBaseDTO.setPin(dto.getPin());
        doctorBaseDTO.setDoctorType(dto.getDoctorType());
        doctorBaseDTO.setIsFullRecommend((dto.getFullRecommend() != null && dto.getFullRecommend())? 1 : 0);
        doctorBaseDTO.setPartnerCode(dto.getPartnerCode());
        return doctorBaseDTO;
    }

}
