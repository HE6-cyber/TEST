package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.MaskUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.export.common.Result;
import com.jd.nethp.export.dto.DoctorImgDTO;
import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.nethp.export.dto.DoctorStatusInfoDTO;
import com.jd.nethp.export.dto.DoctorUpdateAuditDTO;
import com.jd.nethp.export.param.DoctorBaseInfoParam;
import com.jd.nethp.export.param.DoctorBindParam;
import com.jd.nethp.export.service.DoctorExportToDoctorAppService;
import com.jd.nethp.export.service.DoctorInfoExportService;
import com.jd.newnethp.diag.doctor.center.export.core.service.baseinfo.DoctorBaseInfoExport;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.VegaScriptIdConstants;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.man.center.export.DiagInfoManExport;
import com.jd.newnethp.diag.man.center.export.dto.NethpDiagVO;
import com.jd.newnethp.diag.man.center.export.param.DiagESQueryExportParam;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.HospitalDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.pop.nethp.base.export.service.standard.HospitalDoctorReadExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.AfterDiagDoctorExport;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.DepartDiseaseRelationExport;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.AfterDiagDoctorDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DepartDiseaseRelationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.AfterDiagDoctorParam;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DepartDiseaseRelationParam;
import com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseDTO;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取医生信息
 *
 * @author makai5
 * @date 2019-12-11 18:39
 */
