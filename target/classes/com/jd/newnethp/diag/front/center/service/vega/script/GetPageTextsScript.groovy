package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.apache.commons.lang.StringUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
/**
 * 获取页面提示信息脚本
 */
class GetPageTextsScript  extends SingletonScript {
    /**
     * 日志
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private UserInfoSDKService userInfoService;

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    // 医院悬浮窗中的互医首页
    private static final Map<String, String> HOSPITAL_HOME_FLOATING_BUTTON_HOME = new HashMap<>();
    // 医院悬浮窗中的我的问诊
    private static final Map<String, String> HOSPITAL_HOME_FLOATING_BUTTON_INQUIRY = new HashMap<>();
    // 医院悬浮窗中的我的
    private static final Map<String, String> HOSPITAL_HOME_FLOATING_BUTTON_MY = new HashMap<>();

    static {
        HOSPITAL_HOME_FLOATING_BUTTON_HOME.put("copywrite", "互联网医院");
        HOSPITAL_HOME_FLOATING_BUTTON_HOME.put("icon", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/160239/6/38846/1837/64c22367F10f30473/7f20e10a07aa8ec7.png");
        HOSPITAL_HOME_FLOATING_BUTTON_HOME.put("url", "https://m.healthjd.com");

        HOSPITAL_HOME_FLOATING_BUTTON_INQUIRY.put("copywrite", "我的问诊");
        HOSPITAL_HOME_FLOATING_BUTTON_INQUIRY.put("icon", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/182523/22/35341/1741/64c222b0F9a3b97d5/8ee7bd6989808ada.png");
        HOSPITAL_HOME_FLOATING_BUTTON_INQUIRY.put("url", "https://m.healthjd.com/s/my/inquiry");

        HOSPITAL_HOME_FLOATING_BUTTON_MY.put("copywrite", "个人中心");
        HOSPITAL_HOME_FLOATING_BUTTON_MY.put("icon", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/118032/3/40038/1272/64c222b0Fe949a577/6dbc67de2d434ec8.png");
        HOSPITAL_HOME_FLOATING_BUTTON_MY.put("url", "https://m.healthjd.com/s/my");
    }

    @Override
    public Object run(Binding binding) {
        logger.warn("GetPageTextsScript->param={}", JsonUtil.toJSONString(binding.getVariables()));
        String pageKey = binding.getVariable("pageKey") as String;
        Long doctorId = null;
        if (binding.hasVariable("doctorId")) {
            doctorId = binding.getVariable("doctorId") as Long;
        }
        String userPin = null;
        if (binding.hasVariable("pin")) {
            userPin = binding.getVariable("pin") as String;
        }
        String diseaseName = null;
        if (binding.hasVariable("diseaseName")) {
            diseaseName = binding.getVariable("diseaseName") as String;
        }
        logger.info("GetPageTextsScript pageKey={},doctorId={}", pageKey, doctorId);

        LinkedHashMap result = new LinkedHashMap();

        if (StringUtils.isEmpty(pageKey)) {
            logger.info("GetPageTextsScript param illegal");
            return result;
        }

        // 根据pageKey设置返回字段,目前只有一个值且逻辑简单直接用switch实现
        switch(pageKey) {
        // 导诊页-温馨提示
            case "NEWNETHP_prelnquiry":
            case "NEWNETHP_prelnquiryNotDoctor":
                if (Objects.isNull(doctorId)){
                    logger.warn("GetPageTextsScript param illegal");
                    return null;
                }
                String professionTypeName = getProfessionTypeName(doctorId)
                getPrelnquiryTips(result, professionTypeName);
                break;
            case "NEWNETHP_imGetVideoFirstFrameImage":
                result.put("picUrl","https://jkimg10.360buyimg.com/imagetools/jfs/t1/82071/37/20905/8356/647710f3Fe8615d62/a07fe42d136b4d80.png")
                break;
            case "NEWNETHP_hospitalHomeFloatingButton":
                result.put("home", HOSPITAL_HOME_FLOATING_BUTTON_HOME);
                result.put("inquiry", HOSPITAL_HOME_FLOATING_BUTTON_INQUIRY);
                result.put("my", HOSPITAL_HOME_FLOATING_BUTTON_MY);
                break;
            case "NEWNETHP_diseaseDetailAskDoctor"://疾病详情页  问医生相关文案
                buildAskDoctorTagAndOther(result,diseaseName,userPin);
                break;
            case "NEWNETHP_diseaseDetailBottomFastAskDoctor"://疾病详情页  底部吸底相关文案
                buildButtomAskDoctorTagAndOther(result,diseaseName,userPin);
                break;
            default:
                // do something for other values
                break;
        }

        return result;
    }

    /**
     * 构建底部
     * @param result
     */
    private void buildButtomAskDoctorTagAndOther(Map result,String diseaseName,String userPin) {
        if (userPin == null) {
            result.put("isShowPlusIcon", false);
        } else {
            Boolean plus = isPlus(userPin,result)
            result.put("isShowPlusIcon", false);
        }
        result.put("title","在线咨询"+diseaseName+"相关问题");
        result.put("subTitle","智能匹配 · 秒级接诊 · 权威解答");
        result.put("picUrl","https://storage.360buyimg.com/pubfree-bucket/d5321…707/2f20bfb2/6f8af74798a2c07cc5d34f04f837ce76.png");
        String jumpUrl = buildJumpUrl(diseaseName,userPin);
        result.put("jumpUrl",jumpUrl);
    }

