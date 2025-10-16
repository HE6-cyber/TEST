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
import java.util.concurrent.ExecutorService;


/**
 * 医嘱
 * @date 2023-04-25 01:34
 */
public class PageSupportDoctorEntrustInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportDoctorEntrustInit.class);

    @Resource
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Resource
    private ExecutorService pageSupportThreadPoolTaskExecutor;

    @JsfActuator(export = "com.jd.nethp.rx.doctor.export.service.app.RxQueryServiceExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfRxQueryYf;

    @JsfActuator(export = "com.jd.nethp.rx.doctor.export.service.app.RxQueryServiceExport", alias = "yanfa03_online", token = "12345666")
    private JsfActuatorProxy jsfRxQueryOl;

    @JsfActuator(export = "com.jd.newnethp.cps.center.export.service.inspection.InspectionQueryExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfInspectionQueryYf;

    @JsfActuator(export = "com.jd.newnethp.cps.center.export.service.inspection.InspectionQueryExport", alias = "yanfa03_online", token = "123456")
    private JsfActuatorProxy jsfInspectionQueryOl;

    @Autowired
    private EnvUtil envUtil;

    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyTaskQueryClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfSurveyTaskQueryYf;

    @JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyTaskQueryClient", alias = "yanfa03_online", token = "authorization9527")
    private JsfActuatorProxy jsfSurveyTaskQueryOl;

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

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

        JSONArray rxInfoDTOList = contextParam.getJSONArray("vega_doctorEntrustInfoRxInfo");
        JSONArray inspectionList = contextParam.getJSONArray("vega_doctorEntrustInfoInspetsList");
        JSONArray surveyList = contextParam.getJSONArray("vega_doctorEntrustInfoSurveyList");

        int notEmptyNum = 0;
        int count = 0;
        if(CollectionUtil.isNotEmpty(rxInfoDTOList)){
            notEmptyNum = notEmptyNum + 1;
            count = count + rxInfoDTOList.size();
        }
        if(CollectionUtil.isNotEmpty(inspectionList)){
            notEmptyNum = notEmptyNum + 1;
            count = count + inspectionList.size();

        }
        if(CollectionUtil.isNotEmpty(surveyList)){
            notEmptyNum = notEmptyNum + 1;
            count = count + surveyList.size();

        }
        init.put("notEmptyNum",notEmptyNum);
        UserOperateMarkDTO userOperateMarkDTORxId = new UserOperateMarkDTO();
        userOperateMarkDTORxId.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTORxId.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTORxId.setOperateType(74L);
        userOperateMarkDTORxId.setPin(String.format("%s_%s", diagInfo.getUserPin(), diagInfo.getPlatformDiagId()));
        userOperateMarkDTORxId.setUserPin(diagInfo.getUserPin());
        Boolean read = userOperateMarkExportRpc.isRead(userOperateMarkDTORxId);
        init.put("buttonShow", read);
        if(count == 0){
            init.put("buttonText", "医嘱单(0)");
            JSONObject result = new JSONObject();
            result.put("doctorEntrustInfo", init);
            return result;
        }
        init.put("buttonShow", true);
        //存储下按钮曝光过，之后处方撤销后按钮还要展示。
        userOperateMarkExportRpc.markRead(userOperateMarkDTORxId);
        //是否弹框-用户是否点击过弹层的叉号
        //init.put("show", this.isShowAll(diagInfo.getUserPin(), rxInfoDTOList, inspectionList, surveyList, init));
        //设置第一个卡片ID，因为前端用这个字段控制浮层是否展示，只有该问诊单第一个医嘱ID需要前端校验8句话之后才展示。之后的卡片就不校验了（因为推送一个处方卡片的时候同时又展示浮层，IM就没空间了）
        this.setFirstCardId(rxInfoDTOList, inspectionList, surveyList, init);
        //只有一种医嘱的时候需要展示该类型的详细信息
        if(count == 1){
            //处方医嘱数据展示
            this.buildRxResult(init, rxInfoDTOList);
            //检验单医嘱数据展示
            this.buildInspection(init, inspectionList);
            //随访医嘱数据展示
            this.buildSurvey(init, surveyList);
        } else {
            StringBuffer content = new StringBuffer();
            if(CollectionUtil.isNotEmpty(rxInfoDTOList)){
                content.append("处方单").append("x").append(rxInfoDTOList.size()).append(";");
            }
            if(CollectionUtil.isNotEmpty(inspectionList)){
                content.append("检验单").append("x").append(inspectionList.size()).append(";");
            }
            if(CollectionUtil.isNotEmpty(surveyList)){
                content.append("随访医嘱单").append("x").append(surveyList.size()).append(";");
            }
            Map btn = new HashMap<>();
            btn.put("btnId", "detail");
            btn.put("btnName", "去查看");
            init.put("title","医生开具的医嘱");
            init.put("iconUrl","https://img12.360buyimg.com/imagetools/jfs/t1/231306/5/26962/1840/670f6adbFe4ab06b1/a228789dae94efea.png");
            init.put("content", content.delete(content.length() - 1, content.length()).toString());
            List btnList =new ArrayList<>();
            btnList.add(btn);
            init.put("btnList", btnList);
        }
        init.put("buttonText", "医嘱单(" + count + ")");
        JSONObject result = new JSONObject();
        result.put("doctorEntrustInfo", init);
        return result;
    }


    private void setFirstCardId(List rxInfoDTOList, List inspectionList, List surveyList, JSONObject init){
        List<JSONObject> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(rxInfoDTOList)) {
            init.put("rxId", JsonUtil.parseObject(JsonUtil.toJSONString(rxInfoDTOList.get(0))).getLong("rxId"));
            JSONObject firstRxInfo = JsonUtil.parseObject(JsonUtil.toJSONString(rxInfoDTOList.get(rxInfoDTOList.size() - 1)));
            JSONObject info = new JSONObject();
            info.put("cardType", 1);
            info.put("time", firstRxInfo.getDate("rxCreateTime"));
            info.put("id", firstRxInfo.getLong("rxId"));
            list.add(info);
        }

        if (CollectionUtil.isNotEmpty(inspectionList)) {
            init.put("sheetId", JsonUtil.parseObject(JsonUtil.toJSONString(inspectionList.get(0))).getLong("sheetId"));
            JSONObject firstInspection = JsonUtil.parseObject(JsonUtil.toJSONString(inspectionList.get(inspectionList.size() - 1)));
            JSONObject info = new JSONObject();
            info.put("cardType", 2);
            info.put("time", firstInspection.getDate("sendDate"));
            info.put("id", firstInspection.getLong("sheetId"));
            list.add(info);
        }

        if (CollectionUtil.isNotEmpty(surveyList)) {
            init.put("taskGroupId", JsonUtil.parseObject(JsonUtil.toJSONString(surveyList.get(0))).getLong("taskGroupId"));
            JSONObject firstRxInfo = JsonUtil.parseObject(JsonUtil.toJSONString(surveyList.get(0)));
            JSONObject info = new JSONObject();
            info.put("cardType", 3);
            info.put("time", firstRxInfo.getDate("created"));
            info.put("id", firstRxInfo.getLong("taskGroupId"));
            list.add(info);
        }

        // 根据time字段进行倒序排序
        Collections.sort(list, (a, b) -> {
            Date dateA = a.getDate("time");
            Date dateB = b.getDate("time");
            // 倒序排序
            return dateA.compareTo(dateB);
        });
        init.put("firstCardInfo", list.get(0));
    }

    private void buildSurvey(JSONObject init, List dataList){
        if(CollectionUtil.isEmpty(dataList)){
            return;
        }
        JSONObject survey = JsonUtil.parseObject(JsonUtil.toJSONString(dataList.get(0)));
        if(survey.isEmpty()){
            return;
        }
        String title = "医生为您开具了随访医嘱单";
        Map btn = new HashMap<>();
        btn.put("btnId", "buyBtn");
        btn.put("btnName", Objects.equals(survey.getInteger("alreadyPurchased"), 1) ? "查看详情":"立即加入");
        btn.put("jumpUrl", StringEscapeUtils.escapeJava(survey.getString("jumpUrl")));
        init.put("content", survey.getString("templateName"));
        init.put("iconUrl","https://img14.360buyimg.com/imagetools/jfs/t1/178601/7/49785/1633/6710e1b2F736d791b/3b5f513e499259a1.png");
        init.put("title",title);
        List btnList =new ArrayList<>();
        btnList.add(btn);
        init.put("btnList", btnList);
    }

    private void buildInspection(JSONObject init, List dataList){
        if(CollectionUtil.isEmpty(dataList)){
            return;
        }
        JSONObject inspection = JsonUtil.parseObject(JsonUtil.toJSONString(dataList.get(0)));
        if(inspection.isEmpty()){
            return;
        }
        String title = "医生为您开具了检验单";
        StringBuffer content = new StringBuffer();
        Map btn = new HashMap<>();
        btn.put("btnId", "buyBtn");
        btn.put("btnName", inspection.getString("buttonText"));
        btn.put("jumpUrl", StringEscapeUtils.escapeJava(inspection.getString("buttonJumpUrl")));
        JSONArray inspectProjectList = inspection.getJSONArray("inspectProjectList");
        if(CollectionUtil.isNotEmpty(inspectProjectList)){
            for (Object inspect : inspectProjectList) {
                content.append(inspect.toString()).append(";");
            }
            init.put("content", content.delete(content.length() - 1, content.length()).toString());
        }
        init.put("iconUrl","https://img12.360buyimg.com/imagetools/jfs/t1/97233/18/51146/1706/670f6ae6Fb4ae2882/85d06c1fb4deb62b.png");
        init.put("title",title);
        List btnList =new ArrayList<>();
        btnList.add(btn);
        init.put("btnList", btnList);
    }

    private void buildRxResult(JSONObject init, List dataList){
        if(CollectionUtil.isEmpty(dataList)){
            return;
        }
        JSONObject rxInfoDTOJson = JsonUtil.parseObject(JsonUtil.toJSONString(dataList.get(0)));
        if(rxInfoDTOJson.isEmpty()){
            return;
        }
        String title = "医生为您开具了处方";
        StringBuffer content = new StringBuffer();
        Map btn = new HashMap<>();
        JSONArray buttonShowDtoList = rxInfoDTOJson.getJSONArray("buttonShowDtoList");
        if(CollectionUtil.isNotEmpty(buttonShowDtoList)){
            JSONObject buttonShowDto = buttonShowDtoList.getJSONObject(0);
            if(buttonShowDto != null) {
                btn.put("btnId", buttonShowDto.getString("businessId"));
                btn.put("btnName", buttonShowDto.getString("buttonShowName"));
                btn.put("jumpUrl", StringEscapeUtils.escapeJava(buttonShowDto.getString("jumpUrl")));
            }
        }
        JSONArray imRxSkuDtoList = rxInfoDTOJson.getJSONArray("imRxSkuDtoList");
        if(CollectionUtil.isNotEmpty(imRxSkuDtoList)){
            for (Object imRxSkuDto : imRxSkuDtoList) {
                JSONObject imRxSkuDtoJson = JsonUtil.parseObject(JsonUtil.toJSONString(imRxSkuDto));
                if (imRxSkuDtoJson != null) {
                    content.append(imRxSkuDtoJson.getString("medicineName"));
                    if(imRxSkuDtoJson.getInteger("buyNum") != null && imRxSkuDtoJson.getInteger("buyNum") > 0){
                        content.append("x").append(imRxSkuDtoJson.getInteger("buyNum"));
                        content.append(";");
                    } else {
                        content.append(" ");
                    }
                }
            }
            init.put("content", content.delete(content.length() - 1, content.length()).toString());
        }
        init.put("iconUrl","https://img12.360buyimg.com/imagetools/jfs/t1/231306/5/26962/1840/670f6adbFe4ab06b1/a228789dae94efea.png");
        init.put("title",title);
        List btnList =new ArrayList<>();
        btnList.add(btn);
        init.put("btnList", btnList);
    }


    private List<JSONObject> queryRxAndSkuByDiagId(DiagInfoDTO diagInfo, JSONObject param, String logId){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDoctorEntrustInit.queryRxAndSkuByDiagId");
        try {
            MDC.put(SystemConstant.RX_LOGID, logId);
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


    /**
     * 获取最新的检验单信息
     * @param diagInfo
     * @return
     */
    private List<JSONObject> queryInspectsByDiagId(DiagInfoDTO diagInfo, String logId){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDoctorEntrustInit.queryInspectsByDiagId");
        try {
            MDC.put(SystemConstant.RX_LOGID, logId);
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

    private List<JSONObject> findNewPaySurveyListBySourceDiagId(DiagInfoDTO diagInfo, String logId){
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.export.PageSupportDoctorEntrustInit.findNewPaySurveyListBySourceDiagId");
        try {
            MDC.put(SystemConstant.RX_LOGID, logId);
            logger.info("PageSupportDoctorEntrustInit->findNewPaySurveyListBySourceDiagId,diagId={},userPin={}", diagInfo.getPlatformDiagId(), diagInfo.getUserPin());
            JsfActuatorProxy jsfActuatorProxy = envUtil.isYfb() ? jsfSurveyTaskQueryYf : jsfSurveyTaskQueryOl;
            String[] parameterTypes = new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.FindNewPaySurveyParam"};
            Map rpcParam = new HashMap<>();
            rpcParam.put("diagId", diagInfo.getPlatformDiagId());
            rpcParam.put("userPin", diagInfo.getUserPin());
            rpcParam.put("tenantType", diagInfo.getTenantType());

            // 参数对象
            Object[] args = new Object[]{rpcParam};
            Object jsfResultObj = jsfActuatorProxy.generalizationInvoke("findNewPaySurveyListBySourceDiagId", parameterTypes, args);
            logger.info("PageSupportDoctorEntrustInit->findNewPaySurveyListBySourceDiagId,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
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
                String dateA = a.getString("created");
                String dateB = b.getString("created");
                // 倒序排序
                return dateB.compareTo(dateA);
            });
            return jsonList;
        } catch (Throwable e) {
            logger.error("PageSupportDoctorEntrustInit->findNewPaySurveyListBySourceDiagId,error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            MDC.put(SystemConstant.RX_LOGID, null);
        }
        return null;
    }
}
