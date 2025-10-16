package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 医院信息构建组件【第二层】
 *
 * @author pengdeman
 * @date 2021-04-08 10:58
 */
@Component("floor2")
public class HospitalInfoServiceUnitImpl implements DoctorListSearchServiceUnit {
    private static Logger logger = LogUtil.getLogger(HospitalInfoServiceUnitImpl.class);

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor2_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        Map<Long, String> hospitalDescOneMap = doctorListSearchSuppor.getParamContextObject(DoctorListService.ContextKey.HOSPITAL_DESC_ONE_MAP);
        doctorListItemDtos.forEach(doctorListItemDto -> {
            DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                HospitalInfoDTO hospitalInfoDTO = new HospitalInfoDTO();
                BeanUtils.copyProperties(doctorInfoDto, hospitalInfoDTO);
//                logger.info("HospitalInfoServiceUnitImpl->buildDoctorListInfo->hospitalId:{}", doctorInfoDto.getHospitalId());
                if (MapUtils.isNotEmpty(hospitalDescOneMap)) {
                    hospitalInfoDTO.setHospitalDescOne(hospitalDescOneMap.get(doctorInfoDto.getHospitalId()));
                }
                //隐藏医院名称
                hospitalBaseInfoService.replaceHospital(Arrays.asList(hospitalInfoDTO),Arrays.asList("hospitalName", "hospitalDescOne"),
                        String.valueOf(hospitalInfoDTO.getHospitalId()),hospitalInfoDTO.getClass());
                doctorListItemDto.setHospitalInfo(hospitalInfoDTO);
            }
        });
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor2", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        Map<Long, String> hospitalDescOneMap = doctorListSearchSuppor.getParamContextObject(DoctorListService.ContextKey.HOSPITAL_DESC_ONE_MAP);
        doctorItemList.forEach(doctorListItemDto -> {
            DoctorDetailInfoDTO doctorInfoDto = detailInfoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                HospitalInfoDTO hospitalInfoDTO = new HospitalInfoDTO();
                BeanUtils.copyProperties(doctorInfoDto, hospitalInfoDTO);
//                logger.info("HospitalInfoServiceUnitImpl->buildDoctorListInfo->hospitalId:{}", doctorInfoDto.getHospitalId());
                if (MapUtils.isNotEmpty(hospitalDescOneMap)) {
                    hospitalInfoDTO.setHospitalDescOne(hospitalDescOneMap.get(doctorInfoDto.getHospitalId()));
                }
                //隐藏医院名称
                hospitalBaseInfoService.replaceHospital(Arrays.asList(hospitalInfoDTO),Arrays.asList("hospitalName", "hospitalDescOne"),
                        String.valueOf(hospitalInfoDTO.getHospitalId()),hospitalInfoDTO.getClass());
                doctorListItemDto.setHospitalInfo(hospitalInfoDTO);
            }
        });
    }

}
