package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.abtest.sdk.utils.CollectionUtils
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta
import com.jd.newnethp.vega.actuator.jsf.JsfActuator
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import java.math.RoundingMode
import java.util.function.Function
import java.util.stream.Collectors

/**
 * 查询历史438问诊单信息
 * author ext.menghan
 * FrontFassGet483DiagScript
 * @date 2023/5/5 17:14
 */
class Get483DiagScript extends SingletonScript{
    private Logger logger = LoggerFactory.getLogger(getClass());

    static InvokeMeta diagInfoQueryExportJsf = new InvokeMeta();
    static String queryDiagMethodName;
    static {
        diagInfoQueryExportJsf.setAlias("jdhyf");
        diagInfoQueryExportJsf.setTimeout(5000);
        diagInfoQueryExportJsf.setToken("123456");
        diagInfoQueryExportJsf.setInterfaceId("com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport");
        queryDiagMethodName = "queryNethpDiagInfoList";
    }

    static InvokeMeta doctorInfoSearchExportClientJsf = new InvokeMeta();
    static String queryDoctorMethodName;
    static {
        doctorInfoSearchExportClientJsf.setAlias("jdhyf");
        doctorInfoSearchExportClientJsf.setTimeout(5000);
        doctorInfoSearchExportClientJsf.setToken("123456");
        doctorInfoSearchExportClientJsf.setInterfaceId("com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient");
        queryDoctorMethodName = "queryDoctorInfoByDocId";
    }

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    Object run(Binding binding) {
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        // 1、从上下文获取pin
        Object pinObj = binding.getVariable("pin");
        logger.info("Get483DiagScript.run -> pinObj={}", JsonUtil.toJSONString(pinObj))
        if(Objects.isNull(pinObj)){
            logger.error("Get483DiagScript.run -> pinObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String pin = (String)pinObj;
        //试金石灰度
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "Get483DiagScript", null, true);
        if (!pageTouchstoneResult.getGrayscaleResultBool()) {
            return null;
        }

        Map<String, Object> diagBy483 = new HashMap<>();
        diagBy483.put("leftTitle","为您评估过的咨询师");
        diagBy483.put("rightTitle","重新评估");

        // 2、调用rpc方法查询用户已完成483场景问诊单
        List<Integer> businessSceneList = new ArrayList<>();
        businessSceneList.add(483);
        businessSceneList.add(504);
        JSONObject diagInfo = callRpcQuery438Diag(pin,actuator,businessSceneList);
        logger.info("Get483DiagScript.run -> diagInfo={}", JsonUtil.toJSONString(diagInfo))
        if (Objects.isNull(diagInfo)) {
            return null;
        }
        JSONObject diagInfoAll = callRpcQuery438Diag(pin,actuator,null);

        // 3、使用问诊单上的租户和接诊医生查询医生rpc接口获取医生信息
        Long doctorId = diagInfo.getLong("receptionDoctorId");
        String tenantType = diagInfo.getString("tenantType");
        JSONObject doctor = callRpcQueryDoctor(doctorId, tenantType,actuator)
        logger.info("Get483DiagScript.run -> doctor={}", JsonUtil.toJSONString(doctor))
        if (Objects.isNull(doctor)) {
            return null;
        }
        // 4、组装头像、姓名、职称、医院、好评、咨询量、从业年限、医生服务
        List<Map<String, Object>> dtoList = new ArrayList<>();
        Map<String, Object> jsonObject = new HashMap<>();
        jsonObject.put("doctorId",doctorId);
        jsonObject.put("tenantType",tenantType);
        jsonObject.put("doctorName",doctor.getString("doctorName"));
        jsonObject.put("doctorHeadPic",doctor.getString("doctorHeadPic"));
        jsonObject.put("doctorTitleId",doctor.getInteger("doctorTitleId"));
        jsonObject.put("doctorTitleName",doctor.getString("doctorTitleName"));
        jsonObject.put("hospitalId",doctor.getLong("hospitalId"));
        jsonObject.put("hospitalName",doctor.getString("hospitalName"));
        jsonObject.put("patientEvaluationRate",doctor.getDouble("patientEvaluationRate"));
        jsonObject.put("receivePatientNum",doctor.getLong("receivePatientNum"));
        jsonObject.put("averageResponseTime",doctor.getDouble("averageResponseTime"));

        jsonObject.put("serviceType",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getInteger("serviceType"));
        jsonObject.put("businessType",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getInteger("businessType"));
        jsonObject.put("diagType",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getInteger("diagType"));
        jsonObject.put("diagnoseStatus",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getInteger("diagnoseStatus"));
        jsonObject.put("platformDiagId",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getLong("platformDiagId"));
        jsonObject.put("serviceTypeId",Objects.isNull(diagInfoAll) ? null : diagInfoAll.getInteger("serviceTypeId"));
        //从业年限
        jsonObject.put("practiceString",buildPracticeTime(doctor.getDate("practiceTime")));



        /*
         * 服务进行排序，电话>视频>图文问诊
         * 若医生关闭或被下架所有服务，直接跳医生主页
         * 当露出电话服务，点击去咨询，跳转至填写问诊单页面
         * 当露出视频服务，点击去咨询，跳转至填写预约信息页面
         * 当露出图文问诊服务，点击去咨询，跳转至医生助手页
         */
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = JsonUtil.parseArray(doctor.getString("doctorServiceInfoClientDTO"),DoctorServiceInfoClientDTO.class);

        if (CollectionUtils.isNotEmpty(doctorServiceInfoClientDTO)) {
            List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorServiceInfoClientDTO.stream()
                    .filter(clientDTO ->
                            (clientDTO.getServiceTypeId() == 1 && clientDTO.getBusinessTypeId() == 0 && 8 == clientDTO.getOnSellStatus() && "basic".equals(clientDTO.getSceneCode()))
                            || (clientDTO.getServiceTypeId() == 2 && clientDTO.getBusinessTypeId() == 0 && 8 == clientDTO.getOnSellStatus() && "basic".equals(clientDTO.getSceneCode()))
                            || (clientDTO.getServiceTypeId() == 2 && clientDTO.getBusinessTypeId() == 0 && 8 == clientDTO.getOnSellStatus() && "customTime".equals(clientDTO.getSceneCode()))
                            || (clientDTO.getServiceTypeId() == 3 && clientDTO.getBusinessTypeId() == 0 && 8 == clientDTO.getOnSellStatus() && "basic".equals(clientDTO.getSceneCode()))
                            || (clientDTO.getServiceTypeId() == 3 && clientDTO.getBusinessTypeId() == 0 && 8 == clientDTO.getOnSellStatus() && "customTime".equals(clientDTO.getSceneCode()))
                    )
                    .collect(Collectors.toList())
            logger.info("Get483DiagScript.run -> doctorServiceInfoList={}", JsonUtil.toJSONString(doctorServiceInfoList))
            Map<Integer, DoctorServiceInfoClientDTO> maps = new HashMap<>();
            if (CollectionUtils.isNotEmpty(doctorServiceInfoList)) {
                for (DoctorServiceInfoClientDTO dto : doctorServiceInfoList) {
                    maps.put(dto.getServiceTypeId(), dto);
                }
                DoctorServiceInfoClientDTO dto = maps.get(maps.keySet().sort().reverse().get(0));
                jsonObject.put("docSkuId", dto.getSkuId());
                jsonObject.put("docSkuName", dto.getSkuName());
                jsonObject.put("docJdPrice", dto.getJdPrice());
                jsonObject.put("docServiceTypeId", dto.getServiceTypeId());
                jsonObject.put("docServiceTypeName", dto.getServiceTypeName());
            }

        }
        dtoList.add(jsonObject);
        // 5、返回结果对象
        diagBy483.put("doctorCardInfoDTOList",dtoList);
        logger.info("Get483DiagScript.run -> diagBy483={}", JsonUtil.toJSONString(diagBy483))
        return diagBy483;
    }

    /**
     * rpc查询用户进行中或已完成的438场景问诊单
     * @return
     */
    private JSONObject callRpcQuery438Diag(String pin,JsfActuator actuator, List<Integer> businessSceneList) {
        // 1、构造参数类型数组
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo","com.jd.newnethp.trade.center.export.core.param.QueryEsListParam"};
        // 2、构造入参数组
        Map param = new HashMap();
        param.put("userPin", pin);
        if (CollectionUtil.isNotEmpty(businessSceneList)) {
            param.put("businessScene", businessSceneList);
        }

        List<Integer> diagnoseStatus = new ArrayList<>();
        diagnoseStatus.add(2);
        diagnoseStatus.add(11);
        diagnoseStatus.add(15);
        param.put("diagnoseStatus", diagnoseStatus);

        List<Integer> cancelStatus = new ArrayList<>();
        cancelStatus.add(0);
        param.put("cancelStatus", cancelStatus);

        List<Integer> payStatus = new ArrayList<>();
        payStatus.add(82);
        param.put("payStatus", payStatus);

        param.put("pageIndex", 1);
        param.put("pageSize", 1);
        Map nhpClientInfo = buildClientInfo();
        Object[] args = new Object[]{nhpClientInfo,param};
        // 3、jsf泛化调用
        Object jsfResultObj = actuator.invoke(diagInfoQueryExportJsf, queryDiagMethodName, parameterTypes, args);
        logger.info("Get483DiagScript.callRpcQuery438Diag -> jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj))
        // 4、jsf返回result对象和result中的data对象判空
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        // 5、返回查询有无的结果
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject pagination = jsonObject.getJSONObject("data");
        if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getJSONArray("data"))) {
            // 从pagination中取出data
            JSONObject diagInfo = (JSONObject)pagination.getJSONArray("data").get(0);
            return diagInfo;
        }
        return null;
    }

