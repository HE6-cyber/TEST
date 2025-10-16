package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.DepartmentDTO;
import com.jd.pop.nethp.base.export.service.DepartmentExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.depart.BaseDepartmentDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartSimpleDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 科室信息查询
 *
 * @author jinxin25
 * @date 2018-11-13 10:39:10
 */
@Service
public class DepartmentRpcImpl implements DepartmentRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 找医院需求,根据医院id查询该医院有医生的一级科室
     * https://cf.jd.com/pages/viewpage.action?pageId=193529691
     */
    @Autowired
    private DepartmentExportService departmentExportService;

    /**
     * 主数据查询科室信息-新
     */
    @Autowired
    private DepartmentInfoSearchExportClient departmentInfoSearchExportClient;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 查询京东全部的科室信息[一级、二级科室] https://cf.jd.com/pages/viewpage.action?pageId=143589050
     *
     * @return List<DepartmentDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-DepartmentGWExportService.queryDepartmentsWithTwoLevels", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DepartmentDTO> queryDepartmentsWithTwoLevels() {
            TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
            tenantLineDepartQuery.setTenantCode(TenantTypeRelationEnum.JD_JD.getCode());
            tenantLineDepartQuery.setPatientVisible(1);
            List<TenantLineDepartClientDTO> tenantLineDepartClientDTOS = queryTenantLineDepartsByQuery(tenantLineDepartQuery);
            List<DepartmentDTO> serviceResult = new ArrayList<>();
            if (CollectionUtil.isEmpty(tenantLineDepartClientDTOS)) {
                return null;
            }
            for (TenantLineDepartClientDTO departmentDTO : tenantLineDepartClientDTOS) {
                serviceResult.add(buildAllDepartmentDTOFromTenantDepartmentDTO(departmentDTO));
            }
            return serviceResult;
    }

    /**
     * 构建转换对象
     * @param tenantLineDepartClientDTO
     * @return departmentDTO
     */
    private DepartmentDTO buildAllDepartmentDTOFromTenantDepartmentDTO(TenantLineDepartClientDTO tenantLineDepartClientDTO) {
        if (tenantLineDepartClientDTO == null) {
            return null;
        }
        DepartmentDTO departmentDTO = new DepartmentDTO();
        departmentDTO.setId(tenantLineDepartClientDTO.getId());
        departmentDTO.setDepartName(tenantLineDepartClientDTO.getDepartName());
        departmentDTO.setDepartLevel(tenantLineDepartClientDTO.getDepartLevel());
        List<TenantLineDepartClientDTO> subList = tenantLineDepartClientDTO.getSubDepartList();
        if (CollectionUtil.isEmpty(subList)) {
            return departmentDTO;
        }
        List<DepartmentDTO> allDepartmentSubList = new ArrayList<>();
        for (TenantLineDepartClientDTO tenantLineDepartClientDTO1 : subList) {
            allDepartmentSubList.add(buildAllDepartmentDTOFromTenantDepartmentDTO(tenantLineDepartClientDTO1));
        }
        if (CollectionUtil.isNotEmpty(allDepartmentSubList)) {
            departmentDTO.setSubDepartList(allDepartmentSubList);
        }
        return departmentDTO;
    }

    /**
     * 根据医院id查询该医院有医生的一级科室
     * https://cf.jd.com/pages/viewpage.action?pageId=193529691
     *
     * @param hospitalId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-DepartmentGWExportService.getHasDoctorDepartmentByHospitalId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DepartmentDTO> getHasDoctorDepartmentByHospitalId(Long hospitalId) {
        logger.info("DepartmentRpcImpl-->getHasDoctorDepartmentByHospitalId|rpc call com.jd.pop.nethp.base.export.service.DepartmentExportService.getHasDoctorDepartmentByHospitalId,before,hospitalId:{}",hospitalId);
        JSFClientInfo clientInfo = ClientUtil.buildJSFClientInfo("getHasDoctorDepartmentByHospitalId");
        JsfResult<List<DepartmentDTO>> jsfResult = departmentExportService.getHasDoctorDepartmentByHospitalId(hospitalId, clientInfo);
        logger.info("DepartmentRpcImpl-->getHasDoctorDepartmentByHospitalId|rpc call com.jd.pop.nethp.base.export.service.DepartmentExportService.getHasDoctorDepartmentByHospitalId, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && !CollectionUtil.isEmpty(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }

    /**
     * 获取租户业务线科室列表
     * @param tenantLineDepartQuery 租户科室查询参数
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DepartmentRpcImpl.queryTenantLineDepartsByQuery", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TenantLineDepartClientDTO> queryTenantLineDepartsByQuery(TenantLineDepartQuery tenantLineDepartQuery) {
        logger.info("DepartmentRpcImpl-->queryTenantLineDepartsByQuery,query={}", JsonUtil.toJSONString(tenantLineDepartQuery));
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<TenantLineDepartClientDTO>> result = departmentInfoSearchExportClient.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
            logger.info("DepartmentRpcImpl-->queryTenantLineDepartsByQuery,result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && !CollectionUtil.isEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DepartmentRpcImpl-->queryTenantLineDepartsByQuery,error:{}", e.getMessage());
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DepartmentRpcImpl.queryTenantLineDepartsByQueryWithoutError", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TenantLineDepartClientDTO> queryTenantLineDepartsByQueryWithoutError(TenantLineDepartQuery tenantLineDepartQuery) {
        logger.info("DepartmentRpcImpl-->queryTenantLineDepartsByQueryWithoutError,query={}", JsonUtil.toJSONString(tenantLineDepartQuery));
        try {
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<TenantLineDepartClientDTO>> result = departmentInfoSearchExportClient.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
            logger.info("DepartmentRpcImpl-->queryTenantLineDepartsByQueryWithoutError,result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && !CollectionUtil.isEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DepartmentRpcImpl-->queryTenantLineDepartsByQueryWithoutError,error:{}", e.getMessage());
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DepartmentRpcImpl.queryTenantLineDepartDiseaseByDiseaseParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TenantDepartDiseaseClientDTO> queryTenantLineDepartDiseaseByDiseaseParam(TenantDepartDiseaseQueryParam param) {
        logger.info("DepartmentRpcImpl-->queryTenantLineDepartDiseaseByDiseaseParam,query={}", JsonUtil.toJSONString(param));
        try {
            NhpClientInfo clientInfo = ClientUtil.buildClientInfo("queryTenantLineDepartDiseaseByDiseaseParam");
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<TenantDepartDiseaseClientDTO>> result = departmentInfoSearchExportClient.queryTenantLineDepartDiseaseByDiseaseParam(param, clientInfo);
            logger.info("DepartmentRpcImpl-->queryTenantLineDepartDiseaseByDiseaseParam,result={}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && !CollectionUtil.isEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DepartmentRpcImpl-->queryTenantLineDepartDiseaseByDiseaseParam,error:{}", e.getMessage());
        }
        return null;
    }

    @Override
    public DepartmentInfoDTO queryParentDepartBySecondDepartmentCode(DepartParam param) {
        logger.info("DepartmentRpcImpl-->queryParentDepartBySecondDepartmentCode,query={}", JsonUtil.toJSONString(param));
        try {
            NhpClientInfo clientInfo = ClientUtil.buildClientInfo("tenantLineDepartSimpleDTOJsfResult");
            //根据二级科室查询一级科室信息
            com.jd.medicine.b2c.base.export.domain.JsfResult<TenantLineDepartSimpleDTO> tenantLineDepartSimpleDTOJsfResult = departmentInfoSearchExportClient.queryParentDepartByParam(param, clientInfo);
            logger.info("DepartmentRpcImpl-->queryParentDepartBySecondDepartmentCode,result={}", JsonUtil.toJSONString(tenantLineDepartSimpleDTOJsfResult));
            if (tenantLineDepartSimpleDTOJsfResult != null && tenantLineDepartSimpleDTOJsfResult.isSuccess() && Objects.nonNull(tenantLineDepartSimpleDTOJsfResult.getData())) {
                TenantLineDepartSimpleDTO data = tenantLineDepartSimpleDTOJsfResult.getData();
                DepartmentInfoDTO dto = new DepartmentInfoDTO();
                dto.setFirstDepartmentName(data.getDepartName());
                dto.setFirstDepartmentId(data.getId());
                dto.setSecondDepartmentId(param.getDepartId());
                //查询二级科室名称
                com.jd.medicine.b2c.base.export.domain.JsfResult<BaseDepartmentDTO> baseDepartmentDTOJsfResult = departmentInfoSearchExportClient.queryBaseDepartmentById(param.getDepartId());
                BaseDepartmentDTO baseDepartmentDTO = baseDepartmentDTOJsfResult.getData();
                dto.setSecondDepartmentName(baseDepartmentDTO.getDepartName());
                logger.info("DepartmentRpcImpl-->queryParentDepartBySecondDepartmentCode,dto={}", JsonUtil.toJSONString(dto));
                return dto;
            }
        } catch (Throwable e) {
            logger.error("DepartmentRpcImpl-->queryTenantLineDepartDiseaseByDiseaseParam,error:{}", e.getMessage());
        }
        return null;
    }
}
