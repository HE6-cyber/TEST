package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import org.springframework.core.annotation.Order;

import java.util.List;
import java.util.Map;

/**
 * 医生列表 前置单元
 * @author liujiangshan1
 * @data 2021年04月07日
 */
public interface DoctorListSearchPostUnit{
    /**
     * 前置key 名
     */
    public static final String POST_BEFORE_KEY="beforeBuild";

    /**
     * 后置key 名
     */
    public static final String POST_AFTER_KEY="afterBuild";


    /**
     * 组装相关业务数据 前置处理
     *
     * @param doctorInfoDtoMap 医生列表接口主数据基础信息 Map<医生id, 医生信息>
     * @param doctorListItemDtos 医生列表返回对象集合
     * @param doctorListSearchSuppor 医生列表展示配置
     */
    void buildDoctorListInfoBefore(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                             DoctorListSearchSupportDTO doctorListSearchSuppor);


    /**
     * 组装相关业务数据 后置处理
     *
     * @param doctorInfoDtoMap 医生列表接口主数据基础信息 Map<医生id, 医生信息>
     * @param doctorListItemDtos 医生列表返回对象集合
     * @param doctorListSearchSuppor 医生列表展示配置
     */
    void buildDoctorListInfoAfter(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                   DoctorListSearchSupportDTO doctorListSearchSuppor);

}
