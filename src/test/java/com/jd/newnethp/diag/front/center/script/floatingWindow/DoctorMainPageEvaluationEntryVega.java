package com.jd.newnethp.diag.front.center.script.floatingWindow;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
import com.jdh.nethp.evaluate.client.dto.DoctorEvaluationClientDTO;
import com.jdh.nethp.evaluate.client.dto.EvaluationPatientClientParam;
import com.jdh.nethp.evaluate.client.dto.EvaluationWhiteDTO;
import com.jdh.nethp.evaluate.client.dto.EvaluationWhiteParam;
import groovy.lang.Binding;
import org.assertj.core.util.Sets;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2024/11/19
 * @Description:
 * @Version 1.0
 */
public class DoctorMainPageEvaluationEntryVega extends SingletonScript {

    private static final String defaultEvaluationConfig = "{\"floatingName\":\"写评价\",\"windowType\":\"doctorEvaluationEntry\",\"imageUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/198663/28/49267/1096/673c381bFc168ecff/17672a1d705659f6.png\",\"targetUrl\":\"\"}";



    /**
     * doctorEvaluationRemoteService
     */
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Value('${ducc-env}')
    private String env;

    @Resource
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    /**
     * 展示逻辑：便捷入口>送锦旗>皮肤医院>写评价，最多展示三个，如四个均满足展示条件，展示优先级高的三个
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorMainPageEvaluationEntryVega-->inter binding={}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("param") || !binding.hasVariable("floatings")) {
            logger.error("DoctorMainPageEvaluationEntryVega param or floatings is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            FloatingParam floatingParam = (FloatingParam) binding.getVariable("param");
            List<FloatingDTO> floatings = (List<FloatingDTO>) binding.getVariable("floatings");
            if (floatingParam == null || StringUtil.isBlank(floatingParam.getTenantId())){
                logger.error("DoctorMainPageEvaluationEntryVega   tenantId  is null");
                return null;
            }
            if (!Objects.equals(floatingParam.getTenantId(),TenantTypeEnum.JD_JD.getCode())){
                logger.warn("DoctorMainPageEvaluationEntryVega 该租户不需要关注,return");
                return null;
            }

            // 已经全量
//            EvaluationWhiteParam evaluationWhiteParam = new EvaluationWhiteParam();
//            evaluationWhiteParam.setDoctorId(floatingParam.getDoctorId());
//            evaluationWhiteParam.setQueryType(1);
//            EvaluationWhiteDTO evaluationWhiteDTO = doctorEvaluationRemoteService.checkEvaluateWhitelist(evaluationWhiteParam);
//            //如果医生不在百名单中，则不露出入口
//            if (evaluationWhiteDTO == null || Objects.equals(evaluationWhiteDTO.getQueryResult(),0)){
//                logger.info("DoctorMainPageEvaluationEntryVega doctor is not in white list!");
//                return null;
//            }
            List<String> futureMsg = Lists.newArrayList();
            List<CompletableFuture<?>> futureList = Lists.newArrayList();

            FloatingDTO floatingDTO = JsonUtil.parseObject(defaultEvaluationConfig,FloatingDTO.class);
            Map<String, Object> extendData = floatingDTO.getExtendData();

            DoctorSortScoreQueryClientParam scoreParam = new DoctorSortScoreQueryClientParam();
            scoreParam.setDoctorIdSet(Sets.newLinkedHashSet(floatingParam.getDoctorId()));
            scoreParam.setScoreType(21);
            scoreParam.setTenantId(TenantTypeEnum.JD_JD.getCode());

            //根据医生ID列表查询医生评分信息
            CompletableFuture<List<DoctorScoreInfoClientDTO>> doctorScoreInfosFuture = CompletableFuture.supplyAsync(() -> doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(scoreParam),  PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                logger.error("DoctorMainPageEvaluationEntryVega->queryDoctorScoreByDocIdList has error:{}", throwable.getMessage(), throwable);
                return null;
            });
            futureMsg.add("根据医生id查询医生等级");
            futureList.add(doctorScoreInfosFuture);
            if (StringUtil.isEmpty(floatingParam.getUserPin())){
                logger.info("DoctorMainPageEvaluationEntryVega userPin is null");
                //没有登陆也露出入口
                CompletableFuture<Void> future = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[]{}));
                try {
                    future.get(300, TimeUnit.MILLISECONDS);
                } catch (Exception e) {
                    logger.error("DoctorMainPageEvaluationEntryVega->run,查询医生等级异常", e);
                }
                List<DoctorScoreInfoClientDTO> doctorScoreInfoClientDTOS = doctorScoreInfosFuture.get();
                if (CollectionUtil.isNotEmpty(doctorScoreInfoClientDTOS)){
                    showActivity(doctorScoreInfoClientDTOS.get(0),extendData);
                }
                floatings.add(floatingDTO);
                return null;
            }

            String hyEntry = floatingParam.getHyEntry();
            if (StringUtil.isNotEmpty(hyEntry) && hyEntry.contains("%")){
                hyEntry = hyEntry.substring(0,hyEntry.lastIndexOf("%"));
                hyEntry = hyEntry.replace("%", "");
            }
            String from = floatingParam.getFrom();
            DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
            clientParam.setDoctorId(floatingParam.getDoctorId());
            clientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            clientParam.setStatus(-1);
            DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(clientParam);
            //如果医生注销、服务下架，则不展示此评价入口
            if (doctorInfoDetailClientDTO == null || Objects.equals(doctorInfoDetailClientDTO.getStatus(),0) || CollectionUtil.isEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())){
                logger.info("DoctorMainPageEvaluationEntryVega,医生无服务，不露出评价入口");
                return null;
            }
            List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
            List<DoctorServiceInfoClientDTO> serviceInfoClientDTOS = doctorServiceInfoClientDTO.stream().filter(e -> Objects.equals(e.getOnSellStatus(), 8)).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(serviceInfoClientDTOS)){
                logger.info("DoctorMainPageEvaluationEntryVega,医生服务已下架，不露出评价入口");
                return null;
            }
            List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
            if(CollectionUtil.isNotEmpty(professionInfoList) && professionInfoList.get(0) != null) {
                Integer professionType = professionInfoList.get(0).getProfessionType();
                if(!Objects.equals(1, professionType)){
                    logger.info("DoctorMainPageEvaluationEntryVega,非医，不露出评价入口");
                    return null;
                }
            }

            String onlineUrl = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/evaluate-go?doctorId=%s";
            String offLineUrl = "https://laputa-yf.healthjd.com/postDiagnosis/pages/index/index?fid=index&doctorId=%s&tenantId=JD8888&channelId=2&source_id=DoctorDetail_BottomEvaluate&from="+from;
            if (StringUtil.isNotEmpty(hyEntry)){
                 offLineUrl = "https://laputa-yf.healthjd.com/postDiagnosis/pages/index/index?fid=index&doctorId=%s&tenantId=JD8888&channelId=2&source_id=DoctorDetail_BottomEvaluate&from="+from+"&hyEntry="+hyEntry;
            }

            if(FrontConstant.PRODUCTION_ENV.equals(env)){
                onlineUrl = "https://laputa.healthjd.com/doctor_home/doctorHome/evaluate-go?doctorId=%s";
                offLineUrl = "https://laputa.healthjd.com/postDiagnosis/pages/index/index?fid=index&doctorId=%s&tenantId=JD8888&channelId=2&source_id=DoctorDetail_BottomEvaluate&from="+from;
                if (StringUtil.isNotEmpty(hyEntry)){
                    offLineUrl = "https://laputa.healthjd.com/postDiagnosis/pages/index/index?fid=index&doctorId=%s&tenantId=JD8888&channelId=2&source_id=DoctorDetail_BottomEvaluate&from="+from+"&hy_entry="+hyEntry;
                }
            }
            onlineUrl =  String.format(onlineUrl,floatingParam.getDoctorId().toString());
            offLineUrl = String.format(offLineUrl,floatingParam.getDoctorId().toString());

            floatingDTO.setTargetUrl(onlineUrl);

            EvaluationPatientClientParam param = new EvaluationPatientClientParam();
            param.setDoctorId(floatingParam.getDoctorId());
            param.setUserPin(floatingParam.getUserPin());
            param.setTenantId(TenantTypeEnum.JD_JD.getCode());
            CompletableFuture<DoctorEvaluationClientDTO> doctorEvaluationClientDTOFuture = CompletableFuture.supplyAsync(() -> doctorEvaluationRemoteService.queryEvaluationByPatientInfo(param),  PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                logger.error("DoctorMainPageEvaluationEntryVega->queryEvaluationByPatientInfo has error:{}", throwable.getMessage(), throwable);
                return null;
            });
            futureMsg.add("根据医生id+患者pin查询医生线下评价信息");
            futureList.add(doctorEvaluationClientDTOFuture);


            QueryDoctorPatientDiagParam queryDoctorPatientDiagParam = new QueryDoctorPatientDiagParam();
            queryDoctorPatientDiagParam.setDoctorId(floatingParam.getDoctorId());
            queryDoctorPatientDiagParam.setUserPin(floatingParam.getUserPin());
            queryDoctorPatientDiagParam.setType(1);
            CompletableFuture<List<QueryDiagListDTO>> queryDiagListDTOSFuture = CompletableFuture.supplyAsync(() -> diagInfoQueryExportRpc.queryDiagInfoList(queryDoctorPatientDiagParam),  PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                logger.error("DoctorMainPageEvaluationEntryVega->queryDiagInfoList has error:{}", throwable.getMessage(), throwable);
                return null;
            });
            futureMsg.add("根据医生id+患者pin查询医生线上待评价信息");
            futureList.add(queryDiagListDTOSFuture);

            CompletableFuture<Void> future = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[]{}));
            try {
                future.get(1000, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                logger.error("DoctorMainPageEvaluationEntryVega->run,线程池执行异常", e);
            } finally {
                logger.info("DoctorMainPageEvaluationEntryVega->run,线程池执行完毕={}", JsonUtil.toJSONString(futureMsg));
            }
            DoctorEvaluationClientDTO doctorEvaluationClientDTO = doctorEvaluationClientDTOFuture.get();
            List<QueryDiagListDTO> queryDiagListDTOS = queryDiagListDTOSFuture.get();
            List<DoctorScoreInfoClientDTO> doctorScoreInfoClientDTOS = doctorScoreInfosFuture.get();
            if (CollectionUtil.isEmpty(doctorScoreInfoClientDTOS)){
                logger.info("DoctorMainPageEvaluationEntryVega->run|doctorScoreInfoClientDTOS is null return");
                return null;
            }
            DoctorScoreInfoClientDTO doctorScoreInfoClientDTO = doctorScoreInfoClientDTOS.get(0);
            showActivity(doctorScoreInfoClientDTO,extendData);
            //评价入口活动icon
            extendData.put("activityIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/196969/8/49048/14223/67516d6dFcadb10a5/240ebc034ca1ff6c.png");
            //1：待审核，2：审核通过,3：审核驳回,4：待提交，5：问诊已取消
            if (Objects.nonNull(doctorEvaluationClientDTO) && doctorEvaluationClientDTO.getAuditStatus() == 2){
                //如无线上待评价问诊单，且用户已线下评价过该医生,则直接跳评价入口
                if (CollectionUtil.isEmpty(queryDiagListDTOS)){
                    logger.info("DoctorMainPageEvaluationEntryVega->无线上待评价问诊单且已经线下评价过患者,userPin={}",floatingParam.getUserPin());
                    extendData.put("tip","您已对医生完成线上及线下评价，可查看既往评价内容");
                    extendData.put("alreadyEvaluation",true);
                    String showCommentUrl = "https://m.healthjd.com/s/EvaluationManage/EvaluationList?doctorId=%s&tenantId=JD8888&tabKey=comment";
                    showCommentUrl  =  String.format(showCommentUrl,floatingParam.getDoctorId());
                    extendData.put("jumpUrl",showCommentUrl);
                }
                //如有线上待评价问诊单，用户已线下评价过该医生，则点击直接跳转至线上待评价列表页
                if (CollectionUtil.isNotEmpty(queryDiagListDTOS)){
                    extendData.clear();
                    logger.info("DoctorMainPageEvaluationEntryVega->有线上待评价问诊单且已经线下评价过患者,userPin={}",floatingParam.getUserPin());
                }

            }else {
                //如有线上待评价问诊单，且用户未线下评价过该医生，则显示评价医生弹窗
                // 线下评价填写后被驳回、已提交、待审核等情况下，点击后进入内容详情页，可支持“重新编辑”
                if (CollectionUtil.isNotEmpty(queryDiagListDTOS) ){
                    //下发按钮
                    extendData.put("tipTitle","评价医生");
                    extendData.put("tipSubTitle","请选择以下方式进行评价");
                    extendData.put("hasOnlineWaitEvaluateDiag",true);
                    Map<String, Object> button1 = new HashMap<>();
                    button1.put("text","写线上评价");
                    button1.put("title","线上服务评价");
                    button1.put("subTitle","存在线上待评价问诊单");
                    button1.put("targetUrl",onlineUrl);
                    extendData.put("button1",button1);

                    Map<String, Object> button2 = new HashMap<>();
                    button2.put("text","写就诊评价");
                    //内部按钮活动
                    showActivity(doctorScoreInfoClientDTO,button2);
                    button2.put("targetUrl",offLineUrl);
                    button2.put("title","线下就诊评价");
                    button2.put("subTitle","在医院面诊过医生");
                    extendData.put("button2",button2);

                }else {
                    //如无线上待评价问诊单，用户未线下评价过该医生，则显示是否到医院面诊的弹窗：
                    extendData.put("hasOnlineWaitEvaluateDiag",false);
                    //没有线上待评价问诊单列表
                    extendData.put("tipTitle","您是否到线下就诊过？");
                    extendData.put("tipSubTitle","如您到医院就诊过，请写线下就诊评价。如未面诊，暂时无法评价");
                    Map<String, Object> button1 = new HashMap<>();
                    button1.put("text","写就诊评价");
                    button1.put("targetUrl",offLineUrl);
                    //内部按钮活动
                    showActivity(doctorScoreInfoClientDTO,button1);
                    extendData.put("button1",button1);
                    Map<String, Object> button2 = new HashMap<>();
                    button2.put("text","暂不评价");
                    extendData.put("button2",button2);
                }
            }

            logger.info("DoctorMainPageEvaluationEntryVega->run,floatingDTO={}", JsonUtil.toJSONString(floatingDTO));

            floatings.add(floatingDTO);

        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("DoctorMainPageEvaluationEntryVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            logger.error("DoctorMainPageEvaluationEntryVega->run error,logId={}", MDC.get(SystemConstant.RX_LOGID), e);

        }
        return null;
    }

    private void showActivity(DoctorScoreInfoClientDTO doctorScoreInfoClientDTO,Map<String,Object> extendData){
        //针对3-7级医生，诊后评价入口显示活动气泡
        if (doctorScoreInfoClientDTO.getScore() >= 4 && doctorScoreInfoClientDTO.getScore() <= 7) {
            //评价按钮活动
            extendData.put("isShowActivity", false);
            extendData.put("activityIcon","https://img14.360buyimg.com/imagetools/jfs/t1/179775/3/53597/10647/674eb9b3Fb02b6d74/e14774a45ad92d09.png");
            extendData.put("activityName", "送京豆");
        }
    }

}
