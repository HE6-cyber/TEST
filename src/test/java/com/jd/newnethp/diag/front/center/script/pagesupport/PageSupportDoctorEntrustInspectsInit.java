package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;


/**
 * 医嘱
 * @date 2023-04-25 01:34
 */
public class PageSupportDoctorEntrustInspectsInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorEntrustInspectsInit.class);


    @JsfActuator(export = "com.jd.newnethp.cps.center.export.service.inspection.InspectionQueryExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfInspectionQueryYf;

    @JsfActuator(export = "com.jd.newnethp.cps.center.export.service.inspection.InspectionQueryExport", alias = "yanfa03_online", token = "123456")
    private JsfActuatorProxy jsfInspectionQueryOl;

    @Autowired
    private EnvUtil envUtil;
    @Override
    public Object run(Binding binding) {
        JSONObject init = new JSONObject();
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);

        List<JSONObject> surveyList = this.queryInspectsByDiagId(diagInfo);

        JSONObject result = new JSONObject();
        result.put("doctorEntrustInfoInspetsList", surveyList);
        return result;
    }

    /**
     * 获取最新的检验单信息
     * @param diagInfo
     * @return
     */
    private List<JSONObject> queryInspectsByDiagId(DiagInfoDTO diagInfo){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDoctorEntrustInit.queryInspectsByDiagId");
        try {
            String doctorPin = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
            logger.info("PageSupportDoctorEntrustInit->queryInspectsByDiagId,diagId={},doctorPin={}", diagInfo.getPlatformDiagId(), doctorPin);
            JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? jsfInspectionQueryYf : jsfInspectionQueryOl;
            String[] parameterTypes = new String[]{"com.jd.newnethp.cps.center.export.dto.inspection.InspectRxParam"};
            Map rpcParam = new HashMap<>();
            rpcParam.put("diagId", diagInfo.getPlatformDiagId());
            rpcParam.put("userPin", diagInfo.getUserPin());
            // 参数对象
            Object[] args = new Object[]{rpcParam};
            Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("queryInspectsByDiagId", parameterTypes, args);
            logger.info("PageSupportDoctorEntrustInit->queryInspectsByDiagId,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
            if(jsfResultObj == null){
                return null;
            }
            JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONArray dataJson = result.getJSONArray("data");
            if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && CollectionUtil.isEmpty(dataJson)){
                return null;
            }
            // 将JSONArray转换为List<JSONObject>
            List<JSONObject> jsonList = new ArrayList<>();
            for (int i = 0; i < dataJson.size(); i++) {
                jsonList.add(dataJson.getJSONObject(i));
            }

            // 根据date字段进行倒序排序
            Collections.sort(jsonList, (a, b) -> {
                String dateA = a.getString("sendDate");
                String dateB = b.getString("sendDate");
                // 倒序排序
                return dateB.compareTo(dateA);
            });
            return jsonList;
        } catch (Throwable e) {
            logger.error("PageSupportDoctorEntrustInit->queryInspectsByDiagId,error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            MDC.put(SystemConstant.RX_LOGID, null);
        }
        return null;
    }
}
