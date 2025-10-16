package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生擅长信息构建组件【第四层】
 *
 * @author pengdeman
 * @date 2021-04-08 10:58
 */
@Component("floor4")
public class GoodAtInfoServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor4_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {

        String doctorGoodAtDesc = null;
        Map<String, Object> floor4Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR4_CONFIG_KEY);
        if (MapUtils.isNotEmpty(floor4Config)) {
            doctorGoodAtDesc = Objects.nonNull(floor4Config.get("doctorGoodAtDesc")) ? floor4Config.get("doctorGoodAtDesc").toString() : null;
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                GoodAtInfoDTO goodAtInfoDto = new GoodAtInfoDTO();
                BeanUtils.copyProperties(doctorInfoDto, goodAtInfoDto);
                goodAtInfoDto.setDoctorGoodAtDesc(doctorGoodAtDesc);
                doctorListItemDto.setGoodAtInfo(goodAtInfoDto);
            }
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor4", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        String doctorGoodAtDesc = null;
        Map<String, Object> floor4Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR4_CONFIG_KEY);
        if (MapUtils.isNotEmpty(floor4Config)) {
            doctorGoodAtDesc = Objects.nonNull(floor4Config.get("doctorGoodAtDesc")) ? floor4Config.get("doctorGoodAtDesc").toString() : null;
        }

        for (DoctorListItemDTO doctorListItemDto : doctorItemList) {
            DoctorDetailInfoDTO doctorInfoDto = detailInfoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                GoodAtInfoDTO goodAtInfoDto = new GoodAtInfoDTO();
                BeanUtils.copyProperties(doctorInfoDto, goodAtInfoDto);
                goodAtInfoDto.setDoctorGoodAtDesc(doctorGoodAtDesc);
                doctorListItemDto.setGoodAtInfo(goodAtInfoDto);
            }
        }
    }

}
