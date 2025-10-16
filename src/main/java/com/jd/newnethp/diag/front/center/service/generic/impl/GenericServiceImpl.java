package com.jd.newnethp.diag.front.center.service.generic.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GenericModel;
import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericInvoke;
import com.jd.newnethp.diag.front.center.service.generic.GenericParse;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 泛化调用服务
 * @author zhangkai317
 * @data 2021-01-29
 *
 * String config = "{\n" +
 *                 "\t\"mode\":1,\n" +
 *                 "\t\"interfaceList\":[\n" +
 *                 "\t\t{\n" +
 *                 "\t\t\t\"interfaceId\":\"com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService\",\n" +
 *                 "\t\t\t\"methodName\":\"getNethpDiagInfoByDiagId\",\n" +
 *                 "\t\t\t\"type\":1,\n" +
 *                 "\t\t\t\"consumerMsg\":{\n" +
 *                 "\t\t\t\t\"interfaceId\":\"com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService\",\n" +
 *                 "\t\t\t\t\"alias\":\"yanfa03_yfb\",\n" +
 *                 "\t\t\t\t\"protocol\":\"jsf\",\n" +
 *                 "\t\t\t\t\"generic\":true,\n" +
 *                 "\t\t\t\t\"timeOut\":500,\n" +
 *                 "\t\t\t\t\"parameters\":{\n" +
 *                 "\t\t\t\t\t\".token\":\"123456\"\n" +
 *                 "\t\t\t\t}\n" +
 *                 "\t\t\t},\n" +
 *                 "\t\t\t\"paramType\":[\"java.lang.Long\",\"java.lang.String\"],\n" +
 *                 "\t\t\t\"paramKey\":\"p1\"\n" +
 *                 "\t\t}\n" +
 *                 "\t],\n" +
 *                 "\t\"resultKeyMapping\":{\n" +
 *                 "\t\t\"com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService\":\"aaa1\"\n" +
 *                 "\t}\n" +
 *                 "}";
 */
@Slf4j
@Service
public class GenericServiceImpl implements GenericService {

    @Autowired
    private DuccUtil duccUtil;

    @Resource
    private GenericInvoke genericRpcInvokeImpl;

    @Autowired
    private GenericParse genericParse;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 医生获取评价提示语
     */
    private static final String DOCTOR_EVALUATE = "18";

    private static final String ORDER_EVALUATE = "16";
    /**
     * 非医获取评价提示语
     */
    private static final String NON_DOCTOR_EVALUATE = "25";

    @Override
    public Map<String, Object> getGenericResult(GenericDTO genericDTO) {
        Map<String,Object> resultMap = new HashMap<>();
        //如果传的18（评价页面），这时候需要校验医生是否是非医，就会调用不同接口，前端目前调用方式不适合放在前端判断
        if(genericDTO.getGenericId().equals(DOCTOR_EVALUATE)){
            DiagInfoDTO diagInfo = null;
            if(genericDTO.getDiagId() != null){
                diagInfo = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(genericDTO.getDiagId(), genericDTO.getPin());
            }
            if(genericDTO.getOrderId() != null){
                diagInfo = diagInfoQueryExportRpc.getDiagInfoByOrderIdAndUserPin(genericDTO.getOrderId(), genericDTO.getPin());
            }
            if(diagInfo != null){
                Long doctorId = diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId();
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(doctorId);
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());

                if(doctorBaseInfoClientDTO != null && doctorBaseInfoClientDTO.getProfessionType() != null && doctorBaseInfoClientDTO.getProfessionType() != 1){
                    genericDTO.setGenericId(NON_DOCTOR_EVALUATE);
                }
            }
        }

