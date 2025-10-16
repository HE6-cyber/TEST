package com.jd.newnethp.diag.front.center.service.label;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;

import java.util.List;
import java.util.Map;

/**
 * 标签处理
 *
 * @author pengdeman
 */
public interface LabelService {

    /**
     * 通过医院id查询医院排名
     *
     * @param hospitalIdList 医院id集合
     * @return 排名结果
     */
    Map<Long, Integer> getHospitalSortTopByIds(List<Long> hospitalIdList);

    /**
     * 获取医院科室标签
     *
     * @param hospitalId 医院id
     * @param secondDepartId 二级科室id
     * @return 标签信息
     */
    List<HospitalTagDTO> getHospitalDepartTagList(Long hospitalId, String secondDepartId);

    /**
     * 获取医生标签信息
     *
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param doctorIdList 医生id集合
     * @return 医生标签信息
     */
    Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> getDoctorTagInfoMap(String usageScenario, List<Long> doctorIdList);

    /**
     * 医生标签构建
     * 【京东精选】【疾病权威】【自营医生】【名医】【力荐】【院士】【年度好医生】
     *
     * @param tagInfo 主数据的标签信息
     * @param configKey 标签配置key
     * @return 医生标签终态对象
     */
    List<DoctorTagDTO> doctorLabelBuilder(Map<Integer, List<EntityTagInfoClientDTO>> tagInfo, String configKey);
}
