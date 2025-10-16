package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;

import java.util.List;
import java.util.Map;

/**
 * 医生列表查询业务单元
 * @author zhangkai317
 * @data 2021年04月07日
 */
public interface DoctorListSearchServiceUnit {

    /**
     * 医生列表组件执行
     * 各组件监控点名称以doctor_list_frame_开头，日志均以doctor_list_frame_+组件名开头便于日志排查问题
     *
     * @param doctorInfoDtoMap 医生信息 Map<医生id, 医生信息>
     * @param doctorListSearchSuppor 医生列表参数支持
     * @param doctorItemList 医生列表返回对象集合
     */
    void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList);

    /**
     * 组装相关业务数据
     * 各组件名称以doctor_list_frame_开头，日志均以doctor_list_frame_+组件名开头便于日志排查问题
     *
     * @param doctorInfoDtoMap 医生列表接口主数据基础信息 Map<医生id, 医生信息>
     * @param doctorListItemDtos 医生列表返回对象集合
     * @param doctorListSearchSuppor 医生列表展示配置
     */
    @Deprecated
    void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                             DoctorListSearchSupportDTO doctorListSearchSuppor);
}
