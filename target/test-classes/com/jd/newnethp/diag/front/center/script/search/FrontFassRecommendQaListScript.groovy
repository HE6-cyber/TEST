package com.jd.newnethp.diag.front.center.script.search


import com.google.common.collect.Lists
import com.jd.abtest.sdk.utils.CollectionUtils
import com.jd.jsf.gd.util.StringUtils
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.qa.JdhDiagQaInfoExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pfinder.profiler.sdk.PfinderContext
import com.jdh.content.common.dto.ContentDiagDTO
import com.jdh.content.common.dto.DiagQaDTO
import com.jdh.content.common.dto.DoctorInfoDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import javax.annotation.Resource
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.TimeUnit
import java.util.function.Function
import java.util.stream.Collectors
/**
 * @Author liliting1
 * @Date 2024/11/04
 * @Description: 垂搜页面 医患问答推荐脚本
 * @Version 1.0
 */
class FrontFassRecommendQaListScript extends SingletonScript{

    @Resource
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Resource
    private  JdhDiagQaInfoExportRpc jdhDiagQaInfoExportRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;


    @Value('${ducc-env}')
    private String env;





    @Override
    Object run(Binding binding) {
        logger.info("FrontFassRecommendQaListScript->run,binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result = new HashMap<>();

        try {
            String pin = (String)binding.getVariable("pin");
            if (!binding.hasVariable("querySentence")){
                logger.warn("FrontFassRecommendQaListScript->run,缺少参数,param", JsonUtil.toJSONString(binding.getVariables()));
                return null;
            }
            String querySentence = (String)binding.getVariable("querySentence");

            Integer pageNo = binding.hasVariable("pageIndex") ?(Integer) binding.getVariable("pageIndex")  : 1;
            Integer pageSize = binding.hasVariable("pageSize") ?(Integer) binding.getVariable("pageSize")  : 10;
            if (pageSize < 1 || pageSize > 10){
                pageSize = 10;
            }
            String pvId = binding.hasVariable("pvId") ? (String) binding.getVariable("pvId") : null;
            String logId = binding.hasVariable("logId") ? (String) binding.getVariable("logId") : null;
            String deviceId = binding.hasVariable("deviceId") ? (String) binding.getVariable("deviceId") : null;
            Integer sortItem = binding.hasVariable("sortItem") ? (Integer) binding.getVariable("sortItem") : 1;
            Map<String, Object> searchMap = new HashMap<>();
            searchMap.put("pageNo",pageNo);
            searchMap.put("pageSize",pageSize);
            searchMap.put("querySentence",querySentence);
            searchMap.put("pvId",pvId);
            searchMap.put("logId",logId);
            searchMap.put("deviceId",deviceId);
            searchMap.put("sortItem",sortItem);
            logger.info("FrontFassRecommendQaListScript->run,searchMap={}", JsonUtil.toJSONString(searchMap));
            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search("diagChat", searchMap);
            List<Map<String, Object>> searchList = (List<Map<String, Object>>) searchResult.get("searchList");
            if (CollectionUtil.isEmpty(searchList)) {
                return null;
            }
            //测试环境 添加测试单方便测试
//            if(!FrontConstant.PRODUCTION_ENV.equals(env) && pageNo == 1){
//                String json  = "{\"patDocChatQtty\":8,\"docId\":\"311412132771\",\"diagId\":\"8080130642526806\"}";
//                Map testMap = JsonUtil.parseObject(json,Map.class);
//                searchList.set(0,testMap);
//            }

            //透传算法试金石实验
            result.put("reportABSet", searchResult.get("reportABSet"));
            /**
             * 搜索总数量
             */
            Integer resultCount = (Integer) searchResult.get("resultCount");
            if (Objects.nonNull(resultCount) || !Objects.equals(resultCount,0)) {
                Boolean hasNextPage = resultCount > pageNo * pageSize;
                result.put("hasNextPage",hasNextPage);
            }else {
                result.put("hasNextPage",false);
            }
            result.put("sortTagList",buildSortTagList(sortItem));

            //问诊单列表
            List<Long> diagIdList = searchList.stream().map(doctorInfo -> doctorInfo.get("diagId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());

            List<CompletableFuture<?>> futureList = Lists.newArrayList();
            List<String> futureMsg = Lists.newArrayList();

            CompletableFuture<List<DiagQaDTO>> diagQaDTOListFutuer = CompletableFuture.supplyAsync(() -> jdhDiagQaInfoExportRpc.queryQaList(diagIdList),  PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                logger.error("FrontFassRecommendQaListScript->queryQaList has error:{}", throwable.getMessage(), throwable);
                return null;
            });
            futureMsg.add("问诊单对话信息");
            futureList.add(diagQaDTOListFutuer);

            List<Long> doctorIdSet = searchList.stream().map(doctorInfo -> doctorInfo.get("docId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());

            CompletableFuture<List<DoctorInfoClientDTO>> doctorInfoClientDTOListFuture = CompletableFuture.supplyAsync(() -> doctorSearchRpc.queryDoctorInfoByIdList(doctorIdSet, TenantTypeEnum.JD_JD.code),  PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                logger.error("FrontFassRecommendQaListScript->queryQaList has error:{}", throwable.getMessage(), throwable);
                return null;
            });
            futureMsg.add("医生信息");
            futureList.add(doctorInfoClientDTOListFuture);
            // 如果有query词，查询是否命中非医配置
            CompletableFuture<AdviceAssociateDTO> adviceAssociateDTOCompletableFuture = null;
            AdviceAssociateDTO adviceAssociateDTO = null;
            if (StringUtils.isNotEmpty(querySentence)){
                AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
                adviceParamDTO.setMaterial(querySentence);
                adviceParamDTO.setConfigType(AdviceConfigEnumCollection.ConfigType.QUERY.getType());
                adviceParamDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
                adviceParamDTO.setChannel(6);
                adviceParamDTO.setPin(pin);
                adviceParamDTO.setRole(0);
                adviceAssociateDTOCompletableFuture = CompletableFuture.supplyAsync(() -> adviceConfigQueryExportRpc.singleQueryAdviceByMaterial(adviceParamDTO), PfinderContext.executorServiceWrapper(commonThreadPoolTaskExecutor)).exceptionally(throwable -> {
                    logger.error("FrontFassRecommendQaListScript->queryQaList has error:{}", throwable.getMessage(), throwable);
                    return null;
                });
                futureMsg.add("非医配置信息");
                futureList.add(adviceAssociateDTOCompletableFuture);
            }

            CompletableFuture<Void> future = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[]{}));
            try {
                future.get(4600, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                logger.error("FrontFassRecommendQaListScript->run,线程池执行异常", e);
            } finally {
                logger.info("FrontFassRecommendQaListScript->run,线程池执行完毕={}", JsonUtil.toJSONString(futureMsg));
            }
            Map<Integer, DiagQaDTO> diagQaDTOMap = diagQaDTOListFutuer.get().stream()
                    .collect(Collectors.toMap(DiagQaDTO::getDiagId, Function.identity()));
            logger.info("FrontFassRecommendQaListScript->run,diagQaDTOMap={}", JsonUtil.toJSONString(diagQaDTOMap));
            Map<Integer, DoctorInfoClientDTO> doctorListMap = doctorInfoClientDTOListFuture.get().stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity()));

            List<Map<String,Object>> recommendQaList = new ArrayList<>();
            searchList.stream().forEach {e -> {
                buildDetailInfo(diagQaDTOMap,doctorListMap,e,recommendQaList,querySentence);
            }};
            result.put("recommendQaList",recommendQaList)
            if (adviceAssociateDTOCompletableFuture != null) {
                adviceAssociateDTO = adviceAssociateDTOCompletableFuture.get();
            }
            buildBottomButton(result,adviceAssociateDTO,querySentence);
            return result;
        }catch (Exception e){
            logger.error("FrontFassRecommendQaListScript->run,error",e);
        }
        return null;
    }