        JSONObject param = JsonUtil.parseObject(genericDTO.getGenericParam());
        // 临时修复长安工单，针对16的场景，后续会让前端换接口
        if(genericDTO.getGenericId().equals(ORDER_EVALUATE)){
            if(StringUtil.isBlank(genericDTO.getPin())){
                return null;
            }
            param.getJSONArray("queryParam").getJSONObject(0).put("userPin",genericDTO.getPin());
        }
        String config = duccUtil.getStringConfig(DuccResource.GENERIC_SYSTEM, FrontConstant.GENERIC_DUCC_KEY_PROFIX+genericDTO.getGenericId());
        log.info("GenericServiceImpl-->getGenericResult config:{}",config);
        BusinessConfig businessConfig = new JsonObjectConfig(config);
        Map<String,Object> resultKeyMapping = businessConfig.getMap("resultKeyMapping");
        List<Object> list = businessConfig.getList("interfaceList");
        if(CollectionUtil.isNotEmpty(list)){
            GenericModel genericModel = new GenericModel();
            for (Object obj : list) {
                String objs = JSONObject.toJSONString(obj);
                JSONObject jsonObject = JsonUtil.parseObject(objs);
                String interfaceId = jsonObject.getString("interfaceId");
                String method = jsonObject.getString("methodName");
                genericModel.setInterfaceConfig(jsonObject);
                genericModel.setParam(param);
                genericModel.setBusinessConfig(businessConfig);
                genericModel.setPin(genericDTO.getPin());
                InvokeModel invokeModel = genericParse.parse(genericModel);

                log.info("GenericServiceImpl-->getGenericResult invoke param interfaceId:{},methodName:{} param:{}",interfaceId,method,JsonUtil.toJSONString(invokeModel));
                Object data = null;
                Object result = genericRpcInvokeImpl.genericInvoke(invokeModel);

//                HashMap<String, Object> map = (HashMap<String, Object>) result;
                JSONObject map = JsonUtil.parseObject(JsonUtil.toJSONString(result));
                log.info("GenericServiceImpl-->getGenericResult invoke result:{}",JsonUtil.toJSONString(map));
                if(BusinessErrorCode.SUCCESS.getCode().equals(map.getString("code"))){
                    //如果能提取到Boolean值的data,继续判断data是否为 true
                    data = map.get("data");
                }else{
                    Map<String,Object> resultCode = businessConfig.getMap("resultCode");
                    log.info("GenericServiceImpl-->getGenericResult invoke businessConfig:{},resultCode:{}",JsonUtil.toJSONString(businessConfig),JsonUtil.toJSONString(resultCode));
                    if (resultCode != null && !resultCode.isEmpty()){
                        Object code = resultCode.get(map.getString("code"));
                        if (code != null){
                            log.info("GenericInvokeImpl->getGenericResult 调用异常");
                            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
                            undefinedError.setDescription(code.toString());
                            throw BusinessException.asBusinessException(undefinedError);
                        }
                    }
                    data = map.get("data");
                }

                log.info("GenericServiceImpl-->getGenericResult invoke result interfaceId:{},methodName:{} result:{}",interfaceId,method,data);
                data = decryptRule(data,jsonObject,"resultDecryptRule");
                Object resultKey = resultKeyMapping.get(interfaceId);
                log.info("GenericServiceImpl-->getGenericResult resultKey:{}",resultKey);
                resultMap.put(resultKey.toString(),data == null ? null : data);
            }
        }

//        return (Map<String, Object>) getFinalResult(resultMap);
        return resultMap;
    }

    /**
     * 获取最终数据格式--递归排重
     * @param result
     * @return
     */
    public Object getFinalResult(Object result){
        if(Objects.isNull(result)){
            return null;
        }
        if(result instanceof List){
            List emptyList = Lists.newArrayList();
            List listResult = (List)result;
            if(CollectionUtil.isEmpty(listResult)){
                return result;
            }
            listResult.forEach(data->{
                Object element = getFinalResult(data);
                if(Objects.nonNull(element)){
                    emptyList.add(element);
                }
            });
            if(CollectionUtil.isNotEmpty(emptyList)){
                return emptyList;
            }else{
                return null;
            }
        }
        if(result instanceof Map){
            Map emptyMap = Maps.newHashMap();
            Map mapResult = (Map) result;
            if(MapUtils.isEmpty(mapResult)){
                return null;
            }
            mapResult.forEach((k,v)->{
                Object element = getFinalResult(v);
                if(Objects.nonNull(element)){
                    emptyMap.put(k,element);
                }
            });
            return emptyMap;
        }
        if(StringUtil.isBlank(result.toString())){
            return null;
        }
        return result;
    }
    /**
     * 解密
     * @param data
     * @param jsonConfig
     * @return
     */
    private Object decryptRule(Object data,JSONObject jsonConfig,String decryptRuleKey){
        JSONObject decryptRule = jsonConfig.getJSONObject(decryptRuleKey);
        if(decryptRule == null || data == null){
            return data;
        }
        log.info("GenericServiceImpl-->decryptRule config:{}",decryptRule.toJSONString());
        // ALL 真个data解密
        if("ALL".equals(decryptRule.getString("key"))){
            try{
                byte[] rsaPrivateKeys = RsaUtil.decryptByPrivateKey(EncodeUtil.decodeBase64(data.toString()), FrontConstant.PRIVATE_KEY);
                String desStr = new String(rsaPrivateKeys, "UTF-8");
                log.info("GenericServiceImpl-->decryptRule: 解密后数据:{}",desStr);
                return desStr;
            }catch (Throwable e){
                log.info("GenericServiceImpl-->decryptRule ruleKey:{},error",decryptRuleKey,e);
                throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
        }
        return data;
    }
}
