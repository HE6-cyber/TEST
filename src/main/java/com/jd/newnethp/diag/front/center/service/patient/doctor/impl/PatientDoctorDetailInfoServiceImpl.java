package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.BusinessConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.ioc.ServiceLocator;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientDoctorPersonalDetailNewDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.MyServiceInitData;
import com.jd.newnethp.diag.front.center.service.patient.doctor.PatientDoctorDetailInfoService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.doctor.po.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.patient.doctor.po.PersonalDoctorDiagInfo;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author : dpy
 * @version V1.0
 * @date Date : 2022年09月28日 下午5:18
 */
@Service
public class PatientDoctorDetailInfoServiceImpl implements PatientDoctorDetailInfoService {
    /**
     * 日志
     */
    private static  final Logger logger = LoggerFactory.getLogger(PatientDoctorDetailInfoServiceImpl.class);

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;
    /**
     * 订单中台接口
     */
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private ExecutorService myServiceThreadPoolTaskExecutor;

//    @Autowired
//    private Map<String, MyServiceInitData> myServiceInitDataMap;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 获取全部私人医生列表
     *
     * @param pageNum
     * @param pageSize
     * @param userPin
     * @return
     */
    @Override
    public List<PatientDoctorPersonalDetailNewDTO> getPersonalDoctorDetailList(Integer pageNum, Integer pageSize, String userPin) {
        List<PersonalDoctorDiagInfo> personalDoctorDiagInfos = getPersonalDoctorByDiagIdAndPatPin(userPin);
        if (CollectionUtil.isEmpty(personalDoctorDiagInfos)) {
            logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList 无私人医生服务, pageNum={}, pageSize={}, userPin={}", pageNum, pageSize, userPin);
            return null;
        }
        int personalDoctorSize = personalDoctorDiagInfos.size();

        //每页的容量
        pageSize = pageSize == null ? BusinessConstants.PATIENT_DOCTOR_DETAIL_SEARCH_LIMIT : pageSize;
        //计算开始位置(第一页从1开始)
        int startNum = (pageNum - 1) * pageSize;
        //计算结束为止
        int endNum = ((pageNum) * pageSize) - 1;

        //重设 pageNum - 组合医患关系 数据使用;
        pageNum = pageNum - (personalDoctorSize / pageSize);
        if (startNum > personalDoctorSize) {
            return null;
        }



        //排序-支付时间倒叙排序
        Collections.sort(personalDoctorDiagInfos);


        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList, pageNum={}, pageSize={}, userPin={}, startNum={}, endNum={}", pageNum, pageSize, userPin, startNum, endNum);
        personalDoctorDiagInfos = personalDoctorDiagInfos.subList(startNum, endNum > personalDoctorSize ? personalDoctorSize : endNum);

        //定义结果集合
        List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS = new ArrayList<>(personalDoctorDiagInfos.size());
        List<String> doctorPinsForMain = new ArrayList<>(personalDoctorDiagInfos.size());
        for (PersonalDoctorDiagInfo personalDoctorDiagInfo : personalDoctorDiagInfos) {
            //有效的私人医生服务
            PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO = new PatientDoctorPersonalDetailNewDTO();
            patientDoctorPersonalDetailDTO.setDoctorPin(personalDoctorDiagInfo.getDoctorPin());
            patientDoctorPersonalDetailDTO.setDoctorId(personalDoctorDiagInfo.getDoctorId());
            if(personalDoctorDiagInfo.getPatientId() != null){
                patientDoctorPersonalDetailDTO.setPatientId(personalDoctorDiagInfo.getPatientId().toString());
            }
            if(personalDoctorDiagInfo.getPatientName() != null){
                patientDoctorPersonalDetailDTO.setPatientName(personalDoctorDiagInfo.getPatientName());
            }
            patientDoctorPersonalDetailDTO.setDiagId(personalDoctorDiagInfo.getDiagId());
            patientDoctorPersonalDetailDTO.setExpireTime(personalDoctorDiagInfo.getExpiredAt());
            patientDoctorPersonalDetailDTO.setStatus(personalDoctorDiagInfo.getStatus());
            patientDoctorPersonalDetailDTO.setCancelStatus(personalDoctorDiagInfo.getCancelStatus());
            patientDoctorPersonalDetailDTO.setPayTime(personalDoctorDiagInfo.getPayTime());
            patientDoctorPersonalDetailDTOS.add(patientDoctorPersonalDetailDTO);

            //保存doctorPin，批量查询医生信息
            doctorPinsForMain.add(personalDoctorDiagInfo.getDoctorPin());
            //封装医生信息
        }
        //添加接诊时间
        this.addDiagnoseStartTimeToPersonalDetailDTO(patientDoctorPersonalDetailDTOS);
        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList, pageNum={}, pageSize={}, userPin={}, doctorPinsForMain={}", pageNum, pageSize, userPin, JsonUtil.toJSONString(doctorPinsForMain));
        try {
            //私人医生数据
            this.buildDoctorInfo(doctorPinsForMain, patientDoctorPersonalDetailDTOS);
        } catch (Exception e) {
            logger.error("PatientDoctorDetailInfoServiceImpl -> buildDoctorInfo is error", e);
        }

        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList, pageNum={}, pageSize={}, userPin={}, personalDoctorSize={}", pageNum, pageSize, userPin, personalDoctorSize);
        return patientDoctorPersonalDetailDTOS;
    }

