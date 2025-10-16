package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.DiagInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.MedicineInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PatientInfoParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PredictReceptionTimeParam;
import com.jd.newnethp.diag.export.triage.dto.WaitReplyOrderSimplifiedInfoDTO;
import com.jd.newnethp.diag.export.triage.param.UserDoctorRelationQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListInnerParam;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListQuery;
import com.jd.newnethp.diag.front.center.common.domain.QueryAppendDoctorDiagInfoParam;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.DiagOrderListOneResult;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.diagList.DiagBottomTextDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.diagList.DiagInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.diagList.DiagListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.CommonOrderListService;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.SkuDiagInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageAssignExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.BatchNoDiagIdsDTO;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.diag.review.center.export.service.FamilyDoctorFirstOrderExport;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.in.diag.export.im.query.IMQueryParamDTO;
import com.jd.newnethp.in.diag.export.im.query.IMUnReadParamDTO;
import com.jd.newnethp.in.diag.export.im.query.TenantAddressBookDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagInfoListByParentDiagIdParam;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.AllowReplyDoctor;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderListServiceImpl implements OrderListService {

    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 逗号分隔符
     */
    public static final String SEPARATOR_COMMA = ",";

    @Autowired
    private FamilyDoctorFirstOrderExport familyDoctorFirstOrderExport;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserServicePackageExportService userServicePackageExportService;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private SkuDiagInfoExportRpc skuDiagInfoExportRpc;
    @Resource
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private CommonOrderListService commonOrderListService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;


    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;

    @Autowired
    private TriageAssignExportRpc triageAssignExportRpc;

    @Autowired
    private ExecutorService vegaScriptThreadPoolTaskExecutor;

    @Resource
    private PatientExportRpc patientExportRpc;


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderListRemoteServiceImpl.queryFamilyDoctorFirstOrderByUserPinAndBeneficialId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderByUserPinAndBeneficialId(String userPin,Long benficialId) {

        logger.info("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialId,userPin:{},benficialId:{}", userPin,benficialId);
        try {
            Result<NewnethpFamilyDoctorFirstOrderDTO> result = familyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialId(userPin,benficialId);
            logger.info("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialId,rpc result:{}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialId,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderListRemoteServiceImpl.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(String userPin,Long beneficialPackageId) {
        NewnethpFamilyDoctorFirstOrderDTO newnethpFamilyDoctorFirstOrderDTO = null;
        logger.info("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId,userPin:{},benficialId:{}", userPin,beneficialPackageId);
        try {
            Result<NewnethpFamilyDoctorFirstOrderDTO> result = familyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(userPin,beneficialPackageId);
            logger.info("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId,rpc result:{}", JsonUtil.toJSONString(result));
            if(result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                newnethpFamilyDoctorFirstOrderDTO = result.getData();
            }
            // 由于健管侧BUG，导致此处问诊单packageId在复诊系统不一定能查询得到首单
            // 2021-09-30，临时方案为健管侧提供新接口，使用问诊单上packageId查询旧的packageId，然后再去查询复诊系统
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FDOCTOR_MESSAGE_HM_SWITCH, false)) {
                if (newnethpFamilyDoctorFirstOrderDTO == null) {
                    Long packageIdOld = queryRevertId(beneficialPackageId);
                    if (packageIdOld != null) {
                        Result<NewnethpFamilyDoctorFirstOrderDTO> result2 = familyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(userPin,packageIdOld);
                        if(result2 != null && BusinessErrorCode.SUCCESS.getCode().equals(result2.getCode())) {
                            newnethpFamilyDoctorFirstOrderDTO = result2.getData();
                        }
                    }
                }
            }
            return newnethpFamilyDoctorFirstOrderDTO;
        } catch (Throwable e) {
            logger.error("OrderListRemoteServiceImpl->queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 构建问诊单信息
     * @param queryEsListParam
     * @return
     */
    private Pagination<QueryDiagListDTO> buildQueryDiagListDTO(QueryEsListParam queryEsListParam){
        Pagination<QueryDiagListDTO> response = new Pagination<>();
        List<Map<String, Object>> diagInfoListMap = new ArrayList<>();
        try {
            BatchNoDiagIdsDTO batchNoDiagIds = skuDiagInfoExportRpc.getBatchNoDiagIds(queryEsListParam.getBatchNo());
            List<Long> diagIdList = new ArrayList<>();
            if(batchNoDiagIds != null && CollectionUtil.isNotEmpty(batchNoDiagIds.getDiagIdList())){
                List<String> diagIdListString = batchNoDiagIds.getDiagIdList();
                for (String diagString : diagIdListString) {
                    diagIdList.add(Long.valueOf(diagString));
                }
                diagInfoListMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIdList);
            }
        } catch (Throwable e) {
            logger.error("OrderListServiceImpl->buildQueryDiagListDTO,通过缓存获取数据异常", e);
        }
        if(CollectionUtil.isNotEmpty(diagInfoListMap)){
            response.setPageNo(1);
            response.setPageSize(1);
            response.setPageSize(diagInfoListMap.size());
            List<QueryDiagListDTO>  queryDiagListDTOList = new ArrayList<>();
            for (Map<String, Object> diagInfoMap : diagInfoListMap) {
                QueryDiagListDTO queryDiagListDTO = new QueryDiagListDTO();
                queryDiagListDTO.setPlatformDiagId(Long.valueOf(diagInfoMap.get("platformDiagId").toString()));
                queryDiagListDTO.setDiagnoseStatus(Integer.valueOf(diagInfoMap.get("diagnoseStatus").toString()));
                queryDiagListDTO.setCancelStatus(Integer.valueOf(diagInfoMap.get("cancelStatus").toString()));
                queryDiagListDTO.setPayStatus(Integer.valueOf(diagInfoMap.get("payStatus").toString()));
                queryDiagListDTO.setReceptionDoctorId(diagInfoMap.get("receptionDoctorId") != null ? Long.valueOf(diagInfoMap.get("receptionDoctorId").toString()) : null);
                queryDiagListDTO.setReceptionDoctorName(diagInfoMap.get("receptionDoctorName") != null ? diagInfoMap.get("receptionDoctorName").toString() : null);
                queryDiagListDTO.setReceptionSecondDepartmentName(diagInfoMap.get("receptionSecondDepartmentName") != null ? diagInfoMap.get("receptionSecondDepartmentName").toString() : null);
                queryDiagListDTO.setReceptionHospitalName(diagInfoMap.get("receptionHospitalName") != null ? diagInfoMap.get("receptionHospitalName").toString() : null);
                queryDiagListDTO.setBusinessIdentification(diagInfoMap.get("businessIdentification") != null ? diagInfoMap.get("businessIdentification").toString() : null);
                queryDiagListDTO.setBusinessData(diagInfoMap.get("businessData") != null ? diagInfoMap.get("businessData").toString() : null);
                queryDiagListDTO.setDiagType(diagInfoMap.get("businessType") != null ? Integer.valueOf(diagInfoMap.get("businessType").toString()) : null);
                queryDiagListDTO.setInnerBusinessData(diagInfoMap.get("innerBusinessData") != null ? diagInfoMap.get("innerBusinessData").toString() : null);
                queryDiagListDTO.setOrderId(diagInfoMap.get("orderId") != null ? Long.valueOf(diagInfoMap.get("orderId").toString()) : null);
                queryDiagListDTO.setFirstDepartmentCode(diagInfoMap.get("firstDepartmentCode") != null ? Long.valueOf(diagInfoMap.get("firstDepartmentCode").toString()) : null);
                queryDiagListDTO.setSecondDepartmentCode(diagInfoMap.get("secondDepartmentCode") != null ? Long.valueOf(diagInfoMap.get("secondDepartmentCode").toString()) : null);
                queryDiagListDTO.setTenantType(Objects.nonNull(diagInfoMap.get("tenantType")) ? diagInfoMap.get("tenantType").toString() : null);
                queryDiagListDTOList.add(queryDiagListDTO);
            }
            response.setData(queryDiagListDTOList);
            response.setTotalCount(queryDiagListDTOList.size());
        } else {
            // 查询问诊单列表
            response = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        }
        return response;
    }
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.impl.OrderListServiceImpl.queryDiagListByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagListDTO queryDiagListByParam(QueryEsListParam queryEsListParam) {
        logger.info("OrderListServiceImpl-->queryDiagListByParam,queryEsListParam:{}", JsonUtil.toJSONString(queryEsListParam));
        DiagListDTO diagListDTO = new DiagListDTO();
        try {
            Pagination<QueryDiagListDTO> response = buildQueryDiagListDTO(queryEsListParam);
            logger.info("OrderListServiceImpl->queryDiagListByParam,response:{}", JsonUtil.toJSONString(response));
            if(CollectionUtil.isEmpty(response.getData())){
                return null;
            }
            // 问诊单列表文案配置
            String diagListText = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_TEXT, "");
            logger.info("OrderListServiceImpl->queryDiagListByParam,diagListText:{}", diagListText);
            JSONObject diagListTextJsonObject = JsonUtil.parseObject(diagListText);
            diagListDTO.setBottomText(diagListTextJsonObject.getString("bottomText"));
            // 组装返回的数据
            diagListDTO.setPageNo(response.getPageNo());
            diagListDTO.setPageSize(response.getPageSize());
            diagListDTO.setTotalCount(response.getTotalCount());

            // 页面标题
            String pageTitle = diagListTextJsonObject.getString("pageTitle");
            diagListDTO.setPageTitle(pageTitle);

            // 替换配置文案中的变量
            String topText = diagListTextJsonObject.getString("topText").replaceAll("\\{doctorNum}", response.getData().size()+"");
            diagListDTO.setTopText(topText);

            JSONObject tenantTypeTitleMap = diagListTextJsonObject.getJSONObject("tenantTypeTitle");
            List<QueryDiagListDTO> queryDiagListDTOList = response.getData();
            if (CollectionUtils.isEmpty(queryDiagListDTOList)) {
                return null;
            }
            List<PredictReceptionTimeParam> paramList = Lists.newArrayList();
            List<DiagInfoDTO> diagInfoDTOList = new ArrayList<>();
            List<Long> doctorIds = new ArrayList<>();
            for (QueryDiagListDTO queryDiagListDTO : queryDiagListDTOList) {
                DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
                diagInfoDTO.setPlatformDiagId(queryDiagListDTO.getPlatformDiagId());
                diagInfoDTO.setDiagnoseStatus(queryDiagListDTO.getDiagnoseStatus());
                diagInfoDTO.setCancelStatus(queryDiagListDTO.getCancelStatus());
                diagInfoDTO.setPayStatus(queryDiagListDTO.getPayStatus());
                diagInfoDTO.setDiagnoseStatusText(getDiagStatusText(queryDiagListDTO));
                diagInfoDTO.setDoctorId(queryDiagListDTO.getReceptionDoctorId());
                diagInfoDTO.setDoctorName(queryDiagListDTO.getReceptionDoctorName());
                diagInfoDTO.setDepartmentName(queryDiagListDTO.getReceptionSecondDepartmentName());
                diagInfoDTO.setHospitalName(queryDiagListDTO.getReceptionHospitalName());
                diagInfoDTO.setTenantType(queryDiagListDTO.getTenantType());
                diagInfoDTO.setTitle("京东互联网医院");
                if(MapUtils.isNotEmpty(tenantTypeTitleMap)){
                    String title = tenantTypeTitleMap.getString(queryDiagListDTO.getTenantType());
                    if(StringUtil.isNotBlank(title)){
                        diagInfoDTO.setTitle(title);
                    }
                }
                if(!(CancelStatusEnum.CANCELED.getCancelStatus().equals(queryDiagListDTO.getCancelStatus()) ||
                        CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(queryDiagListDTO.getCancelStatus()))){
                    Integer rxFinalStatus = AnalysisBusinessIdentification.getRxFinalStatus(queryDiagListDTO.getBusinessIdentification());
                    if(RxStatusEnum.SUBMITED.getValue().equals(rxFinalStatus) || RxStatusEnum.CHECKED.getValue().equals(rxFinalStatus)){
                        diagInfoDTO.setText(diagListTextJsonObject.getString("diagInfoText"));
                    }

                }
                diagInfoDTOList.add(diagInfoDTO);
                if(queryDiagListDTO.getReceptionDoctorId() != null) {
                    doctorIds.add(queryDiagListDTO.getReceptionDoctorId());
                }
                String businessData = queryDiagListDTO.getBusinessData();
                if(StringUtil.isNotBlank(businessData) &&
                        StringUtil.isNotBlank(queryDiagListDTO.getInnerBusinessData()) &&
                        queryDiagListDTO.getOrderId() != null && queryDiagListDTO.getDiagType() != null){
                    PredictReceptionTimeParam param = new PredictReceptionTimeParam();
                    DiagInfoParam diagInfoParam = new DiagInfoParam();
                    diagInfoParam.setDiagId(String.valueOf(queryDiagListDTO.getPlatformDiagId()));
                    diagInfoParam.setOrderId(String.valueOf(queryDiagListDTO.getOrderId()));
                    diagInfoParam.setDiagType(String.valueOf(queryDiagListDTO.getDiagType()));
                    InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(),InnerBusinessData.class);
                    diagInfoParam.setBusinessScene(String.valueOf(innerBusinessData.getBusinessScene() != null ? innerBusinessData.getBusinessScene() : null));
                    diagInfoParam.setFirstDepartmentId(queryDiagListDTO.getFirstDepartmentCode());
                    diagInfoParam.setSecondDepartmentId(queryDiagListDTO.getSecondDepartmentCode());
                    param.setDiagInfoParam(diagInfoParam);
                    List<MedicineInfoParam> medicineInfoParams = Lists.newArrayList();
                    JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                    JSONArray drugSkuInfos = businessDataJson.getJSONArray("drugSkuInfos");
                    for(int i = 0;i<drugSkuInfos.size();i++){
                        Object sku = drugSkuInfos.getJSONObject(i).get("skuId");
                        if(Objects.nonNull(sku)){
                            MedicineInfoParam medicineInfoParam = new MedicineInfoParam();
                            medicineInfoParam.setSku(String.valueOf(sku));
                            medicineInfoParams.add(medicineInfoParam);
                        }
                    }
                    param.setMedicineInfoParams(medicineInfoParams);
                    PatientInfoParam patientInfoParam = new PatientInfoParam();
                    patientInfoParam.setUserPin(queryEsListParam.getUserPin());
                    param.setPatientInfoParam(patientInfoParam);
                    paramList.add(param);
                }
            }
            try{
                Boolean queryAlgorithm = diagListTextJsonObject.getBoolean("queryAlgorithm");
                Map<String, Long> stringLongMap = Maps.newHashMap();
                if(CollectionUtil.isNotEmpty(paramList)){
                    stringLongMap = queryAlgorithm ? algorithmServiceRpc.batchPredictReceptionTime(paramList) : null;
                }
                // 查主数据,如果主数据异常,不要影响主业务,做开关
                Boolean queryDoctorSwitch = diagListTextJsonObject.getBoolean("queryDoctor");
                List<DoctorInfoClientDTO> doctorInfoClientDTOS = new ArrayList<>();
                if(CollectionUtil.isNotEmpty(doctorIds)) {
                    doctorInfoClientDTOS = queryDoctorSwitch ? doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, TenantTypeEnum.JD_JD.getCode()) : null;
                }
                // 调用批量查询医生接口
                Map<Long, DoctorInfoClientDTO> maps = CollectionUtil.isNotEmpty(doctorInfoClientDTOS) ? doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (key1, key2) -> key2)) : Maps.newHashMap();
                for (DiagInfoDTO diagInfoDTO : diagInfoDTOList) {
                    diagInfoDTO.setDoctorHeadPic(diagListTextJsonObject.getString("doctorHeadPic"));
                    if(!(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus()) ||
                            CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus()))){
                        // 文案处理
                        DiagBottomTextDTO diagBottomTextDTO = diagListTextJsonObject.getObject("diagBottomText",DiagBottomTextDTO.class);
                        Long diagId = diagInfoDTO.getPlatformDiagId();
                        if(diagId != null && MapUtils.isNotEmpty(stringLongMap)){
                            diagBottomTextDTO.setWaitTime(stringLongMap.get(String.valueOf(diagId)) != null ? stringLongMap.get(String.valueOf(diagId)) : diagBottomTextDTO.getWaitTime());
                        }
                        diagInfoDTO.setDiagBottomTextDTO(diagBottomTextDTO);
                        // 医生处理
                        DoctorInfoClientDTO doctorInfoClientDTO = maps.get(diagInfoDTO.getDoctorId());
                        if(doctorInfoClientDTO != null){
                            diagInfoDTO.setDoctorTitleName(doctorInfoClientDTO.getDocTitleName());
                            String docHeadPic = doctorInfoClientDTO.getDocHeadPic();
                            if(docHeadPic != null && !docHeadPic.startsWith("https://") && !docHeadPic.startsWith("http://")
                                    && !docHeadPic.startsWith("HTTPS://") && !docHeadPic.startsWith("HTTP://")){
                                docHeadPic = FrontConstant.PIC_URP_PREFIX + docHeadPic;
                            }
                            diagInfoDTO.setDoctorHeadPic(docHeadPic);
                        }
                    }
                }
            }catch (Exception e){
                logger.info("OrderListServiceImpl-->queryAlgorithm and queryDoctor error",e);
            }
            diagListDTO.setDiagInfoDTOList(diagInfoDTOList);
            return diagListDTO;
        } catch (Throwable e) {
            logger.error("OrderListServiceImpl->queryDiagListByParam,cause error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport.queryNethpDiagInfoList error, success return, not expect result.");
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.method.OrderListServiceImpl.getDiagInfoUnFinishedByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<NethpDiagInfo> getDiagInfoUnFinishedByUserPin(String userPin, List<Integer> diagTypes) {
        DiagOrderListQuery diagOrderListQuery = new DiagOrderListQuery();
        diagOrderListQuery.setOffset(1);
        diagOrderListQuery.setPageSize(1000);
        diagOrderListQuery.setUserPin(userPin);
        if (diagTypes != null && diagTypes.size() > 0) {
            diagOrderListQuery.setAcceptDiagTypes(diagTypes);
        }
        diagOrderListQuery.setAcceptPayStatus(Arrays.asList(82));
        diagOrderListQuery.setAcceptDiagnoseStatus(Arrays.asList(1, 2, 17));
        diagOrderListQuery.setAcceptCancelStatus(Arrays.asList(0, 39, 40));
        return commonOrderListService.queryDiagListToES(diagOrderListQuery);
    }

    @Override
    public com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO queryValidDiagInfoByParentDiagId(String userPin, Long parentDiagId) {
        logger.info("OrderListServiceImpl-->queryValidDiagInfoByParentDiagId param,parentDiagId:{},userPin:{}",parentDiagId,userPin);
        if(StringUtil.isBlank(userPin) || Objects.isNull(parentDiagId)){
            logger.info("OrderListServiceImpl-->queryValidDiagInfoByParentDiagId paramError");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        QueryDiagInfoListByParentDiagIdParam query = new QueryDiagInfoListByParentDiagIdParam();
        query.setParentDiagId(parentDiagId);
        query.setUserPin(userPin);
        // 默认查询生效的
        query.setType(0);
        List<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO> diagInfoDTOS = diagDetailInfoRpc.queryDiagDetailListByParentDiagId(query);
        if(CollectionUtil.isNotEmpty(diagInfoDTOS)){
            for(com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO : diagInfoDTOS){
                if(!Objects.equals(CancelStatusEnum.WAIT_CANCEL.getCancelStatus(),diagInfoDTO.getCancelStatus()) &&
                        !Objects.equals(CancelStatusEnum.CANCELED.getCancelStatus(),diagInfoDTO.getCancelStatus())){
                    return diagInfoDTO;
                }
            }
        }
        return null;
    }

    @Override
    public List<Map<String, Object>> queryDoingAppendDoctorDiagInfo(QueryAppendDoctorDiagInfoParam queryAppendDoctorDiagInfoParam) {
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = PfinderContext.getInstance().traceId();
        try{
            // 1：根据医患查询进行中的问诊单
            CompletableFuture<List<Map<String, Object>>> commDiagListfuture = CompletableFuture.supplyAsync(() -> {
                MDC.put(SystemConstant.RX_LOGID,logId);
                MDC.put(FrontConstant.PFTID_KEY, traceId);
                return doctorPatientExportRpc.queryDiagInfoList(queryAppendDoctorDiagInfoParam.getCommonQueryCondition());
            },vegaScriptThreadPoolTaskExecutor);

            // 2：根据医患查询待接诊的问诊单
            CompletableFuture<List<Map<String, Object>>> waitDiagListfuture = CompletableFuture.supplyAsync(() -> {
                MDC.put(SystemConstant.RX_LOGID,logId);
                MDC.put(FrontConstant.PFTID_KEY, traceId);
                UserDoctorRelationQueryParam userDoctorRelationQueryParam = new UserDoctorRelationQueryParam();
                userDoctorRelationQueryParam.setDoctorId(queryAppendDoctorDiagInfoParam.getDoctorId());
                userDoctorRelationQueryParam.setUserPin(queryAppendDoctorDiagInfoParam.getUserPin());
                userDoctorRelationQueryParam.setDiagTypes(Sets.newHashSet(queryAppendDoctorDiagInfoParam.getAppendDoctorDiagType()));
                userDoctorRelationQueryParam.setTenantType("JD8888");
                List<WaitReplyOrderSimplifiedInfoDTO> waitReplyOrderSimplifiedInfoDTOS = triageAssignExportRpc.queryUserDoctorRelationWaitReplyDiagList(userDoctorRelationQueryParam);
                if(CollectionUtil.isEmpty(waitReplyOrderSimplifiedInfoDTOS)){
                    return null;
                }
                List<Long> diagIds = waitReplyOrderSimplifiedInfoDTOS.stream().map(WaitReplyOrderSimplifiedInfoDTO::getDiagId).collect(Collectors.toList());
                // 2.1 根据查询出来的问诊单id查询
                return diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            },vegaScriptThreadPoolTaskExecutor);
            // 3：根据患者pin查询待支付的问诊单
            CompletableFuture<List<Map<String, Object>>> waitPayListFuture = CompletableFuture.supplyAsync(() -> {
                MDC.put(SystemConstant.RX_LOGID,logId);
                MDC.put(FrontConstant.PFTID_KEY, traceId);
                QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
                queryPatientDiagParam.setUserPin(queryAppendDoctorDiagInfoParam.getUserPin());
                queryPatientDiagParam.setType(4);
                Map map = new HashMap();
                List<Integer> diagStatusList = Lists.newArrayList(1);
                map.put("diagStatusList", diagStatusList);
                map.put("diagTypeList", queryAppendDoctorDiagInfoParam.getAppendDoctorDiagType());
                //map.put("tenantType","JD8888");
                queryPatientDiagParam.setExtraParams(map);
                List<Map<String, Object>> list = patientExportRpc.queryDiagInfoList(queryPatientDiagParam);
                if(CollectionUtil.isEmpty(list)){
                    return null;
                }
                // 判断是否是当前入参传入医生，如果是则留下，如果不是则抛弃
                return list.stream().filter(item -> {
                    if (item.get("innerBusinessData") != null) {
                        InnerBusinessData innerBusinessData = JsonUtil.parseObject(item.get("innerBusinessData").toString(), InnerBusinessData.class);
                        // 看医生是否和入参匹配
                        List<AllowReplyDoctor> allowReplyDoctorList = innerBusinessData.getAllowReplyDoctorList();
                        if(CollectionUtil.isNotEmpty(allowReplyDoctorList)){
                            for(AllowReplyDoctor allowReplyDoctor : allowReplyDoctorList){
                                if(Objects.equals(allowReplyDoctor.getDoctorId(),queryAppendDoctorDiagInfoParam.getDoctorId())){
                                    return true;
                                }
                            }
                        }
                    }
                    return false;
                }).collect(Collectors.toList());
            },vegaScriptThreadPoolTaskExecutor);

            List<Map<String, Object>> commDiagList = commDiagListfuture.get(300, TimeUnit.MILLISECONDS);
            List<Map<String, Object>> waitDiagList = waitDiagListfuture.get(300, TimeUnit.MILLISECONDS);
            List<Map<String, Object>> waitPayList = waitPayListFuture.get(300, TimeUnit.MILLISECONDS);
            List<Map<String, Object>> resultList = new ArrayList<>();
            if(CollectionUtil.isNotEmpty(commDiagList)){
                resultList.addAll(commDiagList);
            }
            if (CollectionUtil.isNotEmpty(waitDiagList)) {
                resultList.addAll(waitDiagList);
            }
            if (CollectionUtil.isNotEmpty(waitPayList)) {
                resultList.addAll(waitPayList);
            }
            if(CollectionUtil.isNotEmpty(resultList)){
                // 排序
                resultList.sort(Comparator.comparing(o -> o.get("orderTime").toString()));
                return resultList;
            }
        }catch (Exception e){
            logger.warn("queryDoingAppendDoctorDiagInfo-->数据查询异常");
        }

        return null;
    }

    /**
     * 获取问诊单状态文案
     * @param queryDiagListDTO
     * @return
     */
    private String getDiagStatusText(QueryDiagListDTO queryDiagListDTO) {
        String statusText = "其他";

        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(queryDiagListDTO.getCancelStatus()) ||
                CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(queryDiagListDTO.getCancelStatus()))
        {
            statusText = CancelStatusEnum.CANCELED.getDesc();
        }
        else if (DiagListStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus())) {
            statusText = DiagListStatusEnum.DIAG_FINISH_ALL.getDesc();
        }
        else if (PayStatusEnum.REFUND.getPayStatus().equals(queryDiagListDTO.getPayStatus())) {
            statusText = PayStatusEnum.REFUND.getDesc();
        }
        else if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(queryDiagListDTO.getPayStatus())) {
            statusText = PayStatusEnum.WAIT_PAY.getDesc();
        }
        else if (PayStatusEnum.PAID.getPayStatus().equals(queryDiagListDTO.getPayStatus()) &&
                DiagListStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus()))
        {
            statusText = DiagListStatusEnum.WAIT_DOCTOR_REPLY.getDesc();
        }
        else if (PayStatusEnum.PAID.getPayStatus().equals(queryDiagListDTO.getPayStatus()) &&
                DiagListStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus()))
        {
            statusText = DiagListStatusEnum.DOCTOR_REPLIED.getDesc();
        }

        return statusText;
    }

    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.order.impl.OrderListServiceImpl.queryRevertId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryRevertId(Long packageId) {
        logger.info("OrderListRemoteServiceImpl#queryRevertId -> packageId={}", packageId);
        try {
            JsfResult<Long> jsfResult = userServicePackageExportService.queryRevertId(packageId);
            logger.info("OrderListRemoteServiceImpl#queryRevertId -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("OrderListRemoteServiceImpl#queryRevertId -> cause error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.health.management.platform.employee.export.service.UserServicePackageExportService.queryRevertId error, success return, not expect result.");
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderListRemoteServiceImpl.showDiagListByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOrderListItemResult> showDiagListByParam(DiagOrderListParam diagOrderListParam) {
        logger.info("OrderListRemoteServiceImpl->showDiagListByParam,param:{}", JsonUtil.toJSONString(diagOrderListParam));
        try {
            // 兼容用户隐私设置
            replacePatientName(diagOrderListParam);
            List<DiagOrderListOneResult> diagOrderListOneResults = showDiagList(diagOrderListParam);
            return buildDiagOrderListItemResult(diagOrderListOneResults);
        } catch (Throwable e) {
            logger.error("OrderListRemoteServiceImpl->showDiagListByParam,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    private void replacePatientName(DiagOrderListParam requestParam) {
        if (Objects.nonNull(requestParam.getUserPin()) && Objects.nonNull(requestParam.getPatientId())) {
            IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
            intHosPatientInfoDTO.setUserPin(requestParam.getUserPin());
            intHosPatientInfoDTO.setPatientId(requestParam.getPatientId());
            IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
            if (Objects.nonNull(patientInfo) && Objects.nonNull(patientInfo.getPatientName())) {
                requestParam.setPatientName(patientInfo.getPatientName());
            } else {
                requestParam.setPatientName(null);
            }
        }
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.OrderListServiceImpl.showDiagList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DiagOrderListOneResult> showDiagList(DiagOrderListParam diagOrderListParam) {
        try {
            //设置问诊单列表配置信息
            setDiagListAcceptConfig(diagOrderListParam);
            List<DiagOrderListOneResult> diagOrderListOneResults = this.frontShowDiagListByParam(diagOrderListParam);
            logger.info("OrderListServiceImpl->showDiagList->pin={}, diagOrderListOneResults={}", diagOrderListParam.getUserPin(), JsonUtil.toJSONString(diagOrderListOneResults));
            return diagOrderListOneResults;
        } catch (Throwable e) {
            logger.error("OrderListServiceImpl->showDiagList,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public SessionListUnreadDTO getSessionListUnRead(SessionListUnReadQuery sessionListUnReadQuery) {
        logger.info("OrderListServiceImpl#getSessionListUnRead -> sessionListUnReadQuery:{}", JsonUtil.toJSONString(sessionListUnReadQuery));
        // 参数校验
        paramCheckForSessionListUnReadQuery(sessionListUnReadQuery);
        // 业务处理
        // 仅查询总未读数
        if (Objects.equals(1, sessionListUnReadQuery.getType())) {
            return buildResultSessionListUnreadDTO(imQueryExportRpc.queryUserUnReadNum(buildIMUnReadParamDTO(sessionListUnReadQuery)), null);
        }
        // 查询未读数及详情
        else if (Objects.equals(2, sessionListUnReadQuery.getType())) {
            return buildResultSessionListUnreadDTO(null, imQueryExportRpc.queryCurrentSessionList(buildIMQueryParamDTO(sessionListUnReadQuery)));
        } else {
            return null;
        }
    }

    @Override
    public DiagListUnreadDTO getDiagListUnread(DiagListUnreadQuery diagListUnreadQuery) {
        logger.info("OrderListServiceImpl#getDiagListUnread -> diagListUnreadQuery:{}", JsonUtil.toJSONString(diagListUnreadQuery));
        // 参数校验
        paramCheckForDiagListUnread(diagListUnreadQuery);
        // 业务处理
        return buildResultDiagListUnreadDTO(imQueryExportRpc.queryCurrentSessionList(buildIMQueryParamDTO(diagListUnreadQuery)));
    }

    private List<com.jd.newnethp.diag.front.center.export.dto.diagorder.DiagOrderListOneResult> frontShowDiagListByParam(DiagOrderListParam diagOrderListParam){
        this.checkParam(diagOrderListParam);
        //构造内部参数
        DiagOrderListInnerParam diagOrderListInnerParam = this.buildInnerParam(diagOrderListParam.getUserPin(), null, diagOrderListParam);
        return commonOrderListService.showDiagList(diagOrderListInnerParam);
    }

    /**
     * 构造内部参数
     *
     * @param userPin      用户PIN
     * @param requestParam 请求参数
     * @param ip           IP
     * @return 列表内部参数
     */
    private DiagOrderListInnerParam buildInnerParam(String userPin, String ip, DiagOrderListParam requestParam) {
        DiagOrderListInnerParam diagOrderListInnerParam = new DiagOrderListInnerParam();
        RxClientDTO rxClientDTO = new RxClientDTO();
        rxClientDTO.setServerIp(ip);
        rxClientDTO.setClient(FrontConstant.APP_NAME);
        diagOrderListInnerParam.setRxClientDTO(rxClientDTO);
        diagOrderListInnerParam.setUserPin(userPin);
        diagOrderListInnerParam.setPatientName(requestParam.getPatientName());
        diagOrderListInnerParam.setStatusFiltering(requestParam.getStatusFiltering());
        diagOrderListInnerParam.setSource(requestParam.getSource());
        diagOrderListInnerParam.setPageIndex(requestParam.getPageIndex());
        diagOrderListInnerParam.setPageSize(requestParam.getPageSize());
        diagOrderListInnerParam.setCityCode(requestParam.getCityCode());
        diagOrderListInnerParam.setVenderId(requestParam.getVenderId());
        diagOrderListInnerParam.setChannel(requestParam.getChannel());
        diagOrderListInnerParam.setDrugParentOrderId(requestParam.getDrugParentOrderId());
        diagOrderListInnerParam.setQueryChannel(requestParam.getQueryChannel());
        if(StringUtil.isBlank(requestParam.getTenantType())){
            diagOrderListInnerParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        }else {
            diagOrderListInnerParam.setTenantType(requestParam.getTenantType());
        }


        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptDiagTypes())){
            diagOrderListInnerParam.setAcceptDiagTypes(requestParam.getAcceptDiagTypes());
        }

        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptBusinessScene())){
            diagOrderListInnerParam.setAcceptBusinessScene(requestParam.getAcceptBusinessScene());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptBusinessType())){
            diagOrderListInnerParam.setAcceptBusinessType(requestParam.getAcceptBusinessType());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptCancelStatus())){
            diagOrderListInnerParam.setAcceptCancelStatus(requestParam.getAcceptCancelStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptChannel())){
            diagOrderListInnerParam.setAcceptChannel(requestParam.getAcceptChannel());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptDiagnoseStatus())){
            diagOrderListInnerParam.setAcceptDiagnoseStatus(requestParam.getAcceptDiagnoseStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptPayStatus())){
            diagOrderListInnerParam.setAcceptPayStatus(requestParam.getAcceptPayStatus());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptServiceType())){
            diagOrderListInnerParam.setAcceptServiceType(requestParam.getAcceptServiceType());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptSource())){
            diagOrderListInnerParam.setAcceptSource(requestParam.getAcceptSource());
        }
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(requestParam.getAcceptTenantType())){
            diagOrderListInnerParam.setAcceptTenantType(requestParam.getAcceptTenantType());
        }

        if(requestParam.getPatientId() != null){
            diagOrderListInnerParam.setPatientId(requestParam.getPatientId());
        }

        String withoutBusinessSceneString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_WITHOUT_BUSINESS_SCENNE_LIST, "");
        if(StringUtil.isNotBlank(withoutBusinessSceneString)) {
            List<Integer> withoutBusinessScene = JsonUtil.parseArray(withoutBusinessSceneString, Integer.class);
            diagOrderListInnerParam.setWithoutBusinessScene(withoutBusinessScene);
        }

        if(requestParam.getDoctorId() != null){
            diagOrderListInnerParam.setDoctorId(requestParam.getDoctorId());
        }
        if(requestParam.getType() != null){
            diagOrderListInnerParam.setType(requestParam.getType());
        }
        if(StringUtil.isNotBlank(requestParam.getPageSource())){
            diagOrderListInnerParam.setPageSource(requestParam.getPageSource());
        }
        return diagOrderListInnerParam;
    }

    /**
     * 检查参数
     *
     * @param diagOrderListParam 前端请求参数
     */
    private void checkParam(DiagOrderListParam diagOrderListParam) {
        // 未获取到请求体
        if (diagOrderListParam == null) {
            logger.error("OrderListServiceImpl-->checkParam,请求参数为空!");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 请求页数
        if (diagOrderListParam.getPageIndex() == null || diagOrderListParam.getPageIndex() <= 0) {
            logger.error("OrderListServiceImpl-->checkParam,请求页数为空或非法!");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 请求容量
        if (diagOrderListParam.getPageSize() == null) {
            logger.error("OrderListServiceImpl-->checkParam,请求容量为空!");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 状态筛选项
        if (StringUtil.isNotBlank(diagOrderListParam.getStatusFiltering())) {
            if (StatusFilteringEnum.fromCode(diagOrderListParam.getStatusFiltering()) == null) {
                logger.error("OrderListServiceImpl-->checkParam,状态筛选项非法!");
                throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
            }
        }
    }

    /**
     * Method buildDiagOrderListItemResult
     *
     * @param list of type List<DiagOrderListOneResult>
     * @return List<DiagOrderListItemResult>
     */
    private List<DiagOrderListItemResult> buildDiagOrderListItemResult(List<DiagOrderListOneResult> list) {
        if(CollectionUtil.isEmpty(list)) {
            return null;
        }
        List<DiagOrderListItemResult> results = new ArrayList<>(list.size());
        for (DiagOrderListOneResult diagOrderListOneResult : list) {
            if(diagOrderListOneResult != null) {
                DiagOrderListItemResult diagOrderListItemResult = new DiagOrderListItemResult();
                BeanUtil.copyProperties(diagOrderListOneResult, diagOrderListItemResult);
                results.add(diagOrderListItemResult);
            }
        }

        return results;
    }

    /**
     * 设置问诊单列表配置信息
     * @param diagOrderListParam
     */
    private void setDiagListAcceptConfig(DiagOrderListParam diagOrderListParam) {
        try{
            String pageSource = diagOrderListParam.getPageSource();
            if (StringUtil.isBlank(pageSource)) {
                logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,pageSource is null set it is default");
                pageSource="default";
            }

            JSONObject pageSourceObject = null;

            //纯私域租户配置
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_TENANT_TYPE, diagOrderListParam.getTenantType())){
                pageSource=diagOrderListParam.getTenantType();

                //查询配置信息
                String privateDiagListAcceptConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_DIAG_LIST_ACCEPT_CONFIG, "");
                if (StringUtil.isBlank(privateDiagListAcceptConfig)) {
                    logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,privateDiagListAcceptConfig is null");
                    return;
                }
                JSONObject configJson = JSONObject.parseObject(privateDiagListAcceptConfig);
                logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,pageSource={}",pageSource);
                pageSourceObject = configJson.getJSONObject(pageSource);
            }
            //不是纯私域时走此逻辑
            else {
                //查询配置信息
                String diagListAcceptConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_ACCEPT_CONFIG, "");
                if (StringUtil.isBlank(diagListAcceptConfig)) {
                    logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,diagListAcceptConfig is null");
                    return;
                }
                JSONObject configJson = JSONObject.parseObject(diagListAcceptConfig);
                logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,pageSource={}",pageSource);
                pageSourceObject = configJson.getJSONObject(pageSource);
                if (Objects.isNull(pageSourceObject)) {
                    pageSourceObject = configJson.getJSONObject("default");
                }
            }

            if(pageSourceObject == null){
                logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,pageSourceObject is null");
                return;
            }


            //设置租户信息
            String tenantTypeConf = pageSourceObject.getString("tenantType");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,tenantTypeConf:{}",tenantTypeConf);
            if(!StringUtil.isBlank(tenantTypeConf)){
                String[] tenantTypetArr = tenantTypeConf.split(SEPARATOR_COMMA);
                List<String> tenantTypeList=new ArrayList();
                for(String tenantType:tenantTypetArr){
                    tenantTypeList.add(tenantType);
                }
                diagOrderListParam.setAcceptTenantType(tenantTypeList);
            }

            //设置source信息
            String businessSceneConf = pageSourceObject.getString("businessScene");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,businessSceneConf:{}",businessSceneConf);
            if(!StringUtil.isBlank(businessSceneConf)){
                String[] businessSceneArr = businessSceneConf.split(SEPARATOR_COMMA);
                List<Integer> businessSceneList=new ArrayList();
                for(String businessScene:businessSceneArr){
                    businessSceneList.add(Integer.parseInt(businessScene));
                }
                diagOrderListParam.setAcceptBusinessScene(businessSceneList);
            }

            //设置问诊单类型信息
            String diagTypeConf = pageSourceObject.getString("diagType");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,diagTypeConf:{}",diagTypeConf);
            if(!StringUtil.isBlank(diagTypeConf)){
                String[] diagTypeArr = diagTypeConf.split(SEPARATOR_COMMA);
                List<Integer> diagTypeList=new ArrayList();
                for (String diagType : diagTypeArr) {
                    diagTypeList.add(Integer.valueOf(diagType));
                }
                diagOrderListParam.setAcceptDiagTypes(diagTypeList);
            }

            //设置场景值信息
            String sourceConf = pageSourceObject.getString("source");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,sourceConf:{}",sourceConf);
            if(!StringUtil.isBlank(sourceConf)){
                String[] sourceArr = sourceConf.split(SEPARATOR_COMMA);
                List<Integer> sourceList=new ArrayList();
                for(String source:sourceArr){
                    sourceList.add(Integer.parseInt(source));
                }
                diagOrderListParam.setAcceptSource(sourceList);
            }

            //通道信息
            String channelConf = pageSourceObject.getString("channel");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,channelConf:{}",channelConf);
            if(!StringUtil.isBlank(channelConf)){
                String[] channelArr = channelConf.split(SEPARATOR_COMMA);
                List<Integer> channelList=new ArrayList();
                for (String channel : channelArr) {
                    channelList.add(Integer.valueOf(channel));
                }
                diagOrderListParam.setAcceptChannel(channelList);
            }

            //服务类型
            String serviceTypeConf = pageSourceObject.getString("serviceType");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,serviceTypeConf:{}",serviceTypeConf);
            if(!StringUtil.isBlank(serviceTypeConf)){
                String[] serviceTypeArr = serviceTypeConf.split(SEPARATOR_COMMA);
                List<Integer> serviceTypeList=new ArrayList();
                for (String serviceType : serviceTypeArr) {
                    serviceTypeList.add(Integer.valueOf(serviceType));
                }
                diagOrderListParam.setAcceptServiceType(serviceTypeList);
            }

            //业务类型
            String businessTypeConf = pageSourceObject.getString("businessType");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,businessTypeConf:{}",businessTypeConf);
            if(!StringUtil.isBlank(businessTypeConf)){
                String[] businessTypeArr = businessTypeConf.split(SEPARATOR_COMMA);
                List<Integer> businessTypeList=new ArrayList();
                for (String businessType : businessTypeArr) {
                    businessTypeList.add(Integer.valueOf(businessType));
                }
                diagOrderListParam.setAcceptBusinessType(businessTypeList);
            }

            //问诊状态
            String diagnoseStatusConf = pageSourceObject.getString("diagnoseStatus");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,diagnoseStatusConf:{}",diagnoseStatusConf);
            if(!StringUtil.isBlank(diagnoseStatusConf)){
                String[] diagnoseStatusArr = diagnoseStatusConf.split(SEPARATOR_COMMA);
                List<Integer> diagnoseStatusList=new ArrayList();
                for (String diagnoseStatus : diagnoseStatusArr) {
                    diagnoseStatusList.add(Integer.valueOf(diagnoseStatus));
                }
                diagOrderListParam.setAcceptDiagnoseStatus(diagnoseStatusList);
            }

            //取消状态
            String cancelStatusConf = pageSourceObject.getString("cancelStatus");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,cancelStatusConf:{}",cancelStatusConf);
            if(!StringUtil.isBlank(cancelStatusConf)){
                String[] cancelStatusArr = cancelStatusConf.split(SEPARATOR_COMMA);
                List<Integer> cancelStatusList=new ArrayList();
                for (String cancelStatus : cancelStatusArr) {
                    cancelStatusList.add(Integer.valueOf(cancelStatus));
                }
                diagOrderListParam.setAcceptCancelStatus(cancelStatusList);
            }

            //支付状态
            String payStatusConf = pageSourceObject.getString("payStatus");
            logger.info("DiagOrderListServiceImpl->setDiagListAcceptConfig,payStatusConf:{}",payStatusConf);
            if(!StringUtil.isBlank(payStatusConf)){
                String[] payStatusArr = payStatusConf.split(SEPARATOR_COMMA);
                List<Integer> payStatusList=new ArrayList();
                for (String payStatus : payStatusArr) {
                    payStatusList.add(Integer.valueOf(payStatus));
                }
                diagOrderListParam.setAcceptPayStatus(payStatusList);
            }
        }catch (Throwable e){
            logger.error("DiagOrderListServiceImpl->setDiagListAcceptConfig,cause error", e);
        }
    }

    /**
     * 会话列表未读小红点入参查询
     */
    private void paramCheckForSessionListUnReadQuery(SessionListUnReadQuery sessionListUnReadQuery) {
        if (Objects.isNull(sessionListUnReadQuery)) {
            logger.info("OrderListServiceImpl#paramCheckForSessionListUnReadQuery -> 参数为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(sessionListUnReadQuery.getUserPin())) {
            logger.info("OrderListServiceImpl#paramCheckForSessionListUnReadQuery -> pin为空");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        if (!Objects.equals(1, sessionListUnReadQuery.getType()) && !Objects.equals(2, sessionListUnReadQuery.getType())) {
            logger.info("OrderListServiceImpl#paramCheckForSessionListUnReadQuery -> type值非法");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (CollectionUtil.isEmpty(sessionListUnReadQuery.getTenantTypeList())) {
            logger.info("OrderListServiceImpl#paramCheckForSessionListUnReadQuery -> 租户列表为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    /**
     * 问诊单列表未读小红点入参查询
     */
    private void paramCheckForDiagListUnread(DiagListUnreadQuery diagListUnreadQuery) {
        if (Objects.isNull(diagListUnreadQuery)) {
            logger.info("OrderListServiceImpl#paramCheckForDiagListUnread -> 参数为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isBlank(diagListUnreadQuery.getUserPin())) {
            logger.info("OrderListServiceImpl#paramCheckForDiagListUnread -> pin为空");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        if (CollectionUtil.isEmpty(diagListUnreadQuery.getTenantTypeList())) {
            logger.info("OrderListServiceImpl#paramCheckForDiagListUnread -> 租户列表为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    /**
     * 构建未读数查询入参
     */
    private IMUnReadParamDTO buildIMUnReadParamDTO(SessionListUnReadQuery sessionListUnReadQuery) {
        IMUnReadParamDTO imUnReadParamDTO = new IMUnReadParamDTO();
        imUnReadParamDTO.setApp("TO_PATIENT");
        imUnReadParamDTO.setPin(sessionListUnReadQuery.getUserPin());
        ArrayList<TenantAddressBookDTO> tenantTypes = new ArrayList<>();
        for (String item : sessionListUnReadQuery.getTenantTypeList()) {
            TenantAddressBookDTO tenantAddressBookDTO = new TenantAddressBookDTO();
            tenantAddressBookDTO.setTenant(item);
            tenantTypes.add(tenantAddressBookDTO);
        }
        imUnReadParamDTO.setTenantTypes(tenantTypes);
        return imUnReadParamDTO;
    }

    /**
     * 构建未读详情查询入参
     */
    private IMQueryParamDTO buildIMQueryParamDTO(SessionListUnReadQuery sessionListUnReadQuery) {
        IMQueryParamDTO imQueryParamDTO = new IMQueryParamDTO();
        imQueryParamDTO.setApp("TO_PATIENT");
        imQueryParamDTO.setPin(sessionListUnReadQuery.getUserPin());
        imQueryParamDTO.setTenantTypes(sessionListUnReadQuery.getTenantTypeList());
        imQueryParamDTO.setStartNum(0);
        imQueryParamDTO.setEndNum(200);
        imQueryParamDTO.setUnreadFlag(true);
        return imQueryParamDTO;
    }

    /**
     * 构建未读详情查询入参
     */
    private IMQueryParamDTO buildIMQueryParamDTO(DiagListUnreadQuery diagListUnreadQuery) {
        IMQueryParamDTO imQueryParamDTO = new IMQueryParamDTO();
        imQueryParamDTO.setApp("TO_PATIENT");
        imQueryParamDTO.setPin(diagListUnreadQuery.getUserPin());
        imQueryParamDTO.setTenantTypes(diagListUnreadQuery.getTenantTypeList());
        imQueryParamDTO.setStartNum(0);
        imQueryParamDTO.setEndNum(200);
        imQueryParamDTO.setUnreadFlag(true);
        return imQueryParamDTO;
    }

    /**
     * 构建会话列表未读小红点返回结果
     */
    private SessionListUnreadDTO buildResultSessionListUnreadDTO(Long allUnReadNum, List<CurrentContentDTO> currentContentDTOList) {
        SessionListUnreadDTO sessionListUnreadDTO = new SessionListUnreadDTO();
        if (Objects.nonNull(allUnReadNum)) {
            sessionListUnreadDTO.setTotalRedNum(allUnReadNum);
        }
        if (CollectionUtil.isNotEmpty(currentContentDTOList)) {
            long totalUnReadNum = 0L;
            List<SessionUnreadDTO> sessionUnreadDTOList = new ArrayList<>();
            for (CurrentContentDTO item : currentContentDTOList) {
                SessionUnreadDTO sessionUnreadDTO = transformCurrentContentDTOToSessionUnreadDTO(item);
                if (Objects.nonNull(sessionUnreadDTO)) {
                    totalUnReadNum += Objects.isNull(item.getUnReadNum()) ? 0 : item.getUnReadNum();
                    sessionUnreadDTOList.add(sessionUnreadDTO);
                }
            }
            sessionListUnreadDTO.setTotalRedNum(totalUnReadNum);
            sessionListUnreadDTO.setPatientDoctorUnreadOneDTOList(sessionUnreadDTOList);
        }
        Integer configPollingRate = 5;
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_UN_READ_POINT_POLLING_RATE_CONF, "");
        JSONObject jsonConfig = JsonUtil.parseObject(stringConfig);
        if (Objects.nonNull(jsonConfig)) {
            configPollingRate = jsonConfig.getInteger("sessionListUnread");
        }
        sessionListUnreadDTO.setPollingRate(configPollingRate);
        return sessionListUnreadDTO;
    }

    /**
     * 会话列表小红点-将诊中返回实体转换为前台返回实体
     */
    private SessionUnreadDTO transformCurrentContentDTOToSessionUnreadDTO(CurrentContentDTO currentContentDTO) {
        if (Objects.nonNull(currentContentDTO) && Objects.nonNull(currentContentDTO.getRelationId())) {
            SessionUnreadDTO sessionUnreadDTO = new SessionUnreadDTO();
            sessionUnreadDTO.setPatientId(currentContentDTO.getPid());
            sessionUnreadDTO.setDoctorPin(currentContentDTO.getDpin());
            sessionUnreadDTO.setRedNum(Objects.isNull(currentContentDTO.getUnReadNum()) ? 0 : currentContentDTO.getUnReadNum());
            sessionUnreadDTO.setChatTime(currentContentDTO.getCurrentTime());
            sessionUnreadDTO.setRolePrefix(currentContentDTO.getPrefix());
            sessionUnreadDTO.setLastContent(currentContentDTO.getCurrentContent());
            try {
                sessionUnreadDTO.setPatientDoctorUniqueId(SignUtil.getMD5HexString(currentContentDTO.getPid() + "#" + currentContentDTO.getDpin()));
            } catch (Exception e) {
                logger.error("OrderListServiceImpl#transformCurrentContentDTO -> getMD5HexString has error", e);
            }
            sessionUnreadDTO.setRelationId(String.valueOf(currentContentDTO.getRelationId()));
            return sessionUnreadDTO;
        }
        return null;
    }

    /**
     * 构建问诊单列表未读小红点返回结果
     */
    private DiagListUnreadDTO buildResultDiagListUnreadDTO(List<CurrentContentDTO> currentContentDTOList) {
        DiagListUnreadDTO diagListUnreadDTO = new DiagListUnreadDTO();
        if (CollectionUtil.isNotEmpty(currentContentDTOList)) {
            long totalUnReadNum = 0L;
            List<DiagUnreadDTO> diagUnreadDTOList = new ArrayList<>();
            for (CurrentContentDTO item : currentContentDTOList) {
                DiagUnreadDTO diagUnreadDTO = transformCurrentContentDTOToDiagUnreadDTO(item);
                if (Objects.nonNull(diagUnreadDTO) && Objects.nonNull(diagUnreadDTO.getUnReadMesNum()) && diagUnreadDTO.getUnReadMesNum() > 0) {
                    totalUnReadNum += item.getUnReadNum();
                    diagUnreadDTOList.add(diagUnreadDTO);
                }
            }
            diagListUnreadDTO.setUnReadMesCount(totalUnReadNum);
            diagListUnreadDTO.setUnReadDiagMesList(diagUnreadDTOList);
        }
        Integer configPollingRate = 10;
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_UN_READ_POINT_POLLING_RATE_CONF, "");
        JSONObject jsonConfig = JsonUtil.parseObject(stringConfig);
        if (Objects.nonNull(jsonConfig)) {
            configPollingRate = jsonConfig.getInteger("diagListUnread");
        }
        diagListUnreadDTO.setPollingRate(configPollingRate);
        return diagListUnreadDTO;
    }

    /**
     * 问诊单列表小红点-将诊中返回实体转换为前台返回实体
     */
    private DiagUnreadDTO transformCurrentContentDTOToDiagUnreadDTO(CurrentContentDTO currentContentDTO) {
        if (Objects.nonNull(currentContentDTO) && Objects.nonNull(currentContentDTO.getDiagId())) {
            DiagUnreadDTO diagUnreadDTO = new DiagUnreadDTO();
            diagUnreadDTO.setDiagId(currentContentDTO.getDiagId());
            diagUnreadDTO.setUnReadMesNum(Objects.isNull(currentContentDTO.getUnReadNum()) ? 0 : currentContentDTO.getUnReadNum());
            diagUnreadDTO.setLastContent(currentContentDTO.getCurrentContent());
            return diagUnreadDTO;
        }
        return null;
    }
}