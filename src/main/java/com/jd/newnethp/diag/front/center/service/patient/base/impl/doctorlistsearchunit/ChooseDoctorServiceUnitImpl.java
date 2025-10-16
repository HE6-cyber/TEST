package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 选择指定服务组件
 * 可通过入参doctorListSearchSuppor.paramContext里的serviceGroupIdList传入serviceGroupId集合筛选服务
 * 与其他构建doctorListItemDTO.setServiceList的组件冲突，不可一起使用，最终服务列表放入doctorListItemDTO.setServiceList
 *
 * @author pengdeman
 */
@Slf4j
@Component("chooseService")
public class ChooseDoctorServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Override
    @JProfiler(jKey = "doctor_list_frame_chooseService_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {

        if (Objects.isNull(doctorListSearchSuppor) || Objects.isNull(doctorListSearchSuppor.getParamContext())) {
            return;
        }
        log.info("doctor_list_frame_chooseService->ParamContext={}", JsonUtil.toJSONString(doctorListSearchSuppor.getParamContext()));
        // 获取过滤的服务组id
        List<Integer> serviceGroupIdList = new ArrayList<>();
        if (Objects.nonNull(doctorListSearchSuppor.getParamContext().get("serviceGroupIdList"))) {
            serviceGroupIdList = (List<Integer>) doctorListSearchSuppor.getParamContext().get("serviceGroupIdList");
        }

        // 获取医生信息
        List<DoctorInfoClientDTO> doctorInfoClients = (List<DoctorInfoClientDTO>)doctorListSearchSuppor.getParamContext().get(DoctorListService.ContextKey.FRAME_DOCTOR_INFO_CLIENTS);
        if (CollectionUtil.isEmpty(doctorInfoClients)) {
            return;
        }
        Map<Long, DoctorInfoClientDTO> doctorInfoMap = doctorInfoClients.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (k1, k2) -> k1));

        // 处理返回需要的服务
        List<Integer> finalServiceGroupIdList = serviceGroupIdList;
        doctorListItemDtos.stream().forEach(doctorListItemDTO -> {
            DoctorInfoClientDTO doctorInfoClientDTO = doctorInfoMap.get(doctorListItemDTO.getDoctorId());
            if (Objects.nonNull(doctorInfoClientDTO) && CollectionUtil.isNotEmpty(doctorInfoClientDTO.getDoctorServiceInfoList())) {
                List<Services> servicesList = doctorInfoClientDTO.getDoctorServiceInfoList().stream()
                        .filter(serviceInfo -> finalServiceGroupIdList.contains(serviceInfo.getServiceGroupId()))
                        .map(v -> {
                            Services service = new Services();
                            BeanUtils.copyProperties(v, service);
                            service.setJdPrice(Objects.nonNull(v.getJdPrice()) ? v.getJdPrice().toString() : "");
                            service.setCurrentPrice(Objects.nonNull(v.getCurrentPrice()) ? v.getCurrentPrice().toString() : "");
                            return service;
                        }).collect(Collectors.toList());
                log.info("doctor_list_frame_chooseService->servicesList={}", JsonUtil.toJSONString(servicesList));
                doctorListItemDTO.setServiceList(servicesList);
            }
        });
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_chooseService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoDTOMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        if (Objects.isNull(doctorListSearchSuppor) || Objects.isNull(doctorListSearchSuppor.getParamContext())) {
            return;
        }
        log.info("doctor_list_frame_chooseService->ParamContext={}", JsonUtil.toJSONString(doctorListSearchSuppor.getParamContext()));
        // 获取过滤的服务组id
        List<Integer> serviceGroupIdList = new ArrayList<>();
        if (Objects.nonNull(doctorListSearchSuppor.getParamContext().get("serviceGroupIdList"))) {
            serviceGroupIdList = (List<Integer>) doctorListSearchSuppor.getParamContext().get("serviceGroupIdList");
        }

        // 获取医生信息
        List<DoctorInfoClientDTO> doctorInfoClients = (List<DoctorInfoClientDTO>)doctorListSearchSuppor.getParamContext().get(DoctorListService.ContextKey.FRAME_DOCTOR_INFO_CLIENTS);
        if (CollectionUtil.isEmpty(doctorInfoClients)) {
            return;
        }
        Map<Long, DoctorInfoClientDTO> doctorInfoMap = doctorInfoClients.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (k1, k2) -> k1));

        // 处理返回需要的服务
        List<Integer> finalServiceGroupIdList = serviceGroupIdList;
        doctorItemList.forEach(doctorListItem -> {
            DoctorInfoClientDTO doctorInfoClientDTO = doctorInfoMap.get(doctorListItem.getDoctorId());
            if (Objects.nonNull(doctorInfoClientDTO) && CollectionUtil.isNotEmpty(doctorInfoClientDTO.getDoctorServiceInfoList())) {
                List<Services> servicesList = doctorInfoClientDTO.getDoctorServiceInfoList().stream()
                        .filter(serviceInfo -> finalServiceGroupIdList.contains(serviceInfo.getServiceGroupId()))
                        .map(v -> {
                            Services service = new Services();
                            BeanUtils.copyProperties(v, service);
                            service.setJdPrice(Objects.nonNull(v.getJdPrice()) ? v.getJdPrice().toString() : "");
                            service.setCurrentPrice(Objects.nonNull(v.getCurrentPrice()) ? v.getCurrentPrice().toString() : "");
                            return service;
                        }).collect(Collectors.toList());
                log.info("doctor_list_frame_chooseService->servicesList={}", JsonUtil.toJSONString(servicesList));
                doctorListItem.setServiceList(servicesList);
            }
        });
    }
}