    /**
     * rpc查询获取医生信息
     * @return
     */
    private JSONObject callRpcQueryDoctor(Long doctorId, String doctorTenantType, JsfActuator actuator) {
        logger.info("Get483DiagScript.callRpcQueryDoctor -> doctorId={},doctorTenantType={}", doctorId,doctorTenantType)
        // 头像、姓名、职称、医院、好评、咨询量、从业年限、服务
        // 找@彭德满 确认一下这个接口是否能拿到上面行这些数据，能拿到就直接用这段代码，拿不到需要换接口或增加其他接口
        if (Objects.isNull(doctorId) || StringUtil.isEmpty(doctorTenantType)) {
            return null;
        }
        // 参数类型
        String[] parameterTypes = new String[]{"com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        // 参数对象
        Map param = new HashMap();
        param.put("doctorId", doctorId);
        param.put("tenantId", doctorTenantType);
        Map nhpClientInfo = buildClientInfo();
        Object[] args = new Object[]{param, nhpClientInfo};
        //泛化调用
        Object jsfResultObj = actuator.invoke(doctorInfoSearchExportClientJsf, queryDoctorMethodName, parameterTypes, args);
        logger.info("Get483DiagScript.callRpcQueryDoctor -> jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj))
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


    /**
     * 构建从业年限
     * @return
     */
    private String buildPracticeTime(Date practiceTime) {

        if (Objects.isNull(practiceTime)) {
            return "-";
        }
        try {
            // 天
            Long days = TimeUtil.daysDifference(practiceTime);
            if (days < TimeUtil.DAYS_PER_MONTH) {
                return "1个月内";
            } else if (TimeUtil.DAYS_PER_MONTH <= days && days < TimeUtil.DAYS_PER_YEAR) {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(TimeUtil.DAYS_PER_MONTH), RoundingMode.DOWN);
                return bigDecimal.toPlainString()+"个月";
            } else {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(TimeUtil.DAYS_PER_YEAR), RoundingMode.DOWN);
                return bigDecimal.toPlainString() + "年";
            }
        } catch (Exception e) {
            logger.error("Get483DiagScript-->buildPracticeTime, error:{}", e.getMessage());
            e.printStackTrace();
        }
    }

}
