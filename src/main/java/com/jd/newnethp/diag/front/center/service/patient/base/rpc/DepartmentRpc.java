package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.pop.nethp.base.export.dto.DepartmentDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;

import java.util.List;

/**
 * 科室信息
 * DepartmentRpc
 *
 * @author jinxin25
 * @date 2018-11-13 10:00:03
 */
public interface DepartmentRpc {

    /**
     * 查询京东全部的科室信息[一级、二级科室] https://cf.jd.com/pages/viewpage.action?pageId=143589050
     *
     * @return List<DepartmentDTO>
     */
    List<DepartmentDTO> queryDepartmentsWithTwoLevels();

    /**
     * 根据医院id查询该医院有医生的一级科室
     * https://cf.jd.com/pages/viewpage.action?pageId=193529691
     * @param hospitalId
     * @return
     */
    List<DepartmentDTO> getHasDoctorDepartmentByHospitalId(Long hospitalId);

    /**
     * 获取租户业务线科室列表
     * @param tenantLineDepartQuery 租户科室查询参数
     * @return
     */
    List<TenantLineDepartClientDTO> queryTenantLineDepartsByQuery(TenantLineDepartQuery tenantLineDepartQuery);


    /**
     * 获取租户业务线科室列表，错误返回空
     * @param tenantLineDepartQuery 租户科室查询参数
     * @return
     */
    List<TenantLineDepartClientDTO> queryTenantLineDepartsByQueryWithoutError(TenantLineDepartQuery tenantLineDepartQuery);

    /**
     * 通过疾病查科室
     *
     * @param param 入参
     * @return 科室信息
     */
    List<TenantDepartDiseaseClientDTO> queryTenantLineDepartDiseaseByDiseaseParam(TenantDepartDiseaseQueryParam param);

    /**
     * 通过二级科室查询 科室信息
     * @param param
     * @return
     */
    DepartmentInfoDTO queryParentDepartBySecondDepartmentCode(DepartParam param);
}