    private  boolean isPlus(String userPin,Map result){
       // plus25年需求后 不需要再调用isPlus接口
//        Boolean isPlus = userInfoService.isPlus(userPin);
//        if(!isPlus){
//            return false;
//        }
        List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
        UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
        if(Objects.isNull(userBeneficialDTO)){
            return false;
        }
        //residueCount 是跟前端约定的剩余次数，plus25年需求改为不下发；改为下发count字段，前端就不需要处理
        result.put("residueCount",userBeneficialDTO.getResidueCount());
        result.put("count",userBeneficialDTO.getResidueCount());
        result.put("iconText","PLUS免费");
        return true;
    }

    /**
     * 构建问医生文案等数据
     * @param result
     */
    private void buildAskDoctorTagAndOther(Map result,String diseaseName,String userPin) {
        if (userPin == null) {
            result.put("isShowPlusIcon", false);
            result.put("buttonText", "9.9元起问诊");
        } else {
            Boolean plus = isPlus(userPin,result)
            result.put("isShowPlusIcon", false);
            if (plus) {
                result.put("buttonText", "0元问医生");
            } else {
                result.put("buttonText", "9.9元起问诊");
            }
        }
        String jumpUrl = buildJumpUrl(diseaseName,userPin);
        result.put("title","快速问医生");
        result.put("subTitle","专业医生·症状咨询·诊断治疗");
        result.put("picUrl","https://storage.360buyimg.com/pubfree-bucket/d5321e61552b42248f76c1f446911707/2f20bfb2/26e2953847f0ab0e08b496fdcefcaa64.png");
        // old:https://m.healthjd.com/s/jdDoctorServe?hy_entry=SearchTopCard_SelfsupportDoc
        result.put("jumpUrl",jumpUrl);
    }

    private String buildJumpUrl(String diseaseName,String userPin){
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setMaterial(diseaseName);
        adviceParamDTO.setConfigType(AdviceConfigEnumCollection.ConfigType.QUERY.getType());
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        adviceParamDTO.setChannel(6);
        adviceParamDTO.setRole(0);
        adviceParamDTO.setPin(userPin);
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(adviceParamDTO);
        String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&saveSession=true&sourceId=1";
        if (Objects.nonNull(adviceAssociateDTO)){
            jumpUrl = "https://m.healthjd.com/s/preInquiryNew?configId=%s&configType=4&material=%s&pageFrom=AppSearch_Guidefloat" ;
            jumpUrl = String.format(jumpUrl,adviceAssociateDTO.getConfigId(),diseaseName);
        }
        return jumpUrl;
    }

    private String getProfessionTypeName(Long doctorId){
        if (doctorId == null){
            logger.warn("GetPageTextsScript param illegal");
            return ;
        }
        // 调用rpc接口查询医生基本信息
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
        // 兜底"医生"
        String professionTypeName = "医生";
        if (doctorBaseInfoClientDTO != null && StringUtil.isNoneBlank(doctorBaseInfoClientDTO.getProfessionTypeName())) {
            professionTypeName = doctorBaseInfoClientDTO.getProfessionTypeName();
        }
        return professionTypeName;
    }

    /**
     * 获取导诊温馨提示语
     * @param result
     * @param doctorId
     */
    private  void getPrelnquiryTips( Map result,String professionTypeName ){

        /**
         * {"relnquiryContent":"真实医生解答·24小时内回复·不满意可申诉","privateRelnquiryContent":"真实医生解答·24小时内回复"}
         * 变更：20231114
         * 【医生】---- 温馨提示：医生在医院工作繁忙，休息时间会尽快回复您；服务不满意可申诉。
         * 【非医】---- 温馨提示：{接诊人职业}平时工作繁忙，休息时间会尽快回复您；服务不满意可申诉。
         *
         */
        String tipContent = "温馨提示：" ;
        if ("医生".equals(professionTypeName)) {
            tipContent += professionTypeName + "在医院工作繁忙，休息时间会尽快回复您";
        }else {
            tipContent += professionTypeName + "平时工作繁忙，休息时间会尽快回复您";
        }
        result.put("tipContent", tipContent);
    }


}
