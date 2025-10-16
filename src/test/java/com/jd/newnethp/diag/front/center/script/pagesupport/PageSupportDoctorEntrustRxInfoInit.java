package com.jd.newnethp.diag.front.center.script.pagesupport;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.common.util.StringEscapeUtils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.common.JsfClientInfo;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;


/**
 * 医嘱
 * @date 2023-04-25 01:34
 */
public class PageSupportDoctorEntrustRxInfoInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorEntrustRxInfoInit.class);

    @JsfActuator(export = "com.jd.nethp.rx.doctor.export.service.app.RxQueryServiceExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfRxQueryYf;

    @JsfActuator(export = "com.jd.nethp.rx.doctor.export.service.app.RxQueryServiceExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy jsfRxQueryOl;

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
        List<JSONObject> rxInfoDTOList = this.queryRxAndSkuByDiagId(diagInfo, param);
        JSONObject result = new JSONObject();
        result.put("doctorEntrustInfoRxInfo", rxInfoDTOList);
        return result;
    }

    private List<JSONObject> queryRxAndSkuByDiagId(DiagInfoDTO diagInfo, JSONObject param){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDoctorEntrustInit.queryRxAndSkuByDiagId");
        try {
            logger.info("PageSupportDoctorEntrustInit->queryRxAndSkuByDiagId,diagId={}", diagInfo.getPlatformDiagId());
            JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? jsfRxQueryYf : jsfRxQueryOl;
            String[] parameterTypes = new String[]{"com.jd.nethp.rx.doctor.export.service.app.domain.ImPageParam", "com.jd.nethp.rx.doctor.export.common.JsfClientInfo"};
            JsfClientInfo jsfClientInfo = new JsfClientInfo();
            jsfClientInfo.setAppName(FrontConstant.APP_NAME);
            jsfClientInfo.setSourceMethod("PageSupportDoctorEntrustInit.queryRxAndSkuByDiagId");
            jsfClientInfo.setClientIp(IpUtil.getInet4AddressNoException());

            String agent = param.getString("agent");
            JSONObject contextParam = param.getJSONObject("contextParam");

            Map rpcParam = new HashMap<>();
            rpcParam.put("diagId", diagInfo.getPlatformDiagId());
            rpcParam.put("ua", agent);
            rpcParam.put("terminal", contextParam.getString("terminal"));
            logger.info("PageSupportDoctorEntrustInit->queryRxAndSkuByDiagId,rpcParam={}", JsonUtil.toJSONString(rpcParam));
            // 参数对象
            Object[] args = new Object[]{rpcParam, jsfClientInfo};
            Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("queryRxAndSkuByDiagId", parameterTypes, args);
            logger.info("PageSupportDoctorEntrustInit->queryRxAndSkuByDiagId,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
            if(jsfResultObj == null){
                return null;
            }
            JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
            JSONObject dataJson = result.getJSONObject("data");
            if (Objects.equals(result.getString("code"), BusinessErrorCode.SUCCESS.getCode()) && dataJson == null){
                return null;
            }
            JSONArray imRxDtoList = dataJson.getJSONArray("imRxDtoList");
            if(CollectionUtil.isEmpty(imRxDtoList)){
                return null;
            }
            // 将JSONArray转换为List<JSONObject>
            List<JSONObject> jsonList = new ArrayList<>();
            for (int i = 0; i < imRxDtoList.size(); i++) {
                jsonList.add(imRxDtoList.getJSONObject(i));
            }

            // 根据date字段进行倒序排序
            Collections.sort(jsonList, (a, b) -> {
                String dateA = a.getString("rxCreateTime");
                String dateB = b.getString("rxCreateTime");
                // 倒序排序
                return dateB.compareTo(dateA);
            });
            return jsonList;
        } catch (Throwable e) {
            logger.error("PageSupportDoctorEntrustInit->queryRxAndSkuByDiagId,error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            MDC.put(SystemConstant.RX_LOGID, null);
        }
        return null;
    }
}
