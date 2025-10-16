package com.jd.newnethp.diag.front.center.service.patient.ant.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DoctorAuthStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DoctorAuthTypeEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.BloodSugarRecordDTO;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.DailyTaskDTO;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.SkuInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.ant.enums.FacilitatorEnum;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntResponseVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.JdXkResponsVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.JdXkSkuUrlVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.request.AntAccessTokenParam;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntResponseSkuInfo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntResultModel;
import org.junit.Test;

import java.net.URLEncoder;
import java.util.*;

/**
 * @author wangmeng247
 * @date 2019/12/19 18:15:38
 */

public class AntServiceImplTest {

    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<AntResultModel>> AntResultModelList_TYPE = new TypeReference<AntResponseVo<AntResultModel>>() {};
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<AntResultModel>> AntResultModel_TYPE = new TypeReference<AntResponseVo<AntResultModel>>() {};
    private static final TypeReference<AntResponseVo<String>> AntResultModel_String_TYPE = new TypeReference<AntResponseVo<String>>() {};
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<AntAccessTokenParam>> AntResultModel_TYPE2 = new TypeReference<AntResponseVo<AntAccessTokenParam>>() {};
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<List<BloodSugarRecordDTO>>> AntResultModel_bloodSugarRecord_TYPE = new TypeReference<AntResponseVo<List<BloodSugarRecordDTO>>>() {};
    /**
     * map类型
     */
    private static final TypeReference<AntResponseVo<List<DailyTaskDTO>>> AntResultModel_dailyTaskDTO_TYPE = new TypeReference<AntResponseVo<List<DailyTaskDTO>>>() {};


    private static String appKey="forjd-50fb33dd";
    private static String secret="ac36a50fb33dd80090be009c233e43b4";
    private static String antServerUrl="http://devwebapi-ant.healthjd.com";
    @Test
    public void getAntSkuInfoList() {
        String openId = "ovo1";
        String keyWord = "";
        Map<String,String> map = new HashMap<>();
        map.put("openId",openId);
        map.put("openId",openId);
        String result = post("getProductInfo",JsonUtil.toJSONString(map),"/api/shop/getProductInfo");
        System.out.println("结果："+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModelList_TYPE);
        List<SkuInfoDTO> skuInfoDTOList = new ArrayList<>();
        if (antResponseVo != null && antResponseVo.isSuccess()){
            AntResultModel antResultModel = antResponseVo.getResult_model();
            if (antResultModel == null || StringUtil.hasBlank(antResultModel.getFacilitatorId(),antResultModel.getSubUnionId())){

            }
            List<String> skuIdList = antResultModel.getSkuId();
            if (CollectionUtil.isNotEmpty(skuIdList)){
                for (String skuId : skuIdList) {
                    SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
                    skuInfoDTO.setFacilitatorId(Long.valueOf(antResultModel.getFacilitatorId()));
                    skuInfoDTO.setSubUnionId(antResultModel.getSubUnionId());
                    skuInfoDTO.setSkuId(Long.valueOf(skuId));
                    skuInfoDTOList.add(skuInfoDTO);
                }
            }
        }

        System.out.println(JsonUtil.toJSONString(skuInfoDTOList));
    }

    @Test
    public void isVip() {
        String openId = "ovoaz0kRCu6RQwBoP1vNiGKpPhdc";
        String keyWord = "";
        Map<String,String> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("checkUserIsVip",JsonUtil.toJSONString(map),"/api/shop/checkUserIsVip");
        System.out.println("结果:"+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            AntResultModel antResultModel = antResponseVo.getResult_model();
            if (antResultModel != null && antResultModel.isVip()){
                System.out.println("是vip");
            }else{
                System.out.println("1不是vip");
            }
        }else{
            System.out.println("2不是vip");
        }
    }

