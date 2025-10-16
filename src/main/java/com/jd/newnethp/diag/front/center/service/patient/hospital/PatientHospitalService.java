package com.jd.newnethp.diag.front.center.service.patient.hospital;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalDoctorSearchParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorSearchResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.InsureType;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.InsureTypeParam;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.RegFeeLockInfo;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.domain.RegFeeResultInfo;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDepartmentDTO;
import com.jd.pop.nethp.base.export.param.standard.HospitalDepartmentQueryParam;

import java.util.List;

/**
 * 私域服务接口
 */
public interface PatientHospitalService {
    /**
     * 获取缴费类型
     *
     * @param insureTypeParam 缴费类型参数
     * @return
     */
    List<InsureType> getInsureTypes(InsureTypeParam insureTypeParam);

    /**
     * 划价锁号操作
     *
     * @param regFeeLockInfo
     * @return actionNo 操作唯一标示
     */
    String regFeeLockDivision(RegFeeLockInfo regFeeLockInfo);

    /**
     * 查询划价结果信息
     *
     * @param venderId 商家id
     * @param actionNo 操作唯一标示
     * @return
     */
    RegFeeResultInfo getRegFeeLockDivision(Long venderId, String actionNo);


    /**
     *
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return
     */
    DoctorForPageDTO searchDoctorListForPrivate(HospitalDoctorSearchParamDTO doctorListParamDTO, int pageIndex, int pageSize);

    /**
     * 私域科室信息 https://cf.jd.com/pages/viewpage.action?pageId=203819569
     * @param hdqp
     * @return
     */
    List<HospitalDepartmentDTO> queryHospitalDepartmentByVenderId(HospitalDepartmentQueryParam hdqp);


}
