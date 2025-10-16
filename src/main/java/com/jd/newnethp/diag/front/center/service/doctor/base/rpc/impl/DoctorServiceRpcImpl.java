package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.common.Result;
import com.jd.nethp.export.dto.CloseDiagSortDTO;
import com.jd.nethp.export.dto.DiagInfoDto;
import com.jd.nethp.export.dto.DiagPeriodSortDTO;
import com.jd.nethp.export.dto.DiagTypeDTO;
import com.jd.nethp.export.param.CloseDiagParam;
import com.jd.nethp.export.param.DiagPeriodParam;
import com.jd.nethp.export.param.DoctorDiagQueryParam;
import com.jd.nethp.export.param.UpdateDoctorServiceParam;
import com.jd.nethp.export.service.DoctorDiagExportService;
import com.jd.nethp.export.service.DoctorExportToDoctorAppService;
import com.jd.newnethp.diag.front.center.common.constants.ConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorServiceRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalDoctorServicesDTO;
import com.jd.pop.nethp.base.export.dto.standard.HospitalServiceDTO;
import com.jd.pop.nethp.base.export.param.standard.HospitalServiceQueryParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.nethp.base.export.service.standard.HospitalDoctorExportService;
import com.jd.pop.nethp.base.export.service.standard.HospitalDoctorReadExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 医生服务rpc
 *
 * @author xuheng
 * @date 2019-11-29 10:29
 */