    @Override
    public MyDoctorServiceListNewDTO getMyService(Integer pageNum, Integer pageSize, String userPin) {
        // 1、获取需要加载的数据源配置
        List<String> listConfig = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.MYSERVICE_DATASOURCE_CONFIG, String.class);
        if (CollectionUtil.isEmpty(listConfig)){
            return null;
        }
        MyDoctorServiceListNewDTO dto = new MyDoctorServiceListNewDTO();
        MyServiceParam param = new MyServiceParam();
        param.setUserPin(userPin);
        param.setPageNum(pageNum);
        param.setPageSize(pageSize);
        param.setCountMap(Maps.newHashMap());
        param.setTenantType(TenantTypeRelationEnum.JD_JD.getCode());

        // 2、各数据源计算 count
        dataSourceCount(param,listConfig);
        // 3、各数据源获取数据
        dataSourceInit(param,listConfig,dto);
        return dto;
    }

    private void dataSourceInit(MyServiceParam param, List<String> listConfig, MyDoctorServiceListNewDTO dto) {
        List<CompletableFuture<Void>> beenlist = new ArrayList<>();
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String tracelogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        listConfig.forEach(beanName->{
            try {
                MyServiceInitData myServiceInitData = ServiceLocator.current().getInstance(beanName, MyServiceInitData.class);
//                MyServiceInitData myServiceInitData = myServiceInitDataMap.get(beanName);
                if(Objects.nonNull(myServiceInitData)) {
                    CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                        try{
                            setTraceId(logId,tracelogId);
                            myServiceInitData.initData(param,listConfig,dto);
                        }catch (BusinessException e) {
                            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceInit.initData businessError 执行异常,errorBean:{}",beanName,e);
                            throw e;
                        } catch (Throwable e){
                            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceInit.initData error 执行异常,errorBean:{}",beanName,e);
                            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                        }finally {
                            MDC.put(SystemConstant.RX_LOGID, null);
                            MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
                        }
                        return null;
                    }, PfinderContext.executorServiceWrapper(myServiceThreadPoolTaskExecutor));
                    beenlist.add(completableFuture);
                }
            } catch (Exception e) {
                logger.info("PatientDoctorDetailInfoServiceImpl -> dataSourceInit -> batch getBean error", e);
            }
        });
        CompletableFuture<Void> f = CompletableFuture.allOf(beenlist.toArray(new CompletableFuture[]{}));
        try{
            f.get(500, TimeUnit.MILLISECONDS);
        }catch (BusinessException e) {
            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceInit businessError 执行异常",e);
        } catch (Throwable e){
            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceInit error 执行异常",e);
        }
    }

    private void dataSourceCount(MyServiceParam param, List<String> listConfig) {
        List<CompletableFuture<Void>> beenlist = new ArrayList<>();
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String tracelogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        listConfig.forEach(beanName->{
            try {
                MyServiceInitData myServiceInitData = ServiceLocator.current().getInstance(beanName, MyServiceInitData.class);
//                MyServiceInitData myServiceInitData = myServiceInitDataMap.get(beanName);
                if(Objects.nonNull(myServiceInitData)) {
                    CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                        try{
                            setTraceId(logId,tracelogId);
                            myServiceInitData.count(param);
                        }catch (BusinessException e) {
                            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceCount.count businessError 执行异常,errorBean:{}",beanName,e);
                            throw e;
                        } catch (Throwable e){
                            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceCount.count error 执行异常,errorBean:{}",beanName,e);
                            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
                        }finally {
                            MDC.put(SystemConstant.RX_LOGID, null);
                            MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
                        }
                        return null;
                    }, PfinderContext.executorServiceWrapper(myServiceThreadPoolTaskExecutor));
                    beenlist.add(completableFuture);
                }
            } catch (Exception e) {
                logger.info("PatientDoctorDetailInfoServiceImpl -> dataSourceCount -> batch getBean error", e);
            }
        });
        CompletableFuture<Void> f = CompletableFuture.allOf(beenlist.toArray(new CompletableFuture[]{}));
        try{
            f.get(500, TimeUnit.MILLISECONDS);
        }catch (BusinessException e) {
            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceCount businessError 执行异常",e);
        } catch (Throwable e){
            logger.error("PatientDoctorDetailInfoServiceImpl--> dataSourceCount error 执行异常",e);
        }
    }

    /**
     * 设置logId
     * @param
     * @param logId
     * @param tracelogId
     */
    private void setTraceId(String logId, String tracelogId) {
        if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
            MDC.put(SystemConstant.RX_LOGID, logId);
        }
        if(StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))){
            MDC.put(SystemConstant.NHP_TRACE_LOGID, tracelogId);
        }

    }

    /**
     * 获取私人医生服务
     *
     * @param userPin
     * @return
     */
    private List<PersonalDoctorDiagInfo> getPersonalDoctorByDiagIdAndPatPin(String userPin) {
        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorByDiagIdAndPatPin start, userPin={}", userPin);
        Map<String, String> personalDoctorDiagInfoMap = jimRedisService.hGetAll(RedisConstant.PATIENT_PERSONAL_SERVICE_KEY + userPin);
        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorByDiagIdAndPatPin get cache end, userPin={}, result={}", userPin, JsonUtil.toJSONString(personalDoctorDiagInfoMap));
        if (personalDoctorDiagInfoMap == null || personalDoctorDiagInfoMap.size() == 0) {
            return null;
        }
        List<PersonalDoctorDiagInfo> pdlist = new ArrayList<>(personalDoctorDiagInfoMap.size());
        for (Map.Entry<String, String> stringStringEntry : personalDoctorDiagInfoMap.entrySet()) {
            pdlist.add(JsonUtil.parseObject(stringStringEntry.getValue(), PersonalDoctorDiagInfo.class));
        }
        return pdlist;
    }
    /**
     * 向私人医生DTO中插入接诊时间
     * @param patientDoctorPersonalDetailDTOS
     */
    private void addDiagnoseStartTimeToPersonalDetailDTO(List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS){
        ArrayList<Long> diagIdList = new ArrayList<>();
        for (PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO : patientDoctorPersonalDetailDTOS){
            diagIdList.add(patientDoctorPersonalDetailDTO.getDiagId());
        }
        int batchSize = 20;//20为订单中心批量查询的大小
        int size = diagIdList.size();
        int batchNum = size % batchSize == 0 ? size/batchSize : size/batchSize+1;
        ArrayList<NethpDiagInfo> diagInfos = new ArrayList<>(size);
        //用于存放<diagId,接诊时间>
        HashMap<Long, Long> diagIdMap = new HashMap<>();
        for (int i = 0; i < batchNum; i++) {
            int fromIndex = i*batchSize;
            int toIndex = Math.min(fromIndex+batchSize, size);
            List<Long> batchList = diagIdList.subList(i * batchSize, toIndex);
            List<NethpDiagInfo> batchDiagInfos = queryDiagInfoList(batchList);
            diagInfos.addAll(batchDiagInfos);
        }
        for(NethpDiagInfo nethpDiagInfo : diagInfos){
            if(Objects.nonNull(nethpDiagInfo) && Objects.nonNull(nethpDiagInfo.getDiagnoseStartTime()))
                diagIdMap.put(nethpDiagInfo.getPlatformDiagId(),nethpDiagInfo.getDiagnoseStartTime().getTime());
        }
        for(PatientDoctorPersonalDetailNewDTO personalDetailDTO : patientDoctorPersonalDetailDTOS){
            personalDetailDTO.setDiagnoseStartTime(diagIdMap.get(personalDetailDTO.getDiagId()));
        }
    }

    /**
     *  问诊单列表
     * @param diagIds
     * @return
     */
    private  List<NethpDiagInfo> queryDiagInfoList(List<Long> diagIds){
        List<NethpDiagInfo> result = Lists.newArrayList();
        try {
            //入参判断
            if (CollectionUtil.isEmpty(diagIds)) {
                return result;
            }

            logger.info("PatientDoctorDetailInfoServiceImpl-->queryDiagInfoListByDiagIds import diagIds={}", diagIds);
            List<Map<String, Object>> diagInfoMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            logger.info("PatientDoctorDetailInfoServiceImpl-->queryDiagInfoListByDiagIds after|jsfResult={} ", JsonUtil.toJSONStringWithDateFormat(diagInfoMap));
            //数据解析映射
            if (CollectionUtils.isEmpty(diagInfoMap)) {
                return result;
            }

            for (Map<String, Object> datum : diagInfoMap) {
                NethpDiagInfo nethpDiagInfo = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(datum), NethpDiagInfo.class);
                result.add(nethpDiagInfo);
            }

            logger.info("PatientDoctorDetailInfoServiceImpl-->queryDiagInfoListByDiagIds return|nethpDiagInfo={} ", JsonUtil.toJSONString(result));
            return result;
        } catch (Throwable e) {
            logger.error("PatientDoctorDetailInfoServiceImpl-->queryDiagInfoListByDiagIds error ", e);
            throw new RuntimeException(e);
        }

    }

    /**
     * /私人医生数据
     * @param doctorPinsForMain
     * @param patientDoctorPersonalDetailDTOS
     */
    private void buildDoctorInfo(List<String> doctorPinsForMain, List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS) {
        if (CollectionUtil.isEmpty(doctorPinsForMain)) {
            return;
        }
        //批量查询医生数据,如果查询医生数据为空则直抛出异常
        List<DoctorBaseDTO> doctorBaseDTOList = doctorSearchRpc.queryBaseInfoByPins(doctorPinsForMain);
        logger.info("PatientDoctorDetailInfoServiceImpl->loadDoctorInfoOnline,共查询到医生{}名", doctorBaseDTOList.size());
        //构造医生基本信息,key是医生PIN,value是主数据返回的医生基本数据
        Map<String, DoctorBaseDTO> doctorBaseInfoDTOMap = new HashMap<>();
        //开始遍历主数据返回的医生集合
        for (DoctorBaseDTO doctorBaseDTO : doctorBaseDTOList) {
            doctorBaseInfoDTOMap.put(doctorBaseDTO.getPin().toLowerCase(), doctorBaseDTO);
        }
        //开始遍历医患基本关系(以分页查询出来的医患基本关系为标准,进行匹配!)
        for (PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO : patientDoctorPersonalDetailDTOS) {
            DoctorBaseDTO doctorBaseDTO = doctorBaseInfoDTOMap.get(patientDoctorPersonalDetailDTO.getDoctorPin().toLowerCase());
            if (doctorBaseDTO == null) {
                logger.error("PatientDoctorDetailInfoServiceImpl->loadDoctorInfo,未查询出医生信息:{}", patientDoctorPersonalDetailDTO.getDoctorPin());
                continue;
            }
            //医生信息
            patientDoctorPersonalDetailDTO.setHospital(doctorBaseDTO.getHospitalName());
            patientDoctorPersonalDetailDTO.setDoctorTitle(doctorBaseDTO.getDocTitleName());
            patientDoctorPersonalDetailDTO.setDoctorPortrait(doctorBaseDTO.getDocHeadPic());
            patientDoctorPersonalDetailDTO.setDoctorName(doctorBaseDTO.getDocName());
            patientDoctorPersonalDetailDTO.setDepartment(doctorBaseDTO.getDepartName());
        }
    }
}