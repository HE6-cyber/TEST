package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.alibaba.fastjson.TypeReference;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.elextend.NethpApacheSha256;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import com.schibsted.spt.data.jslt.impl.BuiltinFunctions;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 签名校验
 * @author zhangkai317
 */
@Slf4j
@Component("proDiagSignCheckInit")
public class ProDiagSignCheckInitImpl implements ProDiagInitParam{

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private ProDiagConfigurable proDiagConfigurable;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SIGN_CHECK,false);
        String specialParam = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SPECIAL_PARAM, String.class);
        String duccKey = ProDiagGuideConstant.SIGN_PREFIX + specialParam;
        String signConfig = proDiagConfigurable.getSignConfig(ProDiagGuideConstant.SIGN_PREFIX + specialParam);
//        logger.info("ProDiagSignCheckInitImpl ducckey:{},signConfig:{}",duccKey,signConfig);
        try{
            String data = JSLTUtil.jsonAdapt(duccKey, signConfig, JsonUtil.toJSONString(proDiagGuideContext.getContextParam()));
            logger.info("ProDiagSignCheckInitImpl signData:{}",data);
            List<String> list = JsonUtil.parseObject(data,new TypeReference<List<String>>(){});
            if(CollectionUtil.isNotEmpty(list) && list.size() == 2){
                if(list.get(0).equals(list.get(1))){
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SIGN_CHECK,true);
                }
            }
        }catch (Exception e){
            logger.info("ProDiagSignCheckInitImpl-->initParam 签名校验失败",e);
        }

    }

//    public static void main(String[] args) {
//        BuiltinFunctions.functions.put(NethpApacheSha256.FUNCTION_NAME,new NethpApacheSha256());
//        String data = JSLTUtil.jsonAdapt("1233", "[nethp-apache-sha256(.userPin+\"_EQJK_\"+.originalParam.reportId+.originalParam.inquiryGuideScene),.originalParam.eSign]",
//                "{\"specialParam\":\"inquiryGuideScene10\",\"userPin\":\"铸剑书生\",\"commonBeneficial\":{\"advantageDescriptions\":[\"动态血糖仪极速图文\"],\"beneficialAttribute\":405,\"beneficialCategory\":4,\"beneficialId\":121792394428465,\"beneficialName\":\"动态血糖仪极速图文\",\"beneficialProvider\":189,\"beneficialType\":-1,\"cardSign\":1,\"currentStatus\":2,\"departments\":[],\"diagType\":10003,\"diagTypes\":[],\"distributionChannel\":4,\"doctorPins\":[],\"doctorTitles\":[],\"effectiveDate\":\"2022-05-12 15:55:57\",\"expiryDate\":\"2022-06-12 00:00:00\",\"hospitalGrades\":[],\"packageId\":121792394428433,\"packageName\":\"测试动态血糖仪极速图文\",\"relationFlag\":0,\"residueCount\":5,\"serviceIntroduces\":[\"动态血糖仪极速图文\"],\"servicePackageConfigId\":121690978779153,\"servicePackageRecordId\":121792394428433,\"settleAddPriceCodes\":[],\"skuId\":-10000008,\"totalCount\":5,\"useFlag\":0},\"helloContent\":\"下午好\",\"originalParam\":{\"BeneficialAttribute\":\"405\",\"reportType\":\"XueTang\",\"sourceId\":\"1\",\"saveSession\":\"true\",\"eSign\":\"bacc5a5e5e749de5b7e2cccabf323b91c189eacf27bdc98629c579842782ae0e\",\"reportId\":\"164310416205241430\",\"patientId\":\"164310416205241430\",\"reportSourceId\":\"10\",\"quickAnswer\":\"true\",\"beneficialId\":\"121792394428465\",\"inquiryGuideScene\":\"10\"},\"signCheck\":false}\n");
//        List<String> list = JsonUtil.parseObject(data,new TypeReference<List<String>>(){});
//
//        System.out.println(JsonUtil.toJSONString(list));
//        if(CollectionUtil.isNotEmpty(list) && list.size() == 2){
//            if(list.get(0).equals(list.get(1))){
//                System.out.println(12333);
//            }
//        }
//    }
}
