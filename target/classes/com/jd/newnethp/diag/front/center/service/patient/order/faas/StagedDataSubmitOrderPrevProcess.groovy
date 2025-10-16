package com.jd.newnethp.diag.front.center.service.patient.order.faas

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.LoadType
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import com.jd.user.sdk.export.domain.UserBasicInfoVo
import org.apache.commons.collections.CollectionUtils
import org.apache.commons.lang3.StringUtils
import org.apache.commons.lang3.math.NumberUtils
import org.springframework.beans.factory.annotation.Autowired


/**
 * 用于暂存数据提单预处理，将数据暂存到缓存中提单从接口获取缓存数据
 *
 * 主要用于SEO提单
 *
 * @author yangqijie
 */
class StagedDataSubmitOrderPrevProcess extends SingletonScript {


    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;


    @Autowired
    private PatientHealthFileService patientHealthFileService;


    @Autowired
    private UserInfoSDKService userInfoSDKService;


    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;


    //@JsfActuator(export = "com.jdh.user.front.jsf.export.CacheDataTempSaveExport", alias = 'jdhyf', token = '123456')
//    @JsfActuator(export = "com.jdh.user.front.jsf.export.CacheDataTempSaveExport", alias = 'yanfa03_online_lf', token = '12345666')
    @JsfActuator(export = "com.jdh.user.front.jsf.export.CacheDataTempSaveExport", isDynamicAlias = true, alias = '${com.jdh.user.front.jsf.export.alias}${com.jdh.user.front.jsf.export.suffix}', isDynamicToken = true, token = '${com.jdh.user.front.jsf.export.token}')
    private JsfActuatorProxy cacheDataTempSaveExport;


    @Override
    Object run(Binding binding) {
        DiagOrderParam param = binding.getVariable("param");


        String userPin = param.getUserPin();
        String paramExtendData = param.getParamExtendData();
        JSONObject paramExtendDataJson = JsonUtil.parseObject(paramExtendData);
        String stagedDataToken = paramExtendDataJson.getString("stagedDataKey");
        if (StringUtils.isBlank(stagedDataToken)) {
            return;
        }

        if (Objects.nonNull(param.getPatientId())) {
            logger.info("StagedDataSubmitOrderPrevProcess->run,患者id不为空,不进行处理");
            return;
        }


        PatientInfoDetailDTO patientDto = new PatientInfoDetailDTO();
        patientDto.setUserPin(userPin)
        patientDto.setCheckPhone(1);//自动查询中台的手机号

        String stagedDataStr = this.queryDate(userPin, stagedDataToken);
        if(StringUtils.isBlank(stagedDataStr)){
            logger.info("StagedDataSubmitOrderPrevProcess->run,通过stagedDataToken查询stagedData失败,stagedDataToken={}",stagedDataToken);
            return;
        }

        //{"patientInfo":{"patientName":"yuyy","patientSex":"1","birthday":"1995-01-01","age":"30岁"},"diseaseDesc":"abcdef"}
        StagedData stagedData = JsonUtil.parseObject(stagedDataStr, StagedData.class);
        if (Objects.nonNull(stagedData) && StringUtils.isNotEmpty(stagedData.getDiseaseDesc())) {
            param.setDiseaseDesc(stagedData.getDiseaseDesc());
        }

        if (Objects.nonNull(stagedData) && Objects.nonNull(stagedData.getPatientInfo())) {
            patientDto.setPatientName(stagedData.getPatientInfo().getPatientName())
            patientDto.setSex(stagedData.getPatientInfo().getPatientSex());
            patientDto.setBirthday(stagedData.getPatientInfo().getBirthday());
            patientDto.setAge(stagedData.getPatientInfo().getAge());
        }

        boolean canCreatePatient = false;
        if (StringUtils.isNotBlank(patientDto.getUserPin())
                && Objects.nonNull(patientDto.getSex())
                && Objects.nonNull(patientDto.getPatientName())
                && Objects.nonNull(patientDto.getBirthday())) {
            canCreatePatient = true;
        }

        List<PatientBaseInfoDTO> patientBaseInfoDTOList = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
        //如果是空,直接创建
        //如果不是空,进行比较选择
        //如果没有比较成功,再判断是否超过了20个,如果没有超过20,就创建,如果超过了就用param参数的方式
        Long patientId = null;
        try {
            if (CollectionUtils.isEmpty(patientBaseInfoDTOList)) {
                if (canCreatePatient) {
                    PatientBaseInfoDTO patientBaseInfoDTO = this.createPatient(patientDto);
                    patientId = patientBaseInfoDTO.getPatientId();
                }

            } else {
                for (PatientBaseInfoDTO patientBaseInfoDTO : patientBaseInfoDTOList) {
                    if (this.patientEquals(patientDto, patientBaseInfoDTO)) {
                        patientId = patientBaseInfoDTO.getPatientId();
                        break;
                    }
                }

                //没有匹配上 并且档案大小小于20 , 并且基本信息足够
                if (Objects.isNull(patientId) && patientBaseInfoDTOList.size() < 20 && canCreatePatient) {
                    PatientBaseInfoDTO patientBaseInfoDTO = this.createPatient(patientDto);
                    patientId = patientBaseInfoDTO.getPatientId();
                }
            }
        } catch (Exception e) {
            logger.warn("StagedDataSubmitOrderPrevProcess->run,获取当前异常", e);
        }

        if (Objects.nonNull(patientId)) {
            param.setPatientId(patientId);
        } else {
            String businessExtendDataStr = Objects.toString(param.getBusinessExtendData(), "{}");
            JSONObject jsonObject = JsonUtil.parseObject(businessExtendDataStr);
            if(StringUtils.isNotBlank(patientDto.getPatientName())){
                jsonObject.put("patientName", patientDto.getPatientName());
            }
            if(Objects.nonNull(patientDto.getSex())){
                jsonObject.put("sex", patientDto.getSex());
            }
            if(StringUtils.isNotBlank(patientDto.getBirthday())){
                jsonObject.put("birthday", patientDto.getBirthday());
            }
            if(StringUtils.isNotBlank(patientDto.getAge())){
                jsonObject.put("age", patientDto.getAge());
            }
            jsonObject.put("phone", this.getOriginPhone(userPin));
            param.setBusinessExtendData(jsonObject.toJSONString());
        }
        return null
    }


