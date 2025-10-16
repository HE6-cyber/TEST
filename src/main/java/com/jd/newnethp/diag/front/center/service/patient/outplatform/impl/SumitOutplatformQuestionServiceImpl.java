package com.jd.newnethp.diag.front.center.service.patient.outplatform.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.image.common.ImageUpload;
import com.jd.image.model.ImageSource;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.BirthDayUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.outplatform.param.*;
import com.jd.newnethp.diag.front.center.service.patient.outplatform.SumitOutplatformQuestionService;
import com.jd.newnethp.diag.front.center.service.patient.outplatform.dto.BuildDiagOrderParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.QuickDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.UserCouponDetailDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.submit.StableDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.*;
import com.jd.newnethp.diag.patient.center.export.core.service.color.UserBaseInfoColorExport;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.QuickDiagOrderExport;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.StableDiagOrderExport;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DepartmentBaseDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.nethp.base.export.param.AffiliationDepartQueryParam;
import com.jd.pop.nethp.base.export.service.AffiliationDepartService;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.PatientInfoDTO;
import com.jd.pop.patient.client.domain.PatientInfoQueryParam;
import com.jd.pop.patient.client.service.PatientInfoManageService;
import com.jd.union.sdk.export.WidMappingExportService;
import com.jd.union.sdk.export.domain.UnionLoginParam;
import com.jd.union.sdk.export.domain.UnionLoginResult;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author wangchenglin13
 * @date 2020-06-16 11:05
 */
