package com.jd.newnethp.diag.front.center.service.tool;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.GwSecureTransportUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author xuheng
 * @Classname JiuYiTongTool
 * @Description 邮件处理：就医通已履约未核销订单结算审批
 * 就医通Q2订单中目前有26单已履约，但因订单涉及高管、重症患者不方便在订单下操作绑定就诊人，故无法核销进行结算，结算金额32226元。
 * 绑定核销需患者姓名-性别-年龄，服务履约过程中已获得就诊人信息，经法务、合规、风控达成共识，由产研后台手动绑定就诊人信息进行订单核销。
 * @Date 2025/8/27 10:09
 */
public class JiuYiTongTool extends SingletonScript {
    @Autowired
    private PatientHealthFileService patientHealthFileService;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    static InvokeMeta userRightAdapterServiceJsf = new InvokeMeta();
    static {
        userRightAdapterServiceJsf.setAlias("xfyl_online");
        userRightAdapterServiceJsf.setTimeout(500);
        userRightAdapterServiceJsf.setToken("1024666");
        userRightAdapterServiceJsf.setInterfaceId("com.jd.health.management.platform.man.export.service.UserRightAdapterService");
    }

    static InvokeMeta fd2bServiceRecordGwServiceJsf = new InvokeMeta();
    static {
        fd2bServiceRecordGwServiceJsf.setAlias("jdh_medical_pop_prod_lf");
        fd2bServiceRecordGwServiceJsf.setTimeout(500);
        fd2bServiceRecordGwServiceJsf.setToken("pop_online");
        fd2bServiceRecordGwServiceJsf.setInterfaceId("com.jdh.medical.famdoc.pop.sdk.servicerecord.Fd2bServiceRecordGwService");
    }
    static InvokeMeta supplyChainServiceJsf = new InvokeMeta();
    //queryInProgressDemandOrderList
    static {
        supplyChainServiceJsf.setAlias("jdh_medical_pop_prod_lf");
        supplyChainServiceJsf.setTimeout(500);
        supplyChainServiceJsf.setToken("pop_online");
        supplyChainServiceJsf.setInterfaceId("com.jdh.medical.famdoc.pop.sdk.export.SupplyChainService");
    }

    /**
     * 20250827 帮辛宇处理5个就医通预约单
     * 321341062764新建预约单=900512457557176325
     * 321506153384新建预约单=900512599668584450
     * 318224763035新建预约单=900512786533220355
     * 317911939421新建预约单=900513244282781698
     * 322746601826新建预约单=900513395843956738
     */

    @Override
    public Object run(Binding binding) {

        //{"orderId": 176192156598289,"patientName":"hahaha","sex": "男","age": 20,"businessUserRightItemId": 176192156598449}
        com.jd.newnethp.vega.actuator.jsf.JsfActuator actuator = (com.jd.newnethp.vega.actuator.jsf.JsfActuator) binding.getVariable("vega-actuator-jsf");
        Long orderId = (Long) binding.getVariable("orderId");
        String patientName = (String) binding.getVariable("patientName");
        String sex = (String) binding.getVariable("sex");
        Integer age = (Integer) binding.getVariable("age");
        Long businessUserRightItemId = (Long) binding.getVariable("businessUserRightItemId");
        //获取用户服务包
        UserServicePackageDTO userServicePackageDTOByOrderId = getUserServicePackageDTOByOrderId(orderId, actuator);
        logger.info("JiuYiTongTool,订单id={},用户服务包={}",orderId,JsonUtil.toJSONString(userServicePackageDTOByOrderId));
        String userPin = userServicePackageDTOByOrderId.getUserPin();
        Long orderId1 = userServicePackageDTOByOrderId.getOrderId();
        if (!Integer.valueOf(1).equals(userServicePackageDTOByOrderId.getStatus())){
            logger.info("JiuYiTongTool,订单id={},服务包不可用，用户服务包={}",orderId,JsonUtil.toJSONString(userServicePackageDTOByOrderId));
            return "JiuYiTongTool,服务包不可用，订单id="+orderId1;
        }

        //获取档案信息
        PatientBaseInfoDTO patientBaseInfoDTO = getPatientIndo(userPin, patientName, sex, age);
        logger.info("JiuYiTongTool,订单id={},patientBaseInfoDTO={}",orderId,JsonUtil.toJSONString(patientBaseInfoDTO));

        //提交预约单
        String  demandOrderId= submitDemandOrderInfo(userServicePackageDTOByOrderId,patientBaseInfoDTO,userPin,businessUserRightItemId,actuator);;



        return demandOrderId;
    }

