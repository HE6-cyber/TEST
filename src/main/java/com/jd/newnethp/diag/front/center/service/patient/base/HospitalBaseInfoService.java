package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.HospitalSearchParamDTO;
import com.jd.nethp.guahao.center.export.dto.ChannelInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FrontHospitalDetailDTO;

import java.util.List;

/**
 * 医院信息
 *
 * @author madekai
 * @date 2019-12-03 11:24
 */
public interface HospitalBaseInfoService {

    /**
     * 搜索医院信息
     *
     * @param hospitalSearchParamDTO 查询参数
     * @param pageIndex 当前页码
     * @param pageSize 分页大小
     * @return HospitalForPageDTO
     */
    HospitalForPageDTO searchHospitalList(HospitalSearchParamDTO hospitalSearchParamDTO, int pageIndex, int pageSize);

    /**
     * 根据HospitalId获取医院详情
     *
     * @param hospitalId 医院id
     * @return JSONObject
     */
    FrontHospitalDetailDTO getHospitalDetailByHospitalId(Long hospitalId);

    /**
     * 根据医院id获取跳转链接信息
     * @param hospitalId
     * @return
     * by:chenweixu3 2023.3.6 主数据团队下线了该系统，不再提供服务
     */
    @Deprecated
    List<ChannelInfoDTO> getChannelInfoByHospitalId(Long hospitalId);

    /**
     * 替换医院信息
     * @param target
     * @param filedNameList
     * @return
     */
    void replaceHospital(List<Object> target, List<String> filedNameList, String hospitalId, Class cla);

}
