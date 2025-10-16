package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.DoctorPatientInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.diag.client.mq.dto.PdDiagNumberInfo;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdDiagRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.PdDiagRelationEsParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户首单信息服务
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/20 6:26 下午
 */
@Slf4j
@Service("scanDoctor")
public class ScanDoctorServiceImpl implements FloorElementService {

    /**
     * 空分页集
     */
    private static final Pagination<DoctorListItemDTO> EMPTY_PAGINATION = new Pagination<>();

    /**
     * 主数据医生查询RPC
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * ducc工具
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 应用上下文组件
     */
    @Autowired
    private ApplicationContextHelper applicationContextHelper;

    @Autowired
    private DoctorPatientInfoExportRpc doctorPatientInfoExportRpc;

    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    /**
     * 问诊单服务
     */
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;

    /**
     * 医生在线状态服务
     */
    @Autowired
    private DoctorActiveService doctorActiveService;
    /**
     * 用户隐私配置RPC
     */
    @Autowired
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Autowired
    private DoctorListService doctorListService;

    @Override
    public Object getElement(Map map) {
        log.info("ScanDoctorServiceImpl-->getElement begin!!!");
        Object userPin = map.get("pin");
        if (Objects.isNull(userPin)) {
            log.warn("ScanDoctorServiceImpl-->getElement userPin is null!!!");
            return EMPTY_PAGINATION;
        }
        Object pageIndex = map.get("pageIndex");
        Object pageSize = map.get("pageSize");
        // 根据userPin查询扫码医生信息
        PdDiagRelationEsParam param = buildParam(userPin, pageIndex, pageSize);
        param.setTenantType("JD8888");
        List<Integer> diagTypes = new ArrayList<>();
        diagTypes.add(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        diagTypes.add(1000000001);
        param.setDiagTypes(diagTypes);
        Pagination<PdDiagRelationDTO> pdDiagRelationDTOPagination = doctorPatientInfoExportRpc.queryPdDiagRelationDtoList(param);
        if (Objects.isNull(pdDiagRelationDTOPagination) || CollectionUtil.isEmpty(pdDiagRelationDTOPagination.getData())) {
            log.warn("ScanDoctorServiceImpl-->getElement 获取扫码医生信息为空!!!");
            return EMPTY_PAGINATION;
        }
        // 获取对应的医生pin集合,做去重
        Set<String> doctorPinSet = pdDiagRelationDTOPagination.getData().stream().map(PdDiagRelationDTO::getDoctorPin).collect(Collectors.toSet());
        Map<String,PdDiagRelationDTO> doctorPinMap = pdDiagRelationDTOPagination.getData().stream().collect(Collectors.toMap(PdDiagRelationDTO::getDoctorPin, Function.identity(),(i1,i2)->{return i1;}));
        log.info("ScanDoctorServiceImpl->getElement -> doctorPinMap={}",  JsonUtil.toJSONString(doctorPinMap));
        // 报道患者数量
        List<String> doctorPins = new ArrayList<>(doctorPinSet);
        List<PdDiagNumberInfo> pdDiagNumberInfos = doctorPatientInfoExportRpc.queryPdDiagRelationInfoToGroup(doctorPins);
        Map<String,PdDiagNumberInfo> parentNumMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(pdDiagNumberInfos)) {
            parentNumMap = pdDiagNumberInfos.stream().collect(Collectors.toMap(PdDiagNumberInfo::getDoctorPin, Function.identity(),(i1,i2)-> i1));
        }
        // 根据userPin查询报道医生，获取diagId（订单id）
        List<FirstOrderRightsDTO> firstOrderRights = firstOrderRightsRpc.getFirstOrderRights(String.valueOf(userPin), null);
        log.info("ScanDoctorServiceImpl->getElement -> firstOrderRights={}",  JsonUtil.toJSONString(firstOrderRights));
        Map<String, RightsPackageDTO> rightsPackageMap = new HashMap<>();
        // 根据userPin和diagId查询订单 获取sid和tenantType 查询追问包信息
        rightsPackageMap = getRightsPackageDTOMap(firstOrderRights, rightsPackageMap);
        log.info("ScanDoctorServiceImpl->getElement -> rightsPackageMap={}",  JsonUtil.toJSONString(rightsPackageMap));
        // 主数据查询医生信息
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByPinListEs(doctorPinSet, "JD8888");
        log.info("ScanDoctorServiceImpl->getElement -> doctorInfoClientDTOS={}",  JsonUtil.toJSONString(doctorInfoClientDTOS));
        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            log.warn("ScanDoctorServiceImpl-->getElement doctorInfoClientDTOS is empty!!!");
            return EMPTY_PAGINATION;
        }
        //一个doctorPin可能会有多个doctorId数据，取最近的一条数据 Map<String,DoctorInfoClientDTO> doctorPinInfoMap=
        Map<String,DoctorInfoClientDTO> doctorPinMapFilter = doctorInfoClientDTOS.stream().filter(Objects::nonNull).collect(Collectors.groupingBy(DoctorInfoClientDTO::getPin,Collectors.collectingAndThen(Collectors.reducing((c1, c2) -> (c2.getCreateTime().compareTo(c1.getCreateTime()) < 0) ? c1 : c2), Optional::get)));
        log.info("ScanDoctorServiceImpl->getElement -> doctorPinMapFilter={}",  JsonUtil.toJSONString(doctorPinMapFilter));
        doctorInfoClientDTOS = new ArrayList<>(doctorPinMapFilter.values());
        log.info("FirstOrderRightServiceImpl-->getElement doctorInfoClientDTOS size:{}", doctorInfoClientDTOS.size());
        // 获取医生ids -> 查询医生在线状态
        List<Long> docotrIds = doctorInfoClientDTOS.stream().map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        log.info("ScanDoctorServiceImpl-->getElement docotrIds : {}", JsonUtil.toJSONString(docotrIds));
        Map<Long, Boolean> longBooleanMap = doctorActiveService.queryDoctorIsOnline(docotrIds,null);
        log.info("ScanDoctorServiceImpl-->getElement longBooleanMap : {}", JsonUtil.toJSONString(longBooleanMap));
        // 获取用户隐私状态
        Boolean userPrivacy = userPrivacyExportRpc.getUserPrivacy(String.valueOf(userPin));
        log.info("ScanDoctorServiceImpl-->getElement userPrivacy : {}", userPrivacy);
        // 组装数据
        List<DoctorListItemDTO> doctorListItemDTOS = getDoctorListItemDTOS(doctorPinMap, parentNumMap, doctorInfoClientDTOS, rightsPackageMap, userPrivacy);
        log.info("ScanDoctorServiceImpl-->getElement doctorListItemDTOS : {}", JsonUtil.toJSONString(doctorListItemDTOS));
        DoctorListSearchSupportDTO doctorListSearchSupport = buildDoctorSupport(String.valueOf(userPin));
        doctorListSearchSupport.setChannel(11);
        log.info("ScanDoctorServiceImpl-->getElement doctorListSearchSupport : {}", JsonUtil.toJSONString(doctorListSearchSupport));
        doctorListService.multithreadExecuteComponent(doctorListSearchSupport.getDoctorModuleList(), doctorInfoClientDTOS, doctorListSearchSupport, doctorListItemDTOS);

