package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.dto.CloseDiagSortDTO;
import com.jd.nethp.export.dto.DiagInfoDto;
import com.jd.nethp.export.dto.DiagPeriodSortDTO;
import com.jd.nethp.export.dto.DiagTypeDTO;
import com.jd.nethp.export.param.CloseDiagParam;
import com.jd.nethp.export.param.DiagPeriodParam;
import com.jd.nethp.export.param.DoctorDiagQueryParam;
import com.jd.nethp.export.param.UpdateDoctorServiceParam;
import com.jd.newnethp.diag.front.center.common.enums.BaseDiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.BaseDiagTypeStatusEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorDiagService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorServiceRpc;
import com.jd.pop.nethp.base.export.dto.standard.HospitalServiceDTO;
import com.jd.pop.nethp.base.export.param.standard.HospitalServiceQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DoctorDiagServiceImpl implements DoctorDiagService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorServiceRpc doctorServiceRpc;

    /**
     * 根据医生pin查询所有问诊服务
     *
     * @param pin      医生pin
     * @return 医生问诊服务
     */
    @Override
    public List<DiagTypeDTO> listDoctorDiagServices(String pin) {
        if (StringUtil.isEmpty(pin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.listDoctorDiagServices(pin);
    }

    /**
     * 查询问诊服务
     *
     * @param pin      医生pin
     * @param diagType 服务类型
     * @return 医生问诊服务
     */
    @Override
    public DiagTypeDTO getDoctorDiagType(String pin, Integer diagType) {
        if (StringUtil.isEmpty(pin) || diagType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.getDoctorDiagType(pin, diagType);
    }

    /**
     * 保存问诊价格
     *
     * @param pin      用户PIN
     * @param diagType 问诊类型
     * @param price    问诊价格
     * @return 操作结果
     */
    @Override
    public Boolean saveDoctorDiagPrice(String pin, Integer diagType, BigDecimal price) {
        if (StringUtil.isEmpty(pin) || diagType == null || price == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.saveDoctorDiagPrice(pin, diagType, price);
    }

    /**
     * 开通问诊服务
     *
     * @param pin      用户pin
     * @param diagType 问诊类型
     * @return 操作结果
     */
    @Override
    public Boolean openDoctorDiag(String pin, Integer diagType) {
        if (StringUtil.isEmpty(pin) || diagType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.openDoctorDiag(pin, diagType);
    }

    /**
     * 查看问诊日期
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 问诊日期集合
     */
    @Override
    public List<Integer> listDiagDays(String pin, Integer diagType) {
        if (StringUtil.isEmpty(pin) || diagType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.listDiagDays(pin, diagType);
    }

    /**
     * 批量新增问诊日期
     *
     * @param pin         用户pin
     * @param diagType    服务类型
     * @param diagDayInts 问诊日期集合
     * @return 是否成功
     */
    @Override
    public Boolean addDiagDays(String pin, Integer diagType, List<Integer> diagDayInts) {
        if (StringUtil.isEmpty(pin) || diagType == null || CollectionUtil.isEmpty(diagDayInts)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.addDiagDays(pin, diagType, diagDayInts);
    }

    /**
     * 查看按照日期分类的问诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的问诊时段集合
     */
    @Override
    public List<DiagPeriodSortDTO> listDiagPeriods(String pin, Integer diagType) {
        if (StringUtil.isEmpty(pin) || diagType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.listDiagPeriods(pin, diagType);
    }

    /**
     * 批量保存问诊时段集合
     *
     * @param pin              用户pin
     * @param diagType         服务类型
     * @param diagPeriodParams 时间段参数
     * @return
     */
    @Override
    public Boolean saveDiagPeriod(String pin, Integer diagType, List<DiagPeriodParam> diagPeriodParams) {
        if (StringUtil.isEmpty(pin) || diagType == null || CollectionUtil.isEmpty(diagPeriodParams)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.saveDiagPeriod(pin, diagType, diagPeriodParams);
    }

    /**
     * 查看按照日期分类的停诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的停诊时段集合
     */
    @Override
    public List<CloseDiagSortDTO> listCloseDiags(String pin, Integer diagType) {
        if (StringUtil.isEmpty(pin) || diagType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.listCloseDiags(pin, diagType);
    }

    /**
     * 保存停诊时段
     *
     * @param pin            用户pin
     * @param diagType       服务类型
     * @param closeDiagParam 停诊时段参数
     * @return List<DiagInfoDto>
     */
    @Override
    public List<DiagInfoDto> saveCloseDiag(String pin, Integer diagType, CloseDiagParam closeDiagParam) {
        if (StringUtil.isEmpty(pin) || diagType == null || closeDiagParam == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.saveCloseDiag(pin, diagType, closeDiagParam);
    }

    /**
     * 删除停诊时段
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @param periodId 时段id
     * @return
     */
    @Override
    public Boolean deleteCloseDiag(String pin, Integer diagType, Long periodId) {
        if (StringUtil.isEmpty(pin) || diagType == null || periodId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.deleteCloseDiag(pin, diagType, periodId);
    }

    /**
     * 修改时段查询冲突问诊
     *
     * @param pin            用户pin
     * @param diagType       服务类型
     * @param closeDiagParam 停诊时段参数
     * @param cycleValue
     * @return List<DiagInfoDto>
     */
    @Override
    public List<DiagInfoDto> listConflictDiagByUpdateSuspendSchedule(String pin, Integer diagType, CloseDiagParam closeDiagParam, Integer cycleValue) {
        if (StringUtil.isEmpty(pin) || diagType == null || cycleValue == null || closeDiagParam == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.listConflictDiagByUpdateSuspendSchedule(pin, diagType, closeDiagParam, cycleValue);
    }

    /**
     * 变更服务上下架
     *
     * @param serviceType
     * @param pin
     * @return
     */
    @Override
    public Boolean changeDoctorService(Integer serviceType, String pin) {
        if (StringUtil.isEmpty(pin) || serviceType == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 私人医生-先校验医生是否开通服务
        if (BaseDiagTypeEnum.SPECIAL_PERSONAL_THIRTY_DAYS.getCode().equals(serviceType)
                || BaseDiagTypeEnum.SPECIAL_PERSONAL_NINETY_DAYS.getCode().equals(serviceType)){
            DiagTypeDTO diagTypeDTO = doctorServiceRpc.getDoctorDiagType(pin, serviceType);
            if (diagTypeDTO == null){
                logger.error("DoctorDiagServiceImpl -> changeDoctorService, get diagTypeDTO is null");
                return false;
            }
            // 如果没有开通，要先开通再上架
            if (BaseDiagTypeStatusEnum.NOT_OPEN.getCode().equals(diagTypeDTO.getOpenState())){
                Boolean openResult = doctorServiceRpc.openDoctorDiag(pin, serviceType);
                if (!openResult){
                    logger.error("DoctorDiagServiceImpl -> changeDoctorService, openDoctorDiag false.");
                    return false;
                }
            }
        }
        return doctorServiceRpc.changeDoctorService(serviceType, pin);
    }

    /**
     * 根据医生id 和医院商家 id 查询私域医生服务
     *
     * @param queryParam
     * @return
     */
    @Override
    public List<HospitalServiceDTO> queryHospitalServicePri(HospitalServiceQueryParam queryParam) {
        if (queryParam== null || queryParam.getDoctorId() == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.queryHospitalServicePri(queryParam);
    }

    /**
     * 查询公域私域问诊服务
     *
     * @param queryParam
     * @return
     */
    @Override
    public List<DiagTypeDTO> getDoctorDiagTypeList(DoctorDiagQueryParam queryParam) {
        if (queryParam== null || queryParam.getPin() == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.getDoctorDiagTypeList(queryParam);
    }

    /**
     * 更新医生服务上下架和价格
     *
     * @param param
     * @return
     */
    @Override
    public Boolean updateDoctorService(UpdateDoctorServiceParam param) {
        if (param == null || param.getPin() == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorServiceRpc.updateDoctorService(param);
    }
}
