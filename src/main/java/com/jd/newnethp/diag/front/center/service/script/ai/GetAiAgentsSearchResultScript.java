package com.jd.newnethp.diag.front.center.service.script.ai;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.common.utils.StopWordsUtil;
import com.jd.newnethp.diag.front.center.service.rpc.ai.JDHDoctorAiAvatarClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.DoctorListExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;
import com.jdh.user.front.jsf.export.dto.DoctorListItemDTO;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.SearchAiDoctorListParamDTO;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * 获取智能体搜索结果脚本
 * NHPFSearchAi_getAiAgentsSearchResult
 *
 * @author pengdeman
 */
public class GetAiAgentsSearchResultScript extends SingletonScript {

    public static final List<Map<String, Object>> AI_TEAM_LIST =
            Collections.unmodifiableList(Arrays.asList(
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "大为");
                        put("professionName", "医生");
                        put("goodAt", "内科、外科、皮肤科、妇科、儿科、男科等常见病或问题咨询");
                        put("doctorHeadPic", "jfs/t1/309875/33/19539/27806/68835ac8Ff88b8bf5/3ebe9b5f16f7a7e1.png");
                        put("serviceDesc", "用户好评率97%+");
                        put("departmentName", "全科");
                        put("jumpUrl", "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=174&showTab=1&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_aidoctor");
                        put("clickType", "jump");
                        put("screenItemId", 174);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小微");
                        put("professionName", "医生");
                        put("goodAt", "血压计、血糖仪、检测试纸等家用医疗设备或医疗器械的使用指导");
                        put("doctorHeadPic", "jfs/t1/305996/25/20933/26252/688373fdF1e29744a/cd2508daa61f9caa.png");
                        put("serviceDesc", "已服务用户300万+");
                        put("departmentName", "全科");
                        put("jumpUrl", "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=168&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_aidoctorxiaowei&showTab=1");
                        put("clickType", "jump");
                        put("screenItemId", 168);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小晶");
                        put("professionName", "营养师");
                        put("goodAt", "健康营养咨询，保健品精准选品，减重、儿童、孕产等全人群营养健康管理");
                        put("doctorHeadPic", "jfs/t1/319735/39/18436/54503/68835aceFc63c074a/65cd25d1ced627aa.png");
                        put("serviceDesc", "日咨询量10万+");
                        put("departmentName", "营养科");
                        put("jumpUrl", "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=172&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Nutritionist");
                        put("clickType", "jump");
                        put("screenItemId", 172);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小方");
                        put("professionName", "药师");
                        put("goodAt", "提供专业的用药指导，解答药品用法用量、注意事项和不良反应等问题");
                        put("doctorHeadPic", "jfs/t1/313719/12/19702/24730/68835ac8F7dd5f85e/c3f7d78c335c17f5.png");
                        put("serviceDesc", "掌握百万级药学知识");
                        put("departmentName", "药剂科");
                        put("jumpUrl", "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=170&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Medlib");
                        put("clickType", "jump");
                        put("screenItemId", 170);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "大仁");
                        put("professionName", "中医");
                        put("goodAt", "中医辨证咨询，中药保健品选品，结合食疗等养生方式进行未病干预与疾病治疗");
                        put("doctorHeadPic", "jfs/t1/307737/16/19762/27065/68835aaaF56cdf9f2/ebcf9246bbbf9cef.png");
                        put("serviceDesc", "成功调理用户50万+");
                        put("departmentName", "中医科");
                        put("jumpUrl", "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=178&page_sourceid=JDKBMY_AIteam&hy_entry=ChatBot_Nutritionist");
                        put("clickType", "jump");
                        put("screenItemId", 178);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小语");
                        put("professionName", "心理咨询师");
                        put("goodAt", "情感困扰、压力焦虑、自我成长、职场困惑等话题疏导");
                        put("doctorHeadPic", "jfs/t1/294627/23/13550/26867/68835ac8Fedf31dae/c8cf5aa323de6a8e.png");
                        put("serviceDesc", "已服务用户200万+");
                        put("departmentName", "心理科");
                        put("jumpUrl", "openapp.jdmobile://virtual?params={\"category\":\"jump\",\"des\":\"jdmp\",\"appId\":\"DEBD00D92B769898184943FE99E1457C\",\"vapptype\":\"1\",\"path\":\"pages/im/index.html?screenItemId=166&hy_entry=AIpsych\",\"scene\":\"eae8\"}");
                        put("clickType", "jump");
                        put("screenItemId", null);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小牧");
                        put("professionName", "宠物医生");
                        put("goodAt", "犬猫等宠物疾病诊疗、科学养护指导、行为心理解读等，全面呵护爱宠健康");
                        put("doctorHeadPic", "jfs/t1/315549/39/19565/25710/68835de8Fff6590f2/4194a7c7455dcd03.png");
                        put("serviceDesc", "用户好评率99%+");
                        put("departmentName", "全科");
                        put("jumpUrl", "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&screenItemId=173&hy_entry=AI_chongyi&page_sourceid=JDKBMY_AIteam&showTab=1");
                        put("clickType", "jump");
                        put("screenItemId", 173);
                        put("toastMsg", null);
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("doctorName", "小南");
                        put("professionName", "护士");
                        put("goodAt", "提供专业的就医规划指导，在线问诊咨询，线下寻医加号等服务");
                        put("doctorHeadPic", "/jfs/t1/316945/26/26931/206880/68a2c452Fc69ca176/90b136334956eeda.png");
                        put("serviceDesc", "已为4k+用户提供就医指导");
                        put("departmentName", "全科");
                        put("jumpUrl", "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&screenItemId=177");
                        put("clickType", "jump");
                        put("screenItemId", 177);
                        put("toastMsg", null);
                    }})
            ));


    public static final List<Map<String, Object>> AI_TOOLS_LIST =
            Collections.unmodifiableList(Arrays.asList(
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img12.360buyimg.com/imagetools/jfs/t1/320927/14/20021/3326/688b6630F7dbc438a/5db41c928726a2e4.png");
                        put("toolsName", "AI秒测肤质");
                        put("toolsDesc", "有皮肤烦恼，1分钱免费问医生");
                        put("searchWord", "AI测肤，ai测皮肤，ai测肤在线，在线测肤，肤质问题");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("肤质报告解读", "5大问题覆盖", "健康分评估"));
                        put("jumpUrl", "https://laputa.jd.com/aiCommonCheck/pages/index/index?fid=skinCheck&sourcechannelid=AIhospital&hy_entry=JD_AIhospital");
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img11.360buyimg.com/imagetools/jfs/t1/312657/21/21767/1898/688b6625Fc050ce29/0cb5feb9f3f6b0a5.png");
                        put("toolsName", "拍舌苔 免费测体质");
                        put("toolsDesc", "气虚质，阳虚质、专业中医医学理解");
                        put("searchWord", "AI舌诊，舌诊，舌象分析，舌苔，智能舌诊，中医舌诊，舌象诊断系统，舌像，舌象仪，舌诊与疾病关系，苔色识别系统，中医测舌头，免费测舌诊，拍舌苔侧体制，舌苔问诊，体质报告，ai侧舌头，ai测舌象，体制测评，ai智能中医舌诊，舌诊自测，舌诊断病，舌诊在线，ai舌诊测体质，舌像采集，舌质，舌色，舌形，舌态，舌体，舌面，舌根，舌诊AI模型，舌诊辅助诊断，舌诊辅助诊疗，舌诊与治疗，齿痕识别，望舌问膳，望舌，免费舌诊，中医ai舌诊系统，舌象特征分析，中医舌诊智能，ai智能舌诊，拍照识舌，拍舌面，舌象报告，上传舌象，舌象综合分析，ai看舌，舌象自测，体质分析，舌像分析，舌诊仪，AI舌苔测体质，拍舌苔测体质，拍舌苔免费测体质，舌诊中医，分析舌象，齿痕，测体质，中医测体质，刷舌苔，看舌，舌苔辨体质，舌苔测体质，拍舌头，舌头拍照，测舌头，测舌象，黄苔，白苔，舌苔发黄，舌苔发白，舌体胖大，舌有齿痕，每日舌诊，舌尖发红，舌中裂纹，舌尖凹陷，舌中凹陷，中医舌头，舌头中医，中医看舌，测舌苔，中医，中医体质");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("中医辨证", "5秒AI体质识别", "专属药方"));
                        put("jumpUrl", "https://laputa.jd.com/jdh-tongue-diagnose/diagnose/home?sourcechannelid=jdyingxiaohuodong&rephoto=1&hy_entry=AIShezhen_JDHchannel");
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img13.360buyimg.com/imagetools/jfs/t1/301657/12/19510/3404/688b6621Fa6846a67/f04ff7c1fd9913f0.png");
                        put("toolsName", "AI脱发风险评估");
                        put("toolsDesc", "有脱发烦恼，1分钱问医生");
                        put("searchWord", "智能测发，AI测发，ai测脱发，在线测脱发，脱发问题");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("脱发风险预测", "毛发解析", "育发指南"));
                        put("jumpUrl", "https://laputa.jd.com/aiCommonCheck/pages/index/index?fid=hairCheckNew&sourcechannelid=AIhospital&hy_entry=JD_AIhospital");
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img13.360buyimg.com/imagetools/jfs/t1/294649/24/11177/3164/688b6628Fbf2cda5e/608dbad7ebf2bf6b.png");
                        put("toolsName", "AI口腔自测");
                        put("toolsDesc", "5秒快速测口腔，获得口腔健康建议");
                        put("searchWord", "");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("诊断牙龈健康", "识别牙齿颜色", "清洁度自查"));
                        put("jumpUrl", "https://laputa.jd.com/aiCheckLand/pages/index/index?fid=aiCavityLand&pageFrom=AIHosKQ");
                    }}),