@Service
public class SumitOutplatformQuestionServiceImpl implements SumitOutplatformQuestionService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * quickDiagOrderExport
     */
    @Autowired
    private QuickDiagOrderExport quickDiagOrderExport;
    /**
     * stableDiagOrderExport
     */
    @Autowired
    private StableDiagOrderExport stableDiagOrderExport;
    /**
     * userBaseInfoColorExport
     */
    @Autowired
    private UserBaseInfoColorExport userBaseInfoColorExport;
    /**
     * 联合登录
     */
    @Autowired
    private WidMappingExportService widMappingExportService;
    /**
     * 获取医生信息
     */
    @Autowired
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    /**
     * duccUtil
     */
    @Autowired
    private DuccUtil duccUtil;
    /**
     * AffiliationDepartService
     */
    @Autowired
    private AffiliationDepartService affiliationDepartService;
    /**
     * 健康档案信息
     */
    @Autowired
    private PatientInfoManageService patientInfoManageService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private RedisLock redisLock;

    @Override
    public Result<DiagOrderSubmitResult> submitOutplatformQuestion(SubmitOutplatformQuestionParam submitOutplatformQuestionParam) {
        String questionId = submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId();
        String redisKey = "outplatform_Order_" + questionId;
        String redisLockKey = "outplatform_Order_Lock" + questionId;
        boolean islock = false;
        try {
            String redisOutformId = jimRedisService.get(redisKey);
            if (StringUtil.isBlank(redisOutformId)) {
                islock = redisLock.tryLock(redisLockKey, questionId, 10, TimeUnit.SECONDS);
                if (islock) {
                    // 提交问题
                    Result<DiagOrderSubmitResult> result = submitOrder(submitOutplatformQuestionParam);
                    //如果提交成功加入缓存3天
                    if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                        jimRedisService.setEx(redisKey, questionId, 3, TimeUnit.DAYS);
                    }
                    //如果发现已经提交过加入缓存3天
                    else if (AppBusinessErrorCode.EXIST_BUSINESSID.getCode().equals(result.getCode())) {
                        jimRedisService.setEx(redisKey, questionId, 3, TimeUnit.DAYS);
                    }
                    return result;
                } else {
                    logger.info("SumitOutplatformQuestionServiceImpl-->submitOutplatformQuestion 并发重复,OutplatformRedisKey={}", redisLockKey);
                    return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.EXIST_BUSINESSID);
                }
            } else {
                logger.info("SumitOutplatformQuestionServiceImpl-->submitOutplatformQuestion 重复的提交记录,RedisOutplatformId={}", redisOutformId);
                return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.EXIST_BUSINESSID);
            }
        } catch (BusinessException b) {
            logger.info("SumitOutplatformQuestionServiceImpl-->submitOutplatformQuestion error", b);
            return JsfResultUtil.buildJsfResult(b.getErrorCode());
        } catch (Throwable t) {
            logger.info("SumitOutplatformQuestionServiceImpl-->submitOutplatformQuestion error", t);
            return JsfResultUtil.buildJsfFaultResult();
        } finally {
            if (islock) {
                redisLock.unLock(redisLockKey);
            }
        }
    }

    /**
     * 提交问诊单
     *
     * @param submitOutplatformQuestionParam
     * @return
     */
    private Result<DiagOrderSubmitResult> submitOrder(SubmitOutplatformQuestionParam submitOutplatformQuestionParam) {
        BuildDiagOrderParam buildDiagOrderParam = new BuildDiagOrderParam();
        //补充提单数据（患者信息、疾病信息、科室信息）
        repairSubmitParams(submitOutplatformQuestionParam, buildDiagOrderParam);
        logger.info("submitOutplatformQuestion,submitOutplatformQuestionParam={},buildDiagOrderParam={}", JsonUtil.toJSONString(submitOutplatformQuestionParam), JsonUtil.toJSONString(buildDiagOrderParam));
        if (StringUtil.isEmpty(buildDiagOrderParam.getUserPin()) && StringUtil.isNotBlank(submitOutplatformQuestionParam.getOutPatientInfo().getPatientPhone())) {
            //账号判断
            Result<String> pinResult = userBaseInfoColorExport.getPinByMobile(buildDiagOrderParam.getPhone());
            logger.info("submitOutplatformQuestion->getPinByMobile返回结果,pinResult={}", JsonUtil.toJSONString(pinResult));
            if (pinResult != null
                    && BusinessErrorCode.SUCCESS.getCode().equals(pinResult.getCode())
                    && StringUtil.isNoneBlank(pinResult.getData())) {
                buildDiagOrderParam.setUserPin(pinResult.getData());
            }
        }
        if (StringUtil.isNotBlank(buildDiagOrderParam.getUserPin())) {
            //有京东pin，查用户组的 京东pin信息，创建健康档案
            hasJDPinHandle(submitOutplatformQuestionParam, buildDiagOrderParam);
        } else {
            //无京东pin，调用联合登录生成虚拟pin
            if (OrderSourceEnum.MINGYIHUI_DIAGNOSE.getId().equals(submitOutplatformQuestionParam.getSubsystemDiagSource())){
                buildDiagOrderParam.setUnionloginFrom(FrontConstant.UNIONLOGIN_FROM_MYH);
            }else if (OrderSourceEnum.SOUGOU_DIAG.getId().equals(submitOutplatformQuestionParam.getSubsystemDiagSource())){
                buildDiagOrderParam.setUnionloginFrom(FrontConstant.UNIONLOGIN_FROM_SG);
            }else {
                Map authBusinessModel = submitOutplatformQuestionParam.getOutExtendInfo().getAuthBusinessModel();
                Integer pinFrom = authBusinessModel == null ? null : (Integer) authBusinessModel.get("pinFrom");
                buildDiagOrderParam.setUnionloginFrom(pinFrom);
            }
            noJDPinHandle(submitOutplatformQuestionParam, buildDiagOrderParam);
        }
        //查询或新增患者信息(有手机号必须能生成健康档案，否则不允许提单)
        //新增校验手机号必须是数字
        if (StringUtil.isNotBlank(buildDiagOrderParam.getPhone()) && StringUtil.isNumeric(buildDiagOrderParam.getPhone())) {
            queryOrSavePatientInfo(submitOutplatformQuestionParam, buildDiagOrderParam);
        }
        logger.info("submitOutplatformQuestion,submitOutplatformQuestionParam={},buildDiagOrderParam={}", JsonUtil.toJSONString(submitOutplatformQuestionParam), JsonUtil.toJSONString(buildDiagOrderParam));
        //定向提单
        if (3 == submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType().intValue()) {
            StableDiagOrderExportParam stableDiagOrderExportParam = new StableDiagOrderExportParam();
            JsfResult<DoctorDiagDTO> jsfResult = doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(submitOutplatformQuestionParam.getOutDoctorInfo().getDoctorId(), ServiceTypeEnum.IMAGE_TEXT.getId(), BusinessTypeEnum.COMMON.getType());

            logger.info("submitOutplatformQuestion,doctorInfo={}", JsonUtil.toJSONString(jsfResult));
            Long productId = null;
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                DoctorDiagDTO resultData = jsfResult.getData();
                //新添加医生skuId
                for (DoctorSKUDTO doctorSKUDTO : resultData.getSkus()) {
                    if (doctorSKUDTO.getBusinessType().intValue() == BusinessTypeEnum.COMMON.getType().intValue()
                            && "basic".equals(doctorSKUDTO.getSceneCode())) {
                        productId = doctorSKUDTO.getSkuId();
                    }
                }
            }
            if (productId == null) {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
            }
            stableDiagOrderExportParam.setProductId(productId);
            //封装提单参数
            wrapperStableDiagOrderSubmitParam(submitOutplatformQuestionParam, buildDiagOrderParam, stableDiagOrderExportParam);
            logger.info("submitOutplatformQuestion,stableDiagOrderExportParam={}", JsonUtil.toJSONString(stableDiagOrderExportParam));
            return stableDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(null), stableDiagOrderExportParam, new UserCouponDetailDto());
        }
        //非定向提单
        if (1 == submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType().intValue() || 2 == submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType().intValue()) {
            QuickDiagOrderExportParam quickDiagOrderExportParam = new QuickDiagOrderExportParam();
            //封装提单参数
            wrapperQuickDiagOrderSubmitParam(submitOutplatformQuestionParam, buildDiagOrderParam, quickDiagOrderExportParam);
            logger.info("submitOutplatformQuestion,quickDiagOrderExportParam={}", JsonUtil.toJSONString(quickDiagOrderExportParam));
            return quickDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(null), quickDiagOrderExportParam, null);
        }
        return null;
    }

    public static void main(String[] args) {
        SubmitOutplatformQuestionParam submitOutplatformQuestionParam = new SubmitOutplatformQuestionParam();
        submitOutplatformQuestionParam.setSubsystemDiagSource(20);
        QuickDiagOrderExportParam quickDiagOrderExportParam = new QuickDiagOrderExportParam();
        BuildDiagOrderParam buildDiagOrderParam = new BuildDiagOrderParam();
        OutQuestionInfo outQuestionInfo = new OutQuestionInfo();
        outQuestionInfo.setChannelDiagId("问题id");
        outQuestionInfo.setContent("问题⽂字描述，⾄多200个汉字");
        outQuestionInfo.setQuestionType(1);
        outQuestionInfo.setPayAmount(1);

        OutPatientInfo outPatientInfo = new OutPatientInfo();
        outPatientInfo.setUserId("jd_42d3de6914536");
        outPatientInfo.setPatientName("徐恒");
        outPatientInfo.setPatientSex(1);
        outPatientInfo.setPatientAge(26);
        outPatientInfo.setPatientAgeMonth(26*12);
        outPatientInfo.setPatientAgeDay(26*365);
        outPatientInfo.setUserPin("jd_42d3de6914536");

        OutExtendInfo outExtendInfo = new OutExtendInfo();
        outExtendInfo.setSenceModel(1);
        outExtendInfo.setRfSystemId(16);
        outExtendInfo.setSupplierId("hyrzsg");
        outExtendInfo.setSupplierName("互医入驻搜狗");
        Map map = new HashMap();
        Map map1 = new HashMap();
        map1.put(1,1);
        map.put("coverSendPay",map1);
        map.put("mainDataCode","basic");
        map.put("serviceType",1);
        map.put("businessType",4);
        map.put("aresDiagSence",34);
        map.put("virtualDoctorId",21);
        map.put("pinFrom",-50);
        outExtendInfo.setAuthBusinessModel(map);

        List<PopRxDrugParam> popRxDrugParamList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PopRxDrugParam popRxDrugParam = new PopRxDrugParam();
            popRxDrugParam.setShopId("123");
            popRxDrugParam.setSkuId("123");
            popRxDrugParam.setShopType("2");
            popRxDrugParam.setDrugNum(1);
            popRxDrugParam.setSkuName("123");
            popRxDrugParamList.add(popRxDrugParam);

        }

        outExtendInfo.setPopRxDrugParamList(popRxDrugParamList);


        OutOrderInfo outOrderInfo = new OutOrderInfo();
        outOrderInfo.setChannelOrderId("订单id");
        outOrderInfo.setPayType(1);
        outOrderInfo.setPayAmount(1);







        submitOutplatformQuestionParam.setOutQuestionInfo(outQuestionInfo);
        submitOutplatformQuestionParam.setOutPatientInfo(outPatientInfo);
