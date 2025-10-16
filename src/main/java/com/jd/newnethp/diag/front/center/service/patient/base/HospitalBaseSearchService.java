package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DropDownSearchDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.DropDownSearchParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalListResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;

import java.util.List;

/**
 * @author xuheng21
 * @date 2020/01/08 16:14:45
 */
public interface HospitalBaseSearchService {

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
     * 通过条件搜索医院信息-日志埋点接口
     * @param param
     * @param pageIndex
     * @param pageSize
     * @return
     */
    HospitalListResultDTO getHospitalListFront(HospitalListParamDTO param, Integer pageIndex, Integer pageSize);
    /**
     * 通过条件搜索医院信息-日志埋点接口
     * @param param
     * @return
     */
    HospitalListResultDTO getHospitalListFront(HospitalListParam param);
}
