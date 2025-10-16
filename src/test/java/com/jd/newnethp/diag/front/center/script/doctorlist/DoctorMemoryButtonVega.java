package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 记忆地图处理医生去咨询按钮
 * @author lijingyi30
 * @date 2024-05-07 18:41
 */
public class DoctorMemoryButtonVega extends SingletonScript {
    /**
     * 医生主页链接
     */
    private final String DOCTOR_HOME_URL_PREFIX = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=";
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorMemoryButtonVega script binging={}", JsonUtil.toJSONString(binding));
        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (binding.hasVariable("doctorItemList") && binding.hasVariable("doctorInfoMap")) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorMemoryButtonVega script  = {}", JsonUtil.toJSONString(doctorInfoMap));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos) || MapUtils.isEmpty(doctorInfoMap)) {
            return null;
        }
        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorDetailInfoDTO doctorInfoDTO = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            if (doctorInfoDTO == null || StringUtil.isEmpty(doctorInfoDTO.getTenantId())){
                continue;
            }
            DoctorButtonInfoDTO doctorButtonInfoDTO = new DoctorButtonInfoDTO();
            for(DoctorServiceInfo doctorService : doctorInfoDTO.getDoctorServiceInfoList()){
                Integer serviceTypeId = doctorService.getServiceTypeId();
                Integer businessTypeId = doctorService.getBusinessType();
                String sceneCode = doctorService.getSceneCode();
                Integer  onSellStatus = doctorService.getOnSellStatus();
                List serviceTypeCommon = Arrays.asList(1,2,3);
                if(onSellStatus == 8 && Objects.equals("basic", sceneCode)) {
                    if((businessTypeId == 0 && serviceTypeCommon.contains(serviceTypeId))
                            || (serviceTypeId == 4 && businessTypeId == 19)){
                        doctorButtonInfoDTO.setDoctorButtonName("去咨询");
                        doctorButtonInfoDTO.setDoctorButtonUrl(DOCTOR_HOME_URL_PREFIX+doctorListItemDto.getDoctorId());
                        doctorListItemDto.getExtendInfo().put("doctorButtonInfoDTO",doctorButtonInfoDTO);
                        logger.info("DoctorMemoryButtonVega script doctorButtonInfoDTO={}", JsonUtil.toJSONString(doctorButtonInfoDTO));
                    }
                }
            }
        }
        return null;
    }
}
