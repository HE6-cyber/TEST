package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.pop.nethp.base.export.dto.DepartmentDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * 患者端首页service接口
 *
 * @author jinxin25
 * @date 2018-11-13 2018-11-13 10:48:58
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(DepartmentServiceImpl.class);

    @Resource
    private DepartmentRpc departmentRpc;

    /**
     * 获取互联网医院所有科室
     *
     * @return List<AllDepartmentDTO>
     */
    @Override
    public List<AllDepartmentDTO> getAllDepartment() {

        List<DepartmentDTO> rpcResult = departmentRpc.queryDepartmentsWithTwoLevels();
        if (!CollectionUtil.isEmpty(rpcResult)) {
            List<AllDepartmentDTO> serviceResult = new ArrayList<>();
            for (DepartmentDTO departmentDTO : rpcResult) {
                serviceResult.add(buildAllDepartmentDTOFromDepartmentDTO(departmentDTO));
            }
            return serviceResult;
        }
        return null;
    }

    /**
     * 根据医院id查询该医院有医生的一级科室
     *
     * @param hospitalId
     * @return
     */
    @Override
    public List<AllDepartmentDTO> getHasDoctorDepartmentByHospitalId(Long hospitalId) {
        List<DepartmentDTO> rpcResult = departmentRpc.getHasDoctorDepartmentByHospitalId(hospitalId);
        if (!CollectionUtil.isEmpty(rpcResult)) {
            List<AllDepartmentDTO> serviceResult = new ArrayList<>();
            for (DepartmentDTO departmentDTO : rpcResult) {
                serviceResult.add(buildAllDepartmentDTOFromDepartmentDTO(departmentDTO));
            }
            return serviceResult;
        }
        return null;
    }

    private AllDepartmentDTO buildAllDepartmentDTOFromDepartmentDTO(DepartmentDTO departmentDTO) {
        if (departmentDTO != null) {
            AllDepartmentDTO allDepartmentDTO = new AllDepartmentDTO();
            allDepartmentDTO.setId(departmentDTO.getId());
            allDepartmentDTO.setDepartName(departmentDTO.getDepartName());
            allDepartmentDTO.setDepartLevel(departmentDTO.getDepartLevel());
            List<DepartmentDTO> subList = departmentDTO.getSubDepartList();
            if (!CollectionUtil.isEmpty(subList)) {
                List<AllDepartmentDTO> allDepartmentSubList = new ArrayList<>();
                allDepartmentDTO.setSubDepartList(allDepartmentSubList);
                for (DepartmentDTO departmentSubDTO : subList) {
                    allDepartmentSubList.add(buildAllDepartmentDTOFromDepartmentDTO(departmentSubDTO));
                }
            }
            return allDepartmentDTO;
        }
        return null;
    }
}