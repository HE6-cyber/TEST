package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.DoctorBaseSearchGWExportService;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalDoctorSearchParamDTO;
import com.jd.nethp.algorithm.engineering.search.export.DoctorsSearchExport;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.qrcode.DoctorQrCodeClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.*;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.NethpDoctorResourceAggrDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.NethpDoctorResourceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.reception.ReceptionRequirementsDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.doctor.NethpDoctorResourceQueryExportClient;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 医生搜索rpc
 *
 * @author jinxin25
 * @date 2018-12-25 14:13
 */
@Service
public class DoctorSearchRpcImpl implements DoctorSearchRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 医生详情缓存key前缀
     */
    private static final String doctorCacheByIdKey = "doctor_detail_cache_";

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=198878433
     * doctorBaseSearchGWExportService
     */
    @Resource
    private DoctorBaseSearchGWExportService doctorBaseSearchGWExportService;
    /**
     * 批量查询医生
     */
    @Resource
    private DoctorInfoForSearchExportService doctorInfoForSearchExportService;
    /**
     * 医生信息接口文档
     * https://cf.jd.com/pages/viewpage.action?pageId=400959756
     */
    @Resource
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;
    @Resource
    private DuccUtil duccUtil;
    /**
     * jimdb服务
     */
    @Resource
    private JimRedisService jimRedisService;
    /**
     * 人医列表搜索-新
     * https://cf.jd.com/pages/viewpage.action?pageId=1070193580
     */
    @Resource
    private DoctorsSearchExport doctorsSearchExport;

    /**
     * 医生信息查询
     */
    @Resource
    NethpDoctorResourceQueryExportClient nethpDoctorResourceQueryExportClient;


    /**
     * 搜索医生列表
     *https://cf.jd.com/pages/viewpage.action?pageId=198878433
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorForPageDTO
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl.searchDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorForPageDTO searchDoctorList(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize) {
        try{
           logger.info("DoctorSearchRpcImpl-->searchDoctorList|rpc call com.jd.medicine.basedata.search.gw.export.nethp.DoctorBaseSearchGWExportService.getDoctorList, doctorListParamDTO: {}, pageIndex: {}, pageSize: {}", JsonUtil.toJSONString(doctorListParamDTO), pageIndex, pageSize);
           //查询至少开通一个服务的医生（过滤掉没有开通任何服务的医生）
           //doctorListParamDTO.setLeastHaveOneService(true);
           JsfResult<DoctorForPageDTO> jsfResult = doctorBaseSearchGWExportService.getDoctorList(doctorListParamDTO, pageIndex, pageSize);
           logger.info("DoctorSearchRpcImpl-->searchDoctorList|rpc call com.jd.medicine.basedata.search.gw.export.nethp.DoctorBaseSearchGWExportService.getDoctorList, return: {}", JsonUtil.toJSONString(jsfResult));
           if(jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null) {
               DoctorForPageDTO jsfData = jsfResult.getData();
               return jsfData;
           }

        }catch (Exception e){
            logger.error("DoctorSearchRpcImpl-->searchDoctorList,error", e);
        }

        return null;
    }

    /**
     * 搜索医生列表
     *https://cf.jd.com/pages/viewpage.action?pageId=198878433
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorForPageDTO
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl.searchDoctorListForPrivate", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorForPageDTO searchDoctorListForPrivate(HospitalDoctorSearchParamDTO doctorListParamDTO, int pageIndex, int pageSize) {
        logger.info("DoctorSearchRpcImpl-->searchDoctorListForPrivate,doctorListParamDTO={},pageIndex={},pageSize={}", JsonUtil.toJSONString(doctorListParamDTO), pageIndex, pageSize);
        JsfResult<DoctorForPageDTO> jsfResult = doctorBaseSearchGWExportService.getHospitalDoctorList(doctorListParamDTO, pageIndex, pageSize);
        logger.info("DoctorSearchRpcImpl-->searchDoctorListForPrivate,doctorSearchResultDTO={}", JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if(jsfResult.isSuccess() && jsfResult.getData()!=null){
            return jsfResult.getData();
        }else{
            logger.error("DoctorSearchRpcImpl-->searchDoctorList,failed");
            return null;
        }
    }

    /**
     * 搜索医生列表 出参包含预问诊预期管理信息的
     *https://cf.jd.com/pages/viewpage.action?pageId=198878433
     * @param nethpDoctorResourceQueryClientParam
     * @return DoctorForPageDTO
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl.queryDoctorReceptionRequirementsDTO", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ReceptionRequirementsDTO queryDoctorReceptionRequirementsDTO(NethpDoctorResourceQueryClientParam nethpDoctorResourceQueryClientParam) {
        logger.info("DoctorSearchRpcImpl-->queryDoctorReceptionRequirementsDTO,nethpDoctorResourceQueryClientParam={}", JsonUtil.toJSONString(nethpDoctorResourceQueryClientParam));
        JsfResult<ReceptionRequirementsDTO> jsfResult = nethpDoctorResourceQueryExportClient.queryDoctorReceptionRequirementsDTO(nethpDoctorResourceQueryClientParam);
        logger.info("DoctorSearchRpcImpl-->queryDoctorReceptionRequirementsDTO,doctorSearchResultDTO={}", JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if(jsfResult.isSuccess() && jsfResult.getData()!=null){
            return jsfResult.getData();
        }else{
            logger.warn("DoctorSearchRpcImpl-->queryDoctorReceptionRequirementsDTO,failed");
            return null;
        }
    }

    /**
     * 批量查询医生详情
     *
     * @param doctorPins 医生PIN集合
     * @return 医生基本信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-DoctorBaseSearchGWExportService.queryBaseInfoByPins", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorBaseDTO> queryBaseInfoByPins(List<String> doctorPins) {
        if (CollectionUtil.isEmpty(doctorPins)) {
            logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,医生PIN集合为空!");
            return null;
        }
        List<DoctorBaseDTO> doctorBaseDTOS = new ArrayList<>();
        //保守考虑小于100的走老逻辑
        if(doctorPins.size()>100){
            int pageNum = doctorPins.size()/100;
            for (int i = 0; i < pageNum; i++) {
                int count = i+1;
                List<String> doctorpinList = doctorPins.subList(i*100,count*100);
                logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,before医生PIN:{}", JsonUtil.toJSONString(doctorpinList));
                com.jd.pop.nethp.base.export.JsfResult<List<DoctorBaseDTO>> listJsfResult = doctorInfoForSearchExportService.queryBaseInfoByPins(doctorpinList);
                logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,after,result:{}", JsonUtil.toJSONString(listJsfResult));
                if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                    List<DoctorBaseDTO> doctorBaseDTOList = listJsfResult.getData();
                    if(doctorBaseDTOList!=null && doctorBaseDTOList.size()>0){
                        doctorBaseDTOS.addAll(doctorBaseDTOList);
                    }
                }
            }
            return doctorBaseDTOS;
        }else{
            logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,before医生PIN:{}", JsonUtil.toJSONString(doctorPins));
            com.jd.pop.nethp.base.export.JsfResult<List<DoctorBaseDTO>> listJsfResult = doctorInfoForSearchExportService.queryBaseInfoByPins(doctorPins);
            logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,after,result:{}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                doctorBaseDTOS = listJsfResult.getData();
            }
            logger.info("BatchDoctorInfoServiceImpl->queryBaseInfoByPins,返回结果:{}", JsonUtil.toJSONString(doctorBaseDTOS));
            return doctorBaseDTOS;
        }
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-doctorInfoSearchExportClient.queryDoctorInfoByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorBaseInfoClientDTO queryDoctorBaseInfoByDocId(DoctorDetailClientParam clientParam, NhpClientInfo nhpClientInfo) {
        logger.info("DoctorSearchRpcImpl -> queryDoctorBaseInfoByDocId -> clientParam={}", JsonUtil.toJSONString(clientParam));
        JsfResult<DoctorBaseInfoClientDTO> doctorBaseInfoResult = doctorInfoSearchExportClient.queryDoctorBaseInfoByDocId(clientParam, nhpClientInfo);
        logger.info("DoctorSearchRpcImpl -> queryDoctorBaseInfoByDocId -> doctorBaseInfoResult={}", JsonUtil.toJSONString(doctorBaseInfoResult));
        if (Objects.nonNull(doctorBaseInfoResult) && doctorBaseInfoResult.isSuccess()) {
            return doctorBaseInfoResult.getData();
        }
        return null;
    }

    /**
     * 批量查询医生详情
     *
     * @param doctorIds 医生id集合
     * @param tenantId 租户id
     * @return 医生基本信息
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-DoctorBaseSearchGWExportService.queryDoctorInfoByIdList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryDoctorInfoByIdList(List<Long> doctorIds,String tenantId) {
        if (CollectionUtil.isEmpty(doctorIds) || StringUtil.isEmpty(tenantId)) {
            logger.info("BatchDoctorInfoServiceImpl->queryDoctorInfoByIdList,医生id集合为空 or tenantid is null!");
            return null;
        }
        List<DoctorInfoClientDTO> doctorBaseDTOS = new ArrayList<>();
        //保守考虑小于100的走老逻辑
        if(doctorIds.size()>100){
            int pageNum = doctorIds.size()/100;
            for (int i = 0; i < pageNum; i++) {
                int count = i+1;
                List<Long> doctorIdList = doctorIds.subList(i*100,count*100);
                DoctorBatchClientParam param = new DoctorBatchClientParam();
                param.setDoctorIdSet(new HashSet<>(doctorIdList));
                param.setTenantId(tenantId);
                logger.info("BatchDoctorInfoServiceImpl->queryDoctorInfoByIdList,param:{}", JsonUtil.toJSONString(param));
                JsfResult<List<DoctorInfoClientDTO>> listJsfResult = doctorInfoSearchExportClient.queryDoctorInfoByIdList(param,RxClientUtil.getNhpClientInfo());
                logger.info("BatchDoctorInfoServiceImpl->queryDoctorInfoByIdList,after,result:{}", JsonUtil.toJSONString(listJsfResult));
                if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                    List<DoctorInfoClientDTO> doctorBaseDTOList = listJsfResult.getData();
                    if(doctorBaseDTOList!=null && doctorBaseDTOList.size()>0){
                        doctorBaseDTOS.addAll(doctorBaseDTOList);
                    }
                }
            }
            return doctorBaseDTOS;
        }else{
            DoctorBatchClientParam param = new DoctorBatchClientParam();
            param.setDoctorIdSet(new HashSet<>(doctorIds));
            param.setTenantId(tenantId);
            logger.info("BatchDoctorInfoServiceImpl->queryDoctorInfoByIdList,param:{}", JsonUtil.toJSONString(param));
            JsfResult<List<DoctorInfoClientDTO>> listJsfResult = doctorInfoSearchExportClient.queryDoctorInfoByIdList(param,RxClientUtil.getNhpClientInfo());
            logger.info("BatchDoctorInfoServiceImpl->queryDoctorInfoByIdList,after,result:{}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
                doctorBaseDTOS = listJsfResult.getData();
            }
            return doctorBaseDTOS;
        }
    }

    /**
     * 查询医生详情
     * @param doctorDetailClientParam 查询参数
     * @return 医生详情
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-DoctorBaseSearchGWExportService.queryDoctorInfoByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailClientDTO queryDoctorInfoByDocId(DoctorDetailClientParam doctorDetailClientParam) {
        logger.info("DoctorSearchRpcImpl->queryDoctorInfoByDocId, doctorDetailClientParam:{}", JsonUtil.toJSONString(doctorDetailClientParam));
        //查询缓存开关
        boolean queryRedisSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_DOCTOR_DETAIL_CACHE_SWITCH, false);
        String redisKey = doctorCacheByIdKey + doctorDetailClientParam.getTenantId() + "_" + doctorDetailClientParam.getDoctorId();
        if (queryRedisSwitch) {
            try {
                String doctorInfoStr = jimRedisService.get(redisKey);
                logger.info("DoctorSearchRpcImpl->queryDoctorInfoByCache, redisKey:{}, userInfoStr:{}", redisKey, doctorInfoStr);
                if (StringUtils.isNotBlank(doctorInfoStr)) {
                    DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = JsonUtil.parseObject(doctorInfoStr, DoctorInfoDetailClientDTO.class);
                    if (Objects.nonNull(doctorInfoDetailClientDTO)) {
                        return doctorInfoDetailClientDTO;
                    }
                }
            } catch (Exception e) {
                logger.error("DoctorSearchRpcImpl->queryDoctorInfoByCache error=", e);
            }
        }
        try {
            JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl->queryDoctorInfoByDocId, result:{}", JsonUtil.toJSONString(result));

            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!= null) {
                jimRedisService.setEx(redisKey, JsonUtil.toJSONString(result.getData()), 10, TimeUnit.MINUTES);
                return result.getData();
            }

        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl->queryDoctorInfoByDocId, doctorId:{}, tenantId:{}, error:{}", doctorDetailClientParam.getDoctorId(), doctorDetailClientParam.getTenantId(), e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-DoctorBaseSearchGWExportService.queryDoctorInfoByDocPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailClientDTO queryDoctorInfoByDocPin(DoctorDetailClientParam doctorDetailClientParam) {
        logger.info("DoctorSearchRpcImpl->queryDoctorInfoByDocPin, doctorDetailClientParam:{}", JsonUtil.toJSONString(doctorDetailClientParam));
        try {
            JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorInfoByPin(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl->queryDoctorInfoByDocPin, result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!= null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl->queryDoctorInfoByDocPin, doctorPin:{}, tenantId:{}, error:{}", doctorDetailClientParam.getDoctorPin(), doctorDetailClientParam.getTenantId(), e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-DoctorBaseSearchGWExportService.queryDoctorInfoByDocId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryDoctorInfoByPinList(List<String> doctorPins, String tenantId) {
        logger.info("DoctorSearchRpcImpl->queryDoctorInfoByPinList, doctorPins:{},tenantId:{}", doctorPins,tenantId);
        try {
            DoctorBatchClientParam param=new DoctorBatchClientParam();
            param.setTenantId(tenantId);
            param.setDoctorPinSet(doctorPins.stream().collect(Collectors.toSet()));
            JsfResult<List<DoctorInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorInfoByPinList(param, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl->queryDoctorInfoByPinList, result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl->queryDoctorInfoByDocId, doctorId:{}, tenantId:{}, error:{}", doctorPins, tenantId, e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 根据skuId查询医生信息
     * @param doctorDetailClientParam 查询参数
     * @return 医生详情
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-DoctorBaseSearchGWExportService.queryDoctorInfoBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorInfoDetailClientDTO queryDoctorInfoBySkuId(DoctorServiceQueryClientParam doctorDetailClientParam) {
        logger.info("DoctorSearchRpcImpl->queryDoctorInfoBySkuId, doctorDetailClientParam:{}", JsonUtil.toJSONString(doctorDetailClientParam));
        try {
            JsfResult<DoctorInfoDetailClientDTO> result = doctorInfoSearchExportClient.queryDoctorInfoBySkuId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl->queryDoctorInfoBySkuId, result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!= null) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl->queryDoctorInfoBySkuId, skuId:{}, tenantId:{}, error:{}", doctorDetailClientParam.getSkuId(), doctorDetailClientParam.getTenantId(), e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-doctorInfoSearchExportClient.queryDoctorBaseInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorBaseInfoClientDTO queryDoctorBaseInfo(DoctorDetailClientParam clientParam) {
        logger.info("DoctorSearchRpcImpl#queryDoctorBaseInfo -> clientParam:{}", JsonUtil.toJSONString(clientParam));
        if ((StringUtil.isBlank(clientParam.getDoctorPin()) && Objects.isNull(clientParam.getDoctorId())) || StringUtil.isBlank(clientParam.getTenantId())) {
            logger.info("DoctorSearchRpcImpl#queryDoctorBaseInfo -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String redisKey = String.format(RedisConstant.DOCTOR_BASE_INFO_CACHE_PREFIX, clientParam.getDoctorPin(), clientParam.getDoctorId(),clientParam.getTenantId());
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_DOCTOR_BASE_INFO_CACHE_SWITCH, false)) {
            String cacheValue = jimRedisService.get(redisKey);
            logger.info("DoctorSearchRpcImpl#queryDoctorBaseInfo -> redisKey:{}, cacheValue:{}", redisKey, cacheValue);
            if (StringUtils.isNotBlank(cacheValue)) {
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = JsonUtil.parseObject(cacheValue, DoctorBaseInfoClientDTO.class);
                if (doctorBaseInfoClientDTO != null) {
                    return doctorBaseInfoClientDTO;
                }
            }
        }
        try {
            JsfResult<DoctorBaseInfoClientDTO> result = doctorInfoSearchExportClient.queryDoctorBaseInfo(clientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl#queryDoctorBaseInfo -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                // TODO 2022-3-21 当前此接口仅用作查询医生身份（兼职/全职），该信息变化较少，故缓存设置1小时，若今后有人需要复用此接口，建议重新评估缓存时长！！！
                jimRedisService.setEx(redisKey, JsonUtil.toJSONString(result.getData()), 60, TimeUnit.MINUTES);
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorBaseInfo -> has error doctorPin:{}, tenantId:{}", clientParam.getDoctorPin(), clientParam.getTenantId(), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 查询医生服务信息
     *
     * @param clientParam   医生条件
     * @return 医生服务列表
     */
    @Override
    public List<DoctorOpenServiceClientDTO> queryDoctorServiceByDocId(DoctorServiceQueryClientParam clientParam) {
        logger.info("DoctorSearchRpcImpl queryDoctorServiceByDocId -> clientParam:{}", JsonUtil.toJSONString(clientParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_SERVICE_RPC);
        try {
            JsfResult<List<DoctorOpenServiceClientDTO>> result =
                    doctorInfoSearchExportClient.queryDoctorServiceByDocId(clientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl queryDoctorServiceByDocId -> result:{}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl queryDoctorServiceByDocId | rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }
        return null;
    }

    @Override
    public List<DoctorInfoClientDTO> queryDoctorInfoByPinListEs(Set<String> doctorPins, String tenantId) {
        try {
            DoctorListClientParam doctorListClientParam=new DoctorListClientParam();
            doctorListClientParam.setDoctorPinSet(doctorPins);
            doctorListClientParam.setBaseTestDoctor(-1);
            doctorListClientParam.setStatus(-1);
            doctorListClientParam.setPageSize(100);
            doctorListClientParam.setPageIndex(1);
            doctorListClientParam.setTenantId(tenantId);
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByPinListEs -> param:{}", JsonUtil.toJSONString(doctorListClientParam));
            JsfResult<Pagination<DoctorInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorInfoList(doctorListClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByPinListEs -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData().getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorBaseInfo -> has error ",  e);
            return null;
        }
        return null;
    }

    @Override
    public List<DoctorInfoClientDTO> queryDoctorInfoByDoctorIdListEs(DoctorListClientParam doctorListClientParam) {
        try {
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByDoctorIdListEs -> param:{}", JsonUtil.toJSONString(doctorListClientParam));
            JsfResult<Pagination<DoctorInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorInfoList(doctorListClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByDoctorIdListEs -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData().getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorInfoByDoctorIdListEs -> has error ",  e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jdh.nethp.doctor.doctorInfoSearchExportClient.queryDoctorInfoByEsParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryDoctorInfoByEsParam(DoctorListClientParam doctorListClientParam) {
        try {
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByEsParam -> param:{}", JsonUtil.toJSONString(doctorListClientParam));
            JsfResult<Pagination<DoctorInfoClientDTO>> result = doctorInfoSearchExportClient.queryDoctorInfoList(doctorListClientParam, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl#queryDoctorInfoByEsParam -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData().getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorInfoByEsParam -> has error ",  e);
            return null;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jdh.nethp.doctor.doctorInfoSearchExportClient.queryDoctorServiceBySkuId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorServiceInfoClientDTO queryDoctorServiceBySkuId(DoctorServiceQueryClientParam clientParam) {
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl-->queryDoctorServiceBySkuId clientParam={}", JsonUtil.toJSONString(clientParam));
        JsfResult<DoctorServiceInfoClientDTO> result = doctorInfoSearchExportClient.queryDoctorServiceBySkuId(clientParam, new NhpClientInfo());
        logger.info("DoctorInfoSearchExportClientServiceRpcImpl-->queryDoctorServiceBySkuId result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    /**
     * 人医列表搜索
     *
     * @param sceneCode
     * @param paramMap
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl.humanDoctorSearch", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SearchResultDto humanDoctorSearch(String sceneCode, Map<String, Object> paramMap) {
        logger.info("DoctorSearchRpcImpl -> humanDoctorSearch, sceneCode={},垂搜接口入参={}", sceneCode, JSON.toJSONString(paramMap));
        try {
            Result<SearchResultDto> result = doctorsSearchExport.humanDoctorSearch(sceneCode, paramMap);
            logger.info("DoctorSearchRpcImpl -> humanDoctorSearch, 垂搜接口返回={}", JSON.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
                // 临时处理：医生如果没有接诊过，算法侧返回的时长为999999；实际数据为null
                this.resetAverageResponseTime(result.getData());
                return result.getData();
            }
        } catch (Throwable t) {
            logger.error("DoctorSearchRpcImpl queryDoctorServiceByDocId | rpc cal error", t);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DOCTORS_SEARCH_HUMAN_DOCTOR_SEARCH_ERROR, String.format("医生列表垂搜RPC接口异常，error=%s", JsonUtil.toJSONString(t)));
        }
        return null;
    }

    /**
     * 重新设置averageResponseTime
     * 医生如果没有接诊过，算法侧返回的时长为999999；实际数据为null
     * @param searchResultDto
     */
    private void resetAverageResponseTime(SearchResultDto searchResultDto) {
        if (searchResultDto != null && searchResultDto.getData() != null) {
            Pagination<Map<String, Object>> data = searchResultDto.getData();
            if (CollectionUtil.isNotEmpty(data.getData())) {
                // 是否进行过重新设置
                boolean reset = false;
                for (Map<String, Object> datum : data.getData()) {
                    Object averageResponseTimeObj = datum.get("averageResponseTime");
                    if (averageResponseTimeObj != null && new BigDecimal("999999").compareTo(new BigDecimal(averageResponseTimeObj.toString())) == 0) {
                        datum.put("averageResponseTime", null);
                        reset = true;
                    }
                }
                if (reset) {
                    logger.info("DoctorSearchRpcImpl -> resetAverageResponseTime, 新的结果={}", JSON.toJSONString(searchResultDto));
                }
            }
        }
    }

    @Override
    @JProfiler(jKey = "fc.DoctorSearchRpcImpl.queryDoctorQrCode", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorQrCodeClientDTO queryDoctorQrCode(DoctorQrCodeClientParam doctorQrCodeClientParam) {
        logger.info("DoctorSearchRpcImpl#queryDoctorQrCode -> doctorQrCodeClientParam={}", JsonUtil.toJSONString(doctorQrCodeClientParam));
        try {
            JsfResult<DoctorQrCodeClientDTO> result = doctorInfoSearchExportClient.queryDoctorQrCode(doctorQrCodeClientParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("DoctorSearchRpcImpl#queryDoctorQrCode -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorQrCode -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "DoctorSearchRpcImpl.queryDoctorInfoByIdsForEs", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryDoctorInfoByIdsForEs(List<Long> doctorIds, Integer status, Integer baseTestDoctor, String tenantId) {
        logger.info("DoctorSearchRpcImpl#queryDoctorInfoByIdsForEs -> doctorIds={}", JsonUtil.toJSONString(doctorIds));
        logger.info("DoctorSearchRpcImpl#queryDoctorInfoByIdsForEs -> status={}, baseTestDoctor={}, tenantId={}", status, baseTestDoctor, tenantId);
        try {
            // 依赖接口最大支持每次查询200条
            int queryCount = 200;
            if (doctorIds.size() <= queryCount) {
                DoctorListClientParam param = new DoctorListClientParam();
                param.setDoctorIdSet(Sets.newHashSet(doctorIds));
                param.setTenantId(tenantId);
                param.setBaseTestDoctor(baseTestDoctor);
                param.setPageIndex(1);
                param.setPageSize(queryCount);
                param.setStatus(status);
                return this.queryDoctorInfoByDoctorIdListEs(param);
            }
            List<DoctorInfoClientDTO> result = Lists.newArrayListWithCapacity(doctorIds.size());
            List<List<Long>> partitions = Lists.partition(doctorIds, queryCount);
            for(List<Long> partition : partitions){
                DoctorListClientParam param = new DoctorListClientParam();
                param.setDoctorIdSet(Sets.newHashSet(partition));
                //不限制测试医生
                param.setBaseTestDoctor(baseTestDoctor);
                param.setTenantId(tenantId);
                param.setPageIndex(1);
                param.setPageSize(queryCount);
                param.setStatus(status);
                List<DoctorInfoClientDTO> doctorInfoClients = this.queryDoctorInfoByDoctorIdListEs(param);
                if(CollectionUtils.isNotEmpty(doctorInfoClients)){
                    result.addAll(doctorInfoClients);
                }
            }
            return result;
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorInfoByIdsForEs -> has error ",  e);
        }
        return null;
    }

    /**
     * 心理咨询师特有信息
     * @param queryClientParam
     * @return
     */
    @Override
    @JProfiler(jKey = "DoctorSearchRpcImpl.querConsultantResourceAggrDTO", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NethpDoctorResourceAggrDTO querConsultantResourceAggrDTO(NethpDoctorResourceQueryClientParam queryClientParam) {
        logger.info("DoctorSearchRpcImpl#querConsultantResourceAggrDTO -> param={}", JsonUtil.toJSONString(queryClientParam));
        try {
            JsfResult<NethpDoctorResourceAggrDTO> resourceAggrDTOJsfResult = nethpDoctorResourceQueryExportClient.queryNethpDoctorResourceAggrDTO(queryClientParam);
            logger.info("DoctorSearchRpcImpl#querConsultantResourceAggrDTO ->rpc-end, result={}", JsonUtil.toJSONString(resourceAggrDTOJsfResult));
            if (resourceAggrDTOJsfResult.isSuccess() && Objects.nonNull(resourceAggrDTOJsfResult.getData())){
                NethpDoctorResourceAggrDTO data = resourceAggrDTOJsfResult.getData();
                return data;
            }
            return null;
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl#querConsultantResourceAggrDTO -> has error ",  e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("查询咨询师特有数据异常,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;

    }

    /**
     * 从缓存中查询医生列表。如果查询成功且有数据，则返回医生列表；否则记录异常信息并返回空值。
     * @param param
     * @return
     */
    @Override
    public List<NethpDoctorCombinedDTO> queryDoctorListFromCache(DoctorBatchClientParam param) {
        logger.info("DoctorSearchRpcImpl#queryDoctorListFromCache -> param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<NethpDoctorCombinedDTO>> listJsfResult = doctorInfoSearchExportClient.queryDoctorListFromCache(param, RxClientUtil.getNhpClientInfo());
            logger.info("DoctorSearchRpcImpl#queryDoctorListFromCache ->rpc-end, result={}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult.isSuccess() && listJsfResult.getData() != null){
                return listJsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorListFromCache -> has error ",  e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("批量查询医生基本信息有数据异常,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "DoctorSearchRpcImpl.queryDoctorResource", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpDoctorResourceClientDTO> queryDoctorResource(NethpDoctorResourceQueryClientParam param) {
        logger.info("DoctorSearchRpcImpl#queryDoctorResource -> param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<NethpDoctorResourceClientDTO>> resourceAggrDTOJsfResult = nethpDoctorResourceQueryExportClient.queryDoctorResource(param);
            logger.info("DoctorSearchRpcImpl#queryDoctorResource ->rpc-end, result={}", JsonUtil.toJSONString(resourceAggrDTOJsfResult));
            if (resourceAggrDTOJsfResult.isSuccess() && Objects.nonNull(resourceAggrDTOJsfResult.getData())){
                List<NethpDoctorResourceClientDTO> data = resourceAggrDTOJsfResult.getData();
                return data;
            }
            return null;
        } catch (Exception e) {
            logger.error("DoctorSearchRpcImpl#queryDoctorResource -> has error ",  e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("查询医生资源数据列表,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }
}