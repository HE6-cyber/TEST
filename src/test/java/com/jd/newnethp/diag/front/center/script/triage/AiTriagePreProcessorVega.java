package com.jd.newnethp.diag.front.center.script.triage;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicalpromise.MedicalPromiseJsfExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam;
import com.jdh.o2oservice.export.report.dto.MedicalReportSummaryDTO;
import com.jdh.o2oservice.export.report.dto.PromiseMedicalReportDTO;
import com.jdh.o2oservice.export.report.query.OuterOrderRequest;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author liliting1
 * @Date 2025/2/19
 * @Description:
 * @Version 1.0
 */
public class AiTriagePreProcessorVega extends SingletonScript {

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Resource
    private MedicalPromiseJsfExportRpc medicalPromiseJsfExportRpc;
    @Autowired
    private DepartmentRpc departmentRpc;

    /**
     * sku 和 科室的映射关系
     */
    private static Map<String,Long> sku_departmentMap = new HashMap();
    /**
     * 区分性别的sku
     */
    private static Set<String> diff_sex_sku = new HashSet<>();

    {
        diff_sex_sku.add("100092081943");
        diff_sex_sku.add("100089607467");
        diff_sex_sku.add("100117903768");


        // key：sku value：二级科室id
        //呼吸内科
        sku_departmentMap.put("100077601060",7300072L);
        sku_departmentMap.put("100106308492",7300072L);
        sku_departmentMap.put("100133417961",7300072L);
        sku_departmentMap.put("100123440630",7300072L);
        sku_departmentMap.put("100133417701",7300072L);
        sku_departmentMap.put("100123369476",7300072L);
        sku_departmentMap.put("100092081929",7300072L);
        sku_departmentMap.put("100164437058",7300072L);
        sku_departmentMap.put("100133417709",7300072L);
//        sku_departmentMap.put("100262274478",7300072L);
//        sku_departmentMap.put("100198632229",7300072L);
        sku_departmentMap.put("100204181855",7300072L);
        sku_departmentMap.put("100204181839",7300072L);
        sku_departmentMap.put("100204181857",7300072L);
        sku_departmentMap.put("100270591650",7300072L);
        sku_departmentMap.put("100270591656",7300072L);



        //小儿内科
        sku_departmentMap.put("100092081947",7300016L);
        sku_departmentMap.put("100132330074",7300016L);
        sku_departmentMap.put("100111997087",7300016L);
        sku_departmentMap.put("100111999813",7300016L);
        sku_departmentMap.put("100133417713",7300016L);
        sku_departmentMap.put("100215474952",7300016L);
        sku_departmentMap.put("100215474954",7300016L);

        // 内分泌科
        sku_departmentMap.put("100089607417",7300078L);
        sku_departmentMap.put("100123369482",7300078L);
        sku_departmentMap.put("100098754588",7300078L);
        sku_departmentMap.put("100133417697",7300078L);
        sku_departmentMap.put("100215474934",7300078L);
        sku_departmentMap.put("100215474950",7300078L);
        sku_departmentMap.put("100215474920",7300078L);

        //心血管内科
        sku_departmentMap.put("100106032735",7300073L);
        sku_departmentMap.put("100106032739",7300073L);

        // 消化内科
        sku_departmentMap.put("100102462826",7300075L);
        sku_departmentMap.put("100102462828",7300075L);
        sku_departmentMap.put("100092081949",7300075L);

        //1男性-皮肤科  2女性-妇科
        sku_departmentMap.put("100092081943_1",7300035L);
        sku_departmentMap.put("100092081943_2",7300084L);
        //1男性-内分泌科  2女性-妇科
        sku_departmentMap.put("100089607467_1",7300078L);
        sku_departmentMap.put("100089607467_2",7300084L);


        //皮肤科
        sku_departmentMap.put("100123440628",7300035L);
        sku_departmentMap.put("100105582197",7300035L);
        sku_departmentMap.put("100102462812",7300035L);
        sku_departmentMap.put("100122708828",7300035L);


        // 全科
        sku_departmentMap.put("100102462832", 7300230L);
        sku_departmentMap.put("100102462804", 7300230L);
        sku_departmentMap.put("100089607445", 7300230L);
        sku_departmentMap.put("100123369438", 7300230L);
        sku_departmentMap.put("100111907761", 7300230L);
        sku_departmentMap.put("100164437082", 7300230L);
        sku_departmentMap.put("100164437056", 7300230L);

        //普通内科 7300106
        sku_departmentMap.put("100216747372", 7300106L);
        sku_departmentMap.put("100216747346", 7300106L);

        //id:7300241, departName:"感染内科",
        sku_departmentMap.put("100262274478", 7300241L);
        sku_departmentMap.put("100198632229", 7300241L);

        //测试sku
        sku_departmentMap.put("100117903768", 7300073L);
        sku_departmentMap.put("100117903768_1", 7300078L);
        sku_departmentMap.put("100117903768_2",7300084L);

    }