        doctorListItemDTOS.forEach(dto -> {
            // 在线状态
            if (Objects.nonNull(longBooleanMap) && longBooleanMap.containsKey(dto.getDoctorId())) {
                if (longBooleanMap.get(dto.getDoctorId())) {
                    dto.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_ON_LINE);
                } else {
                    dto.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_OFF_LINE);
                }
            } else {
                dto.getDoctorInfo().setOnline(ScanDoctorConstants.DOCTOR_OFF_LINE);
            }
        });
        // 构建医生分页结果
        Pagination<DoctorListItemDTO> doctorPagination = new Pagination<>();
        BeanUtil.copyProperties(pdDiagRelationDTOPagination, doctorPagination);
        doctorPagination.setData(doctorListItemDTOS);
        log.info("ScanDoctorServiceImpl-->getElement end!!!");
        return doctorPagination;
    }

    /**
     * 根据userPin和diagId查询订单 获取sid和tenantType 查询追问包信息
     * @param firstOrderRights
     * @param rightsPackageMap
     * @return
     */
    private Map<String, RightsPackageDTO> getRightsPackageDTOMap(List<FirstOrderRightsDTO> firstOrderRights, Map<String, RightsPackageDTO> rightsPackageMap) {
        if (CollectionUtil.isNotEmpty(firstOrderRights)) {
            List<Long> diagIds = firstOrderRights.stream().map(FirstOrderRightsDTO::getDiagId).collect(Collectors.toList());
            List<Map<String, Object>> diagInfoListMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            log.info("ScanDoctorServiceImpl -> getRightsPackageDTOMap -> diagInfoListMap={}",  JsonUtil.toJSONString(diagInfoListMap));
            List<String> sids = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(diagInfoListMap)) {
                for (Map<String, Object> diagInfoMap : diagInfoListMap) {
                    Object object = diagInfoMap.get("innerBusinessData");
                    JSONObject jsonObject = JsonUtil.parseObject(String.valueOf(object));
                    String sid;
                    if (Objects.nonNull(jsonObject.get("sid"))) {
                        sid = String.valueOf(jsonObject.get("sid"));
                    } else if (Objects.nonNull(jsonObject.get("gid"))) {
                        sid = String.valueOf(jsonObject.get("gid"));
                    } else {
                        continue;
                    }
                    sids.add(sid);
                }
            }
            log.info("ScanDoctorServiceImpl -> getRightsPackageDTOMap -> sids={}",  JsonUtil.toJSONString(sids));
            if (CollectionUtil.isNotEmpty(sids)) {
                // 根据sid和tenantType查询追问包
                List<RightsPackageDTO> followUpPackageBatch = rightsPackageExportRpc.getFollowUpPackageBatch(sids, "JD8888");
                log.info("ScanDoctorServiceImpl -> getRightsPackageDTOMap -> followUpPackageBatch={}",  JsonUtil.toJSONString(followUpPackageBatch));
                rightsPackageMap = followUpPackageBatch.stream().collect(Collectors.toMap(RightsPackageDTO::getDoctorPin, Function.identity(), (i1, i2) -> i1));
            }
        }
        return rightsPackageMap;
    }

    /**
     * 组装数据
     * @param doctorPinMap
     * @param parentNumMap
     * @param doctorInfoClientDTOS
     * @param rightsPackageMap
     * @param userPrivacy
     * @return
     */
    private List<DoctorListItemDTO> getDoctorListItemDTOS(Map<String, PdDiagRelationDTO> doctorPinMap,
                                                          Map<String, PdDiagNumberInfo> parentNumMap,
                                                          List<DoctorInfoClientDTO> doctorInfoClientDTOS,
                                                          Map<String,RightsPackageDTO> rightsPackageMap,
                                                          Boolean userPrivacy) {
        // 获取ducc配置
        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SCAN_DOCTOR_SERVICE_CONFIG_KEY, "");
        log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS duccConfig : {}", duccConfig);
        Map<String, Object> serviceMap = JSONObject.parseObject(duccConfig, Map.class);
        log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS config : {}", JsonUtil.toJSONString(serviceMap));
        return doctorInfoClientDTOS.stream().map(d -> {
            DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
            // 如果剩余权益次数大于0，则显示免费追问
            if (Objects.nonNull(rightsPackageMap.get(d.getPin()))) {
                Integer rights = rightsPackageMap.get(d.getPin()).getRights();
                if (rights > 0) {
                    doctorListItemDTO.setAskFreeSign(Boolean.TRUE);
                }
            }
            doctorListItemDTO.setDoctorId(d.getDocId());
            if (Objects.nonNull(doctorPinMap.get(d.getPin()))) {
                doctorListItemDTO.setDiagId(doctorPinMap.get(d.getPin()).getDiagId());
            }
            // 医生服务
            com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO doctorServiceInfoDTO = new com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO();
            List<String> serviceTypeNameList = new ArrayList<>();
            List<DoctorServiceInfoClientDTO> doctorServiceInfoList = d.getDoctorServiceInfoList();
            Map<String,String> serviceTypeNameMap = new HashMap<>();
            for (DoctorServiceInfoClientDTO dto : doctorServiceInfoList) {
                String typeKey = dto.getServiceTypeId() + "_" + dto.getBusinessTypeId();
                log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS typeKey : {}", typeKey);
                if (Objects.nonNull(serviceMap) && serviceMap.containsKey(typeKey)) {
                    if (!serviceTypeNameMap.containsKey(typeKey)) {
                        serviceTypeNameList.add(String.valueOf(serviceMap.get(typeKey)));
                        serviceTypeNameMap.put(typeKey,dto.getServiceTypeName());
                    }
                } else {
                    String codeKey = dto.getServiceTypeId() + "_" + dto.getBusinessTypeId() + "_" + dto.getSceneCode();
                    log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS codeKey : {}", codeKey);
                    if (Objects.nonNull(serviceMap) && serviceMap.containsKey(codeKey)) {
                        if (!serviceTypeNameMap.containsKey(codeKey)) {
                            serviceTypeNameList.add(String.valueOf(serviceMap.get(codeKey)));
                            serviceTypeNameMap.put(codeKey,dto.getServiceTypeName());
                        }
                    }
                }
            }
            // 医生有"图文问诊5轮次"这个服务就不要展示图文问诊了
            if (serviceTypeNameList.contains(String.valueOf(serviceMap.get("1_0_basic"))) && serviceTypeNameList.contains(String.valueOf(serviceMap.get("1_0_sessionRound")))) {
                serviceTypeNameList.remove(String.valueOf(serviceMap.get("1_0_basic")));
            }
            doctorServiceInfoDTO.setDoctorServiceInfoList(serviceTypeNameList);
            doctorListItemDTO.setDoctorServiceInfo(doctorServiceInfoDTO);
            // 补充出参
            PdDiagRelationDTO pdDiagRelationDTO = doctorPinMap.get(d.getPin());
            log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS pdDiagRelationDTO : {}", JsonUtil.toJSONString(pdDiagRelationDTO));
            if (Objects.nonNull(pdDiagRelationDTO)) {
                // 如果报道状态是3或者报道状态为空都是报道成功
                if ((Objects.nonNull(pdDiagRelationDTO.getReportStatus()) && ScanDoctorConstants.REPORT_SUCCESS.equals(pdDiagRelationDTO.getReportStatus()))
                        || Objects.isNull(pdDiagRelationDTO.getReportStatus())) { // 报道成功显示患者姓名和报道时间
                    if (Objects.isNull(pdDiagRelationDTO.getReportStatus())) {
                        pdDiagRelationDTO.setReportStatus(3);
                    }
                    if (!userPrivacy) {
                        doctorListItemDTO.setPatientName(MaskUtil.maskPatientName(pdDiagRelationDTO.getPatientName()));
                    } else {
                        doctorListItemDTO.setPatientName(pdDiagRelationDTO.getPatientName());
                    }
                    log.info("ScanDoctorServiceImpl-->getDoctorListItemDTOS patientName : {}", doctorListItemDTO.getPatientName());
                    doctorListItemDTO.setReportTime(pdDiagRelationDTO.getCreated());
                } else { // 报道未成功显示当前医生下有多少报道患者
                    if (Objects.nonNull(parentNumMap.get(d.getPin()))) {
                        doctorListItemDTO.setPatientNumber(parentNumMap.get(d.getPin()).getPatientNumber() == null ? 0 : parentNumMap.get(d.getPin()).getPatientNumber());
                    } else {
                        doctorListItemDTO.setPatientNumber(0);
                    }
                }
                doctorListItemDTO.setReportStatus(pdDiagRelationDTO.getReportStatus());
                doctorListItemDTO.setCreateTime(pdDiagRelationDTO.getCreated());
                // 医院科室信息
                HospitalInfoDTO hospitalInfoDTO = new HospitalInfoDTO();
                hospitalInfoDTO.setHospitalId(d.getHospitalId());
                hospitalInfoDTO.setHospitalName(d.getHospitalName());
                hospitalInfoDTO.setSecondDepartId(d.getSecondDepartId());
                hospitalInfoDTO.setSecondDepartName(d.getSecondDepartName());
                doctorListItemDTO.setHospitalInfo(hospitalInfoDTO);
            }
            return doctorListItemDTO;
        }).sorted(Comparator.comparing(DoctorListItemDTO::getCreateTime).reversed()).collect(Collectors.toList());
    }

    /**
     * 构造用户首单查询入参
     *
     * @param userPin   用户pin
     * @param pageIndex 页码
     * @param pageSize  页大小
     * @return 入参条件
     */
    private PdDiagRelationEsParam buildParam(Object userPin, Object pageIndex, Object pageSize) {
        PdDiagRelationEsParam param = new PdDiagRelationEsParam();
        param.setUserPin(String.valueOf(userPin));
        param.setStartIndex(Objects.isNull(pageIndex) ? 1 : (int) pageIndex);
        param.setPageSize(Objects.isNull(pageSize) ? 10 : (int) pageSize);
        return param;
    }

    /**
     * 构造医生信息查询支持条件
     *
     * @param userPin 用户pin
     * @return 条件信息
     */
    private DoctorListSearchSupportDTO buildDoctorSupport(String userPin) {
        DoctorListSearchSupportDTO supportDTO = new DoctorListSearchSupportDTO();
        supportDTO.setPin(userPin);
        // 获取DUCC组件配置，如果DUCC配置中心异常导致未获得配置，则显示所有信息
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAGNOSIS_INTEREST_SCAN_DOCTOR_LIST, "");
        List<String> doctorModuleList = applicationContextHelper.getDoctorModules();
        if (StringUtil.isNotEmpty(stringConfig)) {
            Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
            supportDTO.setDoctorListConfig(configMap);
            if (MapUtils.isNotEmpty(configMap)) {
                List<String> floorConfig = (List<String>) configMap.get(DuccConstant.FLOOR_SHOW);
                if (CollectionUtils.isNotEmpty(floorConfig)) {
                    doctorModuleList = floorConfig;
                }
            }
        }
        supportDTO.setDoctorModuleList(doctorModuleList);
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            supportDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        return supportDTO;
    }

}
