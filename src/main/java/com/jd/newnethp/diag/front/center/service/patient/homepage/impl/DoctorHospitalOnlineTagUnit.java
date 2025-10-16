package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorSearchResultDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataWrapperUnit;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 * 处理 医院 主页-推荐医生 在线标签
 *
 * @author liujiangshan1
 * @date 2022-07-04 22:29
 */
@Service
@Slf4j
public class DoctorHospitalOnlineTagUnit implements FloorDataWrapperUnit {

    @Autowired
    private DoctorActiveService doctorActiveService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public void wrapperData(ParamContext paramContext) {
        log.info("DoctorHospitalOnlineTagUnit,组件执行");
        if (paramContext == null) {
            log.info("DoctorHospitalOnlineTagUnit,上下文参数为空");
            return;
        }
        String pin = paramContext.getParamObjOrDefault(FrontConstant.GW_PARAM_PIN, GrayscaleConstants.DEFAULT_NULL_PIN);
        if (!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_DOCTOR_ONLINE_PIC_SWITCH, pin, true)) {
            log.info("DoctorHospitalOnlineTagUnit,不符合切量");
            return;
        }
        //设置医生在线标签，设置医生本地标签
        DoctorSearchResultDTO doctorSearchResultDTO = paramContext.getParamObj(DoctorCompConstants.HOSPITAL_DOCTOR_RETURN_DATA_KEY);
        List<DoctorInfoDTO> doctorInfoDTOList = paramContext.getParamObj(DoctorCompConstants.HOSPITAL_DOCTOR_ORIGIN_DATA_KEY);
        if (CollectionUtil.isEmpty(doctorInfoDTOList) || doctorSearchResultDTO == null || CollectionUtil.isEmpty(doctorSearchResultDTO.getDoctorInfoDTOList())) {
            log.info("DoctorHospitalOnlineTagUnit,上下文数据为空,返回");
            return;
        }
        //读取配置
        DoctorListUnitBO.HomeDoctorListTagBO configBo = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.HOSPITAL_DOCTOR_TAG_CONFIG, DoctorListUnitBO.HomeDoctorListTagBO.class, null);
        if (configBo == null || !configBo.getEnable()) {
            log.info("DoctorHospitalOnlineTagUnit,配置为空或者不启用，返回,{}", configBo);
            return;
        }
        List<Long> fullTimeDoctorIdList = doctorInfoDTOList.stream().filter(item -> {
            return Integer.valueOf(2).equals(item.getJobType());
        }).map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
        List<Long> partTimeDoctorIdList = doctorInfoDTOList.stream().filter(item -> {
            return Integer.valueOf(1).equals(item.getJobType());
        }).map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
        Map<Long, Boolean> doctorOnlineMap = doctorActiveService.queryDoctorIsOnline(fullTimeDoctorIdList, partTimeDoctorIdList);
        //获取当前用户的省市code
        Division userDivison = getDivison(paramContext.getObject(DoctorCompConstants.PARAM_USER_LNG), paramContext.getObject(DoctorCompConstants.PARAM_USER_LAT));
        //查询医院信息，判断是否是本地医生
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap = (userDivison == null) ? Collections.emptyMap() : hospitalBaseSearchGWExportRpc.queryHospitalInfoMapById(doctorInfoDTOList.stream().map(DoctorInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));
        //
        doctorSearchResultDTO.getDoctorInfoDTOList().forEach(originDoctorItem -> {
            originDoctorItem.setHasOnline(Boolean.FALSE);
            originDoctorItem.setHasInlocal(Boolean.FALSE);
            DoctorInfoDTO doctorData = doctorInfoDTOList.stream().filter(item -> {
                return originDoctorItem.getDoctorId().equals(item.getDoctorId());
            }).findFirst().orElse(null);
            if (doctorData == null) {
                return;
            }
            List<DoctorTagSearchDTO> doctorTagList = Optional.ofNullable(doctorData.getDoctorTagSearchDTOMap()).orElse(Collections.emptyMap())
                    .entrySet().stream().flatMap(entryItem -> {
                        return entryItem.getValue().stream();
                    }).collect(Collectors.toList());
            //判断是否展示在线标签,如果在黑名单，不展示
            if (!containsTag(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)) {
                Boolean isOnline = doctorOnlineMap.get(originDoctorItem.getDoctorId());
                if (isOnline != null && isOnline) {
                    originDoctorItem.setHasOnline(Boolean.TRUE);
                }
            }
            //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
            boolean isExclueHospital = configBo.getExclueHospital().contains(String.valueOf(originDoctorItem.getHospitalId()));
            HospitalDetailInfoClientDTO hospital = hospiatalMap.get(originDoctorItem.getHospitalId());
            boolean isLocalDoctor = !isExclueHospital && hospital != null && hospital.getProvinceId() != null && userDivison != null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
            originDoctorItem.setHasInlocal(isLocalDoctor);
        });

    }


    public boolean containsTag(List<DoctorTagSearchDTO> doctorTagList, String tagFileId) {
        if (tagFileId == null || doctorTagList == null) {
            return false;
        }
        for (DoctorTagSearchDTO dto : doctorTagList) {
            if (tagFileId.equals(String.valueOf(dto.getDictionaryId()))) {
                return true;
            }
        }
        return false;
    }

    public Division getDivison(Object lng, Object lat) {
        if (lng == null || lat == null) {
            return null;
        }
        Double lngConv = null;
        Double latConv = null;
        try {
            lngConv = Double.valueOf(lng.toString());
            latConv = Double.valueOf(lat.toString());
        } catch (Exception e) {
            log.info("DoctorHospitalOnlineTagUnit,经纬度 格式不对:{},{}", lng, lat);
            return null;
        }
        P2pServiceRequest request = new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
