package com.jd.newnethp.diag.front.center.service.patient.inspection.impl;

import com.jd.fastjson.JSONObject;
import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;

import com.jd.newnethp.cps.center.export.dto.inspection.*;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.InspectionParamDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.InspectionPurchaseStatus;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.CommonBeanUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SignatureUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.InspectionInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.MedicalConsumption;
import com.jd.newnethp.diag.front.center.service.patient.inspection.InspectionService;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.CheckReportRpc;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectInspectRpc;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectionPackageRPC;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.InspectionRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.DiagOrderService;
import com.jd.newnethp.diag.man.center.export.enums.PayTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.constants.ExportConst;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.compatible.skurecommend.ServiceTypeMessageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.PhysicalDiagOrderResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.submit.StableDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.*;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.dto.DoctorServiceInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import io.swagger.models.auth.In;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

import static com.jd.newnethp.diag.patient.center.export.core.enums.DiagSubmitSceneEnum.REPORT;
import static com.jd.newnethp.diag.patient.center.export.core.enums.DiagSubmitSceneEnum.REPORT_FREE;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2020-09-27 10:57
 */
@Service
public class InspectionServiceImpl implements InspectionService {

    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * 小鸟快验体检报告解读的病情描述
     */
    private static final String INSPECTION_DISEASE_DESC = "以下是我的检查检验报告，请您帮我解读";

    /**
     * 医生端-检验单相关接口
     */
    @Autowired
    private InspectionRpc inspectionRpc;

    /**
     * 主站检验单相关接口
     */
    @Autowired
    private CheckReportRpc checkReportRpc;

    /**
     * 患者端-检验套餐详情接口
     */
    @Autowired
    private InspectionPackageRPC inspectionPackageRPC;
    @Resource
    com.jd.newnethp.diag.front.center.service.patient.base.BaseDataInfo BaseDataInfo;
    @Resource
    MedicalConsumption medicalConsumption;

    /**
     * DoctorInfoForSearchExportServiceRpc
     */
    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DiagOrderService diagOrderService;

    @Autowired
    private InspectInspectRpc inspectInspectRpc;

