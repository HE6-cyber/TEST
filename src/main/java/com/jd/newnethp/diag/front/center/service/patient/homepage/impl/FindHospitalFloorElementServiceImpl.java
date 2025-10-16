package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.*;
import com.jd.medicine.basedata.search.gw.export.nethp.enums.HospitalSortEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FindHospitalFloorResponseDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.AsyncRecommendDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * 首页改版二期-找医院楼层数据获取
 * @author chenweixu3
 * @date 2022/5/30 3:18 PM
 **/
@Component("FindHospital")
public class FindHospitalFloorElementServiceImpl implements FloorElementService {

    private final static Logger logger = LogUtil.getLogger(FindHospitalFloorElementServiceImpl.class);

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Autowired
    private AsyncRecommendDoctorService asyncRecommendDoctorService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FindHospitalFloorElementServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        // 1. 参数组装
        HospitalListParamDTO hospitalListParamDTO = new HospitalListParamDTO();
        hospitalListParamDTO.setSortItem(HospitalSortEnum.HOSPITAL_SORT.getCode());
        Integer pageIndex = 1;
        Integer pageSize = 2;
        DoctorListParamDTO doctorListParamDTO = new DoctorListParamDTO();
        checkParam(map, hospitalListParamDTO, doctorListParamDTO, pageIndex, pageSize);
        // 2. 查询主数据医院信息
        HospitalForPageDTO hospitalList = hospitalBaseSearchGWExportRpc.getHospitalList(hospitalListParamDTO, pageIndex, pageSize);
        if (hospitalList == null || CollectionUtils.isEmpty(hospitalList.getHospitalDTOList())) {
            logger.info("FindHospitalFloorElementServiceImpl#getElement -> 查询医院信息为空 map={}", JsonUtil.toJSONString(map));
            return null;
        }
        List<HospitalDTO> hospitalDTOList = hospitalList.getHospitalDTOList();
        // 3. 根据医院查询医生信息
        ConcurrentHashMap<Long, DoctorForPageDTO> hospitalDocsMap = new ConcurrentHashMap<>();
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        if (!CollectionUtils.isEmpty(hospitalDTOList)) {
            for (HospitalDTO item : hospitalDTOList) {
                DoctorListParamDTO param = new DoctorListParamDTO();
                BeanUtil.copyProperties(doctorListParamDTO, param);
                param.setHospitalId(item.getHospitalId());
                futuresAmount.add(asyncRecommendDoctorService.getHospitalDocs(MDC.get(SystemConstant.RX_LOGID), param, 1, 5, hospitalDocsMap));
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("FindHospitalFloorElementServiceImpl#getElement -> recommendDoctor --> future.get error", e);
            }
        }
        // 4. 组装返回数据
        List<FindHospitalFloorResponseDTO> result = buildResult(hospitalDTOList, hospitalDocsMap);
        logger.info("FindHospitalFloorElementServiceImpl#getElement -> result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 参数组装
     * @param map
     */
    private void checkParam(Map map, HospitalListParamDTO hospitalListParamDTO, DoctorListParamDTO doctorListParamDTO, Integer pageIndex, Integer pageSize) {
        if (hospitalListParamDTO == null) {
            hospitalListParamDTO = new HospitalListParamDTO();
        }
        if (doctorListParamDTO == null) {
            doctorListParamDTO = new DoctorListParamDTO();
        }
        if (map.get("sortItem") != null) {
            hospitalListParamDTO.setSortItem(Integer.parseInt(map.get("sortItem") + ""));
        }
        if (map.get("provinceId") != null) {
            hospitalListParamDTO.setProvinceId(Integer.parseInt(map.get("provinceId") + ""));
        }
        if (map.get("cityId") != null && Integer.parseInt(map.get("cityId") + "") > 0) {
            hospitalListParamDTO.setCityId(Integer.parseInt(map.get("cityId") + ""));
        }
        if (map.get("latitude") != null) {
            hospitalListParamDTO.setLat(map.get("latitude") + "");
        }
        if (map.get("longitude") != null) {
            hospitalListParamDTO.setLon(map.get("longitude") + "");
        }
        if (map.get("pageIndex") != null) {
            pageIndex = Integer.parseInt(map.get("pageIndex") + "");
        }
        if (map.get("pageSize") != null) {
            pageSize = Integer.parseInt(map.get("pageSize") + "");
        }
        if (map.get("pvId") != null) {
            doctorListParamDTO.setPvId(map.get("pvId") + "");
        }
        if (map.get("logId") != null) {
            doctorListParamDTO.setLogId(map.get("logId") + "");
        }
        if (map.get("pin") != null) {
            doctorListParamDTO.setUserPin(map.get("pin") + "");
        }
        if (map.get("uuid") != null) {
            doctorListParamDTO.setUuid(map.get("uuid") + "");
        }
    }

    /**
     * 组装返回结果
     * @param hospitalDTOList
     * @param hospitalDocsMap
     * @return
     */
    private List<FindHospitalFloorResponseDTO> buildResult(List<HospitalDTO> hospitalDTOList, ConcurrentHashMap<Long, DoctorForPageDTO> hospitalDocsMap) {
        List<FindHospitalFloorResponseDTO> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(hospitalDTOList)) {
            for (HospitalDTO item : hospitalDTOList) {
                FindHospitalFloorResponseDTO dto = new FindHospitalFloorResponseDTO();
                dto.setHospitalId(item.getHospitalId());
                dto.setHospitalName(item.getHospitalName());
                dto.setHospitalImage(item.getHospitalImage());
                dto.setAddress(item.getAddress());
                if (hospitalDocsMap.containsKey(item.getHospitalId())) {
                    DoctorForPageDTO doctorForPageDTO = hospitalDocsMap.get(item.getHospitalId());
                    if (doctorForPageDTO != null) {
                        List<DoctorInfoDTO> doctorInfoDTOList = doctorForPageDTO.getDoctorInfoDTOList();
                        if (!CollectionUtils.isEmpty(doctorInfoDTOList)) {
                            List<String> docHeadImages = new ArrayList<>();
                            for (DoctorInfoDTO doc : doctorInfoDTOList) {
                                docHeadImages.add(doc.getDoctorHeadPic());
                            }
                            dto.setDoctorHeadImages(docHeadImages);
                        }
                        dto.setDoctorListDesc(doctorForPageDTO.getTotalCount() + "位医生提供线上就诊服务");
                    }
                }
                List<DoctorTagDTO> hospitalTags = new ArrayList<>();
                if (Objects.nonNull(item.getHospitalGrade()) && item.getHospitalGrade() == 3) {
                    DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                    doctorTagDTO.setTagContent("三甲");
                    doctorTagDTO.setTagSort(1);
                    doctorTagDTO.setTagType(2);
                    hospitalTags.add(doctorTagDTO);
                }
                if (Objects.nonNull(item.getIsState()) && item.getIsState() == 1) {
                    DoctorTagDTO doctorTagDTO = new DoctorTagDTO();
                    doctorTagDTO.setTagContent("公立医院");
                    doctorTagDTO.setTagSort(2);
                    doctorTagDTO.setTagType(2);
                    hospitalTags.add(doctorTagDTO);
                }
                dto.setHospitalTags(hospitalTags);
                result.add(dto);
            }
        }
        return result;
    }

}