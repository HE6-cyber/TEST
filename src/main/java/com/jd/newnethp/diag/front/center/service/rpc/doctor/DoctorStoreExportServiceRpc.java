package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DepartmentStoreNumDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorStoreDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DepartmentStoreParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorStoreParam;

import java.util.List;
import java.util.Map;

/**
 * 医生商店,科室及预约信息
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/12 10:24 上午
 */
public interface DoctorStoreExportServiceRpc {

    /**
     * 查询各科室某天的号源信息
     *
     * @param departmentStoreParam 查询条件
     * @param clientInfo           基础信息
     * @return 科室及号源信息列表
     */
    List<DepartmentStoreNumDto> listDepartmentStoreNum(DepartmentStoreParam departmentStoreParam, ClientInfo clientInfo);

    /**
     * 按医生查询号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    List<DoctorStoreDto> listDoctorStoreInfo(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo);

    /**
     * 查询单个号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    DoctorStoreDto getDoctorStoreInfo(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo);

    /**
     * 批量查询医生号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    Map<Long, List<DoctorStoreDto>> mapDoctorStoreInfoForDoctorIdList(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo);
}
