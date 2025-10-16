package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.tag.HospitalTagQueryParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 医院信息查询服务
 * author zhangshaodi
 *
 * @date 2022/9/22 20:42
 */
public interface HospitalInfoSearchExportClientRpc {

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=626009139
     * @param param
     * @return
     */
    List<HospitalDetailInfoClientDTO> queryHospitalInfoListFromEs(HospitalInfoListQueryClientParam param);

    /**
     * 根据医院Id查询医院的详情
     * 文档第4个：https://cf.jd.com/pages/viewpage.action?pageId=626009139
     *
     * @param param 入参
     * @return 医院详情
     */
    HospitalDetailInfoClientDTO queryHospitalDetailByHospitalId (HospitalInfoBaseQueryClientParam param);

    /**
     * 查询医院标签列表
     * https://joyspace.jd.com/pages/87xSyeLyeTqEIZqj8N3U
     * @param param
     * @return
     */
    List<HospitalTagDTO> queryHospitalTagList(HospitalTagQueryParam param);

    /**
     * 批量查询医院信息
     * https://joyspace.jd.com/pages/eoRn9QP62wZKi86R9LtF?block=My2Iog
     * @param param
     * @return
     */
    List<HospitalDetailInfoClientDTO> queryHospitalDetailList(HospitalInfoBaseQueryClientParam param);

    /**
     * 批量查询医院简称的第一个简称
     * @param hospitalIdSet 医院id
     * @return key:医院id value:医院简称的第一个简称
     */
    Map<Long, String> queryHospitalDescOne(Set<Long> hospitalIdSet);
}