//        submitOutplatformQuestionParam.setOutDoctorInfo(outDoctorInfo);
        submitOutplatformQuestionParam.setOutExtendInfo(outExtendInfo);
        submitOutplatformQuestionParam.setOutOrderInfo(outOrderInfo);
        buildDiagOrderParam.setPatientId(111989616830L);
        buildDiagOrderParam.setUserPin("jd_42d3de6914536");
        buildDiagOrderParam.setChannel(12);
        System.out.println(JsonUtil.toJSONString(submitOutplatformQuestionParam));
        wrapperQuickDiagOrderSubmitParam(submitOutplatformQuestionParam, buildDiagOrderParam, quickDiagOrderExportParam);

        System.out.println(JsonUtil.toJSONString(quickDiagOrderExportParam));
    }

    /**
     * 封装提单参数（非定向单）
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     * @param quickDiagOrderExportParam
     */
    private static void wrapperQuickDiagOrderSubmitParam(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam, QuickDiagOrderExportParam quickDiagOrderExportParam) {
        OutOrderInfo outOrderInfo = submitOutplatformQuestionParam.getOutOrderInfo();
        quickDiagOrderExportParam.setUserPin(buildDiagOrderParam.getUserPin());
        quickDiagOrderExportParam.setBusinessId(submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId());
        quickDiagOrderExportParam.setChannel(buildDiagOrderParam.getChannel());
        quickDiagOrderExportParam.setSource(submitOutplatformQuestionParam.getSubsystemDiagSource());
        //支付类型是二甲或三甲，对应不同的场景值
//        if (null != outOrderInfo.getPayType()) {
//            if (1 == outOrderInfo.getPayType()) {
//                quickDiagOrderExportParam.setScene(34);
//            } else if (2 == outOrderInfo.getPayType()) {
//                quickDiagOrderExportParam.setScene(34);
//            }
//        }
//        //问题类型是1表示免费问诊
//        if (1 == submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType().intValue()) {
//            quickDiagOrderExportParam.setScene(34);
//        }
        quickDiagOrderExportParam.setPayType(4);
        //2020.2.22 京东虚拟pin 均不保存 patientId,@刘强，第二套医患模型
        if (!DiagChannelEnum.OUTPLATFORM_NO_JDPIN.getChannel().equals(buildDiagOrderParam.getChannel())) {
            quickDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        //邻医快药、存健康@黄行2021.6.24
        if (Integer.valueOf(26).equals(submitOutplatformQuestionParam.getSubsystemDiagSource()) ||
                Integer.valueOf(27).equals(submitOutplatformQuestionParam.getSubsystemDiagSource())){
            quickDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        quickDiagOrderExportParam.setPatientName(submitOutplatformQuestionParam.getOutPatientInfo().getPatientName());
        quickDiagOrderExportParam.setDiseaseDesc(submitOutplatformQuestionParam.getOutQuestionInfo().getContent());
        quickDiagOrderExportParam.setDiseasePic(buildDiagOrderParam.getDiseasePic());
        quickDiagOrderExportParam.setTriageUUID(buildDiagOrderParam.getTriageUUID());
        quickDiagOrderExportParam.setTriageDepCode(buildDiagOrderParam.getTriageDepCode());
        JSONObject extentdData = new JSONObject();
        extentdData.put("patientId", buildDiagOrderParam.getPatientId());
        extentdData.put("outOrderId", submitOutplatformQuestionParam.getOutOrderInfo().getChannelOrderId());
        extentdData.put("channelDiagId", submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId());
        extentdData.put("questionType", submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType());
        extentdData.put("payType", submitOutplatformQuestionParam.getOutOrderInfo().getPayType());
        extentdData.put("payAmount", submitOutplatformQuestionParam.getOutOrderInfo().getPayAmount());
        extentdData.put("timestamp", submitOutplatformQuestionParam.getTimestamp());
        extentdData.put("phone", buildDiagOrderParam.getPhone());
        extentdData.put("sex", buildDiagOrderParam.getSex());
        extentdData.put("birthday", buildDiagOrderParam.getBirthday());
        extentdData.put("age", submitOutplatformQuestionParam.getOutPatientInfo().getPatientAge());
        extentdData.put("fristDeptName", submitOutplatformQuestionParam.getFristDeptName());
        extentdData.put("secondDeptName", submitOutplatformQuestionParam.getSecondDeptName());
        extentdData.put("senceModel", submitOutplatformQuestionParam.getOutExtendInfo().getSenceModel());
        extentdData.put("authModel", submitOutplatformQuestionParam.getOutExtendInfo().getAuthModel());
        extentdData.put("rfSystemId", submitOutplatformQuestionParam.getOutExtendInfo().getRfSystemId());
        extentdData.put("supplierId", submitOutplatformQuestionParam.getOutExtendInfo().getSupplierId());
        extentdData.put("supplierName", submitOutplatformQuestionParam.getOutExtendInfo().getSupplierName());
        extentdData.put("authBusinessModel", submitOutplatformQuestionParam.getOutExtendInfo().getAuthBusinessModel());
        extentdData.put("popRxDrugParamList", submitOutplatformQuestionParam.getOutExtendInfo().getPopRxDrugParamList());
        extentdData.put("rxDrugRemark", submitOutplatformQuestionParam.getOutExtendInfo().getRxDrugRemark());
        extentdData.put("drugIdInfos", submitOutplatformQuestionParam.getOutExtendInfo().getDrugIdInfos());
        extentdData.put("shopId", submitOutplatformQuestionParam.getOutExtendInfo().getShopId());
        extentdData.put("shopName", submitOutplatformQuestionParam.getOutExtendInfo().getShopName());
        extentdData.put("diseaseLabel", submitOutplatformQuestionParam.getOutExtendInfo().getDiseaseLabel());
        extentdData.put("diagTriageLimitData1", submitOutplatformQuestionParam.getOutExtendInfo().getDiagTriageLimitData1());
        extentdData.put("diagTriageLimitData2", submitOutplatformQuestionParam.getOutExtendInfo().getDiagTriageLimitData2());
        extentdData.put("symptomInfo", submitOutplatformQuestionParam.getOutExtendInfo().getSymptomInfo());
        quickDiagOrderExportParam.setExtendData(extentdData.toJSONString());
    }

    /**
     * 封装提单参数（定向单）
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     * @param stableDiagOrderExportParam
     */
    private void wrapperStableDiagOrderSubmitParam(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam, StableDiagOrderExportParam stableDiagOrderExportParam) {
        stableDiagOrderExportParam.setUserPin(buildDiagOrderParam.getUserPin());
        stableDiagOrderExportParam.setBusinessId(submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId());
        stableDiagOrderExportParam.setChannel(buildDiagOrderParam.getChannel());
        stableDiagOrderExportParam.setSource(submitOutplatformQuestionParam.getSubsystemDiagSource());
        stableDiagOrderExportParam.setPayType(4);
        //2020.2.22 京东虚拟pin 均不保存 patientId,@刘强，第二套医患模型
        if (!DiagChannelEnum.OUTPLATFORM_NO_JDPIN.getChannel().equals(buildDiagOrderParam.getChannel())) {
            stableDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        //邻医快药、存健康@黄行2021.6.24
        if (Integer.valueOf(26).equals(submitOutplatformQuestionParam.getSubsystemDiagSource()) ||
                Integer.valueOf(27).equals(submitOutplatformQuestionParam.getSubsystemDiagSource())){
            stableDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        stableDiagOrderExportParam.setPatientName(submitOutplatformQuestionParam.getOutPatientInfo().getPatientName());
        stableDiagOrderExportParam.setDiseaseDesc(submitOutplatformQuestionParam.getOutQuestionInfo().getContent());
        stableDiagOrderExportParam.setDiseasePic(buildDiagOrderParam.getDiseasePic());
        stableDiagOrderExportParam.setVenderId(8888L);
        stableDiagOrderExportParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        JSONObject extentdData = new JSONObject();
        Map authBusinessModel = submitOutplatformQuestionParam.getOutExtendInfo().getAuthBusinessModel();
        extentdData.put("patientId", buildDiagOrderParam.getPatientId());
        extentdData.put("outOrderId", submitOutplatformQuestionParam.getOutOrderInfo().getChannelOrderId());
        extentdData.put("channelDiagId", submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId());
        extentdData.put("questionType", submitOutplatformQuestionParam.getOutQuestionInfo().getQuestionType());
        extentdData.put("payAmount", submitOutplatformQuestionParam.getOutOrderInfo().getPayAmount());
        extentdData.put("timestamp", submitOutplatformQuestionParam.getTimestamp());
        extentdData.put("phone", buildDiagOrderParam.getPhone());
        extentdData.put("sex", buildDiagOrderParam.getSex());
        extentdData.put("birthday", buildDiagOrderParam.getBirthday());
        extentdData.put("age", submitOutplatformQuestionParam.getOutPatientInfo().getPatientAge());
        extentdData.put("fristDeptName", submitOutplatformQuestionParam.getFristDeptName());
        extentdData.put("secondDeptName", submitOutplatformQuestionParam.getSecondDeptName());
        extentdData.put("senceModel", submitOutplatformQuestionParam.getOutExtendInfo().getSenceModel());
        extentdData.put("authModel", submitOutplatformQuestionParam.getOutExtendInfo().getAuthModel());
        extentdData.put("rfSystemId", submitOutplatformQuestionParam.getOutExtendInfo().getRfSystemId());
        extentdData.put("supplierId", submitOutplatformQuestionParam.getOutExtendInfo().getSupplierId());
        extentdData.put("supplierName", submitOutplatformQuestionParam.getOutExtendInfo().getSupplierName());
        extentdData.put("authBusinessModel", submitOutplatformQuestionParam.getOutExtendInfo().getAuthBusinessModel());
        if (authBusinessModel != null){
            extentdData.put("businessScene", authBusinessModel.get("aresDiagSence"));
        }
        extentdData.put("popRxDrugParamList", submitOutplatformQuestionParam.getOutExtendInfo().getPopRxDrugParamList());
        stableDiagOrderExportParam.setExtendData(extentdData.toJSONString());
    }

    /**
     * 补充提交参数
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void repairSubmitParams(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        OutPatientInfo outPatientInfo = submitOutplatformQuestionParam.getOutPatientInfo();
        OutQuestionInfo outQuestionInfo = submitOutplatformQuestionParam.getOutQuestionInfo();
        // 患者信息
        String birthday = null;
        if (null != outPatientInfo.getPatientAge()) {
            birthday = BirthDayUtil.ageToBirthday(outPatientInfo.getPatientAge());
        }
        if (null != outPatientInfo.getPatientAgeMonth() && outPatientInfo.getPatientAgeMonth().intValue() > 0) {
            birthday = BirthDayUtil.monthsToBirthday(outPatientInfo.getPatientAgeMonth());
        }
        if (null != outPatientInfo.getPatientAgeDay() && outPatientInfo.getPatientAgeDay().intValue() > 0) {
            birthday = BirthDayUtil.daysToBirthday(outPatientInfo.getPatientAgeDay());
        }
        if(0==outPatientInfo.getPatientSex()){
            buildDiagOrderParam.setSex(1);
        }else if(1==outPatientInfo.getPatientSex()){
            buildDiagOrderParam.setSex(2);
        }
        buildDiagOrderParam.setBirthday(birthday);
        buildDiagOrderParam.setPhone(outPatientInfo.getPatientPhone());
        buildDiagOrderParam.setUserPin(outPatientInfo.getUserPin());
        // 疾病图片信息
        String diseasePic = "";
        if (StringUtil.isNotBlank(outQuestionInfo.getPicUrls())) {
            List<String> arr = JsonUtil.parseArray(outQuestionInfo.getPicUrls().replace("\r\t\n", "").trim(), String.class);
            for (String imageUrl : arr) {
                if (StringUtil.isNotBlank(imageUrl)) {
                    diseasePic = diseasePic + imageUrl + ",";
                }
            }
            if (diseasePic.indexOf(",") > 1) {
                diseasePic = diseasePic.substring(0, diseasePic.length() - 1);
            }
            buildDiagOrderParam.setDiseasePic(diseasePic);
        }
        buildDiagOrderParam.setDiseasePic(diseasePic);
        //封装科室信息
        wrapperDepartmentInfo(submitOutplatformQuestionParam, buildDiagOrderParam);
    }

    /**
     * 封装科室信息
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void wrapperDepartmentInfo(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        String departmentName = "";
        //如果一二级科室都为空，则返回
        if (StringUtil.isBlank(submitOutplatformQuestionParam.getFristDeptName()) && StringUtil.isBlank(submitOutplatformQuestionParam.getSecondDeptName())) {
            return;
        }
        //如果一级科室不为空，暂时取一级科室
        if (StringUtil.isNotBlank(submitOutplatformQuestionParam.getFristDeptName())) {
            departmentName = submitOutplatformQuestionParam.getFristDeptName();
        }
        //如果二级科室不为空，最终取二级科室
        if (StringUtil.isNotBlank(submitOutplatformQuestionParam.getSecondDeptName())) {
            departmentName = submitOutplatformQuestionParam.getSecondDeptName();
        }
        AffiliationDepartQueryParam affiliationDepartQueryParam = new AffiliationDepartQueryParam();
        affiliationDepartQueryParam.setAffiliationCode(4);
        affiliationDepartQueryParam.setAffiliationDepartName(departmentName);
        JsfResult<List<DepartmentBaseDTO>> jsfResult = affiliationDepartService.getDepartByRelationParam(affiliationDepartQueryParam);
        logger.info("affiliationDepartService-->getDepartByRelationParam,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            List<DepartmentBaseDTO> boList = jsfResult.getData();
            if (CollectionUtil.isNotEmpty(boList)) {
                buildDiagOrderParam.setTriageDepCode(boList.get(0).getId().toString());
                buildDiagOrderParam.setTriageUUID(submitOutplatformQuestionParam.getOutQuestionInfo().getChannelDiagId());
            }
        }
    }

    /**
     * 无pin情况
     * 1.channel改为10
     * 2.调用联合登录生成虚拟pin
     * 接口文档: https://cf.jd.com/pages/viewpage.action?pageId=125708579
     * 接入文档: https://cf.jd.com/pages/viewpage.action?pageId=99717903
     * songyanan3
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void noJDPinHandle(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        String userId = submitOutplatformQuestionParam.getOutPatientInfo().getUserId();
        buildDiagOrderParam.setChannel(DiagChannelEnum.OUTPLATFORM_NO_JDPIN.getChannel());
        UnionLoginParam unionLoginParam = new UnionLoginParam();
        unionLoginParam.setXid(userId);
        unionLoginParam.setFrom(buildDiagOrderParam.getUnionloginFrom());
        unionLoginParam.setUserip(IpUtil.getInet4AddressNoException());
        try {
            logger.info("submitOutplatformQuestion->noJDPinHandle入参,baiduUserId={},from={},ip={}", userId, buildDiagOrderParam.getUnionloginFrom(),unionLoginParam.getUserip());
            UnionLoginResult unionLoginResult = widMappingExportService.reg(unionLoginParam);
            logger.info("submitOutplatformQuestion->noJDPinHandle返回结果,unionLoginResult={}", JsonUtil.toJSONString(unionLoginResult));
            if (unionLoginResult != null && StringUtil.isNotBlank(unionLoginResult.getPin())) {
                buildDiagOrderParam.setUserPin(unionLoginResult.getPin());
            }
        } catch (Exception e) {
            logger.error("调用联合登录接口失败！xid={},from={}", userId, buildDiagOrderParam.getUnionloginFrom(), e);
        }
        if (StringUtil.isBlank(buildDiagOrderParam.getUserPin())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    /**
     * 有pin情况
     * 1.channel改为12
     * 2.查用户组的 京东pin信息
     * 3.创建健康档案
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void hasJDPinHandle(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        buildDiagOrderParam.setChannel(DiagChannelEnum.OUTPLATFORM_HAS_JDPIN.getChannel());
    }

    /**
     * 查询后更新或新增患者信息
     * https://cf.jd.com/pages/viewpage.action?pageId=168758034  刘继帅
     * https://cf.jd.com/pages/viewpage.action?pageId=79698791  何慧民
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void queryOrSavePatientInfo(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        PatientInfoQueryParam patientInfoQueryParam = new PatientInfoQueryParam();
        patientInfoQueryParam.setUserPin(buildDiagOrderParam.getUserPin());
        patientInfoQueryParam.setPatientName(submitOutplatformQuestionParam.getOutPatientInfo().getPatientName());
        patientInfoQueryParam.setSex(buildDiagOrderParam.getSex());
        patientInfoQueryParam.setBirthday(buildDiagOrderParam.getBirthday());
        patientInfoQueryParam.setPhone(buildDiagOrderParam.getPhone());
        JSFClientInfo jsfClientInfo = new JSFClientInfo();
        jsfClientInfo.setAppName(FrontConstant.APP_NAME);
        jsfClientInfo.setAppId(FrontConstant.APP_ID);
        jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        jsfClientInfo.setSourceMethod("SumitOutplatformQuestionServiceImpl#queryOrSavePatientInfo");
        logger.info("PatientInfoManageService.queryPatientInfoList入参：userPin={},param={}", patientInfoQueryParam.getUserPin(), JsonUtil.toJSONString(patientInfoQueryParam));
        com.jd.pop.patient.client.domain.JsfResult<List<PatientInfoDTO>> patientInfoListJsfResult =
                patientInfoManageService.queryPatientInfoList(patientInfoQueryParam, jsfClientInfo);
        logger.info("PatientInfoManageService.queryPatientInfoList出参：userPin={},result={}", patientInfoQueryParam.getUserPin(), JsonUtil.toJSONString(patientInfoListJsfResult));
        if (patientInfoListJsfResult != null && "0".equals(patientInfoListJsfResult.getCode()) && CollectionUtil.isNotEmpty(patientInfoListJsfResult.getData())) {
            buildDiagOrderParam.setPatientId(patientInfoListJsfResult.getData().get(0).getPatientId());
        }
        if (null == buildDiagOrderParam.getPatientId()) {
            //保存患者健康档案
            savePatientInfo(submitOutplatformQuestionParam, buildDiagOrderParam);
        } else {
            PatientInfoDTO patientInfoDTO = patientInfoListJsfResult.getData().get(0);
            //如果性别或出生日期和健康档案不一致，则更新健康档案信息
            if (!patientInfoDTO.getSex().equals(buildDiagOrderParam.getSex()) ||
                    !patientInfoDTO.getBirthday().equals(buildDiagOrderParam.getBirthday())) {
                patientInfoDTO.setSex(buildDiagOrderParam.getSex());
                patientInfoDTO.setBirthday(buildDiagOrderParam.getBirthday());
                logger.info("PatientInfoManageService.updatePatientInfo入参：patientId={},sex={},birthday={}", patientInfoDTO.getPatientId(), patientInfoDTO.getSex(), patientInfoDTO.getBirthday());
                patientInfoManageService.updatePatientInfo(patientInfoDTO);
            }
        }
        if (null == buildDiagOrderParam.getPatientId()) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    /**
     * 保存患者健康档案
     *
     * @param submitOutplatformQuestionParam
     * @param buildDiagOrderParam
     */
    private void savePatientInfo(SubmitOutplatformQuestionParam submitOutplatformQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        PatientInfoDTO patientInfoDTO = new PatientInfoDTO();
        patientInfoDTO.setUserPin(buildDiagOrderParam.getUserPin());
        patientInfoDTO.setPatientName(submitOutplatformQuestionParam.getOutPatientInfo().getPatientName());
        patientInfoDTO.setSex(buildDiagOrderParam.getSex());
        patientInfoDTO.setBirthday(buildDiagOrderParam.getBirthday());
        patientInfoDTO.setPhone(buildDiagOrderParam.getPhone());
        patientInfoDTO.setChannel(14);//百度渠道
        logger.info("PatientInfoManageService.savePatientInfo入参：userPin={},param={}", patientInfoDTO.getUserPin(), JsonUtil.toJSONString(patientInfoDTO));
        com.jd.pop.patient.client.domain.JsfResult<PatientInfoDTO> patientInfoDTOJsfResult = patientInfoManageService.savePatientInfo(patientInfoDTO);
        logger.info("PatientInfoManageService.savePatientInfo出参：userPin={},result={}", patientInfoDTO.getUserPin(), JsonUtil.toJSONString(patientInfoDTOJsfResult));
        if ("110".equals(patientInfoDTOJsfResult.getCode())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_NUM_OUT_USER);
        }
        if (patientInfoDTOJsfResult != null && "0".equals(patientInfoDTOJsfResult.getCode())) {
            buildDiagOrderParam.setPatientId(patientInfoDTOJsfResult.getData().getPatientId());
        }
    }

    /**
     * 上传图片文件
     *
     * @param imageUrl
     * @return
     */
    public String uploadImageFile(String imageUrl) {
        try {
            if (StringUtil.isBlank(imageUrl)) {
                return "";
            }
            URL url = new URL(imageUrl);
            InputStream is = url.openStream();
            byte[] paramArrayOfByte = new byte[is.available()];
            //将文件内容写入字节数组，
            is.read(paramArrayOfByte);
            ImageSource imageSource = new ImageSource();
            imageSource.setAppid(FrontConstant.APP_ID);
            imageSource.setClientIp(IpUtil.getInet4AddressNoException());
            imageSource.setIpPort(IpUtil.getInet4AddressNoException() + ":80");
            String result = ImageUpload.uploadFile(paramArrayOfByte, FrontConstant.IMAGEUPLOAD_AUCODE, imageSource);
            logger.info("上传图片返回值:result={}", result);
            List<JSONObject> jsonObjectList = JsonUtil.parseArray(result, JSONObject.class);
            JSONObject jsonObject = jsonObjectList.get(0);
            if (!"1".equals(jsonObject.getString("id"))) {
                logger.error("上传图片异常,msg={}", jsonObject.getString("msg"));
            }
            return jsonObject.getString("msg");
        } catch (Exception e) {
            logger.error("上传图片异常", e);
        }
        return "";
    }

}