    private String submitDemandOrderInfo(UserServicePackageDTO userServicePackageDTO, PatientBaseInfoDTO patientInfoDetailDTO, String userPin, Long businessUserRightItemId, JsfActuator actuator) {
//        String s = "{\"uspId\":\"176192156598321\",\"businessUserRightItemId\":\"176192156598449\",\"diseaseDescriptionDemand\":\"主诉\",\"reservationHospital\":\"意向医院\",\"patientPin\":\"jd_42d3de6914536\",\"patientId\":\"13526372617581\",\"patientName\":\"hahaha\",\"patientNameMask\":\"*ahaha\",\"phone\":\"13*****0347\",\"phoneMask\":\"13*****0347\",\"phoneEncrypt\":\"F77F91FF75649642B1425598F9C6E4A4\",\"reportPicList\":[]}";
        // 参数类型
        // 参数对象
        //{
        //    "body" : "{\"reservationHospital\":\"123123\",\"uspId\":\"176184746312337\",\"businessUserRightItemId\":\"176184746312449\",\"diseaseDescriptionDemand\":\"123123\",\"patientPin\":\"jd_42d3de6914536\",\"patientId\":\"1337529296512365\",\"patientName\":\"徐恒\",\"patientNameMask\":\"*恒\",\"phoneMask\":\"13*****0347\",\"reportPicList\":[]}",
        //    "pin": "jd_42d3de6914536"
        //  }
        Map<String, Object> body = new HashMap();
        body.put("uspId",userServicePackageDTO.getRecordId());
        body.put("businessUserRightItemId",businessUserRightItemId);
        body.put("diseaseDescriptionDemand","挂号");
        body.put("reservationHospital","医院");
        body.put("patientPin",userPin);
        body.put("patientId",patientInfoDetailDTO.getPatientId());
        body.put("patientName",patientInfoDetailDTO.getPatientName());
        body.put("patientNameMask", MaskUtil.maskPrivacyName(patientInfoDetailDTO.getPatientName()));
        body.put("phoneMask",patientInfoDetailDTO.getPhoneMask());
        Map<String, String> param = new HashMap();
        param.put("pin", userPin);
        param.put("body", JsonUtil.toJSONString(body));
        Object[] args = new Object[]{param};
        String[] parameterTypes = new String[]{"java.util.Map"};
        //泛化调用
        try {
            Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(fd2bServiceRecordGwServiceJsf,"saveFd2bDemandOrderInfo",parameterTypes,args);
            logger.info("saveFd2bDemandOrderInfo->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfRes));
            if (Objects.nonNull(jsfRes) && jsfRes.containsKey("data")) {
                Object o = jsfRes.get("data");
                return "新建预约单="+o;
            }else if (JsonUtil.toJSONString(jsfRes).contains("存在正在进行中")){
                Map<String, Object> param1 = new HashMap();
                param1.put("pin", userPin);
                param1.put("uspId", userServicePackageDTO.getRecordId());
                Object[] args1 = new Object[]{param1};
                String[] parameterTypes1 = new String[]{"com.jdh.medical.famdoc.pop.sdk.export.param.DemandOrderQueryParam"};
                Map<String, Object> jsfRes1 = (Map<String, Object>) actuator.invoke(supplyChainServiceJsf,"queryInProgressDemandOrderList",parameterTypes1,args1);
                logger.info("queryInProgressDemandOrderList->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfRes));
                if (Objects.nonNull(jsfRes1) && jsfRes.containsKey("data")) {
                    Object o = jsfRes.get("data");
                    List<JSONObject> jsonObjects = JsonUtil.parseArray(JsonUtil.toJSONString(o), JSONObject.class);
                    Object o1 = jsonObjects.get(0).get("demandOrderCode");
                    return "已存在预约单="+o1;
                }
            }
        } catch (Exception e) {
            logger.error("saveFd2bDemandOrderInfo->run is error", e);
        }
        return null;
    }

    private PatientBaseInfoDTO getPatientIndo(String userPin, String patientName, String sex, Integer age) {
        PatientBaseInfoDTO patientBaseInfoDTO = null;
        //获取pin的患者列表
        List<PatientBaseInfoDTO> patientInfoList = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
        if (CollectionUtil.isNotEmpty(patientInfoList)){
            // 筛选 patientName 等于 "asd"，获取第一个 birthday
            Optional<PatientBaseInfoDTO> first = patientInfoList.stream()
                    .filter(p -> patientName.equals(p.getPatientName()))
                    .findFirst();
            // 如果有结果，取出值
            if (first.isPresent()) {
                patientBaseInfoDTO = first.get();
            }
            if (patientBaseInfoDTO == null && patientInfoList.size()>19){
                return patientInfoList.get(0);
            }
        }
        if (patientBaseInfoDTO == null){
            //创建一个档案
            Date date = DateUtil.addYears(new Date(), -age);
            String birthday = DateUtil.formatDate(date, "yyyy-MM-dd");
//            String testPhone = "13552580347";
            String testPhone = "13501105660";
            Long patientId = createPatient(userPin, patientName, sex, birthday, testPhone);
            List<PatientBaseInfoDTO> patientInfoList1 = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
            // 筛选 patientName 等于 "asd"，获取第一个 birthday
            Optional<PatientBaseInfoDTO> first = patientInfoList1.stream()
                    .filter(p -> patientId.equals(p.getPatientId()))
                    .findFirst();
            // 如果有结果，取出值
            if (first.isPresent()) {
                patientBaseInfoDTO = first.get();
            }
        }
        return patientBaseInfoDTO;
    }

    Long createPatient(String userPin, String patientName, String sex, String birthday, String phone){
        try {
            PatientInfoDetailDTO patientInfoDetailDTO = new PatientInfoDetailDTO();

            // 自动建档
            patientInfoDetailDTO.setUserPin(userPin);
            patientInfoDetailDTO.setPatientName(patientName);
            patientInfoDetailDTO.setBirthday(birthday);
            patientInfoDetailDTO.setSex(sex.equals("男") ? 1 : 2);
            patientInfoDetailDTO.setPhoneCountryCode("86");
            patientInfoDetailDTO.setPhone(GwSecureTransportUtil.encryptWithRandom(phone, 6, "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCfLe9G0rOZUZ12GbStvam3Be4EwtkMipKTuhKqYKkEQcH8ic3gjQTyO02IOXbYAhH2ZoCb/9TcphzjUDC5clxLmj1ZMhDjKmSah/zkNnVV0R3rDCI8G/NHxHILEMbjh55W3jOn6jOTT14X0EkSt7Cw9XJ7o1VfxCeRtd0ya7++CQIDAQAB"));
            PatientInfoDetailDTO newPatient = patientHealthFileService.upOrInsertPatientInfoV2(userPin, patientInfoDetailDTO);
            if (newPatient == null || newPatient.getPatientId() == null || newPatient.getPatientId() < 0) {
                return null;
            }else {
                return newPatient.getPatientId();
            }
        } catch (Exception e) {
            logger.error("JiuYiTongTool.createPatient.run,error", e);
        }
        return null;
    }

    private UserServicePackageDTO getUserServicePackageDTOByOrderId(Long orderId,JsfActuator actuator) {
        // 参数类型
        // 参数对象
        Map<String, Object> param = new HashMap();
        param.put("orderId", orderId);
        Object[] args = new Object[]{param};
        String[] parameterTypes = new String[]{"com.jd.health.management.platform.man.export.param.UserServicePackageRecrodParam"};
        //泛化调用

        try {
            Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(userRightAdapterServiceJsf,"getServicePackageRecrodByPage",parameterTypes,args);
            logger.info("getUserServicePackageDTOByOrderId->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfRes));
            if (Objects.nonNull(jsfRes) && jsfRes.containsKey("data")) {
                Object o = jsfRes.get("data");
                Pagination pagination = JsonUtil.parseObject(JsonUtil.toJSONString(o), Pagination.class);
                Object o1 = pagination.getData().get(0);
                return JsonUtil.parseObject(JsonUtil.toJSONString(o1),UserServicePackageDTO.class);

            }
        } catch (Exception e) {
            logger.error("getUserServicePackageDTOByOrderId->run is error", e);
        }
        return null;
    }
}