    /**
     * 查询数据
     * @param userPin
     * @param token
     * @return
     */
    private String queryDate(String userPin, String token) {
        Map<String,Object> cacheQueryPara = new HashMap<>();
        cacheQueryPara.put("userPin", userPin)
        cacheQueryPara.put("action", "query")
        cacheQueryPara.put("token", token)



        String[] paramTypeArr = new String[]{"com.jdh.user.front.jsf.export.dto.CacheDataQueryParamDTO"};
        Object[] paramArr = new Object[1];
        paramArr[0] = cacheQueryPara;

        //泛化调用
        Map<String, Object> invokeResult = (Map<String, Object>) cacheDataTempSaveExport.generalizationInvoke("query", paramTypeArr, paramArr);
        logger.info("StagedDataSubmitOrderPrevProcess->queryDate,返回内容:{}", JsonUtil.toJSONString(invokeResult));
        String code = invokeResult.get("code")
        String msg = invokeResult.get("msg")
        String data = invokeResult.get("data")

        if (StringUtils.isNotBlank(code) && "0000".equalsIgnoreCase(code)) {
            return data;
        }
        return null;
    }

    /**
     * 获得原始手机号码
     * @param phoneEncrypt
     * @return
     */
    private String getOriginPhone(String userPin) {
        UserBasicInfoVo userBasicInfoByPin = userInfoSDKService.getUserBasicInfoByPin(userPin, LoadType.ALL);
        //1代表可以用手机号登录 2不能手机号登录
        if (NumberUtils.INTEGER_ONE.equals(userBasicInfoByPin.getMobileYn())
                || NumberUtils.INTEGER_TWO.equals(userBasicInfoByPin.getMobileYn())) {
            return userBasicInfoByPin.getMobile();
        }
        return null;
    }
    /**
     * 对比档案是否一致
     *
     * @param patientDto
     * @param patientBaseInfoDTO
     * @return
     */
    private boolean patientEquals(PatientInfoDetailDTO patientDto, PatientBaseInfoDTO patientBaseInfoDTO) {
        if (Objects.isNull(patientDto) || Objects.isNull(patientBaseInfoDTO)) {
            return false;
        }
        if (!StringUtils.equalsIgnoreCase(patientDto.getUserPin(), patientBaseInfoDTO.getUserPin())) {
            return false;
        }
        if (!StringUtils.equalsIgnoreCase(patientDto.getPatientName(), patientBaseInfoDTO.getPatientName())) {
            return false;
        }

        if (!Objects.equals(patientDto.getSex(), patientBaseInfoDTO.getSex())) {
            return false;
        }
        return true;
    }

    /**
     * 创建档案
     *
     * @param patientDto
     * @return
     */
    private PatientBaseInfoDTO createPatient(PatientInfoDetailDTO patientDto) {
        Map<String, Object> resultMap = patientHealthFileService.addPatientInfo(patientDto);
        String code = resultMap.get("code");
        String msg = resultMap.get("msg");
        PatientBaseInfoDTO data = (PatientBaseInfoDTO) resultMap.get("data");
        if (StringUtils.isNotBlank(code) && BusinessErrorCode.SUCCESS.getCode().equalsIgnoreCase(code)) {
            logger.info("StagedDataSubmitOrderPrevProcess->createPatient,患者保存成功");
            return data;
        }
        logger.info("StagedDataSubmitOrderPrevProcess->createPatient,操作失败,code={},msg={},data={}", code, msg, JsonUtil.toJSONString(data));
        throw new BusinessException(AppBusinessErrorCode.PATIENTINFOMANAGESERVICE_UPDATE_FAILED);
    }

    static class StagedData {

        private PatientInfo patientInfo;
        private String diseaseDesc;

        PatientInfo getPatientInfo() {
            return patientInfo
        }

        void setPatientInfo(PatientInfo patientInfo) {
            this.patientInfo = patientInfo
        }

        String getDiseaseDesc() {
            return diseaseDesc
        }

        void setDiseaseDesc(String diseaseDesc) {
            this.diseaseDesc = diseaseDesc
        }
    }

    static class PatientInfo {
        private String patientName;
        private Integer patientSex;
        private String birthday;
        private String age;

        String getPatientName() {
            return patientName
        }

        void setPatientName(String patientName) {
            this.patientName = patientName
        }

        Integer getPatientSex() {
            return patientSex
        }

        void setPatientSex(Integer patientSex) {
            this.patientSex = patientSex
        }

        String getBirthday() {
            return birthday
        }

        void setBirthday(String birthday) {
            this.birthday = birthday
        }

        String getAge() {
            return age
        }

        void setAge(String age) {
            this.age = age
        }
    }


}