@Service
public class DoctorBaseRpcImpl implements DoctorBaseRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DoctorExportToDoctorAppService doctorExportToDoctorAppService;

    /**
     * 医生审核信息（自建）
     */
    @Autowired
    private DoctorInfoExportService doctorInfoExportService;

    /**
     * 医生基础信息
     */
    @Autowired
    private DoctorBaseInfoExport doctorBaseInfoExport;

    /**
     * 私域--医生信息查询接口
     * https://cf.jd.com/pages/viewpage.action?pageId=255187313
     */
    @Autowired
    private HospitalDoctorReadExportService hospitalDoctorReadExportService;


    /** 调用远程依赖  */
    @Autowired
    private DoctorInfoForAppExportService doctorInfoForAppExportService;
    /**
     * ES查询订单相关信息
     */
    @Autowired
    private DiagInfoManExport diagInfoManExport;
    /**
     * 主数据医生基本信息
     */
    @Autowired
    private DoctorExportToDoctorAppService doctorExport;

    @Autowired
    private DiagInfoQueryExport diagInfoQueryExport;
    /**
     * 主数据查询科室信息-新
     */
    @Autowired
    private DepartmentInfoSearchExportClient departmentInfoSearchExportClient;

    @Resource
    private VegaService vegaService;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     *  来自诊后服务组的 科室疾病映射关系服务
     */
    @Resource
    private DepartDiseaseRelationExport departDiseaseRelationExport;

    /**
     *  来自诊后服务组的 诊后医生服务
     */
    @Resource
    private AfterDiagDoctorExport afterDiagDoctorExport;
    /**
     * 查询医生基本信息
     *
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.getDoctorInfoByPin.getDoctorInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.nethp.export.dto.DoctorInfoDTO getDoctorInfoByPin(String pin) {
        logger.info("DoctorInfoServiceImpl->getDoctorInfoByPin,入参pin={}", pin);
        Result<com.jd.nethp.export.dto.DoctorInfoDTO> result = doctorExportToDoctorAppService.getDoctorInfoByPin(pin);
        logger.info("pin={},DoctorInfoServiceImpl->getDoctorInfoByPin={}", pin, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            com.jd.nethp.export.dto.DoctorInfoDTO resultData = result.getData();
            return resultData;
        }
        return null;
    }

    /**
     * 查询医生基本信息
     *
     * @param phone
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.getDoctorInfoByPin.getDoctorInfoByPhone", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDTO getDoctorInfoByPhone(String phone) {
        logger.info("DoctorInfoServiceImpl->getDoctorInfoByPhone,入参phone={}", MaskUtil.maskMobile(phone));
        Result<DoctorInfoDTO> result = doctorExportToDoctorAppService.getDoctorInfoByPhone(phone);
        logger.info("DoctorInfoServiceImpl->getDoctorInfoBy,Phone={},result={}", MaskUtil.maskMobile(phone), JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    /**
     * 通过pin医生审核信息
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryDoctorStatusInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorStatusInfoDTO queryDoctorStatusInfoByPin(String pin) {
        logger.info("DoctorInfoServiceImpl->queryDoctorStatusInfoByPin,入参pin={}", pin);
        Result<DoctorStatusInfoDTO> result = doctorInfoExportService.queryDoctorStatusInfo(pin);
        logger.info("pin={},DoctorInfoServiceImpl->queryDoctorStatusInfoByPin结果jsfResult={}", pin, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            DoctorStatusInfoDTO resultData = result.getData();
            return resultData;
        }
        return null;
    }

    /**
     * 查询医生基本信息
     *
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorBaseInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO getDoctorBaseInfo(String pin) {
        logger.info("DoctorInfoServiceImpl->getDoctorBaseInfo,入参pin={}", pin);
        com.jd.medicine.b2c.base.export.domain.Result<com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO> result = doctorBaseInfoExport.getDoctorBaseInfo(ClientUtil.getRxClientDTO("newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorBaseInfo"), pin);
        logger.info("pin={},DoctorInfoServiceImpl->getDoctorBaseInfo={}", pin, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            com.jd.newnethp.diag.export.doctor.dto.DoctorInfoDTO resultData = result.getData();
            return resultData;
        }
        return null;
    }

    /**
     * 医生绑定 pin
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.bindDoctorAccount", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean bindDoctorAccount(DoctorBindParam param) {
        logger.info("DoctorInfoServiceImpl->bindDoctorAccount,入参pin={},param={}", param.getPin(),JsonUtil.toJSONString(param));
        Result<Boolean> result = doctorExportToDoctorAppService.bindDoctorAccount(param);
        logger.info("pin={},DoctorInfoServiceImpl->bindDoctorAccount,result={}", param.getPin(), JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return false;
    }

    /**
     * 删除医生信息
     *
     * @param phone
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.deleteDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean deleteDoctor(String phone) {
        logger.info("DoctorInfoServiceImpl->deleteDoctor,入参,phone={}", phone);
        Result<Boolean> result = doctorExportToDoctorAppService.deleteDoctor(phone);
        logger.info("phone={},DoctorInfoServiceImpl->deleteDoctor,result={}", phone, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return false;
    }

    /**
     * 根据医生 id 获取医生的私域医院信息
     * @param doctorId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorHospitalPri", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalDTO> getDoctorHospitalPri(Long doctorId) {
        logger.info("DoctorInfoServiceImpl->getDoctorHospitalPri,入参doctorId={}", doctorId);
        JsfResult<List<HospitalDTO>> result = hospitalDoctorReadExportService.getDoctorHospital(doctorId,ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorHospital"));
        logger.info("DoctorInfoServiceImpl->getDoctorHospitalPri,afetr,doctorId={},result={}", doctorId, JsonUtil.toJSONString(result));
        if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryDoctorQRCode", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String queryDoctorQRCode(Long doctorId, Integer serviceType, Integer businessType) {
        logger.info("DoctorBaseRpcImpl-->queryDoctorQRCode before rcp call| doctorId={},serviceType={},businessType={},", doctorId,serviceType,businessType);
        String result = null;
        if (doctorId == null){
            return result;
        }
        JsfResult<String> jsfResult = doctorInfoForAppExportService.queryDoctorQRCodeByDocIdAndServiceTypeAndBusinessType( doctorId, serviceType,businessType);
        logger.info("DoctorBaseRpcImpl-->queryDoctorQRCode  after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 查询医生接诊订单的数量
     * @param receptionDoctorPin
     * @param diagType
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryOrderNumOfDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryOrderNumOfDoctor(String receptionDoctorPin, Integer diagType, Date startTime, Date endTime) {
        logger.info("DoctorBaseRpcImpl-->queryOrderNumOfDoctor before rcp call| receptionDoctorPin={},diagType={},startTime={},endTime={}",receptionDoctorPin, diagType, startTime, endTime);
        Long result = 0L;
        com.jd.medicine.b2c.base.export.domain.JsfResult<Long> jsfResult = diagInfoManExport.queryOrderNumOfDoctor(receptionDoctorPin, diagType, startTime, endTime);
        logger.info("DoctorBaseRpcImpl-->queryOrderNumOfDoctor after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /** 查询医生身份证正反图片信息
     * @param pin 登录即可查询
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorIdCardImgInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorImgDTO> getDoctorIdCardImgInfo(String pin) {
        logger.info("DoctorBaseRpcImpl-->getDoctorIdCardImgInfo before rcp call| pin={}",pin);
        List<DoctorImgDTO> result = null;
        Result<List<DoctorImgDTO>> jsfResult = doctorExport.getDoctorIdCardImgInfo(pin);
        logger.info("DoctorBaseRpcImpl-->getDoctorIdCardImgInfo after rcp call| idCardImgList={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.PARAM_INVALID;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }else if (jsfResult != null && jsfResult.getCode() != null){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 修改医生基本信息的方法
     * 本方法适用于需要审核的医生信息修改，支持：头像、职称、医院、科室
     * NHFDDoctorBase/updateInfoByPinWithAudit
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     *
     * @param doctorBaseInfoParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.updateInfoByPinWithAudit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updateInfoByPinWithAudit(DoctorBaseInfoParam doctorBaseInfoParam) {
        logger.info("DoctorBaseRpcImpl-->updateInfoByPinWithAudit before rcp call| doctorBaseInfoParam={}",doctorBaseInfoParam);
        Boolean result = false;
        Result<Boolean> jsfResult = doctorExport.updateDoctorBaseInfoByPinWithAudit(doctorBaseInfoParam);
        logger.info("DoctorBaseRpcImpl-->updateInfoByPinWithAudit after rcp call| auditWaitInfo={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.PARAM_INVALID;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }else if (jsfResult != null && jsfResult.getCode() != null){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        logger.info("DoctorBaseRpcImpl-->updateInfoByPinWithAudit return result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 查询医生所有未通过审核的数据（包括待审核数据和驳回数据）
     * NHFDDoctorBase/getUpdateAuditUnpassInfo
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     *
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorUpdateAuditUnpassInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorUpdateAuditDTO> getDoctorUpdateAuditUnpassInfo(String pin) {
        logger.info("DoctorBaseRpcImpl-->getDoctorUpdateAuditUnpassInfo before rcp call| pin={}",pin);
        List<DoctorUpdateAuditDTO> result = null;
        Result<List<DoctorUpdateAuditDTO>> jsfResult = doctorExport.getDoctorUpdateAuditUnpassInfo(pin);
        logger.info("DoctorBaseRpcImpl-->getDoctorUpdateAuditUnpassInfo after rcp call| unpassInfo={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.PARAM_INVALID;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }else if (jsfResult != null && jsfResult.getCode() != null){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 查询医生某项个人信息是否处于待审状态
     * NHFDDoctorBase/getUpdateAuditWaitInfo
     * 文档地址：https://cf.jd.com/pages/viewpage.action?pageId=287604230
     *
     * @param pin
     * @param modifiedItem
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.getDoctorUpdateAuditWaitInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean getDoctorUpdateAuditWaitInfo(String pin, Integer modifiedItem) {
        logger.info("DoctorBaseRpcImpl-->getDoctorUpdateAuditWaitInfo before rcp call| pin={},modifiedItem={}",pin,modifiedItem);
        Boolean result = Boolean.FALSE;  // 很容易出现空指针错误!!! 不能随便设置null
        Result<Boolean> jsfResult = doctorExport.getDoctorUpdateAuditWaitInfo(pin, modifiedItem);
        logger.info("DoctorBaseRpcImpl-->getDoctorUpdateAuditWaitInfo after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.PARAM_INVALID;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }else if (jsfResult != null && jsfResult.getCode() != null){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 根据条件查询问诊记录
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<NethpDiagVO> queryDiagInfoList(DiagESQueryExportParam param) {
        logger.info("DoctorBaseRpcImpl-->queryDiagInfoList before rcp call| param={}", JsonUtil.toJSONString(param));
        Pagination<NethpDiagVO> pageNethpDiagVO = new Pagination();
        com.jd.medicine.b2c.base.export.domain.JsfResult<Pagination<NethpDiagVO>> jsfResult = diagInfoManExport.rawList(param);
        logger.info("DoctorBaseRpcImpl-->queryDiagInfoList after rcp call| jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            pageNethpDiagVO = jsfResult.getData();
        }
        return pageNethpDiagVO;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryDiseaseLabelList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TenantDepartDiseaseDTO> queryDiseaseLabelList(String departmentId, String diseaseTenantLine, String tenantType) {
        logger.info("DoctorBaseRpcImpl-->queryDiseaseLabelList before rcp call| departmentId={}", departmentId);
      try{
          Boolean newDiagSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.QUERY_DISEASE_LABEL_LIST_RECORD_SWITCH, "1", false);
          TenantDepartDiseaseQueryParam tenantDepartDiseaseQueryParam = new TenantDepartDiseaseQueryParam();
          if(newDiagSwitch) {
              if(VenderIdEnum.WEICAI.getTenantType().equals(tenantType)){
                  tenantDepartDiseaseQueryParam.setTenantCode(VenderIdEnum.WEICAI.getTenantType());
                  tenantDepartDiseaseQueryParam.setTenantLineId(FrontConstant.WEICAI_DISEASE_TENANT_LINE_ID);
              }else{
                  tenantDepartDiseaseQueryParam.setTenantCode(VenderIdEnum.JINGDONG.getTenantType());
                  if ("common".equals(diseaseTenantLine)) {
                      tenantDepartDiseaseQueryParam.setTenantLineId(FrontConstant.COMMON_DISEASE_TENANT_LINE_ID);
                  } else {
                      tenantDepartDiseaseQueryParam.setTenantLineId(FrontConstant.DISEASE_TENANT_LINE_ID);
                  }
              }
              if (StringUtil.isNotBlank(departmentId)) {
                  tenantDepartDiseaseQueryParam.setSecondDepartId(Long.valueOf(departmentId));
              }
          } else {
              Map map = new HashMap();
              map.put("departmentId", departmentId);
              map.put("diseaseTenantLine", diseaseTenantLine);
              map.put("tenantType", tenantType);
              Object vegaData = vegaService.getData(VegaScriptIdConstants.DBRPC_QUERYDISEASELABELLIST_BULIDPARAM, map);
              tenantDepartDiseaseQueryParam = JsonUtil.parseObject(JsonUtil.toJSONString(vegaData), TenantDepartDiseaseQueryParam.class);
          }
          logger.info("DoctorBaseRpcImpl-->queryDiseaseLabelList befor rcp call param={}", JsonUtil.toJSONString(tenantDepartDiseaseQueryParam));
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<TenantDepartDiseaseDTO>> listJsfResult = departmentInfoSearchExportClient
                    .queryDiseaseListByTenantAndDepartIdAndLine(tenantDepartDiseaseQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorBaseRpcImpl-->queryDiseaseLabelList after rcp call| jsfResult={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null) {
                return listJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->queryDiseaseLabelList, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return null;
    }


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorBaseRpcImpl.queryTenantLineDepartDiseaseByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<TenantDepartDiseaseDTO> queryTenantLineDepartDiseaseByParam(String diseaseTenantLine, List<Long> secondDepartIds) {
        logger.info("DoctorBaseRpcImpl-->queryTenantLineDepartDiseaseByParam before rcp call| secondDepartIds={}", JsonUtil.toJSONString(secondDepartIds));
        try{
            TenantDepartDiseaseQueryParam tenantDepartDiseaseQueryParam = new TenantDepartDiseaseQueryParam();
            tenantDepartDiseaseQueryParam.setTenantCode(VenderIdEnum.JINGDONG.getTenantType());
            if ("common".equals(diseaseTenantLine)) {
                tenantDepartDiseaseQueryParam.setTenantLineId(FrontConstant.COMMON_DISEASE_TENANT_LINE_ID);
            } else {
                tenantDepartDiseaseQueryParam.setTenantLineId(FrontConstant.DISEASE_TENANT_LINE_ID);
            }
            if(CollectionUtil.isNotEmpty(secondDepartIds)) {
                tenantDepartDiseaseQueryParam.setSecondDepartIds(secondDepartIds);
            }
            com.jd.medicine.b2c.base.export.domain.JsfResult<List<TenantDepartDiseaseDTO>> listJsfResult = departmentInfoSearchExportClient
                    .queryTenantLineDepartDiseaseByParam(tenantDepartDiseaseQueryParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorBaseRpcImpl-->queryTenantLineDepartDiseaseByParam after rcp call| jsfResult={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null) {
                return listJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->queryTenantLineDepartDiseaseByParam, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return null;
    }

    @Override
    public DepartDiseaseRelationDTO queryDepartDiseaseRelationForDetail(DepartDiseaseRelationParam departDiseaseRelationParam) {
        logger.info("DoctorBaseRpcImpl-->queryDepartDiseaseRelationForDetail departDiseaseRelationParam={}", JsonUtil.toJSONString(departDiseaseRelationParam));
        try{
            com.jd.medicine.b2c.base.export.domain.JsfResult<DepartDiseaseRelationDTO> result = departDiseaseRelationExport.queryDepartDiseaseRelationForDetail(departDiseaseRelationParam);
            logger.info("DoctorBaseRpcImpl-->queryDepartDiseaseRelationForDetail after rcp call| jsfResult={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->queryDepartDiseaseRelationForDetail, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return null;
    }

    @Override
    public AfterDiagDoctorDTO queryAfterDiagDoctorInfoByDoctorId(AfterDiagDoctorParam afterDiagDoctorParam) {
        logger.info("DoctorBaseRpcImpl-->queryAfterDiagDoctorInfoByDoctorId afterDiagDoctorParam={}", JsonUtil.toJSONString(afterDiagDoctorParam));
        try{
            com.jd.medicine.b2c.base.export.domain.JsfResult<AfterDiagDoctorDTO> result = afterDiagDoctorExport.queryAfterDiagDoctorInfoByDoctorId(afterDiagDoctorParam);
            logger.info("DoctorBaseRpcImpl-->queryAfterDiagDoctorInfoByDoctorId after rcp call| jsfResult={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorInviteRpcImpl->queryAfterDiagDoctorInfoByDoctorId, error", e);
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.RPC_ERROR;
            throw BusinessException.asBusinessException(undefinedError);
        }
        return null;
    }


}
