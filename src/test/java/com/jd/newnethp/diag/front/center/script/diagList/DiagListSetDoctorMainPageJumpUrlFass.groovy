//package com.jd.newnethp.diag.front.center.script.diagList
//
//import com.alibaba.fastjson.JSONObject
//import com.jd.medicine.base.common.util.CollectionUtil
//import com.jd.medicine.base.common.util.JsonUtil
//import com.jd.medicine.base.common.util.StringUtil
//import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
//import org.springframework.beans.factory.annotation.Value
//
///**
// * 问诊单列表设置医生主页跳转链接
// * diagListSetDoctorMainPageJumpUrlFass
// * author zhangshaodi
// * @date 2023/8/9 15:49
// */
//class DiagListSetDoctorMainPageJumpUrlFass extends SingletonScript{
//    @Value('${ducc-env}')
//    private String env;
//    /**
//     * 禁止跳转医生主页的场景
//     * 20240407 镁信需求 场景为600的不跳转医生主页
//     * 20250513 安联儿童成长计划 场景为834、835的不跳转医生主页
//     */
//    private List<Integer> forbidden_doctorMainPage_BusinessScene = Arrays.asList(BusinessSceneEnum.MEI_XIN.getType(),834,835,864,865);
//    @Override
//    Object run(Binding binding) {
//
//        String queryBean = (String) binding.getVariable("queryBean");
//        ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//        logger.info("DiagListSetDoctorMainPageJumpUrlFass queryBean={}, context={}", queryBean, JsonUtil.toJSONString(context));
//        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//        if (CollectionUtil.isEmpty(processDataList)) {
//            return null;
//        }
//        for (DiagOrderListItemResult item : processDataList) {
//
//            Long doctorId = item.getDoctorId()
//            if(doctorId == null){
//                continue;
//            }
//            String url="";
//            /**
//             * 经和前端对接，卫材医生主页也用公域的医生主页地址
//             */
//            if(Objects.equals(env, "yfb")){
//                url= "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId="+item.getDoctorId();
//            }else {
//                url= "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+item.getDoctorId();
//            }
//            // 20231104 识别问诊单单是否是复诊续方接三方的问诊单，如是复诊续方接三方问诊单则不返回跳转到医生主页的跳转地址，点击医生头像时不能跳转到医生主页
//            // 根据柴林提供识别复诊续方接三方逻辑为：businessData.orderTags.shieldDoctorHomePage == "1"
//            Boolean isFuZhenXuFangSanFangDiag = isFuZhenXuFangSanFangDiag(item.getBusinessData());
//            if (!isFuZhenXuFangSanFangDiag) {
//                item.getExtendInfo().put("doctorMainPageJumpUrl", url);
//                item.getExtendInfo().put("forbiddenJumpToDoctorHome", false);
//            } else {
//                item.getExtendInfo().put("forbiddenJumpToDoctorHome", true);
//            }
//            //
//            if(forbidden_doctorMainPage_BusinessScene.contains(item.getBusinessScene())){
//                item.getExtendInfo().put("forbiddenJumpToDoctorHome", true);
//            }
//        }
//        return null
//    }
//
//    private boolean isFuZhenXuFangSanFangDiag(String businessData) {
//        if (StringUtil.isBlank(businessData)) {
//            return false;
//        }
//        JSONObject businessDataJson = JsonUtil.parseObject(businessData);
//        JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
//        if (Objects.isNull(orderTagsJson)) {
//            return false;
//        }
//        String shieldDoctorHomePage = orderTagsJson.getString("shieldDoctorHomePage");
//        // shieldDoctorHomePage == "1" 代表是复诊续方三方问诊单
//        return Objects.equals("1", shieldDoctorHomePage);
//    }
//}