//                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
//                        put("toolsImg", "https://img12.360buyimg.com/imagetools/jfs/t1/314297/1/21508/2725/688b662cF87f4a003/363ea622d0101ab4.png");
//                        put("toolsName", "AI测身高");
//                        put("toolsDesc", "");
//                        put("searchWord", "");
//                        put("buttonText", "去体验");
//                        put("toolsLabelList", Lists.newArrayList("", "", ""));
//                        put("jumpUrl", "");
//                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img12.360buyimg.com/imagetools/jfs/t1/305417/5/22745/3135/688b6634Fcbf6565b/35f17817de99572a.png");
                        put("toolsName", "AI报告解读");
                        put("toolsDesc", "助您多维度自身健康状态");
                        put("searchWord", "体检报告，体检，报告解读，指标异常，异常解读，风险解读，体检指标");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("疾病风险筛查", "异常提醒", "个性解读建议"));
                        put("jumpUrl", "https://laputa.jd.com/inspectAfter/inspect/updataMedicalReport?reportSource=1100001045&tenantUnid=8888_3_hy-patient_2_MeeiYm&uploadType=all");
                    }}),
                    Collections.unmodifiableMap(new HashMap<String, Object>() {{
                        put("toolsImg", "https://img14.360buyimg.com/imagetools/jfs/t1/328245/22/3631/3141/689adca5Ffc9efbe1/dbf3f2d8e1d7b082.png");
                        put("toolsName", "AI秒测皮肤疾病风险");
                        put("toolsDesc", "名医问诊零距离、皮肤健康一键解锁、疾病风险提前知");
                        put("searchWord", "");
                        put("buttonText", "去体验");
                        put("toolsLabelList", Lists.newArrayList("皮肤疾病早筛", "多病诊断", "医生专业建议"));
                        put("jumpUrl", "https://laputa.jd.com/aiCommonCheck/pages/index/index?fid=allergyCheck&toAppLogin=1&sourcechannelid=AIhospital&hy_entry=JD_AIhospital");
                    }})
            ));

    @Autowired
    private DoctorListExportRpc doctorListExportRpc;
    @Autowired
    private JDHDoctorAiAvatarClientRpc jdhDoctorAiAvatarClientRpc;

    @Override
    public Object run(Binding binding) {
        MonitorDataHolder.addEvent("进入AI智能体搜索结果脚本！=》" + JsonUtil.toJSONString(binding.getVariables()));
        Map<String, Object> result = new HashMap<>();
        if (!binding.hasVariable("listType")) {
            logger.error("GetAiAgentsSearchResultScript->listType入参为空！");
            return result;
        }
        String logId = MDC.get(SystemConstant.RX_LOGID)+"_"+MDC.get(SystemConstant.NHP_TRACE_LOGID);
        binding.setVariable("traceId", logId);
        // 列表类型 1：综合搜索页列表 2：AI团队列表 3：医生列表 4：AI工具列表 5：医生分身
        int listType = (int) binding.getVariable("listType");
        String querySentence = binding.hasVariable("querySentence") ? binding.getVariable("querySentence").toString().trim() : null;
        logger.info("GetAiAgentsSearchResultScript->param={}，querySentence=【{}】", JsonUtil.toJSONString(binding.getVariables()), querySentence);
        List<SegToken> segmentationWordResult = null;
        if (StringUtil.isNotBlank(querySentence)) {
            // 分词逻辑
            JiebaSegmenter segmenter = new JiebaSegmenter();
            segmentationWordResult = segmenter.process(querySentence, JiebaSegmenter.SegMode.SEARCH);
            if (CollectionUtil.isNotEmpty(segmentationWordResult)) {
                MonitorDataHolder.addEvent("分词处理结束！分词后结果=》"+segmentationWordResult.stream().map(s -> s.word).collect(Collectors.joining(",")));
                // 去除停用词
                segmentationWordResult = segmentationWordResult.stream().filter(segToken -> !StopWordsUtil.isStopWord(segToken.word)).collect(Collectors.toList());
                MonitorDataHolder.addEvent("停用词处理结束！去除停用词后结果=》"+segmentationWordResult.stream().map(s -> s.word).collect(Collectors.joining(",")));
            }
        }

        if (listType == 2) {
            MonitorDataHolder.addEvent("列表类型为2-进入AI团队列表逻辑！");
            result.put("aiTeamList", getAiTeamList(querySentence, segmentationWordResult));
            MonitorDataHolder.addEvent("AI团队列表逻辑执行结束！=》" + JsonUtil.toJSONString(result.get("aiTeamList")));
            eventPrint();
            return result;

        } else if (listType == 3) {
            MonitorDataHolder.addEvent("列表类型为3-进入医生列表逻辑！");
            SearchAiDoctorListParamDTO searchParam = buildSearchParam(binding);
            DoctorListResultDTO doctorListResult = getSearchResult(searchParam);
            logger.info("GetAiAgentsSearchResultScript->进入了医生列表逻辑！pin=》{}，返回=》{}", binding.getVariable("pin"), JsonUtil.toJSONString(doctorListResult));
            MonitorDataHolder.addEvent("医生列表逻辑执行结束！=》" + JsonUtil.toJSONString(doctorListResult));
            eventPrint();
            return doctorListResult;

        } else if (listType == 4) {
            MonitorDataHolder.addEvent("列表类型为4-进入AI工具列表逻辑！");
            result.put("aiToolsList", getAiToolsList(querySentence, segmentationWordResult));
            MonitorDataHolder.addEvent("AI工具列表逻辑执行结束！=》" + JsonUtil.toJSONString(result.get("aiToolsList")));
            eventPrint();
            return result;

        } else if (listType == 5) {
            MonitorDataHolder.addEvent("列表类型为5-进入分身数字人医生列表逻辑！");
            SearchAiDoctorListParamDTO searchParam = buildSearchParam(binding);
            searchParam.setDigitalHuman(1);
            DoctorListResultDTO doctorListResult = getSearchResult(searchParam);
            JSONObject doctorListResultJson = JsonUtil.parseObject(JsonUtil.toJSONString(doctorListResult));
            doctorListResultJson.put("aiDoctorList", doctorListResult.getDoctorList());
            doctorListResultJson.remove("doctorList");
            logger.info("GetAiAgentsSearchResultScript->进入分身数字人医生列表逻辑！pin={}，返回={}", binding.getVariable("pin"), JsonUtil.toJSONString(doctorListResultJson));
            MonitorDataHolder.addEvent("分身数字人医生列表逻辑执行结束！=》" + JsonUtil.toJSONString(doctorListResultJson.get("aiDoctorList")));
            eventPrint();
            return doctorListResultJson;

        } else if (listType == 1) {
            MonitorDataHolder.addEvent("列表类型为1-进入综合搜索逻辑！query词=》"+querySentence);
            List<CompletableFuture<?>> futureList = Lists.newArrayList();
            // 搜索真实医生列表
            SearchAiDoctorListParamDTO searchParam = buildSearchParam(binding);
            CompletableFuture<DoctorListResultDTO> doctorInfoListFuture =  CompletableFuture.supplyAsync(() -> getSearchResult(searchParam));
            futureList.add(doctorInfoListFuture);
            // 搜索分身数字人医生列表
            SearchAiDoctorListParamDTO searchParam2 = buildSearchParam(binding);
            searchParam2.setDigitalHuman(1);
            CompletableFuture<DoctorListResultDTO> aiDoctorInfoListFuture =  CompletableFuture.supplyAsync(() -> getSearchResult(searchParam2));
            futureList.add(aiDoctorInfoListFuture);
            try {
                CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).get(2000, TimeUnit.MILLISECONDS);
            } catch (InterruptedException | ExecutionException | TimeoutException e) {
                logger.error("GetAiAgentsSearchResultScript->异步执行异常！error=", e);
            }

            DoctorListResultDTO doctorListResult = doctorInfoListFuture.getNow(new DoctorListResultDTO());
            List<DoctorListItemDTO> doctorList = doctorListResult.getDoctorList();
            logger.info("GetAiAgentsSearchResultScript->搜索真实医生列表结果=》{}", JsonUtil.toJSONString(doctorListResult));
            DoctorListResultDTO aiDoctorListResult = aiDoctorInfoListFuture.getNow(new DoctorListResultDTO());
            List<DoctorListItemDTO> aiDoctorList = aiDoctorListResult.getDoctorList();
            logger.info("GetAiAgentsSearchResultScript->搜索分身数字人医生列表结果=》{}", JsonUtil.toJSONString(aiDoctorListResult));

            // 真人医生和医生分身列表存在相同医生，则移除真人医生列表的医生
            if (CollectionUtil.isNotEmpty(doctorListResult.getDoctorList()) && CollectionUtil.isNotEmpty(aiDoctorListResult.getDoctorList())) {
                Set<Object> aiDoctorIds = aiDoctorList.stream()
                        .map(aiDoctor -> aiDoctor.getDoctorInfo().get("doctorId"))
                        .collect(Collectors.toSet());

                doctorList.removeIf(doctor -> aiDoctorIds.contains(doctor.getDoctorInfo().get("doctorId")));
            }

            if (CollectionUtil.isNotEmpty(doctorList)) {
                result.put("doctorList", doctorList);
            }
            MonitorDataHolder.addEvent("进入综合搜索逻辑-搜索真实医生逻辑处理结束！=》" + JsonUtil.toJSONString(result.get("doctorList")));

            if (CollectionUtil.isNotEmpty(aiDoctorList)) {
                result.put("aiDoctorList", aiDoctorList);
            }
            MonitorDataHolder.addEvent("进入综合搜索逻辑-搜索AI数字人医生逻辑处理结束！=》" + JsonUtil.toJSONString(result.get("aiDoctorList")));

            // 搜索AI团队列表
            result.put("aiTeamList", getAiTeamList(querySentence, segmentationWordResult));
            MonitorDataHolder.addEvent("进入综合搜索逻辑-搜索AI团队列表逻辑处理结束！=》" + JsonUtil.toJSONString(result.get("aiTeamList")));

            // 搜索AI工具列表
            result.put("aiToolsList", getAiToolsList(querySentence, segmentationWordResult));
            MonitorDataHolder.addEvent("进入综合搜索逻辑-搜索AI工具列表逻辑处理结束！=》" + JsonUtil.toJSONString(result.get("aiToolsList")));

            MonitorDataHolder.addEvent("综合搜索逻辑处理结束！");
            eventPrint();
            return result;
        } else {
            logger.error("GetAiAgentsSearchResultScript->listType参数错误！");
        }
        eventPrint();
        return result;
    }

    private void eventPrint() {
        logger.info("GetAiAgentsSearchResultScript->接口事件集合=》{}", JsonUtil.toJSONString(MonitorDataHolder.getEventList()));
    }

    private SearchAiDoctorListParamDTO buildSearchParam(Binding binding) {
        SearchAiDoctorListParamDTO searchAiDoctorListParam = new SearchAiDoctorListParamDTO();
        searchAiDoctorListParam.setSci("AIDoctorList");
        searchAiDoctorListParam.setPageNo(binding.hasVariable("pageIndex") ? Integer.parseInt(binding.getVariable("pageIndex").toString()) : 1);
        searchAiDoctorListParam.setPageSize(binding.hasVariable("pageSize") ? Integer.parseInt(binding.getVariable("pageSize").toString()) : 10);
        String pvId = (!binding.hasVariable("pvId") || (binding.hasVariable("pvId") && StringUtil.isBlank(binding.getVariable("pvId").toString()))) ? UUID.randomUUID().toString() : binding.getVariable("pvId").toString();
        String logId = (!binding.hasVariable("pvId") || (binding.hasVariable("pvId") && StringUtil.isBlank(binding.getVariable("pvId").toString()))) ? pvId : UUID.randomUUID().toString();
        searchAiDoctorListParam.setPvId(pvId);
        searchAiDoctorListParam.setLogId(logId);
        if (binding.hasVariable("querySentence")) {
            searchAiDoctorListParam.setQuerySentence(binding.getVariable("querySentence").toString());
        }
        if (binding.hasVariable("pin")) {
            searchAiDoctorListParam.setPin(binding.getVariable("pin").toString());
        }
        if (binding.hasVariable("firstDepartId") && !Objects.equals(-1, binding.getVariable("firstDepartId"))) {
            searchAiDoctorListParam.setFirstDepartId((Long) binding.getVariable("firstDepartId"));
        }
        if (binding.hasVariable("secondDepartId") && !Objects.equals(-1, binding.getVariable("secondDepartId"))) {
            searchAiDoctorListParam.setSecondDepartId((Long) binding.getVariable("secondDepartId"));
        }
        if (binding.hasVariable("tenantIds")) {
            searchAiDoctorListParam.setTenantIds(JsonUtil.parseArray(binding.getVariable("tenantIds").toString(), String.class));
        }
        if (Objects.nonNull(binding.getVariable("lon")) && Objects.nonNull(binding.getVariable("lat"))) {
            searchAiDoctorListParam.setLon(binding.getVariable("lon").toString());
            searchAiDoctorListParam.setLat(binding.getVariable("lat").toString());
        }
        return searchAiDoctorListParam;
    }

    /**
     * 搜索AI团队
     *
     * @param querySentence query词
     * @param segmentationWordResult 分词结果
     * @return 搜索结果
     */
    private Object getAiTeamList(String querySentence, List<SegToken> segmentationWordResult) {
        List<Map<String, Object>> aiTeamList = new LinkedList<>();
        for (Map<String, Object> aiAgentItem : AI_TEAM_LIST) {
            if (Objects.nonNull(querySentence) && CollectionUtil.isNotEmpty(segmentationWordResult)) {
                for (SegToken s : segmentationWordResult) {
                    if (aiAgentItem.toString().contains(s.word)) {
                        logger.info("GetAiAgentsSearchResultScript->getAiTeamList->搜索词命中了AI团队列表成员！搜索词={}，AI团队成员={}", s.word, JsonUtil.toJSONString(aiAgentItem));
                        aiTeamList.add(buildAiTeamListItem(aiAgentItem));
                    } else {
                        logger.info("GetAiAgentsSearchResultScript->getAiTeamList->搜索词没有命中AI团队列表成员！搜索词={}", s.word);
                    }
                }
            } else {
                aiTeamList.add(buildAiTeamListItem(aiAgentItem));
            }
        }
        if (CollectionUtil.isNotEmpty(aiTeamList)) {
            aiTeamList = new LinkedList<>(aiTeamList.stream()
                    .collect(Collectors.toMap(
                            map -> map.get("doctorInfo"),
                            map -> map,
                            (existing, replacement) -> existing,
                            LinkedHashMap::new
                    )).values());
        }
        return aiTeamList;
    }

    /**
     * 搜索AI工具
     *
     * @param querySentence query词
     * @param segmentationWordResult 分词结果
     * @return 搜索结果
     */
    private Object getAiToolsList(String querySentence, List<SegToken> segmentationWordResult) {
        List<Map<String, Object>> aiToolsList = new LinkedList<>();
        for (Map<String, Object> aiToolsItem : AI_TOOLS_LIST) {
            if (Objects.nonNull(querySentence) && CollectionUtil.isNotEmpty(segmentationWordResult)) {
                for (SegToken s : segmentationWordResult) {
                    if (aiToolsItem.toString().contains(s.word)) {
                        MonitorDataHolder.addEvent("分词"+s.word+"命中了工具"+aiToolsItem.get("toolsName"));
                        logger.info("GetAiAgentsSearchResultScript->getAiToolsList->搜索词命中了AI工具！搜索词={}，AI工具={}", s.word, JsonUtil.toJSONString(aiToolsItem));
                        aiToolsList.add(buildAiToolsListItem(aiToolsItem));
                    } else {
                        logger.info("GetAiAgentsSearchResultScript->getAiToolsList->搜索词没有命中AI工具！搜索词={}", s.word);
                    }
                }
            } else {
                aiToolsList.add(buildAiToolsListItem(aiToolsItem));
            }
        }
        if (CollectionUtil.isNotEmpty(aiToolsList)) {
            aiToolsList = new LinkedList<>(aiToolsList.stream()
                    .collect(Collectors.toMap(
                            map -> map.get("toolsName"),
                            map -> map,
                            (existing, replacement) -> existing,
                            LinkedHashMap::new
                    )).values());
        }
        return aiToolsList;
    }

    /**
     * 构建AI工具列表项
     * @param aiToolsItem
     * @return
     */
    private Map<String, Object> buildAiToolsListItem(Map<String, Object> aiToolsItem) {
        Map<String, Object> aiToolsItemMap = new HashMap<>(aiToolsItem);
        if (Objects.nonNull(aiToolsItem.get("toolsLabelList"))) {
            List<String> toolsLabelList = (List<String>) aiToolsItem.get("toolsLabelList");
            if (toolsLabelList.size() > 3) {
                toolsLabelList = toolsLabelList.subList(0, 3);
            }
            List<Map<String, Object>> toolsLabelListMap = new ArrayList<>();
            toolsLabelList.forEach(tagName -> {
                Map<String, Object> toolsLabelMap = new HashMap<>();
                toolsLabelMap.put("tagName", tagName);
                toolsLabelMap.put("tagColor", "#02B176");
                toolsLabelListMap.add(toolsLabelMap);
            });
            aiToolsItemMap.put("toolsLabelList", toolsLabelListMap);
        }
        return aiToolsItemMap;
    }

    /**
     * 构建ai团队列表项
     *
     * @param aiAgentItem ai团队列表项
     * @return 医生列表项
     */
    private Map<String, Object> buildAiTeamListItem(Map<String, Object> aiAgentItem) {
        Map<String, Object> buildResult = new HashMap<>();
        Map<String, Object> doctorInfo = new HashMap<>();
        doctorInfo.put("doctorName", aiAgentItem.get("doctorName"));
        doctorInfo.put("professionName", aiAgentItem.get("professionName"));
        doctorInfo.put("goodAt", aiAgentItem.get("goodAt"));
        doctorInfo.put("doctorHeadPic", aiAgentItem.get("doctorHeadPic"));
        doctorInfo.put("cardType", "ai");
        buildResult.put("doctorInfo", doctorInfo);

        List<Map<String, Object>> doctorLabelList = new ArrayList<>();
        Map<String, Object> departmentLabel = new HashMap<>();
        departmentLabel.put("tagName", aiAgentItem.get("departmentName"));
        departmentLabel.put("tagBackGround", "rgba(2,177,118,0.08)");
        departmentLabel.put("tagColor", "#02B176");
        departmentLabel.put("priorityLevel", 3);
        doctorLabelList.add(departmentLabel);
        Map<String, Object> serviceDescLabel = new HashMap<>();
        serviceDescLabel.put("tagName", aiAgentItem.get("serviceDesc"));
        serviceDescLabel.put("tagBackGround", "#F0F2F5");
        serviceDescLabel.put("tagColor", "#646566");
        serviceDescLabel.put("priorityLevel", 3);
        doctorLabelList.add(serviceDescLabel);
        buildResult.put("doctorLabelList", doctorLabelList);

        buildResult.put("jumpUrl", aiAgentItem.get("jumpUrl"));
        buildResult.put("screenItemId", aiAgentItem.get("screenItemId"));
        buildResult.put("toastMsg", aiAgentItem.get("toastMsg"));
        return buildResult;
    }

    /**
     * 获取搜索医生结果
     *
     * @param param 入参
     * @return 搜索医生
     */
    private DoctorListResultDTO getSearchResult(SearchAiDoctorListParamDTO param) {
        logger.info("GetAiAgentsSearchResultScript->getSearchResult param={}", JsonUtil.toJSONString(param));
        DoctorListResultDTO doctorListResult = doctorListExportRpc.searchAiDoctorList("GetAiAgentsSearchResultScript", param);
        if (Objects.isNull(doctorListResult)) {
            logger.error("GetAiAgentsSearchResultScript->getSearchResult->doctorListResult为空!");
            return new DoctorListResultDTO();
        }
        List<Long> doctorIdList = new ArrayList<>();
        doctorListResult.getDoctorList().forEach(dItem -> {
            if (Objects.nonNull(dItem.getDoctorInfo())) {
                dItem.getDoctorInfo().put("cardType", "default");
                if (Objects.nonNull(dItem.getDoctorInfo().get("doctorId"))) {
                    doctorIdList.add((Long) dItem.getDoctorInfo().get("doctorId"));
                }
            }
        });
        DoctorAiAvatarInQueryParam doctorAiAvatarInQueryParam = new DoctorAiAvatarInQueryParam();
        doctorAiAvatarInQueryParam.setDoctorIds(doctorIdList);
        List<JDHDoctorAiAvatarInfoDTO> aiAvatarList = jdhDoctorAiAvatarClientRpc.queryDoctorAiAvatarInfoListByIdOrPin("GetAiAgentsSearchResultScript", doctorAiAvatarInQueryParam);
        // 构建医生是否是数字人数据 key 医生id value 是否是数字人
        Map<Long, Boolean> aiDoctorMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(aiAvatarList)) {
            aiAvatarList.forEach(aiAvatar -> {
                Boolean isAiDoctor = Objects.equals(aiAvatar.getHomepageAvatarStatus(), 1) && Objects.equals(aiAvatar.getHomepageAiAvatarPatientSeeStatus(), 1);
                aiDoctorMap.put(aiAvatar.getDoctorId(), isAiDoctor);
            });
        }
        logger.info("GetAiAgentsSearchResultScript->doctorListResult-》aiDoctorMap={}", JsonUtil.toJSONString(aiDoctorMap));
        List<DoctorListItemDTO> aiDoctorList = new ArrayList<>();
        doctorListResult.getDoctorList().forEach(dItem -> {
            if (Objects.nonNull(dItem.getDoctorInfo())) {
                Long doctorId = (Long) dItem.getDoctorInfo().get("doctorId");
                dItem.getDoctorInfo().put("aiDoctor", Objects.nonNull(aiDoctorMap.get(doctorId)) ? aiDoctorMap.get(doctorId) : false);
                // 如果是搜索数字人，则判断是否是数字人医生，是的保留
                if (Objects.nonNull(param.getDigitalHuman()) && Objects.equals(1, param.getDigitalHuman()) && Objects.nonNull(aiDoctorMap.get(doctorId)) && aiDoctorMap.get(doctorId)) {
                    aiDoctorList.add(dItem);
                } else {
                    logger.info("GetAiAgentsSearchResultScript->医生【{}】不是数字人了！", dItem.getDoctorInfo().get("doctorId"));
                }
            }
        });
        if (CollectionUtil.isNotEmpty(aiDoctorList)) {
            doctorListResult.setDoctorList(aiDoctorList);
        }
        doctorListResult.setLogId(param.getLogId());
        doctorListResult.setPvId(param.getPvId());
        return doctorListResult;
    }
}