    @Override
    public Object run(Binding binding) {
        logger.info("AiTriagePreProcessorVega-->inter,param={}",binding.getVariables());
        TriageDepartmentDTO departmentDTO = null;
        if (!binding.hasVariable("triageDepartmentParam")) {
            return null;
        }
        TriageDepartmentParam param = (TriageDepartmentParam) binding.getVariable("triageDepartmentParam");
        String inquiryGuideScene = param.getInquiryGuideScene();
        Map<String,String> urlParamMap = getDiagReportId(param);
        if (!checkBusiness(inquiryGuideScene,urlParamMap)){
            return null;
        }
        String diagReportId = urlParamMap.get("diagReportId");
        Map result = new HashMap();
        String key = "";
        TriageDepartmentDTO triageDepartmentDTO = new TriageDepartmentDTO();

        Long patientId = param.getPatientId();
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(param.getUserPin());
        intHosPatientInfoDTO.setPatientId(patientId);
        IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
        if (patientInfo != null){
            Date date = DateUtil.parseDateWithPatterns(patientInfo.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE);
            Integer age = AgeUtil.getAge(date);
            //如果患者年龄小于等于14岁  则直接返回小儿内科
            if (Objects.nonNull(age) && age <= 14 ){
                triageDepartmentDTO.setFirstDepartmentId(5L);
                triageDepartmentDTO.setFirstDepartmentName("儿科");
                triageDepartmentDTO.setSecondDepartmentId(7300016L);
                triageDepartmentDTO.setSecondDepartmentName("小儿内科");
                result.put("result",triageDepartmentDTO);
                return result;
            }
            OuterOrderRequest outerOrderRequest = new OuterOrderRequest();
            outerOrderRequest.setMedicalPromiseId(Long.valueOf(diagReportId.toString()));
            outerOrderRequest.setPatientId(patientId);
            outerOrderRequest.setUserPin(param.getUserPin());
            outerOrderRequest.setReportDetail(false);
            MedicalReportSummaryDTO medicalReportSummaryDTO = medicalPromiseJsfExportRpc.queryListByMedPromiseId(outerOrderRequest);
            if (medicalReportSummaryDTO != null) {
                List<PromiseMedicalReportDTO> reportDtoList = medicalReportSummaryDTO.getReportDtoList();
                if (CollectionUtil.isNotEmpty(reportDtoList)){
                    PromiseMedicalReportDTO promiseMedicalReportDTO = reportDtoList.get(0);
                    String skuId = promiseMedicalReportDTO.getServiceId();
                    key = skuId;
                    if (diff_sex_sku.contains(skuId)){
                        //患者性别 1-男；2-女；3-保密
                        key = skuId + "_" + patientInfo.getSex();
                    }
                }
            }
        }
        if (sku_departmentMap.containsKey(key)){
            Long secondDepartmentCode = sku_departmentMap.get(key);
            DepartParam departParam = new DepartParam();
            departParam.setDepartId(secondDepartmentCode);
            departParam.setTenantCode(TenantTypeEnum.JD_JD.getCode());
            DepartmentInfoDTO departmentInfoDTO = departmentRpc.queryParentDepartBySecondDepartmentCode(departParam);

            BeanUtils.copyProperties(departmentInfoDTO,triageDepartmentDTO);
            result.put("result",triageDepartmentDTO);
            logger.info("AiTriagePreProcessorVega-->run,pin:{},patientInfo:{},triageDepartmentDTO={}", param.getUserPin(), JsonUtil.toJSONString(patientInfo),triageDepartmentDTO);
            return result;
        }

        if (StringUtil.isNotEmpty(key)){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_FASS_SCRIPT_ERROR,
                    System.currentTimeMillis(),
                    String.format("新增体检报告套餐，没有加分诊映射，请联系业务,skuId=%s,logId=%s",key, MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    private Boolean checkBusiness(String inquiryGuideScene,Map<String,String> urlParamMap){
        if (MapUtils.isEmpty(urlParamMap) || !urlParamMap.containsKey("diagReportId")||!urlParamMap.containsKey("diagReportType")){
            return false;
        }
        String diagReportType = urlParamMap.get("diagReportType");
        String diagReportId = urlParamMap.get("diagReportId");

        if (!"10006".equals(diagReportType) || StringUtil.isEmpty(diagReportId)){
            return false;
        }
        return true;
    }

    private Map<String,String> getDiagReportId(TriageDepartmentParam param) {
        if (param == null || !"95".equals(param.getInquiryGuideScene())){
             return null;
        }
        if(MapUtils.isEmpty(param.getExtension()) || !param.getExtension().containsKey("page_name")){
            return null;
        }
        Map<String,String> result = new HashMap<>();
        String name_page = param.getExtension().get("page_name");
        Map<String, String> paramsForUrl = HttpUtil.getParamsForUrl(name_page);
        if (MapUtils.isNotEmpty(paramsForUrl) && paramsForUrl.containsKey("diagReportId")){
            String diagReportId = paramsForUrl.get("diagReportId");
            String diagReportType = paramsForUrl.get("diagReportType");
            result.put("diagReportId",diagReportId);
            result.put("diagReportType",diagReportType);
            return result;
        }
        return null;
    }

}
