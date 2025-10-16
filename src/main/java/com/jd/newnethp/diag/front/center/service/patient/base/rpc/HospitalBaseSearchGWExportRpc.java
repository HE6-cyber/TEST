package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DropDownSearchDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.DropDownSearchParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalListResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchCountResultClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchQueryListClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchQueryClientParam;

import java.util.List;
import java.util.Map;

/**
 * @author xuheng21
 * @date 2020/01/08 16:14:45
 */
public interface HospitalBaseSearchGWExportRpc {

    /**
     * 通过条件搜索医院信息
     * @param param
     * @param pageIndex
     * @param pageSize
     * @return
     */
    HospitalForPageDTO getHospitalList(HospitalListParamDTO param, Integer pageIndex, Integer pageSize);

    /**
     * 互医联想词搜索接口
     * @param dropDownSearchParamDTO
     * @return
     */
    List<DropDownSearchDTO> getDropDownSearch(DropDownSearchParamDTO dropDownSearchParamDTO);

    /**
     * 根据id批量查询，每次不超过50个
     * @param hospitalId
     * @return
     */
    List<HospitalDetailInfoClientDTO> queryHospitalInfoById(List<Long> hospitalId);


    /**
     * 根据id批量查询，每次不超过50个
     * @param hospitalId
     * @return
     */
    Map<Long,HospitalDetailInfoClientDTO> queryHospitalInfoMapById(List<Long> hospitalId);

    /**
     * 根据地图数据ID查询机构和医生
     * @param param
     * @return HospitalListResultDTO
     */
    HospitalListResultDTO queryMapDataRelationInfoList(HospitalListParam param);
    /**
     * 推荐地图数据
     * @param param
     * @return HospitalListResultDTO
     */
    HospitalListResultDTO recommendMapDataInfoList(HospitalListParam param);

    /**
     * 查询地图筛选项配置信息
     * @param param
     * @return List<MapDataConfigClientDTO>
     */
    List<MapDataConfigClientDTO> queryMapDataConfigInfo(MapDataSearchQueryClientParam param);

    /**
     * 查询记忆地图数据统计
     * @param param
     * @return MapDataSearchCountResultClientDTO
     */
    MapDataSearchCountResultClientDTO queryMapDataCountInfo(MapDataSearchQueryClientParam param);
}
