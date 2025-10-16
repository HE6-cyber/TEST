package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;

import com.jd.nethp.export.dto.CloseDiagSortDTO;
import com.jd.nethp.export.dto.DiagInfoDto;
import com.jd.nethp.export.dto.DiagPeriodSortDTO;
import com.jd.nethp.export.dto.DiagTypeDTO;
import com.jd.nethp.export.param.CloseDiagParam;
import com.jd.nethp.export.param.DiagPeriodParam;
import com.jd.nethp.export.param.DoctorDiagQueryParam;
import com.jd.nethp.export.param.UpdateDoctorServiceParam;
import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorServicesDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalServiceDTO;
import com.jd.pop.nethp.base.export.param.standard.HospitalServiceQueryParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 医生服务rpc
 *
 * @author xuheng
 * @date 2019-11-29 10:28
 */
public interface DoctorServiceRpc {

    /**
     * 查询问诊服务列表
     *
     * @param pin      医生pin
     * @return 医生问诊服务
     */
    List<DiagTypeDTO> listDoctorDiagServices(String pin);

    /**
     * 查询问诊服务
     *
     * @param pin      医生pin
     * @param diagType 服务类型
     * @return 医生问诊服务
     */
    DiagTypeDTO getDoctorDiagType(String pin, Integer diagType);

    /**
     * 保存问诊价格
     *
     * @param pin      用户PIN
     * @param diagType 问诊类型
     * @param price    问诊价格
     * @return 操作结果
     */
    Boolean saveDoctorDiagPrice(String pin, Integer diagType, BigDecimal price);


    /**
     * 开通问诊服务
     *
     * @param pin      用户pin
     * @param diagType 问诊类型
     * @return 操作结果
     */
    Boolean openDoctorDiag(String pin, Integer diagType);

    /**
     * 查看问诊日期
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 问诊日期集合
     */
    List<Integer> listDiagDays(String pin, Integer diagType);

    /**
     * 批量新增问诊日期
     *
     * @param pin         用户pin
     * @param diagType    服务类型
     * @param diagDayInts 问诊日期集合
     * @return 是否成功
     */
    Boolean addDiagDays(String pin, Integer diagType, List<Integer> diagDayInts);

    /**
     * 查看按照日期分类的问诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的问诊时段集合
     */
    List<DiagPeriodSortDTO> listDiagPeriods(String pin, Integer diagType);

    /**
     * 批量保存问诊时段集合
     *
     * @param pin              用户pin
     * @param diagType         服务类型
     * @param diagPeriodParams 时间段参数
     * @return
     */
    Boolean saveDiagPeriod(String pin, Integer diagType, List<DiagPeriodParam> diagPeriodParams);

    /**
     * 查看按照日期分类的停诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的停诊时段集合
     */
    List<CloseDiagSortDTO> listCloseDiags(String pin, Integer diagType);

    /**
     * 保存停诊时段
     *
     * @param pin            用户pin
     * @param diagType       服务类型
     * @param closeDiagParam 停诊时段参数
     * @return List<DiagInfoDto>
     */
    List<DiagInfoDto> saveCloseDiag(String pin, Integer diagType, CloseDiagParam closeDiagParam);

    /**
     * 删除停诊时段
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @param periodId 时段id
     * @return
     */
    Boolean deleteCloseDiag(String pin, Integer diagType, Long periodId);


    /**
     * 修改时段查询冲突问诊
     *
     * @param pin            用户pin
     * @param diagType       服务类型
     * @param closeDiagParam 停诊时段参数
     * @return List<DiagInfoDto>
     */
    List<DiagInfoDto> listConflictDiagByUpdateSuspendSchedule(String pin, Integer diagType, CloseDiagParam closeDiagParam, Integer cycleValue);

    /**
     * 变更服务上下架
     * @param serviceType
     * @param pin
     * @param pin
     * @return
     */
    Boolean changeDoctorService(Integer serviceType, String pin);

    /**
     * 根据医生id 和医院商家 id 查询私域医生服务
     * @param queryParam
     * @return
     */
    List<HospitalServiceDTO> queryHospitalServicePri(HospitalServiceQueryParam queryParam);

    /**
     * 查询公域私域问诊服务
     * @param doctorDiagQueryParam
     * @return
     */
    List<DiagTypeDTO> getDoctorDiagTypeList(DoctorDiagQueryParam doctorDiagQueryParam);

    /**
     * 更新医生服务上下架和价格
     * @param param
     * @return
     */
    Boolean updateDoctorService(UpdateDoctorServiceParam param);


    /**
     * 根据医生pin获取医生信息
     *
     * @param pin
     * @param vendorId
     * @return
     */
    HospitalDoctorServicesDTO getDoctorHospitalDoctorServicesDTO(String pin, Long vendorId);

    /**
     * 根据医生pin获取医生信息
     *
     * @param doctorPin
     * @return
     */
    DoctorDetailInfoDTO getDoctorDetailInfoForPin(String doctorPin);
}