    /**
     * 去除文本中的html标签 换行符
     * @param htmlString
     * @return
     */
    private  String removeHtmlTags(String htmlString) {
        String noHtmlString = htmlString.replaceAll("<.*?>", "");
        noHtmlString = noHtmlString.replaceAll("\n","");
        return noHtmlString;
    }

    /**
     * 在搜索词后追加文本
     * @param oldText
     * @param querySentence
     * @return
     */
    private  String appendHtmlTags(String oldText,String querySentence) {
        if (StringUtil.isEmpty(querySentence)){
            return removeHtmlTags(oldText);
        }
        String htmlString = oldText.replaceAll(querySentence, "<b>"+querySentence+"</b>");
        return htmlString;
    }

    /**
     * 底部按钮信息构建
     * https://m.healthjd.com/s/preInquiryNew?configId=1071539648368007&configType=4&material=%E6%B5%8B%E8%AF%951&pageFrom=InternetHospital_List_InquiryRecord&queryWord=%E6%B5%8B%E8%AF%951
     * @param diagInfo
     * @param diagDetail
     */
    private void buildBottomButton(Map<String,Object> result,AdviceAssociateDTO adviceAssociateDTO,String querySentence){
        Map<String,Object> extendMap = new HashMap<>();
        String askUrl = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1";
        if (StringUtil.isNotEmpty(querySentence) && adviceAssociateDTO != null && adviceAssociateDTO.getUseStatus() == 1){
            askUrl = "https://m.healthjd.com/s/preInquiryNew?configId=%s&configType=4&material=%s&pageFrom=InternetHospital_List_InquiryRecord";
            askUrl = String.format(askUrl,adviceAssociateDTO.getConfigId(),querySentence,);
        }
        extendMap.put("askDoctorJumpUrl",askUrl)
        extendMap.put("askDoctorTitle","快速问医生")
        result.put("extendMap",extendMap);

    }
    private void buildDetailInfo( Map<Integer, DiagQaDTO> diagQaDTOMap,Map<Integer, DoctorInfoClientDTO> doctorListMap,Map<String,Object> searchMap,List<Map<String,Object>> recommendQaList,String querySentence){
        try {
            Map<String,Object> diagDetail  = new HashMap<>();
            DiagQaDTO diagInfo = diagQaDTOMap.get(Long.valueOf(searchMap.get("diagId").toString()))
            if (Objects.isNull(diagInfo)){
                logger.info("FrontFassRecommendQaListScript->buildDetailInfo,没有查到问诊单，跳过");
                return;
            }

            String question = diagInfo.getIntroduction();
            String answer = diagInfo.getSuggestion();
            question = removeHtmlTags(question);
            //question = appendHtmlTags(question,querySentence);
            diagDetail.put("question",question);
            answer = removeHtmlTags(answer);
            answer = appendHtmlTags(answer,querySentence);
            diagDetail.put("answer",answer);

            List<ContentDiagDTO> contentDiagDTOList = diagInfo.getContentDiags();
            ContentDiagDTO contentDiagDTO = contentDiagDTOList.get(0)
            Map<String,Object> doctorMap = new HashMap<String,Object>();
            Integer flag = diagInfo.getDisplayFlag()
            List<DoctorInfoDTO> doctorInfoDTOList = diagInfo.getDoctorInfos();
            Map<String,Object> extendMap = new HashMap<String,Object>();
            //hypageFrom 为1
            String qaDetailUrl = String.format("https://laputa.healthjd.com/qa-detail/qa/%s?diagId=%s&hypageFrom=1",diagInfo.getDiagId(),diagInfo.getDiagId());
            if (!Objects.equals(env, FrontConstant.PRODUCTION_ENV)){
                 qaDetailUrl = String.format("https://laputa-yf.healthjd.com/qa-detail/qa/%s?diagId=%s&hypageFrom=1",diagInfo.getDiagId(),diagInfo.getDiagId());
            }
            extendMap.put("qaDetailJumpUrl",qaDetailUrl);
            diagDetail.put("extendMap",extendMap)
            //doctorInfoDTOList  为空，一般是医生已经注销
            if (CollectionUtils.isEmpty(doctorInfoDTOList)){
                logger.info("FrontFassRecommendQaListScript->buildDetailInfo,医生已注销,跳过,diagId={}",diagInfo.getDiagId());
                return;
            }

            DoctorInfoDTO doctorInfoDTO = doctorInfoDTOList.get(0)
            String doctorHomeUrl = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=%s&querySentence=%s";
            if (!Objects.equals(env, FrontConstant.PRODUCTION_ENV)){
                doctorHomeUrl = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=%s&querySentence=%s";
            }
            doctorHomeUrl = String.format(doctorHomeUrl,doctorInfoDTO.getDocId(),querySentence);
            String askDoctorUrl = doctorHomeUrl;

            DoctorInfoClientDTO detailClientDTO = doctorListMap.get(doctorInfoDTO.getDocId());
            if (Objects.isNull(detailClientDTO) || Objects.equals(detailClientDTO.getStatus(), Integer.valueOf(0)) ){
                logger.info("FrontFassRecommendQaListScript->buildDetailInfo,医生已注销 或者下架，跳过,diagId={},docId={}",diagInfo.getDiagId(), JsonUtil.toJSONString(doctorInfoDTO.getDocId()));
                return;
            }
            //问诊单信息
            Map<String,Object> diagMap = new HashMap<String,Object>();
            //问诊单的标志为对外展示，则下发信息医生和 患者的年龄，性别等
            if (Objects.equals(flag,1)){
                /**
                 * 性别 1-男 2-女
                 */
                if (Objects.nonNull(contentDiagDTO.getPatientSex())){
                    diagMap.put("sexString",Objects.equals(contentDiagDTO.getPatientSex(),1)?"男": "女");
                    diagMap.put("sex",contentDiagDTO.getPatientSex());
                }
                diagMap.put("age",contentDiagDTO.getPatientAge());

                def count = searchMap.get("patDocChatQtty")
                diagMap.put("roundCount",count);
                //医生信息
                if (Objects.nonNull(detailClientDTO)){
                    doctorMap.put("doctorHeadPic",detailClientDTO.getDocHeadPic());
                    List<DoctorServiceInfoClientDTO> serviceInfoClientDTO = detailClientDTO.getDoctorServiceInfoList();
                    Optional<DoctorServiceInfoClientDTO> first = serviceInfoClientDTO.stream().filter
                    { e -> Objects.equals("1-0-basic", e.getServiceTypeId() + "-" + e.getBusinessTypeId() + "-" + e.getSceneCode()) && Objects.equals(8, e.getOnSellStatus()) }.findFirst();
                    if (first.isPresent()) {
                        askDoctorUrl = String.format("https://m.healthjd.com/s/preInquiryNew?doctorId=%s&inquiryGuideScene=68&serviceTypeId=1&skuId=%s&querySentence=%s"
                                ,doctorInfoDTO.getDocId(),first.get().getSkuId(),querySentence)
                    }
                }
                /**
                 * 扩展字段
                 */
                extendMap.put("askDoctorTitle","问医生");
                extendMap.put("askDoctorJumpUrl",askDoctorUrl);
                extendMap.put("doctorHomeJumpUrl",doctorHomeUrl);
                doctorMap.put("doctorName",doctorInfoDTO.getDocName());

                doctorMap.put("secondDepartName",doctorInfoDTO.getSecondDepartName());
                doctorMap.put("doctorId",doctorInfoDTO.getDocId());
                diagDetail.put("doctorInfo",doctorMap);
            }


            //医院信息
            Map<String,Object> hospitalMap = new HashMap<String,Object>();
            if (detailClientDTO != null) {
                doctorMap.put("doctorTitleName",detailClientDTO.getDocTitleName());
                doctorMap.put("doctorHeadPic",detailClientDTO.getDocHeadPic());
                hospitalMap.put("hospitalName",detailClientDTO.getHospitalName());
                if (detailClientDTO.getHospitalGrade() == 3){
                    hospitalMap.put("hospitalGradeName","三甲");
                    hospitalMap.put("hospitalGradeId",detailClientDTO.getHospitalGrade());
                }
            }else {
                try {
                    doctorMap.put("doctorHeadPic",doctorInfoDTO.getDoctorHeadImg());
                }catch (Exception e){
                    logger.error("FrontFassRecommendQaListScript->run,doctorHeadPic处理", e);
                }
                doctorMap.put("doctorTitleName",doctorInfoDTO.getTitleName());
                hospitalMap.put("hospitalName",doctorInfoDTO.getHospitalName());
                if (doctorInfoDTO.getHospitalGrade() == 3){
                    hospitalMap.put("hospitalGradeName","三甲");
                    hospitalMap.put("hospitalGradeId",doctorInfoDTO.getHospitalGrade());
                }
            }
            diagDetail.put("hospitalInfo",hospitalMap);


            diagMap.put("diagnoseEndTime", DateUtil.formatDate(contentDiagDTO.getDiagnoseEndTime(),"yyyy-MM-dd HH:mm:ss"));

            diagMap.put("displayFlag",flag);
            diagMap.put("diagId",contentDiagDTO.getDiagId());
            diagDetail.put("diagInfo",diagMap);
            //疾病标签
            //diseaseTagList
            diagDetail.put("diseaseTagList",diagInfo.getDiseaseDTOS());
            logger.info("FrontFassRecommendQaListScript->buildDetailInfo,diagDetail={}", JsonUtil.toJSONString(diagDetail));
            recommendQaList.add(diagDetail);
        }catch (Exception e){
            e.printStackTrace();
            logger.error("FrontFassRecommendQaListScript->buildDetailInfo-error,处理异常 message={},searchMap={}", e.getMessage(),JsonUtil.toJSONString(searchMap),e);
        }
    }

    private List<Map<String, Object>> buildSortTagList(Integer sortItem) {
        List<Map<String,Object>> tagList =  new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        map.put("id",1);
        map.put("text","综合");
        map.put("selected",Objects.equals(sortItem,1));
        tagList.add(map);
        Map<String,Object> map1 = new HashMap<>();
        map1.put("id",2);
        map1.put("text","最新");
        map1.put("selected",Objects.equals(sortItem,2));
        tagList.add(map1);

        return tagList;

    }

}
