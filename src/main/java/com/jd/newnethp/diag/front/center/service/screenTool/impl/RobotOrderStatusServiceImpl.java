package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.trade.center.export.core.enums.PatientDiagStatusEnum;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.BatchDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugInformationDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class RobotOrderStatusServiceImpl implements RobotOrderStatusService {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Autowired
    private PatientExportRpc patientExportRpc;

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    /**
     * 试金石
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private VegaService vegaService;


    @Override
    public Boolean isUserBuySkuInDays(RobotOrderStatusParam param) {
        if (Objects.isNull(param)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        log.info("RobotOrderStatusServiceImpl#checkSkuOrderStatus param:{}", JsonUtil.toJSONString(param));
        if (StringUtil.isEmpty(param.getPin()) || Objects.isNull(param.getSkuId())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        //判断购后逻辑，如果非购后，返回false
        boolean isBuy = false;
        //判断是否购后
        BatchDrugQueryDTO queryDTO = new BatchDrugQueryDTO();
        queryDTO.setSkuIdSet(new HashSet<>(Collections.singletonList(param.getSkuId())));
        queryDTO.setQueryTextField(false);
        queryDTO.setPipelineGet(true);
        //单次最多20个sku
        List<DrugInformationDTO> drugInfoDTOS = bpDrugInfoExportRpc.batchQueryDrugInfo(queryDTO);
        if (CollectionUtil.isNotEmpty(drugInfoDTOS) && StringUtil.isNotEmpty(drugInfoDTOS.get(0).getGenericName())) {
            String drugNameKey = String.format(ChatbotCacheKeyConstants.CHATBOT_USER_SKU_DRUG_ORDER_KEY_TEMPLATE, param.getPin(), drugInfoDTOS.get(0).getGenericName());
            log.info("RobotOrderStatusServiceImpl#checkSkuOrderStatus drugNameKey:{}", drugNameKey);
            if (StringUtil.isNotEmpty(jimRedisService.get(drugNameKey))) {
                isBuy = true;
            }
        }
        return isBuy;
    }

    @Override
    public Boolean isShowInPreInquiryNewPage(RobotOrderStatusParam param) {
        //判断是否有进行中订单、判断是购后
        if (Objects.isNull(param)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        log.info("RobotOrderStatusServiceImpl#checkSkuOrderStatus param:{}", JsonUtil.toJSONString(param));
        if (StringUtil.isEmpty(param.getPin()) || Objects.isNull(param.getSkuId())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Boolean userBuySkuInDays = isUserBuySkuInDays(param);
        if (!userBuySkuInDays) {
            return false;
        }
        //如果有进行中或者待接诊的订单，返回false
        QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
        queryPatientDiagParam.setUserPin(param.getPin());
        queryPatientDiagParam.setType(4);
        Map<String, Object> extParamMap = new HashMap<>();
        extParamMap.put("diagStatusList", Arrays.asList(PatientDiagStatusEnum.UN_REPLY.getStatus(), PatientDiagStatusEnum.REPLIED.getStatus()));
        queryPatientDiagParam.setExtraParams(extParamMap);
        List<Map<String, Object>> maps = patientExportRpc.queryDiagInfoList(queryPatientDiagParam);
        if (CollectionUtil.isNotEmpty(maps)) {
            for (Map<String, Object> diagMap : maps) {
                if (diagMap.containsKey("innerBusinessData")) {
                    Object bizDataObj = diagMap.get("innerBusinessData");
                    if (Objects.nonNull(bizDataObj)) {
                        JSONObject bizDataJson = JsonUtil.parseObject(diagMap.get("innerBusinessData").toString());
                        if (bizDataJson.containsKey("submitDrugSkuId") && bizDataJson.containsKey("businessScene")) {
                            if (bizDataJson.getInteger("businessScene") == 297 && param.getSkuId().equals(bizDataJson.getLong("submitDrugSkuId"))) {
                                return false;
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * @param skuId
     * @param channel 1商详17买后必看
     * @return
     */
    @Override
    public String getDrugPreInquiryUrl(String skuId, Integer channel, boolean appendPageFrom) {
        try {
            AdviceParamDTO paramDTO = new AdviceParamDTO();
            paramDTO.setConfigType(1);
            paramDTO.setMaterial(skuId);
            paramDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            paramDTO.setChannel(channel);
            AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(paramDTO);
            if (Objects.nonNull(adviceAssociateDTO)) {
                String url = "https://m.healthjd.com/s/preInquiryNew?hy_entry=ChatBot_Nutritionist&drugskuId=" + skuId;
                if(appendPageFrom) {
                    if (channel == 1) {
                        url += "&pageFrom=PharmacistBot";
                    }
                    if (channel == 17) {
                        url += "&pageFrom=AfterBuy";
                    }
                }
                url += "&inquiryGuideScene=12";
                if (Objects.nonNull(adviceAssociateDTO.getConfigId())) {
                    url += "&configId=" + adviceAssociateDTO.getConfigId();
                }
                if (Objects.nonNull(adviceAssociateDTO.getConfigType())) {
                    url += "&configType=" + adviceAssociateDTO.getConfigType();
                }
                if (Objects.nonNull(adviceAssociateDTO.getMaterial())) {
                    url += "&material=" + adviceAssociateDTO.getMaterial();
                }
                return url;
            }
        } catch (Exception e) {
            log.error("RobotOrderStatusServiceImpl->getDrugPreInquiryUrl,error", e);
        }
        return null;
    }


    /**
     * 核心逻辑： 主要是判断购前的试金石逻辑
     * @param param
     * @return
     */
    @Override
    public RobotOrderStatusDTO showInPreInquiryNewPage(RobotOrderStatusParam param) {
        log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage param={}",JsonUtil.toJSONString(param));
        RobotOrderStatusDTO robotOrderStatusDTO=new RobotOrderStatusDTO();
        robotOrderStatusDTO.setCode(1);
        // true是购后 false是购前
        Boolean isBuyAfter = isShowInPreInquiryNewPage(param);
        log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage.isShowInPreInquiryNewPage.isBuyAfter={}",isBuyAfter);
        if (isBuyAfter){
            robotOrderStatusDTO.setCode(2);
            return robotOrderStatusDTO;
        }
        Long skuId = param.getSkuId();
        // 处理购前逻辑
        // 这个有个灰度逻辑.避免上线过程期间有问题
        boolean  useNewBlackStrategy = duccUtil.getBooleanConfig(DuccResource.SCREENTOOL_CONFIG, "ai_chatbot_use_new_skuId_black_config",false);
        log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage -> run  useNewBlackStrategy={}", useNewBlackStrategy);
        if (useNewBlackStrategy){
            // 先查询药品，如果药品Id是黑名单则走真人
            Map<String,Object>  paramMap =new HashMap<>();
            paramMap.put("skuId",skuId);
            boolean  isBlackSkuId = (boolean) vegaService.executeScript("RobotPharmacistSkuIdBlackListVega", paramMap);
            log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage -> run  isBlackSkuId={}", isBlackSkuId);
            if (isBlackSkuId){
                log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage skuId命中skuId配置的黑名单 skuId={}",skuId);
                return robotOrderStatusDTO;
            }
        }else {
            String skuIdBlackConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "ai_chatbot_black_skuId_config");
            if (StringUtil.isNotBlank(skuIdBlackConfig)){
                List<Long>  blackIdList = JsonUtil.parseArray(skuIdBlackConfig,Long.class);
                if (blackIdList.contains(skuId)){
                    log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage skuId命中sku配置的黑名单");
                    return robotOrderStatusDTO;
                }
            }
        }

        // 2:获取类目配置,如果类目配置为空，则走真人
        String skuCidConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "ai_chatbot_pharmacist_sku_cid_config");
        if (StringUtil.isBlank(skuCidConfig)){
            log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage 配置的类目配置为空");
            return robotOrderStatusDTO;
        }

        // 3:查询商品信息获取商品类目，如果三级类目在提供的类目配置中，则走试金石，命中试金石-》智能 否则：真人；如果不在配置的类目中：则直接真人
        List<String> skuList = new ArrayList<>();
        skuList.add(String.valueOf(skuId));
        Map<String, ProductInfo> productInfoBySkuId = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
        if (CollectionUtils.isEmpty(productInfoBySkuId) || productInfoBySkuId.get(String.valueOf(skuId))==null){
            log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage skuId没有查询到商品信息 返回真人逻辑");
            return robotOrderStatusDTO;
        }
        ProductInfo productInfo =productInfoBySkuId.get(String.valueOf(skuId));
        Integer cid3= productInfo.getCatid();
        if (Objects.isNull(cid3)){
            log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage skuId没有查询到cid3信息 skuId={}",skuId);
            return robotOrderStatusDTO;
        }
        Map<String, Map<String, Object>> configMap = JsonUtil.parseObject(skuCidConfig, new TypeReference<Map<String, Map<String, Object>>>(){});
        Map<String, Object> map = configMap.getOrDefault("pharmacist_cid_" + cid3, null);
        if (CollectionUtils.isEmpty(map)){
            log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage skuId对应的类目不再配置中 skuId={},cid3={}",skuId,cid3);
            return robotOrderStatusDTO;
        }

        // 2025-03-24 产品要求 每个类目都是一个试金石
        String abTestName = (String) map.getOrDefault("experimentName", "pharmacistBeforeBuy");


        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(param.getPin(), abTestName, null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        log.info("RobotOrderStatusServiceImpl.showInPreInquiryNewPage 试金石结果 pin={}, skuId={},grayscaleResultBool={}",param.getPin(),skuId,grayscaleResultBool);
        if (grayscaleResultBool){
            robotOrderStatusDTO.setCode(3);
        }
        return robotOrderStatusDTO;
    }
}
