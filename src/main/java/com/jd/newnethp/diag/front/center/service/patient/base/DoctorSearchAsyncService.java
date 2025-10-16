package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

/**
 * 医生列表组件执行
 *
 * @author pengdeman
 */
public interface DoctorSearchAsyncService {
    /**
     * 医生列表多线程组装数据
     *
     * @param doctorInfoDtoMap 医生列表基础信息 Map<医生id, 医生信息>
     * @param doctorListItemDtos 医生列表查询结果
     * @param doctorListSearchSuppor 医生模块展示配置
     * @param doctorModule 构建信息得模块
     * @return 处理结果
     */
    @Deprecated
    Future<Boolean> doctorListSearchScheduling(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                               DoctorListSearchSupportDTO doctorListSearchSuppor, String doctorModule);

    /**
     * 医生列表组件调度
     *
     * @param componentName 组件名称
     * @param doctorInfoDtoMap 医生信息
     * @param doctorListSearchSuppor 医生列表参数支持
     * @param doctorItemList 医生列表结果集
     * @return 执行结果
     */
    Future<Boolean> doctorListComponentScheduling(String componentName, Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList);
}
