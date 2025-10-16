package com.jd.newnethp.diag.front.center.script.servicePackage;

import com.jd.health.management.platform.employee.export.dto.RightPackageShareRecordRpcDTO;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightPackageShareExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2025/6/25
 * @Description: 权益共享-患者没有绑定的档案列表
 * @Version 1.0
 */
public class QueryPatientFilesList extends SingletonScript {

    @Resource
    private RightPackageShareExportServiceRpc rightPackageShareExportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;


    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        logger.info("QueryPatientFilesList-->inter binding={}", JsonUtil.toJSONString(binding));
        Long servicePackageRecordId = (Long) binding.getVariable("servicePackageRecordId");
        String userPin = "";
        if (variables.containsKey("pin")){
            userPin = (String)variables.get("pin");
        }
        if (Objects.isNull(servicePackageRecordId) || StringUtil.isEmpty(userPin)) {
            logger.info("QueryPatientFilesList#run -> 参数错误 or 用户没有登陆");
            return null;
        }

        try {
                List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(userPin);
                List<RightPackageShareRecordRpcDTO> rightPackageShareList = rightPackageShareExportServiceRpc.getRightPackageShareList(userPin,servicePackageRecordId);
                Set<IntHosPatientInfoDTO> sharePatientInfo = patientInfoList.stream().collect(Collectors.toSet());
                Set<Long> alreadyRelPatientList = new HashSet<>();
                if (CollectionUtil.isNotEmpty(rightPackageShareList)){
                    alreadyRelPatientList = rightPackageShareList.stream().map(e -> e.getPId()).collect(Collectors.toSet());
                }
                List<Map> list = new ArrayList<>();
                for (IntHosPatientInfoDTO intHosPatientInfoDTO : sharePatientInfo) {
                    Map<String,Object> map = new HashMap();
                    map.put("patientId",intHosPatientInfoDTO.getPatientId());
                     Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
                    logger.info("QueryPatientFilesList--->res：{}",res);
                    if (!res){
                        //根据患者隐私状态转换患者姓名
                        String privacyName = MaskUtil.maskPrivacyName(intHosPatientInfoDTO.getPatientName());
                        logger.info("QueryPatientFilesList--->隐私患者姓名转换：{}",privacyName);
                        intHosPatientInfoDTO.setPatientName(privacyName);
                    }
                    map.put("patientName",intHosPatientInfoDTO.getPatientName());
                    if (alreadyRelPatientList.contains(intHosPatientInfoDTO.getPatientId())){
                        map.put("isAdd", 1);
                    }else {
                        map.put("isAdd", 0);
                    }
                    /**
                     * 患者性别
                     * 1-男；2-女；3-保密
                     */
                    map.put("sex",Objects.equals(1,intHosPatientInfoDTO.getSex()) ? "男" : Objects.equals(2,intHosPatientInfoDTO.getSex()) ? "女":"保密");
                    map.put("ageString", AgeUtil.getAge(DateUtil.parseDate(intHosPatientInfoDTO.getBirthday(), "yyyy-MM-dd")));
                    map.put("relationTag", getRelTag(intHosPatientInfoDTO.getRelation()));
                    map.put("headPicUrl", "https://jkimg10.360buyimg.com/pop/jfs/t1/172654/24/30401/7265/632404c9Ed3a375ee/5d92c158a010ace9.png");
                    if (Objects.equals(intHosPatientInfoDTO.getSex(),2)){
                        map.put("headPicUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/319912/6/13907/2745/68678634F88ae56aa/0361ec3459d014bf.png");
                    }
                    map.put("maskPhone", intHosPatientInfoDTO.getMaskPhone());
                    map.put("userPin", intHosPatientInfoDTO.getUserPin());
                    list.add(map);
                }
                Map<String,Object> result = new HashMap<>();
                result.put("result",list);
                return  result;

            } catch (ParseException e) {
                 logger.error("QueryPatientFilesList->run|-error",e);
            }

        return null;
    }

    /**
     *  1.本人2.家庭成员3.亲戚4.朋友5.其他
     * @param relation
     * @return
     */
    private String getRelTag(Integer relation){
        String relTag = "其他";
        switch (relation){
            case 1:
                relTag = "本人";
                break;
            case 2:
                relTag = "家庭成员";
                break;
            case 3:
                relTag = "亲戚";
                break;
            case 4:
                relTag = "朋友";
                break;
        }
        return relTag;
    }
}
