package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * AI医生团队列表
 *
 * @author tanghao113
 * @date 2025-05-27 09:41
 */
public class FrontFassAIDoctorTeamRoleVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;

    private static Map<String, Integer> INITIAL_ROLE_SERVICE_USERS_NUM_MAP = new LinkedHashMap<>();

    private static String AI_DOCTOR_TEAM_VISIT_CACHE_KEY_PREFIX = "AI_DOCTOR_TEAM_VISIT_CACHE_KEY_PREFIX_";
    private static String AI_DOCTOR_TEAM_SERVICE_USERS_MAP_CACHE_KEY = "AI_DOCTOR_TEAM_SERVICE_USERS_MAP_CACHE_KEY_";

    static {
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("daWei", 504);
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("nutritionistXiaoJing", 319);
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("medlibXiaoFang", 209);
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("psychologyXiaoYu", 162);
        // -1表示暂不开放
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("chineseMedicineDaRen", -1);
        INITIAL_ROLE_SERVICE_USERS_NUM_MAP.put("PetDoctorXiaoMu", -1);

    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassAIDoctorTeamRoleVega -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> map = new HashMap<>();
        Date date = new Date();
        String dateStr = DateUtil.formatDate(date, "yyyyMMdd");
        String cacheKey = AI_DOCTOR_TEAM_VISIT_CACHE_KEY_PREFIX + dateStr;

        // 没有被访问过，设置缓存标志，并增加缓存的角色用户服务数
        if (!jimRedisService.exsits(cacheKey)) {
            jimRedisService.setEx(cacheKey, "1", 1, TimeUnit.DAYS);
            for (String role : INITIAL_ROLE_SERVICE_USERS_NUM_MAP.keySet()) {
                // 暂不开放的角色，不增加缓存
                if (!Objects.equals(INITIAL_ROLE_SERVICE_USERS_NUM_MAP.get(role), -1)) {
                    String redisValue = jimRedisService.hGet(AI_DOCTOR_TEAM_SERVICE_USERS_MAP_CACHE_KEY, role);
                    // 未提供hExist方法
                    boolean existValue = StringUtils.isNotBlank(redisValue);
                    logger.info("FrontFassAIDoctorTeamRoleVega -> run | role:{}, existValue:{}, redisValue:{}", role, existValue, redisValue);
                    if (!existValue) {
                        jimRedisService.hSet(AI_DOCTOR_TEAM_SERVICE_USERS_MAP_CACHE_KEY, role,
                                String.valueOf(INITIAL_ROLE_SERVICE_USERS_NUM_MAP.get(role)));
                    } else {
                        int currentNum = Integer.parseInt(redisValue);
                        int number = getRandomInRange(1, 5);
                        logger.info("FrontFassAIDoctorTeamRoleVega -> run | role:{}, currentNum:{}, number:{}", role,
                                currentNum, number);
                        jimRedisService.hIncrBy(AI_DOCTOR_TEAM_SERVICE_USERS_MAP_CACHE_KEY, role, number);
                    }
                }
            }
        }

        // 构建卡片
        JSONArray jsonArray = new JSONArray();
        // 大为
        JSONObject daWeiDoctorInfo = createDoctorInfoJson(
                "内科、外科、皮肤科、妇科、儿科、男科等常见病或问题咨询",
                "医生",
                "大为",
                "jfs/t1/309875/33/19539/27806/68835ac8Ff88b8bf5/3ebe9b5f16f7a7e1.png"
        );
//        String daWeiServiceUserNumDesc = getRoleServiceUserNumDesc("daWei");
        String daWeiServiceUserNumDesc = "用户好评率97%+";
        JSONArray daWeiDoctorLabelList = createDoctorLabelListJson(Arrays.asList(3, 3),
                Arrays.asList("全科", daWeiServiceUserNumDesc),
                Arrays.asList("#02B176", null),
                Arrays.asList("rgba(2,177,118,0.08)",
                        null));
        JSONObject daWeiDoctorRole = createDoctorRoleJson(
                daWeiDoctorInfo,
                daWeiDoctorLabelList,
                "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=174&showTab=1&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_aidoctor",
                "jump",
                174,
                null
        );
        jsonArray.add(daWeiDoctorRole);

        //小微
        JSONObject xiaoWeiDoctorInfo = createDoctorInfoJson(
                "血压计、血糖仪、检测试纸等家用医疗设备或医疗器械的使用指导",
                "医生",
                "小微",
                "jfs/t1/305996/25/20933/26252/688373fdF1e29744a/cd2508daa61f9caa.png"
        );
        String xiaoWeiServiceUserNumDesc = "已服务用户300万+";
        JSONArray xiaoWeiDoctorLabelList = createDoctorLabelListJson(
                Arrays.asList(3, 3),
                Arrays.asList("全科", xiaoWeiServiceUserNumDesc),
                Arrays.asList("#02B176", null),
                Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject xiaoWeiDoctorRole = createDoctorRoleJson(
                xiaoWeiDoctorInfo,
                xiaoWeiDoctorLabelList,
                "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=168&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_aidoctorxiaowei&showTab=1",
                "jump",
                168,
                null
        );
        jsonArray.add(xiaoWeiDoctorRole);

        // 小晶
        JSONObject xiaoJingDoctorInfo = createDoctorInfoJson(
                "健康营养咨询，保健品精准选品，减重、儿童、孕产等全人群营养健康管理",
                "营养师",
                "小晶",
                "jfs/t1/319735/39/18436/54503/68835aceFc63c074a/65cd25d1ced627aa.png"
        );
//        String xiaoJingServiceUserNumDesc = getRoleServiceUserNumDesc("nutritionistXiaoJing");
        String xiaoJingServiceUserNumDesc = "日咨询量10万+";
        JSONArray xiaoJingDoctorLabelList = createDoctorLabelListJson(Arrays.asList(3, 3),
                Arrays.asList("营养科", xiaoJingServiceUserNumDesc), Arrays.asList("#02B176", null), Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject xiaoJingDoctorRole = createDoctorRoleJson(
                xiaoJingDoctorInfo,
                xiaoJingDoctorLabelList,
                "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=172&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Nutritionist",
                "jump",
                172,
                null
        );
        jsonArray.add(xiaoJingDoctorRole);

        // 小方
        JSONObject xiaoFangDoctorInfo = createDoctorInfoJson(
                "提供专业的用药指导，解答药品用法用量、注意事项和不良反应等问题",
                "药师",
                "小方",
                "jfs/t1/313719/12/19702/24730/68835ac8F7dd5f85e/c3f7d78c335c17f5.png"
        );
//        String xiaoFangServiceUserNumDesc = getRoleServiceUserNumDesc("medlibXiaoFang");
        String xiaoFangServiceUserNumDesc = "掌握百万级药学知识";
        JSONArray xiaoFangDoctorLabelList = createDoctorLabelListJson(Arrays.asList(3, 3),
                Arrays.asList("药剂科", xiaoFangServiceUserNumDesc), Arrays.asList("#02B176", null), Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject xiaoFangDoctorRole = createDoctorRoleJson(
                xiaoFangDoctorInfo,
                xiaoFangDoctorLabelList,
                "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=170&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Medlib",
                "jump",
                170,
                null
        );
        jsonArray.add(xiaoFangDoctorRole);


        // 大仁
        JSONObject daRenDoctorInfo = createDoctorInfoJson(
                "中医辨证咨询，中药保健品选品，结合食疗等养生方式进行未病干预与疾病治疗",
                "中医",
                "大仁",
                "jfs/t1/307737/16/19762/27065/68835aaaF56cdf9f2/ebcf9246bbbf9cef.png"
        );
        String daRenServiceUserNumDesc = "成功调理用户50万+";
        JSONArray daRenDoctorLabelList = createDoctorLabelListJson(Arrays.asList(3, 3),
                Arrays.asList("中医科", daRenServiceUserNumDesc), Arrays.asList("#02B176", null), Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject daRenDoctorRole = createDoctorRoleJson(
                daRenDoctorInfo,
                daRenDoctorLabelList,
                "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=178&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Nutritionist",
                "jump",
                178,
                null
        );
        jsonArray.add(daRenDoctorRole);

        // 小语
        JSONObject xiaoYuDoctorInfo = createDoctorInfoJson(
                "情感困扰、压力焦虑、自我成长、职场困惑等话题疏导",
                "心理咨询师",
                "小语",
                "jfs/t1/294627/23/13550/26867/68835ac8Fedf31dae/c8cf5aa323de6a8e.png"
        );
//        String xiaoYuServiceUserNumDesc = getRoleServiceUserNumDesc("psychologyXiaoYu");
        String xiaoYuServiceUserNumDesc = "已服务用户200万+";
        JSONArray xiaoYuDoctorLabelList = createDoctorLabelListJson(Arrays.asList(3, 3),
                Arrays.asList("心理科", xiaoYuServiceUserNumDesc), Arrays.asList("#02B176", null), Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject xiaoYuDoctorRole = createDoctorRoleJson(
                xiaoYuDoctorInfo,
                xiaoYuDoctorLabelList,
                "openapp.jdmobile://virtual?params={\"category\":\"jump\",\"des\":\"jdmp\",\"appId\":\"DEBD00D92B769898184943FE99E1457C\",\"vapptype\":\"1\",\"path\":\"pages/im/index.html?screenItemId=166&hy_entry=AIpsych\",\"scene\":\"eae8\"}",
                "jump",
                null,
                null
        );
        jsonArray.add(xiaoYuDoctorRole);

        //小牧
        JSONObject xiaoMuDoctorInfo = createDoctorInfoJson(
                "犬猫等宠物疾病诊疗、科学养护指导、行为心理解读等，全面呵护爱宠健康",
                "宠物医生",
                "小牧",
                "jfs/t1/315549/39/19565/25710/68835de8Fff6590f2/4194a7c7455dcd03.png"
        );
        String xiaoMuServiceUserNumDesc = "用户好评率99%+";
        JSONArray xiaoMuDoctorLabelList = createDoctorLabelListJson(
                Arrays.asList(3, 3),
                Arrays.asList("全科", xiaoMuServiceUserNumDesc),
                Arrays.asList("#02B176", null),
                Arrays.asList("rgba(2,177,118,0.08)", null));
        JSONObject xiaoMuDoctorRole = createDoctorRoleJson(
                xiaoMuDoctorInfo,
                xiaoMuDoctorLabelList,
                "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&screenItemId=173&hy_entry=AI_chongyi&page_sourceid=JDKBMY_AIteam&showTab=1",
                "jump",
                173,
                null
        );
        jsonArray.add(xiaoMuDoctorRole);





        map.put("doctorList", jsonArray);
        map.put("title", "您可以选择以下专家为您服务");
        return map;
    }

    private int getRandomInRange(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min + 1) + min;
    }

    private JSONObject createDoctorInfoJson(String goodAt, String professionName, String doctorName, String doctorHeadPic) {
        JSONObject doctorInfo = new JSONObject();
        doctorInfo.put("goodAt", goodAt);
        doctorInfo.put("professionName", professionName);
        doctorInfo.put("doctorName", doctorName);
        doctorInfo.put("doctorHeadPic", doctorHeadPic);
        return doctorInfo;
    }

    private JSONArray createDoctorLabelListJson(List<Integer> priorityLevels, List<String> tagNames, List<String> tagColor, List<String> tagBackGround) {
        JSONArray doctorLabelList = new JSONArray();
        for (int i = 0; i < priorityLevels.size(); i++) {
            JSONObject label = new JSONObject();
            label.put("priorityLevel", priorityLevels.get(i));
            label.put("tagName", tagNames.get(i));
            String color = tagColor.get(i);
            if (StringUtils.isNotBlank(color)) {
                label.put("tagColor", color);
            }
            String backGround = tagBackGround.get(i);
            if (StringUtils.isNotBlank(backGround)) {
                label.put("tagBackGround", backGround);
            }
            doctorLabelList.add(label);
        }
        return doctorLabelList;
    }

    private JSONObject createDoctorRoleJson(
            JSONObject doctorInfo,
            JSONArray doctorLabelList,
            String jumpUrl,
            String clickType,
            Integer screenItemId,
            String toastMsg) {

        JSONObject doctorRoleJson = new JSONObject();
        doctorRoleJson.put("doctorInfo", doctorInfo);
        doctorRoleJson.put("doctorLabelList", doctorLabelList);
        doctorRoleJson.put("jumpUrl", jumpUrl);
        doctorRoleJson.put("clickType", clickType);
        if (screenItemId != null) {
            doctorRoleJson.put("screenItemId", screenItemId);
        }

        if (toastMsg != null && !toastMsg.isEmpty()) {
            doctorRoleJson.put("toastMsg", toastMsg);
        }

        return doctorRoleJson;
    }
}
