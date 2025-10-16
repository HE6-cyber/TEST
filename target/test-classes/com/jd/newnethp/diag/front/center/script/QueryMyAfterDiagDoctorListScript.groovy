package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.springframework.beans.factory.annotation.Value

import javax.annotation.Resource

/**
 * 查询用户的诊后报道医生
 * functionId: QueryMyAfterDiagDoctorList
 * @author zhangyafeng1
 * @date 2023-04-25 01:34
 */
class QueryMyAfterDiagDoctorListScript extends SingletonScript {
    @JsfActuator(export = "com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport", isDynamicAlias = true, alias = '${com.jd.newnethp.trade.center.export.alias}', isDynamicToken = true, token = '${com.jd.newnethp.trade.center.export.token}')
    private JsfActuatorProxy jsfResourceActuatorForDiag;
    @JsfActuator(export = "com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient", isDynamicAlias = true, alias = '${com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.alias}', isDynamicToken = true, token = '${com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.token}')
    private JsfActuatorProxy jsfResourceActuatorForDoctor;
    // 设置各个租户返回的医生数量
    private static Map<String, Integer> doctorSizeConfig = new HashMap<String, Integer>() {{put("JD1000", 1)}};

    @Value('${ducc-env}')
    private String env;
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    Object run(Binding binding) {
        logger.info("QueryMyAfterDiagDoctorListScript->callRpcQueryDoctor->开始调用,env:{}", env);
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> doctorList = new ArrayList<>();
        def pin = binding.getVariable("pin") as String
        if (StringUtil.isBlank(pin)) {
            return result;
        }
        result.put("doctorList", doctorList);
        // 业务来源的租户
        def tenantTypeSource = binding.getVariable("tenantType") as String
        // 调用rpc查询用户的诊后订单
        JSONObject diag = callRpcQueryUserAfterDiag(pin, tenantTypeSource)
        if (Objects.nonNull(diag)) {
            Map<String, Object> doctorMap = new HashMap<>();
            // 从问诊单取出接诊医生id和接诊医生的租户，再调用查医生的接口
            Long receptionDoctorId = diag.getLong("receptionDoctorId");
            // 现在问诊单的租户是啥，必须是那个租户的医生才能接诊，所以问诊单的租户和医生的租户是相同的
            String tenantType = diag.getString("tenantType");
            JSONObject doctor = callRpcQueryDoctor(receptionDoctorId, tenantType);
            if (Objects.nonNull(doctor)) {
                doctorMap.put("doctorId", receptionDoctorId);
                doctorMap.put("docName", doctor.getString("docName"));
                doctorMap.put("doctorHeadPic", doctor.getString("doctorHeadPic"));
                doctorMap.put("doctorTitleName", doctor.getString("doctorTitleName"));
                doctorMap.put("secondDepartName", doctor.getString("secondDepartName"));
                doctorMap.put("hospitalName", doctor.getString("hospitalName"));
                doctorMap.put("hospitalId", doctor.getLong("hospitalId"));
                hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorMap),Arrays.asList("hospitalName"),String.valueOf(doctorMap.get("hospitalId")),Map.class);
                logger.info("QueryMyAfterDiagDoctorListScript->callRpcQueryDoctor->doctorMap:{}", JsonUtil.toJSONString(doctorMap));
                if (Objects.equals(env, "yfb")) {
                    // 20230621 将银发通医生主页链接换成公域医生主页链接
                    // 银发通医生主页链接
//                    String jumpUrl = new StringBuilder("https://hospital-yf.healthjd.com/smk/inquiry/doctordetail?doctorId=").append(receptionDoctorId).append("&skuId=&limitCount=20&pageNo=1&pageSize=20").toString();
                    // 公域医生主页链接
                    String jumpUrl = new StringBuilder("https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=").append(receptionDoctorId).toString();
                    doctorMap.put("jumpUrl", jumpUrl);
                } else {
                    // 20230621 将银发通医生主页链接换成公域医生主页链接
                    // 银发通医生主页链接
//                    String jumpUrl = new StringBuilder("https://hospital.healthjd.com/smk/inquiry/doctordetail?doctorId=").append(receptionDoctorId).append("&skuId=&limitCount=20&pageNo=1&pageSize=20").toString();
                    // 公域医生主页链接
                    String jumpUrl = new StringBuilder("https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=").append(receptionDoctorId).toString();
                    doctorMap.put("jumpUrl", jumpUrl);
                }
                doctorList.add(doctorMap);
            }
        }
        logger.info("QueryMyAfterDiagDoctorListScript->callRpcQueryDoctor->doctorList:{}", JsonUtil.toJSONString(doctorList));

        return result;
    }

    /**
     * rpc查询获取用户诊后单
     * @return
     */
    private JSONObject callRpcQueryUserAfterDiag(String pin, String tenantTypeSource) {
        // 参数类型
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "com.jd.newnethp.trade.center.export.core.param.QueryEsListParam"};
        // 参数对象
        Map param = new HashMap();
        param.put("userPin", pin);
        // 一般情况下一对医患只有一个诊后报道单，从配置中取的这个租户要返回的医生数量，当做size去查诊后报道问诊单
        param.put("pageSize", doctorSizeConfig.get(tenantTypeSource));
        param.put("pageIndex", 1);
        param.put("tenantType", Lists.newArrayList(tenantTypeSource));
        param.put("diagTypeList", Lists.newArrayList(10001));
        Map nhpClientInfo = buildClientInfo()
        Object[] args = new Object[]{nhpClientInfo, param};
        //泛化调用
        Object jsfResultObj = jsfResourceActuatorForDiag.generalizationInvoke("queryNethpDiagInfoList", parameterTypes, args);
        logger.info("QueryMyAfterDiagDoctorListScript->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject pagination = jsonObject.getJSONObject("data");
        if (Objects.nonNull(pagination)) {
            JSONArray data = pagination.getJSONArray("data")
            if (CollectionUtil.isNotEmpty(data)) {
                // 从pagination中取出data
                return pagination.getJSONArray("data").get(0);
            }
        }
        return null;
    }

    /**
     * rpc查询获取医生信息
     * @return
     */
    private JSONObject callRpcQueryDoctor(Long doctorId, String doctorTenantType) {
        // 头像、姓名、科室、职称、医院
        // 参数类型
        String[] parameterTypes = new String[]{"com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        // 参数对象
        Map param = new HashMap();
        param.put("doctorId", doctorId);
        param.put("tenantId", doctorTenantType);
        Map nhpClientInfo = buildClientInfo()
        Object[] args = new Object[]{param, nhpClientInfo};
        //泛化调用
        Object jsfResultObj = jsfResourceActuatorForDoctor.generalizationInvoke("queryDoctorBaseInfoByDocId", parameterTypes, args);
        logger.info("QueryMyAfterDiagDoctorListScript->callRpcQueryDoctor,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject doctor = jsonObject.getJSONObject("data");
        return doctor;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "QueryAfterDiagOrderListByUserScript");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }
}