    @Override
    public InspectionAndSkuDTO getInspectionDetailAndSkuInfoList(Long inspectionSheetId, String loginPin) {
        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, inspectionSheetId={}", inspectionSheetId);
        List<Long> inspectionItemIds = new ArrayList<>();
        List<String> skuIds = new ArrayList<>();
        InspectionAndSkuDTO inspectionAndSkuDTO = new InspectionAndSkuDTO();
        InspectionInfoDTO inspectionInfoDTO = new InspectionInfoDTO();
        List<InspectionPackageDTO> inspectionPackageDTOS = new ArrayList<>();
        //构建接口参数

        QueryCheckGroupSkuParam queryCheckGroupSkuParam = new QueryCheckGroupSkuParam();
        queryCheckGroupSkuParam.setGroupNos(inspectionItemIds);

        //获取医生端检验单详情
        JsfClientInfo jsfClientInfo = new JsfClientInfo();
        JsfClientInfo info = JsfClientInfo.buildJsfClientInfo(FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), "newnethp-diag-front-center.InspectionServiceImpl.getInspectionDetailAndSkuInfoList", null);
        BeanUtil.copyProperties(info, jsfClientInfo);
        InspectionQueryParam param = new InspectionQueryParam();
        param.setInspectionSheetId(inspectionSheetId);
        com.jd.newnethp.cps.center.export.dto.inspection.InspectionInfoDTO inspection = inspectInspectRpc.getInspectionDetail(param, jsfClientInfo);
        //查询该患者pin是否是当前登录人
        if (!Objects.equals(inspection.getUserPin(), loginPin)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.UNSUPPORT_OPERATION);
        }

        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, inspection={}", JsonUtil.toJSONString(inspection));
        //如果详情接口返回空，不执行后续逻辑，直接返回
        if (inspection == null) {
            return inspectionAndSkuDTO;
        }
        //构建检验单详情对象
        buildInspectionInfoDTO(inspection, inspectionInfoDTO, inspectionItemIds);
        inspectionAndSkuDTO.setInspectionInfo(inspectionInfoDTO);
        //获取检验项对应sku信息
        List<CheckGroupDTO> checkGroups = checkReportRpc.queryCheckGroupByNo(queryCheckGroupSkuParam);
        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, checkGroups={}", JsonUtil.toJSONString(checkGroups));
        for (CheckGroupDTO checkGroup : checkGroups) {
            //获取检验套餐中skuId集合
            skuIds.add(checkGroup.getSkuNo());
        }
        //如果未获取到sku信息，直接返回
        if (skuIds.size() == 0) {
            return inspectionAndSkuDTO;
        }

        Map<String, Integer> map=new HashMap<>();
        if(inspection.getAreaLevelOne()!=null && inspection.getAreaLevelTwo()!=null){
            //查是否有货
            map = medicalConsumption.checkInspectionIsInStock(skuIds, inspection.getAreaLevelOne().intValue(), inspection.getAreaLevelTwo().intValue());
            logger.info("InspectionServiceImpl-->checkInspectionIsInStock, map={}", JsonUtil.toJSONString(map));
        }
        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, map={}", JsonUtil.toJSONString(map));
        //换取Cps推广链接      scenceCode:1 商品推荐 2 推广链接 3 文字链 4 医生主页 5 检验单
        Map<String, String> mapurl = BaseDataInfo.queryCpsUrlList(skuIds, "5", inspection.getDiagId(), inspection.getCreatorPin(), "JD8888");

        //根据sku获取检验套餐商品信息
        List<ServiceTypeMessageDTO> serviceTypeMessages = inspectionPackageRPC.getInspectionPackageDetails(skuIds);
        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, serviceTypeMessages={}", JsonUtil.toJSONString(serviceTypeMessages));
        for (ServiceTypeMessageDTO serviceTypeMessage : serviceTypeMessages) {
            InspectionPackageDTO inspectionPackageDTO = new InspectionPackageDTO();
            BeanUtils.copyProperties(serviceTypeMessage, inspectionPackageDTO);
            //返参添加是否有货状态
            Integer serviceStatus =1;
            if(!CollectionUtils.isEmpty(map)){
                logger.info("InspectionServiceImpl--> map={}", JsonUtil.toJSONString(map));
                logger.info("InspectionServiceImpl--> sku={},serviceStatus={}", inspectionPackageDTO.getSku(),map.get(inspectionPackageDTO.getSku()));
                serviceStatus = map.get(inspectionPackageDTO.getSku());
            }
            inspectionPackageDTO.setServiceStatus(serviceStatus);
            //返参添加url链接
            if(!CollectionUtils.isEmpty(mapurl)){
                String url = mapurl.get(inspectionPackageDTO.getSku());
                inspectionPackageDTO.setUrl(url);
            }
            inspectionPackageDTOS.add(inspectionPackageDTO);
        }
        inspectionAndSkuDTO.setSkuInfoList(inspectionPackageDTOS);
        logger.info("InspectionServiceImpl-->getInspectionDetailAndSkuInfoList, inspectionAndSkuDTO={}", JsonUtil.toJSONString(inspectionAndSkuDTO));
        return inspectionAndSkuDTO;
    }

    /*private InspectionDTO getInspection(Long inspectionSheetId) {

        List<InspectionItemDTO> itemDTOS = new ArrayList<>();
        for (com.jd.newnethp.cps.center.export.dto.inspection.InspectionItemDTO dto : inspectionItemDTOS) {
            InspectionItemDTO itemDTO = new InspectionItemDTO();
            List<com.jd.newnethp.cps.center.export.dto.inspection.InspectionItemDetailDTO> itemDetailList = dto.getInspectionItemDetailList();
            List<InspectionItemDetailDTO> detailDTOS = CommonBeanUtil.copyListProperties(InspectionItemDetailDTO.class, itemDetailList);
            itemDTO.setInspectionItemDetailList(detailDTOS);
            BeanUtil.copyProperties(dto, itemDTO);
        }

        List<CheckGroupSearchDTO> checkGroupSearchDTOS = inspectionCps.getCheckGroupSearchDTOS();
        List<com.jd.nethp.doctor.side.front.export.inspection.dto.CheckGroupSearchDTO> searchDTOS =
                CommonBeanUtil.copyListProperties(com.jd.nethp.doctor.side.front.export.inspection.dto.CheckGroupSearchDTO.class, checkGroupSearchDTOS);
        InspectionDTO inspection = new InspectionDTO();
        BeanUtil.copyProperties(inspectionCps, inspection);
        inspection.setInspectionItemDTOS(itemDTOS);
        inspection.setCheckGroupSearchDTOS(searchDTOS);


        return inspection;
    }*/

    /**
     * 小鸟快验体检检验单报告解读定向下单
     *
     * @param userPin
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.inspection.impl.InspectionServiceImpl.submitOrder", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PhysicalDiagOrderResult submitOrder(String userPin, InspectionParamDTO param) {
        logger.info("InspectionServiceImpl-->submitOrder,userPin:{}, param:{}", userPin, JsonUtil.toJSONString(param));
        Boolean validateSignature = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_VALIDATE_SIGNATURE_KEY, false);

        //参数签名校验
        if (validateSignature) {
            String token = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_SIGNATURE_TOKEN_KEY);
            String paramStr = String.format("orderId=%s&patientId=%s", param.getOrderId(), param.getPatientId());
            String signatureStr = SignatureUtil.getSignatureStr(token, paramStr);
            logger.info("InspectionServiceImpl-->submitOrder,signatureStr:{}", signatureStr);

            if (!signatureStr.equals(param.getSignature())) {

                logger.error("InspectionServiceImpl-->submitOrder, 参数签名校验失败");
                throw BusinessException.asBusinessException(BusinessErrorCode.INVALID_SIGN_VALUE);
            }
        }

        //查找是否存在该订单相应的问诊单
        String businessId = ExportConst.INSPECTION_BUSINESS_ID_PREFIX + param.getOrderId();
        DiagInfoDTO nethpDiagInfo = inspectionPackageRPC.getNethpDiagInfoByBusinessId(businessId, userPin);

        //检验单二期逻辑开关 true新逻辑 false老逻辑
//        Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_SWITCH, true);
        Long productId = null;
        StableDiagOrderExportParam stableDiagOrderExportParam = null;
        DiagOrderParam diagOrderParam = null;
//        if (flag) {
            //检验单二期新增逻辑，构建新的提单接口入参
            diagOrderParam = buildNewSubmitParam(userPin, param);
            productId = diagOrderParam.getProductId();
//        } else {
//            stableDiagOrderExportParam = buildSubmitParam(userPin, param);
//            productId = stableDiagOrderExportParam.getProductId();
//        }

        if (Objects.nonNull(nethpDiagInfo)) {
            PhysicalDiagOrderResult physicalDiagOrderResult = new PhysicalDiagOrderResult();

            physicalDiagOrderResult.setDiagId(nethpDiagInfo.getPlatformDiagId());
            physicalDiagOrderResult.setOrderId(nethpDiagInfo.getOrderId());
            physicalDiagOrderResult.setNeedMoney(Double.valueOf(0));

            //跳转页面 0预问诊页/假IM待接诊页（非定向二次进入） 1IM页 2极速问诊页
            Integer directive = 0;
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(nethpDiagInfo.getInnerBusinessData(), InnerBusinessData.class);

            if (innerBusinessData != null && BusinessSceneEnum.INSPECTION_DIRECTIVE.getType().equals(innerBusinessData.getBusinessScene())) {
                directive = 1;
                //检验单二期新增逻辑，定向单没有医生服务则跳转到极速问诊页
                if (Objects.isNull(productId)) {
                    directive = 2;
                }
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(nethpDiagInfo.getDiagnoseStatus())
                    || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(nethpDiagInfo.getCancelStatus())
                    || CancelStatusEnum.CANCELED.getCancelStatus().equals(nethpDiagInfo.getCancelStatus())) {
                //检验单二期新增逻辑，问诊状态是【问诊结束】或者取消状态为【取消中】或者【已取消】的进入极速问诊页
                directive = 2;
            }

            physicalDiagOrderResult.setDirective(directive);
            return physicalDiagOrderResult;
        }

        //未找到医生正常返回，不抛异常
        if (Objects.isNull(productId)) {
            logger.info("InspectionServiceImpl-->submitOrder, no doctor service find");
            PhysicalDiagOrderResult physicalDiagOrderResult = new PhysicalDiagOrderResult();

            physicalDiagOrderResult.setDiagId(0L);
            physicalDiagOrderResult.setOrderId(0L);
            physicalDiagOrderResult.setNeedMoney(Double.valueOf(0));
            physicalDiagOrderResult.setDirective(0);

            return physicalDiagOrderResult;
        }

        try {
//            if (flag) {
                //检验单二期新增逻辑，改成新的交易下单接口
                DiagOrderSubmitDTO diagOrderSubmitResult = diagOrderService.submitOrder(diagOrderParam);
                PhysicalDiagOrderResult result = buildPhysicalResult(diagOrderSubmitResult);
                logger.info("InspectionServiceImpl-->submitOrder|result:{}", JsonUtil.toJSONString(result));
                return result;
//            } else {
//                DiagOrderSubmitResult diagOrderSubmitResult = inspectionPackageRPC.submitOrder(stableDiagOrderExportParam);
//                PhysicalDiagOrderResult physicalDiagOrderResult = new PhysicalDiagOrderResult();
//                physicalDiagOrderResult.setDiagId(diagOrderSubmitResult.getDiagId());
//                physicalDiagOrderResult.setOrderId(diagOrderSubmitResult.getOrderId());
//                physicalDiagOrderResult.setNeedMoney(Double.valueOf(diagOrderSubmitResult.getWhatYouWant().get("needMoney") + ""));
//                physicalDiagOrderResult.setDirective(1);
//                return physicalDiagOrderResult;
//            }
        } catch (BusinessException e) {
            //下单失败,有该医生进行中的问诊
            if (e.getErrorCode().getCode().equals("201078")) {

                logger.info("InspectionServiceImpl-->submitOrder, 有该医生进行中的问诊");
                PhysicalDiagOrderResult physicalDiagOrderResult = new PhysicalDiagOrderResult();

                physicalDiagOrderResult.setDiagId(0L);
                physicalDiagOrderResult.setOrderId(0L);
                physicalDiagOrderResult.setNeedMoney(Double.valueOf(0));
                physicalDiagOrderResult.setDirective(0);

                return physicalDiagOrderResult;
            }

            throw e;
        }
    }

    private DiagOrderParam buildNewSubmitParam(String userPin, InspectionParamDTO param) {
        DiagOrderParam diagOrderParam = new DiagOrderParam();
        diagOrderParam.setUserPin(userPin);
        diagOrderParam.setChannel(param.getChannel());
        diagOrderParam.setSource(OrderSourceEnum.JINGDONG.getId());
        diagOrderParam.setPayType(PayTypeEnum.OnlinePayment.getPayType());
        diagOrderParam.setPatientId(param.getPatientId());
        diagOrderParam.setDiseaseDesc(INSPECTION_DISEASE_DESC);
        diagOrderParam.setProductId(getDoctorServiceSkuId(param));
        diagOrderParam.setBusinessScene(BusinessSceneEnum.INSPECTION_DIRECTIVE.getType().toString());
        //扩展信息
        JSONObject extendData = new JSONObject();
        extendData.put("businessScene", BusinessSceneEnum.INSPECTION_DIRECTIVE.getType());
        extendData.put(ExportConst.INSPECTION_ITEM_ID_LIST, param.getInspectionItemIdList());
        extendData.put(ExportConst.INSPECTION_REPORT_ID_LIST, param.getReportIdList());
        diagOrderParam.setBusinessExtendData(extendData.toJSONString());
        extendData.put("businessId", ExportConst.INSPECTION_BUSINESS_ID_PREFIX + param.getOrderId());
        diagOrderParam.setParamExtendData(extendData.toJSONString());
        return diagOrderParam;
    }

    /**
     * 构造提单参数
     *
     * @param userPin
     * @param param
     * @return
     */
    private StableDiagOrderExportParam buildSubmitParam(String userPin, InspectionParamDTO param) {
        StableDiagOrderExportParam stableDiagOrderExportParam = new StableDiagOrderExportParam();
        stableDiagOrderExportParam.setUserPin(userPin);
        stableDiagOrderExportParam.setChannel(param.getChannel());
        stableDiagOrderExportParam.setSource(OrderSourceEnum.JINGDONG.getId());
        stableDiagOrderExportParam.setPayType(PayTypeEnum.OnlinePayment.getPayType());

        //患者相关信息
        Long patientId = param.getPatientId();
        PatientInfoDetailDTO patientInfoDetailDTO = inspectionPackageRPC.getPatientDetailInfo(userPin, patientId);

        if (patientInfoDetailDTO == null) {
            logger.error("InspectionServiceImpl-->buildSubmitParam, no patient info find");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        stableDiagOrderExportParam.setPatientId(patientId);
        stableDiagOrderExportParam.setPatientName(patientInfoDetailDTO.getPatientName());
        stableDiagOrderExportParam.setDiseaseDesc(INSPECTION_DISEASE_DESC);

        //医生服务SKU
        Long skuId = getDoctorServiceSkuId(param);
        stableDiagOrderExportParam.setProductId(skuId);

        //扩展信息
        JSONObject extendData = new JSONObject();
        extendData.put("businessScene", BusinessSceneEnum.INSPECTION_DIRECTIVE.getType());
        extendData.put(ExportConst.INSPECTION_ITEM_ID_LIST, param.getInspectionItemIdList());
        extendData.put(ExportConst.INSPECTION_REPORT_ID_LIST, param.getReportIdList());
        stableDiagOrderExportParam.setExtendData(extendData.toJSONString());

        String businessId = ExportConst.INSPECTION_BUSINESS_ID_PREFIX + param.getOrderId();
        stableDiagOrderExportParam.setBusinessId(businessId);
        return stableDiagOrderExportParam;
    }

    /**
     * 获取定向医生体检报告解读服务SKU
     *
     * @param param
     */
    private Long getDoctorServiceSkuId(InspectionParamDTO param) {
        Long skuId = null;

        try {
            Long patientId = param.getPatientId();
            List<Long> inspectionItemIdList = param.getInspectionItemIdList();

            if (CollectionUtil.isEmpty(inspectionItemIdList)) {
                logger.info("InspectionServiceImpl-->getDoctorServiceSkuId,检验项 id 列表为空，无法匹配医生");
                return skuId;
            }

            com.jd.nethp.doctor.side.front.export.inspection.dto.InspectionDTO recentInspection = inspectionRpc.getRecentInspection(inspectionItemIdList, patientId);

            //定位到医生的报告解读服务，ServiceType：1，BusinessType：0，SceneCode：physicalReportBasic
            Long doctorId = recentInspection.getDoctorId();
            Integer serviceType = ServiceTypeEnum.IMAGE_TEXT.getId();
            List<Integer> businessTypeList = Arrays.asList(BusinessTypeEnum.COMMON.getType());
            DoctorInfoDetailDTO doctorInfoDetailDTO = doctorInfoForSearchExportServiceRpc.queryDoctorDetail(doctorId, serviceType, businessTypeList);
            Optional<DoctorServiceInfoDTO> doctorServiceInfoDTO = doctorInfoDetailDTO.getDoctorServiceInfoList().stream().filter(i -> i.getSceneCode().equals(REPORT_FREE.getMainDataCode())).findFirst();

            if (doctorServiceInfoDTO.isPresent()) {

                skuId = doctorServiceInfoDTO.get().getSkuId();
            }
        } catch (Exception e) {
            logger.error("InspectionServiceImpl-->getDoctorServiceSkuId,cause error", e);
        }

        return skuId;
    }

    /**
     * 构造体检提单结果
     *
     * @param diagOrderSubmitResult
     * @return
     */
    private PhysicalDiagOrderResult buildPhysicalResult(DiagOrderSubmitDTO diagOrderSubmitResult) {
        PhysicalDiagOrderResult physicalDiagOrderResult = new PhysicalDiagOrderResult();

        if (physicalDiagOrderResult != null) {

            physicalDiagOrderResult.setDiagId(diagOrderSubmitResult.getDiagId());
            physicalDiagOrderResult.setOrderId(diagOrderSubmitResult.getOrderId());
            physicalDiagOrderResult.setNeedMoney(Double.valueOf(diagOrderSubmitResult.getWhatYouWant().get("needMoney") + ""));
            physicalDiagOrderResult.setDirective(1);
        }

        return physicalDiagOrderResult;
    }

    /**
     * 构建检验单详情对象
     *
     * @param inspection
     * @param inspectionInfoDTO
     * @param inspectionItemIds
     */
    private void buildInspectionInfoDTO(com.jd.newnethp.cps.center.export.dto.inspection.InspectionInfoDTO inspection, InspectionInfoDTO inspectionInfoDTO, List<Long> inspectionItemIds) {
        if (Objects.equals(inspection.getTenantId(), TenantTypeEnum.JD_WEICAI.getCode())) {
            inspectionInfoDTO.setInterHospitalName("银发通互联网医院");
        }
        List<InspectionItemInfoDTO> inspectionItemInfoDTOS = new ArrayList<>();
        if (inspection.getInspectionItemDTOS() != null) {
            for (InspectionItemDTO inspectionItem : inspection.getInspectionItemDTOS()) {
                //获取检验单中“检验项”id集合
                inspectionItemIds.add(inspectionItem.getInspectionItemId());
                //检验项对象转换
                InspectionItemInfoDTO inspectionItemInfoDTO = new InspectionItemInfoDTO();
                BeanUtils.copyProperties(inspectionItem, inspectionItemInfoDTO);
                inspectionItemInfoDTOS.add(inspectionItemInfoDTO);
                //转换“检验细项”
                List<InspectionItemDetailInfoDTO> inspectionItemDetailInfoList = new ArrayList<>();
                inspectionItemInfoDTO.setInspectionItemDetailInfoList(inspectionItemDetailInfoList);
                if (inspectionItem.getInspectionItemDetailList() != null) {
                    for (InspectionItemDetailDTO inspectionItemDetail : inspectionItem.getInspectionItemDetailList()) {
                        InspectionItemDetailInfoDTO inspectionItemDetailInfo = new InspectionItemDetailInfoDTO();
                        //检验细项对象转换
                        BeanUtils.copyProperties(inspectionItemDetail, inspectionItemDetailInfo);
                        inspectionItemDetailInfoList.add(inspectionItemDetailInfo);
                    }
                }
            }
        }
        //检验单对象转换
        BeanUtils.copyProperties(inspection, inspectionInfoDTO);
        inspectionInfoDTO.setInspectionItemDTOS(inspectionItemInfoDTOS);

        //检验单二期逻辑，根据购买状态返回不同的跳转链接
        if (Objects.isNull(inspectionInfoDTO.getInspectionPurchaseStatus())) {
            inspectionInfoDTO.setInspectionPurchaseStatus(0);
        }
        String jumpLink = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_SERVICE_LINK, "");
        Map<String, String> jumpLinkMap = JsonUtil.parseObject(jumpLink, Map.class);
        if (MapUtils.isNotEmpty(jumpLinkMap) && Objects.nonNull(inspectionInfoDTO.getInspectionPurchaseStatus())) {
            String jumpUrl = jumpLinkMap.get(inspectionInfoDTO.getInspectionPurchaseStatus().toString());
            if (StringUtil.isBlank(jumpUrl)) {
                return;
            }
            logger.info("InspectionServiceImpl -> buildInspectionInfoDTO -> jumpUrl={}",jumpUrl);
            if (InspectionPurchaseStatus.SUBMIT_UNPAY_STATUS.getStatus().equals(inspectionInfoDTO.getInspectionPurchaseStatus())
                    || InspectionPurchaseStatus.PAID_STATUS.getStatus().equals(inspectionInfoDTO.getInspectionPurchaseStatus())) {
                jumpUrl = String.format(jumpUrl, inspectionInfoDTO.getInspectionSheetId(), inspectionInfoDTO.getInspectionOrderId());
            } else if (InspectionPurchaseStatus.UNSUBMIT_UNPAY_STATUS.getStatus().equals(inspectionInfoDTO.getInspectionPurchaseStatus())){
                jumpUrl = String.format(jumpUrl, inspectionInfoDTO.getInspectionSheetId());
            }
            inspectionInfoDTO.setInspectionServiceLink(jumpUrl);
        }

    }
}
