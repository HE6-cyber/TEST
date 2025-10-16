package com.jd.newnethp.diag.front.center.service.patient.baidu.impl;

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
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.BaiduAesUtil;
import com.jd.newnethp.diag.front.center.common.utils.BirthDayUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.baidu.param.SubmitUserQuestionParam;
import com.jd.newnethp.diag.front.center.service.patient.baidu.SumitUserQuestionService;
import com.jd.newnethp.diag.front.center.service.patient.baidu.dto.BuildDiagOrderParam;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.QuickDiagOrderExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.UserCouponDetailDto;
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
import com.jd.sec_api.SecApi;
import com.jd.union.sdk.export.WidMappingExportService;
import com.jd.union.sdk.export.domain.UnionLoginParam;
import com.jd.union.sdk.export.domain.UnionLoginResult;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 请填写类的描述
 *
 * @author zhengkai5
 * @date 2019-12-23 17:05
 */
@Service
public class SumitUserQuestionServiceImpl implements SumitUserQuestionService {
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
    public Result submitUserQuestion(SubmitUserQuestionParam submitUserQuestionParam) {
        //提交订单参数校验
        submitOrderParamCheck(submitUserQuestionParam);
        String baiduId = submitUserQuestionParam.getBusinessId().toString();
        String redisKey = "baidu_Order_"+baiduId;
        String redisLockKey = "baidu_Order_Lock"+baiduId;
        boolean islock = false;
        try{
            String redisBaiDuId = jimRedisService.get(redisKey);
            if(StringUtil.isBlank(redisBaiDuId)){
                islock = redisLock.tryLock(redisLockKey,baiduId,10, TimeUnit.SECONDS);
                if(islock){
                    Result result = submitOrder(submitUserQuestionParam);
                    //如果提交成功加入缓存3天
                    if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                        jimRedisService.setEx(redisKey,baiduId,3,TimeUnit.DAYS);
                    //如果发现已经提交过加入缓存3天
                    }else if(AppBusinessErrorCode.EXIST_BUSINESSID.getCode().equals(result.getCode())){
                        jimRedisService.setEx(redisKey,baiduId,3,TimeUnit.DAYS);
                    }
                    return result;
                }else{
                    logger.info("SumitUserQuestionServiceImpl-->submitUserQuestion 并发重复,BaiduRedisKey={}",redisLockKey);
                    return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.EXIST_BUSINESSID);
                }
            }else{
                logger.info("SumitUserQuestionServiceImpl-->submitUserQuestion 重复的提交记录,BaiduRedisKey={}",baiduId);
                return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.EXIST_BUSINESSID);
            }
        } catch (BusinessException b) {
            logger.info("SumitUserQuestionServiceImpl-->submitUserQuestion error", b);
            return JsfResultUtil.buildJsfResult(b.getErrorCode());
        } catch (Throwable t) {
            logger.info("SumitUserQuestionServiceImpl-->submitUserQuestion error", t);
            return JsfResultUtil.buildJsfFaultResult();
        } finally {
            if(islock){
                redisLock.unLock(redisLockKey);
            }
        }
    }


    private Result submitOrder(SubmitUserQuestionParam submitUserQuestionParam) {
        //提交订单参数校验
        submitOrderParamCheck(submitUserQuestionParam);
        BuildDiagOrderParam buildDiagOrderParam =new BuildDiagOrderParam();
        //补充提单数据
        repairSubmitParams(submitUserQuestionParam, buildDiagOrderParam);
        logger.info("submitUserQuestion,submitUserQuestionParam={},buildDiagOrderParam={}",JsonUtil.toJSONString(submitUserQuestionParam),JsonUtil.toJSONString(buildDiagOrderParam));
        if(StringUtil.isNotBlank(submitUserQuestionParam.getEncryptPhone())){
            //TODO
            String testMobile=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"baidu_test_mobile");
            if(StringUtil.isNotBlank(testMobile)){
                buildDiagOrderParam.setPhone(testMobile);
            }
            //账号判断
            Result<String>    pinResult=  userBaseInfoColorExport.getPinByMobile(buildDiagOrderParam.getPhone());
            logger.info("submitUserQuestion->getPinByMobile返回结果,pinResult={}",JsonUtil.toJSONString(pinResult));
            if(pinResult!=null
                    && BusinessErrorCode.SUCCESS.getCode().equals(pinResult.getCode())
                    && StringUtil.isNoneBlank(pinResult.getData())){
                buildDiagOrderParam.setUserPin(pinResult.getData());
            }
        }
        if(StringUtil.isNotBlank(buildDiagOrderParam.getUserPin())){
            //有京东pin，查用户组的 京东pin信息，创建健康档案
            hasJDPinHandle(submitUserQuestionParam, buildDiagOrderParam);
        }else {
            //无京东pin，调用联合登录生成虚拟pin
            noJDPinHandle(submitUserQuestionParam, buildDiagOrderParam);
        }
        //查询或新增患者信息(有手机号必须能生成健康档案，否则不允许提单)
        //新增校验手机号必须是数字
        if(StringUtil.isNotBlank(buildDiagOrderParam.getPhone()) && StringUtil.isNumeric(buildDiagOrderParam.getPhone())){
            queryOrSavePatientInfo(submitUserQuestionParam, buildDiagOrderParam);
        }
        logger.info("submitUserQuestion,submitUserQuestionParam={},buildDiagOrderParam={}",JsonUtil.toJSONString(submitUserQuestionParam),JsonUtil.toJSONString(buildDiagOrderParam));
        //定向提单
        if(3==submitUserQuestionParam.getQuestionType().intValue()){
            StableDiagOrderExportParam stableDiagOrderExportParam=new StableDiagOrderExportParam();
            JsfResult<DoctorDiagDTO> jsfResult= doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(submitUserQuestionParam.getBaiduExpertId(), ServiceTypeEnum.IMAGE_TEXT.getId(), BusinessTypeEnum.COMMON.getType());

            logger.info("submitUserQuestion,doctorInfo={}",JsonUtil.toJSONString(jsfResult));
            Long productId=null;
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                DoctorDiagDTO resultData = jsfResult.getData();
                for (DoctorSKUDTO doctorSKUDTO : resultData.getSkus()) {
                    if (BusinessTypeEnum.COMMON.getType().equals(doctorSKUDTO.getBusinessType())
                    && "basic".equals(doctorSKUDTO.getSceneCode())) {
                        productId=doctorSKUDTO.getSkuId();
                    }
                }
            }
            if(productId==null){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
            }
            stableDiagOrderExportParam.setProductId(productId);
            //封装提单参数
            wrapperStableDiagOrderSubmitParam(submitUserQuestionParam, buildDiagOrderParam, stableDiagOrderExportParam);
            logger.info("submitUserQuestion,stableDiagOrderExportParam={}",JsonUtil.toJSONString(stableDiagOrderExportParam));
            return stableDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(null),stableDiagOrderExportParam,new UserCouponDetailDto());
        }
        //非定向提单
        if(1==submitUserQuestionParam.getQuestionType().intValue() || 2==submitUserQuestionParam.getQuestionType().intValue()){
            QuickDiagOrderExportParam quickDiagOrderExportParam=new QuickDiagOrderExportParam();
            //封装提单参数
            wrapperQuickDiagOrderSubmitParam(submitUserQuestionParam, buildDiagOrderParam, quickDiagOrderExportParam);
            logger.info("submitUserQuestion,quickDiagOrderExportParam={}",JsonUtil.toJSONString(quickDiagOrderExportParam));
            return quickDiagOrderExport.submitOrderFront(RxClientUtil.getRxClientDTO(null),quickDiagOrderExportParam,null);
        }
        return null;
    }
    /**
     * 封装提单参数
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     * @param quickDiagOrderExportParam
     */
    private void wrapperQuickDiagOrderSubmitParam(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam, QuickDiagOrderExportParam quickDiagOrderExportParam) {
        quickDiagOrderExportParam.setUserPin(buildDiagOrderParam.getUserPin());
        quickDiagOrderExportParam.setBusinessId(submitUserQuestionParam.getBusinessId().toString());
        quickDiagOrderExportParam.setChannel(buildDiagOrderParam.getChannel());
        quickDiagOrderExportParam.setSource(OrderSourceEnum.BAIDU_DIAGNOSE.getId());
        //支付类型是二甲或三甲，对应不同的场景值
        if(null!=submitUserQuestionParam.getBaiduPayType()){
            if(1==submitUserQuestionParam.getBaiduPayType()){
                quickDiagOrderExportParam.setScene(DiagSubmitSceneEnum.BAIDU_DOUBLEA.getType());
            }else if(2==submitUserQuestionParam.getBaiduPayType()){
                quickDiagOrderExportParam.setScene(DiagSubmitSceneEnum.BAIDU_TRIPLEA.getType());
            }
        }
        //问题类型是1表示免费问诊
        if(1==submitUserQuestionParam.getQuestionType().intValue()){
            quickDiagOrderExportParam.setScene(DiagSubmitSceneEnum.BAIDU_FREE_DIAG.getType());
        }
        quickDiagOrderExportParam.setPayType(4);
        //2020.2.22 京东虚拟pin 均不保存 patientId,@刘强，第二套医患模型
        if(!DiagChannelEnum.BAIDU_NO_JDPIN.getChannel().equals(buildDiagOrderParam.getChannel())){
            quickDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        quickDiagOrderExportParam.setPatientName(submitUserQuestionParam.getPatientName());
        quickDiagOrderExportParam.setDiseaseDesc(submitUserQuestionParam.getContent());
        quickDiagOrderExportParam.setDiseasePic(buildDiagOrderParam.getDiseasePic());
        quickDiagOrderExportParam.setTriageUUID(buildDiagOrderParam.getTriageUUID());
        quickDiagOrderExportParam.setTriageDepCode(buildDiagOrderParam.getTriageDepCode());
        //2020/09/15百度开方标识
        if("rx_medicine".equals(submitUserQuestionParam.getImType())){
            quickDiagOrderExportParam.setNeedRx(1);
        }
        quickDiagOrderExportParam.setAppointmentPhone(buildDiagOrderParam.getAppointmentPhone());
        JSONObject extentdData=new JSONObject();
        extentdData.put("patientId",buildDiagOrderParam.getPatientId());
        extentdData.put("baiduOrderId",submitUserQuestionParam.getBaiduOrderId());
        extentdData.put("questionType",submitUserQuestionParam.getQuestionType());
        extentdData.put("baiduPayType",submitUserQuestionParam.getBaiduPayType());
        extentdData.put("payAmount",submitUserQuestionParam.getPayAmount());
        extentdData.put("timestamp",submitUserQuestionParam.getTimestamp());
        extentdData.put("phone",buildDiagOrderParam.getPhone());
        extentdData.put("sex",buildDiagOrderParam.getSex());
        extentdData.put("birthday",buildDiagOrderParam.getBirthday());
        extentdData.put("age",submitUserQuestionParam.getPatientAge());
        extentdData.put("fristDepartmentName",submitUserQuestionParam.getFristDepartmentName());
        extentdData.put("secondDepartmentName",submitUserQuestionParam.getSecondDepartmentName());
        quickDiagOrderExportParam.setExtendData(extentdData.toJSONString());
    }

    /**
     * 封装提单参数
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     * @param stableDiagOrderExportParam
     */
    private void wrapperStableDiagOrderSubmitParam(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam, StableDiagOrderExportParam stableDiagOrderExportParam) {
        stableDiagOrderExportParam.setUserPin(buildDiagOrderParam.getUserPin());
        stableDiagOrderExportParam.setBusinessId(submitUserQuestionParam.getBusinessId().toString());
        stableDiagOrderExportParam.setChannel(buildDiagOrderParam.getChannel());
        stableDiagOrderExportParam.setSource(OrderSourceEnum.BAIDU_DIAGNOSE.getId());
        stableDiagOrderExportParam.setPayType(4);
        //2020.2.22 京东虚拟pin 均不保存 patientId,@刘强，第二套医患模型
        if(!DiagChannelEnum.BAIDU_NO_JDPIN.getChannel().equals(buildDiagOrderParam.getChannel())){
            stableDiagOrderExportParam.setPatientId(buildDiagOrderParam.getPatientId());
        }
        stableDiagOrderExportParam.setPatientName(submitUserQuestionParam.getPatientName());
        stableDiagOrderExportParam.setDiseaseDesc(submitUserQuestionParam.getContent());
        stableDiagOrderExportParam.setDiseasePic(buildDiagOrderParam.getDiseasePic());
        stableDiagOrderExportParam.setVenderId(8888L);
        stableDiagOrderExportParam.setTenantType(TenantTypeEnum.JD_JD.getCode());
        //2020/09/15百度开方标识
        if("rx_medicine".equals(submitUserQuestionParam.getImType())){
            stableDiagOrderExportParam.setNeedRx(1);
        }
        stableDiagOrderExportParam.setAppointmentPhone(buildDiagOrderParam.getAppointmentPhone());
        JSONObject extentdData=new JSONObject();
        extentdData.put("patientId",buildDiagOrderParam.getPatientId());
        extentdData.put("baiduOrderId",submitUserQuestionParam.getBaiduOrderId());
        extentdData.put("questionType",submitUserQuestionParam.getQuestionType());
        extentdData.put("baiduPayType",submitUserQuestionParam.getBaiduPayType());
        extentdData.put("payAmount",submitUserQuestionParam.getPayAmount());
        extentdData.put("timestamp",submitUserQuestionParam.getTimestamp());
        extentdData.put("phone",buildDiagOrderParam.getPhone());
        extentdData.put("sex",buildDiagOrderParam.getSex());
        extentdData.put("birthday",buildDiagOrderParam.getBirthday());
        extentdData.put("age",submitUserQuestionParam.getPatientAge());
        extentdData.put("fristDepartmentName",submitUserQuestionParam.getFristDepartmentName());
        extentdData.put("secondDepartmentName",submitUserQuestionParam.getSecondDepartmentName());
        stableDiagOrderExportParam.setExtendData(extentdData.toJSONString());
    }

    /**
     * 补充提交参数
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void repairSubmitParams(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        String mobile= BaiduAesUtil.ecbDecrypt(submitUserQuestionParam.getEncryptPhone(), FrontConstant.BAIDU_SECRET_KEY);
        //2020.2.21 百度下的订单，姓名要进行修正，统一为 匿名用户
        String fixedPatientName=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"baidu_fixed_patientName");
        if(StringUtil.isNotBlank(fixedPatientName)){
            submitUserQuestionParam.setPatientName(fixedPatientName);
        }
        if(0==submitUserQuestionParam.getPatientSex()){
             buildDiagOrderParam.setSex(1);
        }else if(1==submitUserQuestionParam.getPatientSex()){
             buildDiagOrderParam.setSex(2);
        }
        //TODO 测试暂时屏蔽
        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,"baidu_test_isCheckMobile")){
            if(StringUtil.isNotBlank(mobile)){
            logger.error("SumitUserQuestionServiceImpl#repairSubmitParams,手机号校验不通过！");
                throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
            }
        }
        buildDiagOrderParam.setPhone(mobile);
        String birthday=null;
        if(null!=submitUserQuestionParam.getPatientAge()){
            birthday= BirthDayUtil.ageToBirthday(submitUserQuestionParam.getPatientAge());
        }
        if(null!=submitUserQuestionParam.getPatientAgeMonth() && submitUserQuestionParam.getPatientAgeMonth().intValue()>0){
            birthday= BirthDayUtil.monthsToBirthday(submitUserQuestionParam.getPatientAgeMonth());
        }
        if(null!=submitUserQuestionParam.getPatientAgeDay() && submitUserQuestionParam.getPatientAgeDay().intValue()>0){
            birthday= BirthDayUtil.daysToBirthday(submitUserQuestionParam.getPatientAgeDay());
        }
        buildDiagOrderParam.setBirthday(birthday);
        String diseasePic="";
        if(StringUtil.isNotBlank(submitUserQuestionParam.getPicUrls())){
            List<String> arr=JsonUtil.parseArray(submitUserQuestionParam.getPicUrls().replace("\r\t\n","").trim(),String.class);
            for (String imageUrl : arr) {
                String urlStr=uploadImageFile(imageUrl);
                if(StringUtil.isNotBlank(urlStr)){
                    diseasePic=urlStr+",";
                }
            }
            if(diseasePic.indexOf(",")>1){
                diseasePic=diseasePic.substring(0,diseasePic.length()-1);
            }
            buildDiagOrderParam.setDiseasePic(diseasePic);
        }

        buildDiagOrderParam.setDiseasePic(diseasePic);
        //封装科室信息
        wrapperDepartmentInfo(submitUserQuestionParam, buildDiagOrderParam);
    }

    /**
     * 封装科室信息
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void wrapperDepartmentInfo(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        String departmentName="";
        //如果一二级科室都为空，则返回
        if(StringUtil.isBlank(submitUserQuestionParam.getFristDepartmentName()) && StringUtil.isBlank(submitUserQuestionParam.getSecondDepartmentName())){
            return;
        }
        //如果一级科室不为空，暂时取一级科室
        if(StringUtil.isNotBlank(submitUserQuestionParam.getFristDepartmentName())){
            departmentName=submitUserQuestionParam.getFristDepartmentName();
        }
        //如果二级科室不为空，最终取二级科室
        if(StringUtil.isNotBlank(submitUserQuestionParam.getSecondDepartmentName())){
            departmentName=submitUserQuestionParam.getSecondDepartmentName();
        }
        AffiliationDepartQueryParam affiliationDepartQueryParam=new AffiliationDepartQueryParam();
        affiliationDepartQueryParam.setAffiliationCode(4);
        affiliationDepartQueryParam.setAffiliationDepartName(departmentName);
        JsfResult<List<DepartmentBaseDTO>> jsfResult=affiliationDepartService.getDepartByRelationParam(affiliationDepartQueryParam);
        logger.info("affiliationDepartService-->getDepartByRelationParam,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            List<DepartmentBaseDTO> boList=jsfResult.getData();
            if(CollectionUtil.isNotEmpty(boList)){
                buildDiagOrderParam.setTriageDepCode(boList.get(0).getId().toString());
                buildDiagOrderParam.setTriageUUID(submitUserQuestionParam.getBusinessId().toString());
            }
        }
        //TODO 暂设置测试科室
        String triageDepartmentCode=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"baidu_test_triageDepartmentCode");
        if(StringUtil.isNotBlank(triageDepartmentCode)){
            buildDiagOrderParam.setTriageDepCode(triageDepartmentCode);
        }
        /*//如果没有找到映射的科室，则抛异常
        if(StringUtil.isBlank(buildDiagOrderParam.getTriageDepCode())){
            logger.error("SumitUserQuestionServiceImpl#wrapperDepartmentInfo,部门code为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }*/
    }

    /**
     * 无pin情况
     * 1.channel改为10
     * 2.调用联合登录生成虚拟pin
     * 接口文档: https://cf.jd.com/pages/viewpage.action?pageId=125708579
     接入文档: https://cf.jd.com/pages/viewpage.action?pageId=99717903
     songyanan3
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void noJDPinHandle(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        buildDiagOrderParam.setChannel(DiagChannelEnum.BAIDU_NO_JDPIN.getChannel());
        UnionLoginParam unionLoginParam=new UnionLoginParam();
        unionLoginParam.setXid(submitUserQuestionParam.getBaiduUserId());
        unionLoginParam.setFrom(FrontConstant.UNIONLOGIN_FROM);
        unionLoginParam.setUserip(IpUtil.getInet4AddressNoException());
        try {
            logger.info("submitUserQuestion->noJDPinHandle入参,baiduUserId={},from=8,ip={}",submitUserQuestionParam.getBaiduUserId(),unionLoginParam.getUserip());
            UnionLoginResult unionLoginResult=widMappingExportService.reg(unionLoginParam);
            logger.info("submitUserQuestion->noJDPinHandle返回结果,unionLoginResult={}",JsonUtil.toJSONString(unionLoginResult));
            if(unionLoginResult!=null && StringUtil.isNotBlank(unionLoginResult.getPin())){
                buildDiagOrderParam.setUserPin(unionLoginResult.getPin());
                //TODO 设置测试pin
                String userPin=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,"baidu_test_userPin");
                if(StringUtil.isNotBlank(userPin)){
                    buildDiagOrderParam.setUserPin(userPin);
                }
            }
        } catch (Exception e) {
            logger.error("调用联合登录接口失败！xid={},from={}", submitUserQuestionParam.getBaiduUserId(),FrontConstant.UNIONLOGIN_FROM,e);
        }
        if(StringUtil.isBlank(buildDiagOrderParam.getUserPin())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    /**
     * 有pin情况
     * 1.channel改为9
     * 2.查用户组的 京东pin信息
     * 3.创建健康档案
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void hasJDPinHandle(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        buildDiagOrderParam.setChannel(DiagChannelEnum.BAIDU_HAS_JDPIN.getChannel());
        /*Result<JDUserInfoDTO> userInfoDTOResult=userBaseInfoColorExport.getUserBaseInfoForFont(buildDiagOrderParam.getUserPin());
        logger.info("submitUserQuestion->getUserBaseInfoForFont返回结果,userInfoDTOResult={}",JsonUtil.toJSONString(userInfoDTOResult));
        if(userInfoDTOResult==null  || !BusinessErrorCode.SUCCESS.getCode().equals(userInfoDTOResult.getCode())
                || userInfoDTOResult==null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }*/
    }

    /**
     * 查询后更新或新增患者信息
     * https://cf.jd.com/pages/viewpage.action?pageId=168758034  刘继帅
     *https://cf.jd.com/pages/viewpage.action?pageId=79698791  何慧民
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void queryOrSavePatientInfo(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        PatientInfoQueryParam patientInfoQueryParam=new PatientInfoQueryParam();
        patientInfoQueryParam.setUserPin(buildDiagOrderParam.getUserPin());
        patientInfoQueryParam.setPatientName(submitUserQuestionParam.getPatientName());
//        patientInfoQueryParam.setSex(buildDiagOrderParam.getSex());
//        patientInfoQueryParam.setBirthday(buildDiagOrderParam.getBirthday());
        patientInfoQueryParam.setPhone(buildDiagOrderParam.getPhone());
        JSFClientInfo jsfClientInfo=new JSFClientInfo();
        jsfClientInfo.setAppName(FrontConstant.APP_NAME);
        jsfClientInfo.setAppId(FrontConstant.APP_ID);
        jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        jsfClientInfo.setSourceMethod("com.jd.newnethp.diag.front.center.service.patient.baidu.impl.SumitUserQuestionServiceImpl#queryOrSavePatientInfo");
        logger.info("PatientInfoManageService.queryPatientInfoList入参：userPin={},param={}",patientInfoQueryParam.getUserPin(),JsonUtil.toJSONString(patientInfoQueryParam));
        com.jd.pop.patient.client.domain.JsfResult<List<PatientInfoDTO>> patientInfoListJsfResult=
                patientInfoManageService.queryPatientInfoList(patientInfoQueryParam,jsfClientInfo);
        logger.info("PatientInfoManageService.queryPatientInfoList出参：userPin={},result={}",patientInfoQueryParam.getUserPin(),JsonUtil.toJSONString(patientInfoListJsfResult));
        if(patientInfoListJsfResult!=null && "0".equals(patientInfoListJsfResult.getCode()) && CollectionUtil.isNotEmpty(patientInfoListJsfResult.getData())){
            buildDiagOrderParam.setPatientId(patientInfoListJsfResult.getData().get(0).getPatientId());
        }
        if(null==buildDiagOrderParam.getPatientId()){
            //保存患者健康档案
            savePatientInfo(submitUserQuestionParam, buildDiagOrderParam);
        }else{
            PatientInfoDTO patientInfoDTO=patientInfoListJsfResult.getData().get(0);
            //如果性别或出生日期和健康档案不一致，则更新健康档案信息
            if(!patientInfoDTO.getSex().equals(buildDiagOrderParam.getSex()) ||
                    !patientInfoDTO.getBirthday().equals(buildDiagOrderParam.getBirthday())){
                patientInfoDTO.setSex(buildDiagOrderParam.getSex());
                patientInfoDTO.setBirthday(buildDiagOrderParam.getBirthday());
                logger.info("PatientInfoManageService.updatePatientInfo入参：patientId={},sex={},birthday={}",patientInfoDTO.getPatientId(),patientInfoDTO.getSex(),patientInfoDTO.getBirthday());
                patientInfoManageService.updatePatientInfo(patientInfoDTO);
            }
        }
        if(null==buildDiagOrderParam.getPatientId()){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    /**
     * 保存患者健康档案
     * @param submitUserQuestionParam
     * @param buildDiagOrderParam
     */
    private void savePatientInfo(SubmitUserQuestionParam submitUserQuestionParam, BuildDiagOrderParam buildDiagOrderParam) {
        PatientInfoDTO patientInfoDTO=new PatientInfoDTO();
        patientInfoDTO.setUserPin(buildDiagOrderParam.getUserPin());
        patientInfoDTO.setPatientName(submitUserQuestionParam.getPatientName());
        patientInfoDTO.setSex(buildDiagOrderParam.getSex());
        patientInfoDTO.setBirthday(buildDiagOrderParam.getBirthday());
        patientInfoDTO.setPhone(buildDiagOrderParam.getPhone());
        patientInfoDTO.setChannel(14);//百度渠道
        logger.info("PatientInfoManageService.savePatientInfo入参：userPin={},param={}",patientInfoDTO.getUserPin(), JsonUtil.toJSONString(patientInfoDTO));
        com.jd.pop.patient.client.domain.JsfResult<PatientInfoDTO> patientInfoDTOJsfResult= patientInfoManageService.savePatientInfo(patientInfoDTO);
        logger.info("PatientInfoManageService.savePatientInfo出参：userPin={},result={}",patientInfoDTO.getUserPin(),JsonUtil.toJSONString(patientInfoDTOJsfResult));
        if(patientInfoDTOJsfResult!=null && "0".equals(patientInfoDTOJsfResult.getCode())){
            buildDiagOrderParam.setPatientId(patientInfoDTOJsfResult.getData().getPatientId());
        }
    }

    /**
     * 提交订单参数校验
     * @param submitUserQuestionParam
     */
    private void submitOrderParamCheck(SubmitUserQuestionParam submitUserQuestionParam) {
        if(null==submitUserQuestionParam.getBusinessId()){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,问题id为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(submitUserQuestionParam.getBaiduUserId())){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,百度专家⽤户唯⼀标示为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(submitUserQuestionParam.getContent())){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,问题⽂字描述为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(null==submitUserQuestionParam.getQuestionType()){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,问题类别为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(submitUserQuestionParam.getPatientName())){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,患者姓名为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(null==submitUserQuestionParam.getPatientSex()){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,患者性别为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(null==submitUserQuestionParam.getPatientAge()){
            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,患者年龄为空！");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
//        if(null==submitUserQuestionParam.getEncryptPhone()){
//            logger.error("SumitUserQuestionServiceImpl#submitUserQuestion,患者电话为空！");
//            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
//        }
    }

    /**
     * 上传图片文件
     * @param imageUrl
     * @return
     */
    public  String uploadImageFile(String imageUrl) {
        try {
            if(StringUtil.isBlank(imageUrl)){
                return "";
            }
            boolean checked = SecApi.validator().jdSsrfExternalCheck(imageUrl);
            if (!checked) {
                logger.info("SumitUserQuestionServiceImpl->uploadImageFile->图片url校验失败，imageUrl:{}", imageUrl);
                return "";
            }
            URL url = new URL(imageUrl);
            InputStream is = url.openStream();
            // 20230309，由于预发不好测试，所以增加开关，到线上进行测试，线上现在就有问题，直接上线也不会更坏，线上验证无误后，可以删除old
            Boolean codeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BAIDU_SUBMIT_ORDER_OLD_NEW_CODE_SWITCH, true);
            byte[] paramArrayOfByte = null;
            //将文件内容写入字节数组，
            if (codeSwitch) {
                // new
                paramArrayOfByte = readInputStream(is);
            } else {
                // old
                paramArrayOfByte  = new byte[is.available()];
                //将文件内容写入字节数组，
                is.read(paramArrayOfByte);
            }
            ImageSource imageSource=new ImageSource();
            imageSource.setAppid(FrontConstant.APP_ID);
            imageSource.setClientIp(IpUtil.getInet4AddressNoException());
            imageSource.setIpPort(IpUtil.getInet4AddressNoException()+":80");
            String result= ImageUpload.uploadFile(paramArrayOfByte, FrontConstant.IMAGEUPLOAD_AUCODE,  imageSource);
            logger.info("上传图片返回值:result={}",result);
            List<JSONObject> jsonObjectList= JsonUtil.parseArray(result,JSONObject.class);
            JSONObject jsonObject=jsonObjectList.get(0);
            if(!"1".equals(jsonObject.getString("id"))){
                logger.error("上传图片异常,msg={}",jsonObject.getString("msg"));
            }
            String msg = jsonObject.getString("msg");
            if (StringUtil.isNotBlank(msg)){
                msg = FrontConstant.NETHP_IMAGE_DOMAN + msg;
            }
            return msg;
        } catch (Exception e) {
            logger.error("上传图片异常",e);
        }
        return "";
    }

    public static byte[] readInputStream(InputStream inStream) throws Exception {
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len = 0;
        while ((len = inStream.read(buffer)) != -1) {
            outStream.write(buffer, 0, len);
        }
        inStream.close();
        return outStream.toByteArray();
    }
}