@Service
public class DoctorServiceRpcImpl implements DoctorServiceRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生服务开通
     * https://cf.jd.com/pages/viewpage.action?pageId=239300199
     */
    @Autowired
    private DoctorDiagExportService doctorDiagExportService;

    /**
     * 自建服务上下架
     */
    @Autowired
    private DoctorExportToDoctorAppService doctorExportToDoctorAppService;

    /**
     * 私域--医生信息查询接口
     * https://cf.jd.com/pages/viewpage.action?pageId=255187313
     */
    @Autowired
    private HospitalDoctorReadExportService hospitalDoctorReadExportService;

    /**
     * 查询私域医生服务
     */
    @Autowired(required = false)
    private HospitalDoctorExportService hospitalDoctorExportService;

    /**
     * duccUtil ducc配置
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 医生信息服务
     */
    @Resource
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;

    /**
     * 根据医生pin查询问诊服务列表
     *
     * @param pin      医生pin
     * @return 医生问诊服务
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.listDoctorDiagServices", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagTypeDTO> listDoctorDiagServices(String pin) {
        logger.info("DoctorServiceRpcImpl-->listDoctorDiagServices,doctorPin={}", pin);
        List<DiagTypeDTO> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<DiagTypeDTO>> result = doctorDiagExportService.getDoctorDiagTypeListByPin(pin);
                logger.info("DoctorServiceRpcImpl-->listDoctorDiagServices,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->listDoctorDiagServices,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->listDoctorDiagServices is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 查询问诊服务
     *
     * @param pin      医生pin
     * @param diagType 服务类型
     * @return 医生问诊服务
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagTypeDTO getDoctorDiagType(String pin, Integer diagType) {
        logger.info("DoctorServiceRpcImpl-->getDoctorDiagType,doctorPin={},diagType={}", pin, diagType);
        DiagTypeDTO res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<DiagTypeDTO> result = doctorDiagExportService.getDoctorDiagType(pin, diagType);
                logger.info("DoctorServiceRpcImpl-->getDoctorDiagType,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->getDoctorDiagType,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->getDoctorDiagType is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean saveDoctorDiagPrice(String pin, Integer diagType, BigDecimal price) {
        logger.info("DoctorServiceRpcImpl-->saveDoctorDiagPrice,doctorPin={},diagType={},price={}", pin, diagType, price);
        Boolean res = Boolean.FALSE;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<Boolean> result = doctorDiagExportService.saveDoctorDiagPrice(pin, diagType, price);
                logger.info("DoctorServiceRpcImpl-->saveDoctorDiagPrice,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->saveDoctorDiagPrice,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->saveDoctorDiagPrice is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 开通问诊服务
     *
     * @param pin      用户pin
     * @param diagType 问诊类型
     * @return 操作结果
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean openDoctorDiag(String pin, Integer diagType) {
        logger.info("DoctorServiceRpcImpl-->openDoctorDiag,doctorPin={},diagType={}", pin, diagType);
        Boolean res = Boolean.FALSE;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<Boolean> result = doctorDiagExportService.openDoctorDiag(pin, diagType);
                logger.info("DoctorServiceRpcImpl-->openDoctorDiag,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->openDoctorDiag,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->openDoctorDiag is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 查看问诊日期
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 问诊日期集合
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Integer> listDiagDays(String pin, Integer diagType) {
        logger.info("DoctorServiceRpcImpl-->listDiagDays,doctorPin={},diagType={}", pin, diagType);
        List<Integer> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<Integer>> result = doctorDiagExportService.listDiagDays(pin, diagType);
                logger.info("DoctorServiceRpcImpl-->listDiagDays,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->listDiagDays,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->listDiagDays is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addDiagDays(String pin, Integer diagType, List<Integer> diagDayInts) {
        logger.info("DoctorServiceRpcImpl-->addDiagDays,doctorPin={},diagType={},diagDayInts={}", pin, diagType, JsonUtil.toJSONString(diagDayInts));
        Boolean res = Boolean.FALSE;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<Boolean> result = doctorDiagExportService.addDiagDays(pin, diagType, diagDayInts);
                logger.info("DoctorServiceRpcImpl-->addDiagDays,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->addDiagDays,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->addDiagDays is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 查看按照日期分类的问诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的问诊时段集合
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagPeriodSortDTO> listDiagPeriods(String pin, Integer diagType) {
        logger.info("DoctorServiceRpcImpl-->listDiagPeriods,doctorPin={},diagType={}", pin, diagType);
        List<DiagPeriodSortDTO> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<DiagPeriodSortDTO>> result = doctorDiagExportService.listDiagPeriods(pin, diagType);
                logger.info("DoctorServiceRpcImpl-->listDiagPeriods,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->listDiagPeriods,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->listDiagPeriods is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean saveDiagPeriod(String pin, Integer diagType, List<DiagPeriodParam> diagPeriodParams) {
        logger.info("DoctorServiceRpcImpl-->saveDiagPeriod,doctorPin={},diagType={},diagPeriodParams={}", pin, diagType, JsonUtil.toJSONString(diagPeriodParams));
        Boolean res = Boolean.FALSE;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<Boolean> result = doctorDiagExportService.saveDiagPeriod(pin, diagType, diagPeriodParams);
                logger.info("DoctorServiceRpcImpl-->saveDiagPeriod,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->saveDiagPeriod,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->saveDiagPeriod is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 查看按照日期分类的停诊时段集合
     *
     * @param pin      用户pin
     * @param diagType 服务类型
     * @return 按照日期分类的停诊时段集合
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CloseDiagSortDTO> listCloseDiags(String pin, Integer diagType) {
        logger.info("DoctorServiceRpcImpl-->saveDiagPeriod,doctorPin={},diagType={}", pin, diagType);
        List<CloseDiagSortDTO> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<CloseDiagSortDTO>> result = doctorDiagExportService.listCloseDiags(pin, diagType);
                logger.info("DoctorServiceRpcImpl-->listCloseDiags,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->listCloseDiags,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->listCloseDiags is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagInfoDto> saveCloseDiag(String pin, Integer diagType, CloseDiagParam closeDiagParam) {
        logger.info("DoctorServiceRpcImpl-->saveCloseDiag,doctorPin={},diagType={},closeDiagParam={}", pin, diagType, JsonUtil.toJSONString(closeDiagParam));
        List<DiagInfoDto> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<DiagInfoDto>> result = doctorDiagExportService.saveCloseDiag(pin, diagType, closeDiagParam);
                logger.info("DoctorServiceRpcImpl-->saveCloseDiag,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
                if (result != null && "23009".equals(result.getCode())){
                }else if (result != null && "23007".equals(result.getCode())){
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->saveCloseDiag,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->saveCloseDiag is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean deleteCloseDiag(String pin, Integer diagType, Long periodId) {
        logger.info("DoctorServiceRpcImpl-->deleteCloseDiag,doctorPin={},diagType={},periodId={}", pin, diagType, periodId);
        Boolean res = Boolean.FALSE;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<Boolean> result = doctorDiagExportService.deleteCloseDiag(pin, diagType, periodId);
                logger.info("DoctorServiceRpcImpl-->deleteCloseDiag,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->deleteCloseDiag,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->deleteCloseDiag is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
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
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagInfoDto> listConflictDiagByUpdateSuspendSchedule(String pin, Integer diagType, CloseDiagParam closeDiagParam, Integer cycleValue) {
        logger.info("DoctorServiceRpcImpl-->listConflictDiagByUpdateSuspendSchedule,doctorPin={},diagType={},closeDiagParam={},cycleValue={}", pin, diagType, JsonUtil.toJSONString(closeDiagParam), cycleValue);
        List<DiagInfoDto> res = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                com.jd.nethp.export.common.Result<List<DiagInfoDto>> result = doctorDiagExportService.listConflictDiagByUpdateSuspendSchedule(pin, diagType, closeDiagParam, cycleValue);
                logger.info("DoctorServiceRpcImpl-->listConflictDiagByUpdateSuspendSchedule,result={}", JsonUtil.toJSONString(result));
                if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    res = result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->listConflictDiagByUpdateSuspendSchedule,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->listConflictDiagByUpdateSuspendSchedule is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 变更服务上下架
     *
     * @param serviceType
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean changeDoctorService(Integer serviceType, String pin) {
        logger.info("DoctorServiceRpcImpl-->changeDoctorService,doctorPin={},serviceType={},", pin, serviceType);
        Boolean res = Boolean.FALSE;
        com.jd.nethp.export.common.Result<Boolean> result = null;
        try {
            if (StringUtil.isNotBlank(pin)) {
                result = doctorExportToDoctorAppService.changeDoctorService(pin, serviceType, "9.9.9");
                logger.info("DoctorServiceRpcImpl-->changeDoctorService,result={}", JsonUtil.toJSONString(result));
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->changeDoctorService,error", e);
        }
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            res = result.getData();
        } else if (result != null && "21000".equals(result.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(result.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        logger.info("DoctorServiceRpcImpl-->changeDoctorService is end,doctorPin={},res={}", pin, JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 根据医生id 和医院商家 id 查询私域医生服务
     *
     * @param queryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.queryHospitalServicePri", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalServiceDTO> queryHospitalServicePri(HospitalServiceQueryParam queryParam) {
        logger.info("DoctorServiceRpcImpl-->queryHospitalService,doctorId={},queryParam={},", queryParam.getDoctorId(), JsonUtil.toJSONString(queryParam));
        List<HospitalServiceDTO> res = null;
        try {
            JsfResult<List<HospitalServiceDTO>> result = hospitalDoctorReadExportService.queryHospitalService(queryParam, ClientUtil.buildJSFClientInfo("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorServiceRpcImpl.queryHospitalService"));
            logger.info("DoctorServiceRpcImpl-->queryHospitalServicePri,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                res = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->queryHospitalServicePri,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->queryHospitalServicePri is end,res={}", JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 查询公域私域问诊服务
     *
     * @param doctorDiagQueryParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.getDoctorDiagTypeList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagTypeDTO> getDoctorDiagTypeList(DoctorDiagQueryParam doctorDiagQueryParam) {
        logger.info("DoctorServiceRpcImpl-->queryHospitalService,doctorId={},queryParam={},", doctorDiagQueryParam.getPin(), JsonUtil.toJSONString(doctorDiagQueryParam));
        List<DiagTypeDTO> res = null;
        try {
            Result<List<DiagTypeDTO>> result = doctorDiagExportService.getDoctorDiagTypeList(doctorDiagQueryParam);
            logger.info("DoctorServiceRpcImpl-->getDoctorDiagTypeList,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                res = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorServiceRpcImpl-->getDoctorDiagTypeList,error", e);
        }
        logger.info("DoctorServiceRpcImpl-->getDoctorDiagTypeList is end,res={}", JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 更新医生服务上下架和价格
     *
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceRpcImpl.updateDoctorService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateDoctorService(UpdateDoctorServiceParam param) {
        logger.info("DoctorServiceRpcImpl-->updateDoctorService,doctorPin={},queryParam={},", param.getPin(), JsonUtil.toJSONString(param));
        Boolean res = Boolean.FALSE;
        Result<Boolean> result = doctorDiagExportService.updateDoctorService(param);
        logger.info("DoctorServiceRpcImpl-->updateDoctorService,result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            res = result.getData();
        } else if("3021".equals(result.getCode())){
            throw new BusinessException(AppBusinessErrorCode.SKU_TEAM_SERVICE_MEMEBER_NUM_ERROR);
        }
        logger.info("DoctorServiceRpcImpl-->updateDoctorService is end,res={}", JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 根据医生pin获取医生信息
     *
     * @param pin
     * @param vendorId
     * @return
     */
    /**
     * 私域根据医生pin获取医生详情
     *
     * @param pin
     * @param venderId
     * @return
     */
    @JProfiler(jKey = "newnethp.diag.patient.center.service.DoctorServiceImpl.getDoctorHospitalDoctorServicesDTO", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public HospitalDoctorServicesDTO getDoctorHospitalDoctorServicesDTO(String pin, Long venderId) {
        logger.info("DoctorServiceImpl->getDoctorHospitalDoctorServicesDTO,入参pin={},vnderId={}", pin, venderId);
        com.jd.pop.nethp.base.export.common.JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo("newnethp.diag.patient.center.service.DoctorServiceImpl.getDoctorHospitalDoctorServicesDTO", null);
        JsfResult<HospitalDoctorServicesDTO> jsfResult = hospitalDoctorExportService.getDoctorWithServicesByPin(pin, venderId, jsfClientInfo);
        logger.info("DoctorServiceImpl->getDoctorHospitalDoctorServicesDTO,结果pin={},jsfResult={}", pin, JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess()) {
            return jsfResult.getData();
        }
        return null;
    }

    /**
     * 根据医生pin获取医生信息
     *
     * @param doctorPin
     * @return
     */
    @Override
    public DoctorDetailInfoDTO getDoctorDetailInfoForPin(String doctorPin) {
        DoctorDetailInfoDTO res = null;
        logger.info("DoctorServiceImpl->getDoctorInfoForPin.before,doctorPin={}",
                doctorPin);
        //使用前缀和医生pin拼接RedisKey
        String redisKey = RedisConstant.DOCTOR_DETAIL_INFO_PIN + doctorPin;
        //查询缓存开关
        boolean queryRedisSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, ConfigConstants.GET_DOCTOR_DETAIL_FOR_PIN_BY_REDIS_SWITCH, true);
        if (queryRedisSwitch) {
            res = queryDoctorDetailRedisByPin(redisKey);
        }
        //如果缓存中可以查询到数据，直接返回
        if (res != null) {
            return res;
        }
        JsfResult<DoctorDetailInfoDTO> result = doctorInfoForDiagExportService.getDoctorInfoByPin(doctorPin);
        logger.info("DoctorServiceImpl->getDoctorInfoForPin.after,doctorPin={},result:{}",
                doctorPin, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            res = result.getData();
            jimRedisService.setEx(redisKey, JsonUtil.toJSONString(res), 10, TimeUnit.MINUTES);
        }
        logger.info("DoctorServiceImpl->getDoctorInfoForPin.return,result:{}",
                JsonUtil.toJSONString(res));
        return res;
    }

    /**
     * 根据医生pin查询Redis中医生信息
     * @param key 缓存key
     * @return
     */
    private DoctorDetailInfoDTO queryDoctorDetailRedisByPin(String key) {
        DoctorDetailInfoDTO doctorDetailInfo = null;
        //使用前缀和医生pin拼接RedisKey
        String doctorDetailStr = jimRedisService.get(key);
        logger.info("DoctorServiceImpl->queryDoctorDetailRedisByPin,doctorDetailStr:{}", doctorDetailStr);
        if (StringUtils.isNotBlank(doctorDetailStr)) {
            doctorDetailInfo = JsonUtil.parseObject(doctorDetailStr, DoctorDetailInfoDTO.class);
            if (doctorDetailInfo != null) {
                return doctorDetailInfo;
            }
        }
        return doctorDetailInfo;
    }
}
