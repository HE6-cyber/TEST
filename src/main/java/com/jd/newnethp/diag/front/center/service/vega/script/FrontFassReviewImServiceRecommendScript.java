package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.*;

/**
 * 复诊续方诊中推荐服务
 * @author lijingyi30
 * @date 2024-08-06 16:47
 */
public class FrontFassReviewImServiceRecommendScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassReviewImServiceRecommendScript.class);
    private static String config = "[\n" +
            "            {\n" +
            "                \"buttonName\": \"去咨询\",\n" +
            "                \"subTitle\": \"30秒内响应，99%好评\",\n" +
            "                \"avatar\": \"https://img11.360buyimg.com/imagetools/jfs/t1/237146/10/25391/77382/66e162e3F7320d61c/a4d306c5c4c0d055.png\",\n" +
            "         \n" +
            "                \"title\": \"问医生\",\n" +
            "                \"type\": 1,\n" +
            "                \"jumpUrl\": \"https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=97&pageFrom=ReviewInDiag\"\n" +
            "            },\n" +
            "            {\n" +
            "                \"buttonName\": \"去咨询\",\n" +
            "                \"subTitle\": \"添加药师企微快速咨询用药问题\",\n" +
            "                \"iconType\": 2,\n" +
            "                \"type\": 2,\n" +
            "                \"avatar\": \"https://img12.360buyimg.com/imagetools/jfs/t1/177004/10/48461/89471/66e162e3Fd58ab704/07d970f3fec6ec47.png\",\n" +
            "                \"title\": \"问药师\",\n" +
            "                \"jumpUrl\": \"https://3.cn/-10h4pttr\",\n" +
            "                \"text\": \"9:00-21:00\"\n" +
            "            }\n" +
            "        ]";
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;
    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassReviewImServiceRecommendScript->run,binding={}",JsonUtil.toJSONString(binding));
        Map param = binding.getVariables();
        if(MapUtils.isEmpty(param) ||StringUtil.isBlank((String) param.get("pin")) || StringUtil.isBlank(config)){
            return null;
        }
        String diagId = (String) param.get("diagId");
        List<Map> resultList = JsonUtil.parseObject(config,List.class);
        Map queryDoctor = resultList.get(0);
        //问医卡片
        PlusBeneficialRemainParamDTO plusParam = new PlusBeneficialRemainParamDTO();
        String jumpUrl = (String) queryDoctor.get("jumpUrl");
        if(StringUtil.isNotBlank(diagId)){
            jumpUrl += "&diagId="+diagId;
            RxQueryParam rxQueryParam = new RxQueryParam();
            rxQueryParam.setDiagId(Long.valueOf(diagId));
            try {
                List<RxDetailDTO> rxDetailDTOS = rxCenterDoctorExportServiceRpc.findRxInfoByDiagId(rxQueryParam);
                if(Objects.nonNull(rxDetailDTOS) && Objects.nonNull(rxDetailDTOS.get(0))){
                    RxInfoDTO rxInfoDTO = rxDetailDTOS.get(0).getRxInfoDTO();
                    List<RxSkuDTO> rxSkuDTOS = rxDetailDTOS.get(0).getRxSkuDTOS();
                    if(Objects.nonNull(rxInfoDTO) && CollectionUtil.isNotEmpty(rxSkuDTOS) && Objects.nonNull(rxSkuDTOS.get(0))){
                        RxSkuDTO rxSkuDTO = rxSkuDTOS.get(0);
                        if(Objects.nonNull(rxSkuDTO.getSkuId())){
                            jumpUrl += "&drugskuId=" + rxSkuDTO.getSkuId().toString();
                        }
                        if(StringUtil.isNotBlank(rxSkuDTO.getMedicineName()) && StringUtil.isNotBlank(rxInfoDTO.getDisease())) {
                            List<Map> disease = JsonUtil.parseObject(rxInfoDTO.getDisease(),List.class);
                            Map diseaseMap = disease.get(0);
                            jumpUrl += "&medicineName="+rxSkuDTO.getMedicineName() + "&diseaseName=" + diseaseMap.get("name");
                        }
                    }
                }
            }catch (Exception e){
                logger.error("FrontFassReviewImServiceRecommendScript->run,查询处方出错！");
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_PRESCRIPTION_ERROR,
                        String.format("预问诊页查询处方出错！ logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            }
        }
        queryDoctor.put("jumpUrl",jumpUrl);
        // 查询用户plus权益
        plusParam.setUserPin((String) param.get("pin"));
        plusParam.setBeneficialProvider(202);
        PlusBeneficialRemainDTO plusRes = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(plusParam);
        Boolean isPlus = beneficialJdPlusExportServiceRpc.isPlus((String) param.get("pin"));
        // 如果是plus并且有问诊权益次数
        if (BooleanUtils.isTrue(isPlus)) {
            //iconType=1 plus，2 免费咨询
            queryDoctor.put("iconType",1);
        }
        if (Objects.nonNull(plusRes) && plusRes.getCount() > 0) {
            //iconType=1 plus，2 免费咨询
            queryDoctor.put("iconType",1);
            queryDoctor.put("text",plusRes.getCount()+"次免费");
        }
//        if (Objects.nonNull(plusRes) && plusRes.getCount() > 0) {
//            //iconType=1 plus，2 免费咨询
//            queryDoctor.put("iconType",1);
//            queryDoctor.put("text",plusRes.getCount()+"次免费");
//        }else {
//            resultList.remove(0);
//        }

        //问药师卡片
        Map map = new HashMap();
        map.put("result",resultList);
        logger.info("FrontFassReviewImServiceRecommendScript->run,map={}",JsonUtil.toJSONString(map));
        return map;

    }

}
