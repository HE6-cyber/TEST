package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.health.disease.dto.DepartmentsDto;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.base.manage.export.specialist.dto.NethpSpecialistCenterDto;
import com.jd.nethp.base.manage.export.specialist.param.NethpSpecialistCenterParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInfoForSearchExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.YellowPagesDoctorDTO;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 专科中心楼层
 *
 * @author dupenglun
 * @date 2021-07-01 14:23
 */
@Service("specialistCenter")
public class SpecialistCenterFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorElementRpc floorElementRpc;

    /**
     * 医生查询服务
     */
    @Resource
    private DoctorInfoForSearchExportServiceRpcImpl doctorInfoForSearchExportServiceRpc;

    private static final Integer PAGE_SIZE = 10;

    private static final Integer PAGE_NO = 1;


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SpecialistCenterFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("page") == null) {
            logger.info("SpecialistCenterFloorElementService-->getElement page is null");
            return null;
        }
        String pageName = map.get("page").toString();
        List<Long> departIds = new ArrayList<>();
        switch (pageName) {
            case FrontConstant.DISEASE_PAGE:
                if (map.get("diseaseName") == null) {
                    return null;
                }
                //查询疾病词对应科室信息
                DepartmentsDto departmentsDto = floorElementRpc.getDepartmentsByKeyword(map.get("diseaseName").toString());
                if (departmentsDto == null) {
                    return null;
                }
                if (CollectionUtil.isNotEmpty(departmentsDto.getWesternDepartmentIds())) {
                    departIds.addAll(departmentsDto.getWesternDepartmentIds());
                }
                if (CollectionUtil.isNotEmpty(departmentsDto.getChineseDepartmentIds())) {
                    departIds.addAll(departmentsDto.getChineseDepartmentIds());
                }
                break;
            case FrontConstant.DOCTOR_PAGE:
                if (map.get("doctorId") == null) {
                    return null;
                }
                departIds = getDepartIdByDoctor(Long.parseLong(map.get("doctorId").toString()));
                break;
            case FrontConstant.DEPARTMENT_PAGE:
                if (map.get("departId") == null) {
                    return null;
                }
                departIds = Arrays.asList(Long.parseLong(map.get("departId").toString()));
                break;
            case FrontConstant.HOSPITAL_PAGE:
                if (map.get("departId") == null) {
                    return null;
                }
                departIds = Arrays.asList(Long.parseLong(map.get("departId").toString()));
                break;
            default:
                logger.error("JGWRecommendDoctorFloorElement-->getDiseaseRecommendDoctor page match fail");
                break;
        }

        //查询疾病词对应科室信息
        NethpSpecialistCenterParam nethpSpecialistCenterParam = new NethpSpecialistCenterParam();
        nethpSpecialistCenterParam.setDepartIds(departIds);
        nethpSpecialistCenterParam.setPageSize(PAGE_SIZE);
        nethpSpecialistCenterParam.setPageNo(PAGE_NO);
        List<NethpSpecialistCenterDto> nethpSpecialistCenters = floorElementRpc.querySpecialistCenterByDepartId(nethpSpecialistCenterParam);

        return nethpSpecialistCenters;
    }

    /**
     * 根据医生ID查询所属二级科室
     * @param doctorId
     * @return
     */
    private List<Long> getDepartIdByDoctor(Long doctorId) {
        List<Long> departIds = new ArrayList<>();
        //根据医生ID查询黄页医生信息
        YellowPagesDoctorQueryParam queryParam = new YellowPagesDoctorQueryParam();
        queryParam.setYellowpagesDocId(doctorId);
        JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.SpecialistCenterFloorElementService.getDepartIdByDoctor");
        YellowPagesDoctorDTO yellowPagesDoctorDTO = doctorInfoForSearchExportServiceRpc.queryYellowPagesDoctorDetail(queryParam, jsfClientInfo);
        if (yellowPagesDoctorDTO != null && yellowPagesDoctorDTO.getSecondDepartId() != null) {
            departIds = Arrays.asList(yellowPagesDoctorDTO.getSecondDepartId());
        }
        return departIds;
    }
}
