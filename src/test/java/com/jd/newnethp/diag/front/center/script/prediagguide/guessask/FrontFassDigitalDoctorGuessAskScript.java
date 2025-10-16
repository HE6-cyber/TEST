package com.jd.newnethp.diag.front.center.script.prediagguide.guessask;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PatientDiagInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liliting1
 * @date 2024-03-15 14:57
 */
public class FrontFassDigitalDoctorGuessAskScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private PatientDiagInfoService patientDiagInfoService;

    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    private static final String QUOTA_GUESS_ASK_MONITOR = "常规猜你想问埋点上报";

    private final Set<String> whiltePinList  = Sets.newHashSet("ignory","lovevolU");
    @Override
    public Object run(Binding binding ){
        logger.info("DigitalDoctorGuessAskScript param:{}", binding.getVariables());
        Map variables = binding.getVariables();
        JSONObject param = new JSONObject(variables);
        String pin = param.getString("pin");
        //上报参数
        Map paramMonitor = Maps.newHashMap();

        try {
            String cardTabScene = param.getString("cardTabScene");
            String doctorIdStr = param.getString("docId");
            Map<String, Object> result = new HashMap<>();
            String quickAnswerScene = param.getString("quickAnswerScene");
            if(Objects.equals(quickAnswerScene,"WechatSearch")){
                Map map = buildStaticResult();
                result.put("manGuessAsk",map);
                paramMonitor.put("result",result);
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("FrontFassGuessAskScript")
                        .businessData(paramMonitor)
                        .level("2")
                        .userPin(pin)
                        .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                        .build());
                return map;
            }
            paramMonitor.put("param",param);

            //定向场景，出曾经问过
            logger.info("FrontFassGuessAskScript->定向猜你想问处理,doctorIdStr={},contains={}",doctorIdStr,whiltePinList.contains(pin));
            if (!param.containsKey("docId")) {
                logger.warn("FrontFassGuessAskScript->定向猜你想问缺少医生id:{}", JsonUtil.toJSONString(param));
                return null;
            }
            String sceneCode = "jdhGuessAsk";
            Map<String, Object> paramMap = new HashMap<>();
            int pageNo = param.getInteger("pageNo") != null ? param.getInteger("pageNo") : 1;
            int pageSize = param.getInteger("pageSize") != null ? param.getInteger("pageSize") : 15;
            paramMap.put("pageNo", pageNo);
            paramMap.put("pageSize", pageSize);
            paramMap.put("pin", pin);
            paramMap.put("scene", param.get("scene").toString());
            String deviceNumFromRequest = DeviceNumUtil.getDeviceNumFromRequest(DeviceNumUtil.getAgent(param));
            paramMap.put("deviceId", deviceNumFromRequest);
            paramMap.put("querySentence", param.getString("material"));
            if (StringUtils.isEmpty(doctorIdStr)) {
                return null;
            }
            paramMap.put("docId", doctorIdStr);
            DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(Long.valueOf(doctorIdStr));
            if (doctorBaseDTO == null) {
                return null;
            }
            paramMap.put("docName", doctorBaseDTO.getDocName());
            paramMap.put("docGoodAt", doctorBaseDTO.getDocGoodAt());
            paramMap.put("departId", doctorBaseDTO.getDepartId().toString());
            paramMap.put("departName", doctorBaseDTO.getDepartName());
            paramMap.put("secondDepartId", doctorBaseDTO.getSecondDepartId().toString());
            paramMap.put("secondDepartName", doctorBaseDTO.getSecondDepartName());
            paramMap.put("hospitalId", doctorBaseDTO.getHospitalId().toString());
            paramMap.put("hospitalName", doctorBaseDTO.getHospitalName());
            Map<String, Object> search = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
            Map aiGuessAsk = builDirectedInquiryResult(search);
            result.put("aiGuessAsk", aiGuessAsk);

            try {
                //曾经问过
                QueryPatientDiagParam queryPatientDiagParam = new QueryPatientDiagParam();
                queryPatientDiagParam.setUserPin(pin);
                queryPatientDiagParam.setPatientId(param.getLong("patientId"));
                queryPatientDiagParam.setType(param.getInteger("type") == null ? 1 : param.getInteger("type"));
                //"extraParams":{"tenantType":"JD8888","doctorId":413515712271},"type":1},
                if (StringUtils.isNotEmpty(doctorIdStr)){
                    Map map = new HashMap();
                    map.put("doctorId",Long.valueOf(doctorIdStr));
                    //map.put("tenantType","JD8888");
                    queryPatientDiagParam.setExtraParams(map);
                }
                List<DiagDiseaseDescDTO> diagDiseaseDescDTOS = patientDiagInfoService.queryDiagDiseaseDescList(queryPatientDiagParam);
                Map historyDiseaseDescList = new HashMap();
                //取前50条猜你想问
                List<DiagDiseaseDescDTO> first50Elements = diagDiseaseDescDTOS.subList(0, Math.min(diagDiseaseDescDTOS.size(), 50));

                historyDiseaseDescList.put("diseaseDescList", first50Elements);
                result.put("historyDiseaseDescList", historyDiseaseDescList);
                if(Objects.equals(cardTabScene,"doctorHomeAgent")){
                    first50Elements.forEach(dto -> dto.setCustomerBizCode("doctorHomeAgentHistoryDisease"));
                    // 处理曾经问过
                    List<Map<String, Object>> historyDiseaseList = buildDoctorAgentHistoryDisease(first50Elements);
                    // 处理猜你想问
                    List<Map<String, Object>> guessAskList = buildDoctorAgentGuessAsk(search);
                    List<Map<String, Object>> doctorAgentResultList = Lists.newArrayList();
                    if(CollectionUtil.isNotEmpty(historyDiseaseList)){
                        doctorAgentResultList.add(historyDiseaseList.get(0));
                    }
                    if(CollectionUtil.isNotEmpty(guessAskList)){
                        doctorAgentResultList.addAll(guessAskList);
                    }
                    // 针对医生主页智能体返回猜你想问数据
                    result.put("doctorAgentResultList",doctorAgentResultList);
                }
            }catch (Exception e){
                logger.error("FrontFassGuessAskScript->diseaseDescList-error", e);
            }

            paramMonitor.put("result",result);
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("FrontFassGuessAskScript")
                    .businessData(paramMonitor)
                    .level("2")
                    .userPin(pin)
                    .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                    .build());

            return result;
        }catch (Exception e){
            paramMonitor.put("error",e.getMessage());
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("FrontFassGuessAskScript")
                    .businessData(paramMonitor)
                    .level("2")
                    .userPin(pin)
                    .businessQuota(QUOTA_GUESS_ASK_MONITOR)
                    .build());
        }
        return null;
    }

    private List<Map<String,Object>> buildDoctorAgentGuessAsk(Map<String, Object> search){
        List<Map<String,Object>> guessAskList = Lists.newArrayList();
        if(MapUtils.isEmpty(search)){
            return null;
        }
        if (!search.containsKey("searchList")){
            return null;
        }
        //[{"score":0.7,"questionId":"3","question":"拉肚子时有腹部胀气，希望缓解"}]
        JSONArray jsonArray = JSONObject.parseArray(JsonUtil.toJSONString(search.get("searchList")));
        for (Object obj : jsonArray) {
            JSONObject jsonObject  = JSONObject.parseObject(obj.toString());
            Map<String,Object> guessAskMap = Maps.newHashMap();
            guessAskMap.put("text",jsonObject.getString("question"));
            guessAskList.add(guessAskMap);
        }
        return guessAskList;
    }

    private List<Map<String,Object>> buildDoctorAgentHistoryDisease(List<DiagDiseaseDescDTO> first50Elements){
        List<Map<String,Object>> historyDiseaseList = Lists.newArrayList();
        if(CollectionUtil.isEmpty(first50Elements)){
            return null;
        }
        // 现在只有一个曾经问过的标记，所以先放在循环外层，后续如果有其他标签要考虑往循环内层放
        List<Map<String,Object>> tagList = Lists.newArrayList();
        Map<String,Object> tag = Maps.newHashMap();
        tag.put("text","曾经问过");
        tagList.add(tag);
        first50Elements.forEach(e->{
            Map<String,Object> historyMap = Maps.newHashMap();
            historyMap.put("text",e.getDiseaseDesc());
            historyMap.put("tagList",tagList);
            historyMap.put("historyDisease",e);
            historyDiseaseList.add(historyMap);
        });
        return historyDiseaseList;
    }

    private Map buildStaticResult(){
        String jsonObject = "[{\"relativeMaterial\":\"皮肤有小红点\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤有灼烧感\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"起疙瘩\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"长红斑\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤硬块\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"脱皮\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"瘙痒\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤凹陷\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤溃烂\",\"material\":[\"noMaterial\"]}]";
        List<Map> mapList = JsonUtil.parseArray(jsonObject, Map.class);
        Map resultMap = new HashMap();
        resultMap.put("materialList",mapList);
        return  resultMap;
    }

    private Map builDirectedInquiryResult(Map<String, Object> map){
        if (!map.containsKey("searchList")){
            return null;
        }
        List materialList = new ArrayList();
        //[{"score":0.7,"questionId":"3","question":"拉肚子时有腹部胀气，希望缓解"}]
        JSONArray jsonArray = JSONObject.parseArray(JsonUtil.toJSONString(map.get("searchList")));
        for (Object obj : jsonArray) {
            JSONObject jsonObject  = JSONObject.parseObject(obj.toString());
            Map materialMap = new HashMap();
            materialMap.put("relativeMaterial",jsonObject.getString("question"));
            materialList.add(materialMap);
        }
        Map resultMap = new HashMap();
        resultMap.put("materialList",materialList);
        return  resultMap;
    }
}