    @Test
    public void syncDoctorDataToAntPlatform(){
        Map<String, Object> antParam = new HashMap<>(16);
        antParam.put("openId", "10123456");
        antParam.put("telphone", "13153151998");
        antParam.put("UserName", "测试 张贺通");
        antParam.put("Sex", 1);
        antParam.put("InstitutionsID", "北京6186医院");
        antParam.put("DepartmentID", "呼吸内科");
        antParam.put("JobTitle", "主治医师");
        String result = post("puthDoctorInfo", JsonUtil.toJSONString(antParam), "/api/doctor/puthDoctorInfo");
        System.out.println(result);
        AntResponseVo antResponseVo = JsonUtil.parseObject(result, AntResponseVo.class);
        if (antResponseVo == null || !antResponseVo.isSuccess()) {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_SYNC_DATA_ERROR);
        }
    }

    @Test
    public void syncDoctorStatusToAntPlatform(){
        Map<String, Object> antParam = new HashMap<>(8);
        antParam.put("openId", "10123456");
        antParam.put("type", DoctorAuthTypeEnum.QUALIFICATION.getType());
        antParam.put("status", DoctorAuthStatusEnum.REJECT.getStatus());
        String result = post("syncDoctorStatus", JsonUtil.toJSONString(antParam), "/api/doctor/syncDoctorStatus");
        System.out.println(result);
        AntResponseVo antResponseVo = JsonUtil.parseObject(result, AntResponseVo.class);
        if (antResponseVo == null || !antResponseVo.isSuccess()) {
            throw new BusinessException(AppBusinessErrorCode.ANT_DOCTOR_SYNC_DATA_ERROR);
        }
    }

    public String post(String functionId, String param,String apiUrl){

        Map<String,String> requestParam = new HashMap<>();
        requestParam.put("method",functionId);
        requestParam.put("timestamp",String.valueOf(System.currentTimeMillis()/1000));
        requestParam.put("version","1.0");
        requestParam.put("signMethod","md5");
        requestParam.put("appKey",appKey);
        requestParam.put("param",AesUtil.encrypt(param,FrontConstant.ANTDOCTOR_AES_KEY));

        String[] keyList = new String[requestParam.size()];
        int i = 0;
        for (String key:requestParam.keySet()){
            keyList[i] = key;
            i++;
        }
        Arrays.sort(keyList);
        StringBuffer sb = new StringBuffer(secret);
        for(String key:keyList){
            sb.append(key).append(requestParam.get(key));
        }
        sb.append(secret);
        System.out.println("签名前的参数："+sb.toString());
        String sign = EncodeUtil.encodeMD5Hex(sb.toString()).toUpperCase();
        System.out.println("签名："+sign);
        requestParam.put("sign",sign);

        Map<String,String> requestHeader = new HashMap<>();
        requestHeader.put("Content-Type","application/json");
        System.out.println("http请求参数："+JsonUtil.toJSONString(requestParam));
        return SimpleHttpClient.simplePost(antServerUrl+apiUrl,requestHeader,JsonUtil.toJSONString(requestParam));
    }

    /**
     * 微信手q基础地址
     */
    private static final String wqsUrl = "https://wqitem.jd.com/item/view?sku=";
    /**
     * map类型
     */
    private static final TypeReference<JdXkResponsVo<JdXkSkuUrlVo>> JdXkRespons_TYPE = new TypeReference<JdXkResponsVo<JdXkSkuUrlVo>>() {};

    @Test
    public void tte(){
        AntRequestVo antRequestVo= new AntRequestVo();
        antRequestVo.setSubUnionId("550022D3-1298-4AEB-B543-49F3C537F080");
        antRequestVo.setSkuId(100010221168L);
        antRequestVo.setFacilitatorId(10160L);

        String jdxk = "http://jdxk.500jia.vip/outside/queryCpsUrl?";
        Map<String,Object> map = new HashMap<>();
        map.put("facilitatorId",antRequestVo.getFacilitatorId());
        map.put("materialId",wqsUrl+antRequestVo.getSkuId());
        map.put("subUnionId",antRequestVo.getSubUnionId());
        //转链类型，1：长链， 2 ：短链 ，3： 长链+短链，默认短链
        map.put("chainType",3);
        String strContent = JsonUtil.toJSONString(map);
        Integer facilitatorId = Integer.valueOf(antRequestVo.getFacilitatorId().toString());
        String secret = FacilitatorEnum.fromFacilitatorId(facilitatorId).getSecret();
        String strSign = EncodeUtil.encodeMD5Hex(strContent+secret);
        try {
            strContent =URLEncoder.encode( strContent, "UTF-8" );
        }catch (Exception e){
            e.printStackTrace();
        }
        String url = jdxk+"strContent="+strContent+"&strSign="+strSign;
        System.out.println("JdXkServiceImpl-->getSkuClickUrl-->url:"+url);
        String  result = SimpleHttpClient.simpleGet(url);
        System.out.println("JdXkServiceImpl-->getSkuClickUrl-->result:"+result);

        JdXkResponsVo<JdXkSkuUrlVo> jdXkResponsVo = JsonUtil.parseObject(result,JdXkRespons_TYPE);
        if (jdXkResponsVo!=null && Integer.valueOf(1).equals(jdXkResponsVo.getCode()) && jdXkResponsVo.getResult() && jdXkResponsVo.getData()!=null){
            System.out.println("jieguo :"+JsonUtil.toJSONString(jdXkResponsVo));
        }
    }


    @Test
    public void getBloodSugarRecord() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Integer days = 1;
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        map.put("days",days);
        String result = post("getBloodSugarRecordInfo",JsonUtil.toJSONString(map),"/api/patient/getBloodSugarRecordInfo");
        System.out.println("getBloodSugarRecord,结果:"+result);
        AntResponseVo<List<BloodSugarRecordDTO>> antResponseVo = JsonUtil.parseObject(result,AntResultModel_bloodSugarRecord_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("getBloodSugarRecord,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void getDailyTaskInfo() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("getDailyTaskInfo",JsonUtil.toJSONString(map),"/api/patient/getDailyTaskInfo");
        System.out.println("getDailyTaskInfo,结果:"+result);
        AntResponseVo<List<DailyTaskDTO>> antResponseVo = JsonUtil.parseObject(result,AntResultModel_dailyTaskDTO_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("getDailyTaskInfo,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void checkPatientIsExit() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("checkPatientIsExit",JsonUtil.toJSONString(map),"/api/patient/checkPatientIsExit");
        System.out.println("checkPatientIsExit,结果:"+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("checkPatientIsExit,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void getSugarStatistics() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("getSugarStatistics",JsonUtil.toJSONString(map),"/api/patient/getSugarStatistics");
        System.out.println("getSugarStatistics,结果:"+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("getSugarStatistics,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void getFamous() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("getfamous",JsonUtil.toJSONString(map),"/api/famoussaying/getfamous");
        System.out.println("getFamous,结果:"+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("getFamous,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void getDoctorAndIm() {
        String openId = "oVdjX1T1gKaaW1ECbC97GJV5Fmgo1";
        Map<String,Object> map = new HashMap<>();
        map.put("openId",openId);
        String result = post("getdoctorandim",JsonUtil.toJSONString(map),"/api/patient/getdoctorandim");
        System.out.println("getDoctorAndIm,结果:"+result);
        AntResponseVo<AntResultModel> antResponseVo = JsonUtil.parseObject(result,AntResultModel_TYPE);
        if (antResponseVo != null && antResponseVo.isSuccess()){
            System.out.println("getDoctorAndIm,解析后的对象："+JsonUtil.toJSONStringWithDateFormat(antResponseVo));
        }
    }

    @Test
    public void doctorInfo(){
        String body = "{\"result_code\":200,\"result_model\":\"OK\",\"result_msg\":\"OK\"}";
        AntResponseVo<String> antResponseVo = JsonUtil.parseObject(body,AntResultModel_String_TYPE);
        System.out.println(JsonUtil.toJSONString(antResponseVo));
    }
}