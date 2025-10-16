package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.alibaba.fastjson.serializer.SerializerFeature
import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorEvaluationDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.EvaluationDTO
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam
import com.jdh.nethp.evaluate.client.dto.DoctorEvaluationClientDTO
import com.jdh.nethp.evaluate.client.dto.EvaluationPatientClientParam
import org.apache.commons.collections.MapUtils
import org.apache.commons.lang3.StringUtils
import org.assertj.core.util.Sets
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.util.regex.Matcher
import java.util.regex.Pattern
/**
 * CommentFloorServiceImpl的fass接口
 * @author chenweixu3
 * @date 2023/5/8 11:00 AM
 **/
class CommentFloorServiceFassImpl extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    /**
     * 脱敏http接口路径
     */
    String geturl = "http://sensitive.word.query.jd.local/sensitive/newest";

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;


    @Override
    Object run(Binding binding) {
            logger.info("CommentFloorServiceFassImpl-->inter binding={}", JsonUtil.toJSONString(binding));
            Long doctorId = (Long) binding.getVariable("doctorId");
            DoctorEvaluationDTO doctorEvaluationDTO = (DoctorEvaluationDTO) binding.getVariable("doctorEvaluationDTO");

            Map  queryParam = null;
            if (binding.hasVariable("queryParam")){
                queryParam = (Map) binding.getVariable("queryParam");
            }
            if (Objects.isNull(doctorId) || Objects.isNull(doctorEvaluationDTO)) {
                logger.info("CommentFloorServiceFassImpl#run -> 参数错误");
                return;
            }
            String userPin = "";
            if (queryParam.containsKey("userPin")){
                userPin = queryParam.get("userPin");
            }

            List<EvaluationDTO> evaluationDTOList = doctorEvaluationDTO.getEvaluationDTOList();
            try {
                buildBottomButton(doctorEvaluationDTO,doctorId,userPin,queryParam);
            }catch (Exception e){
                logger.error("CommentFloorServiceFassImpl#run -> error！",e);
            }

            if (CollectionUtil.isEmpty(evaluationDTOList)) {
                logger.info("CommentFloorServiceFassImpl#run -> evaluationDTOList is null！");
                return;
            }

            Integer professionType = 1;
            DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
            if (Objects.nonNull(doctorBaseDTO) && CollectionUtil.isNotEmpty(doctorBaseDTO.getProfessionInfoList()) && Objects.nonNull(doctorBaseDTO.getProfessionInfoList().get(0))) {
                professionType = doctorBaseDTO.getProfessionInfoList().get(0).getProfessionType();
            }

            Map<Long, Map<String, Object>> diagInfoListMap = fillExtendedInformationMap(professionType, evaluationDTOList);

//            //对患者主诉脱敏
//            sensitiveDiseaseDesc(evaluationDTOList);
            try{
                //对评价内容脱敏
                sensitiveContent(evaluationDTOList,diagInfoListMap);
            }catch (Exception e){
                logger.error("CommentFloorServiceFassImpl#sensitiveContent -> error！",e);
            }
            //计算分页
            countPage(doctorEvaluationDTO,queryParam);
        // 处理安全工单，单号不返回，去掉
        doctorEvaluationDTO.setOrderId(null);
    }


    private void buildBottomButton(DoctorEvaluationDTO doctorEvaluationDTO, Long doctorId, String pin,Map queryParam) {
        if (StringUtil.isEmpty(pin)){
            logger.info("CommentFloorServiceFassImpl#buildBottomButton->user is not login,return");
            return;
        }
        Map<String, Object> extendData = doctorEvaluationDTO.getExtendData();
        //如果是线下评价列表 下发线下评价按钮 活动等
        if (queryParam.containsKey("channelId") && Objects.equals(queryParam.get("channelId"),2)){
            //如有线上待评价问诊单，且用户未线下评价过该医生，则显示评价医生弹窗
            EvaluationPatientClientParam param = new EvaluationPatientClientParam();
            param.setDoctorId(doctorId);
            param.setUserPin(pin);
            param.setTenantId(TenantTypeEnum.JD_JD.getCode());
            DoctorEvaluationClientDTO doctorEvaluationClientDTO = doctorEvaluationRemoteService.queryEvaluationByPatientInfo(param);
            if (Objects.nonNull(doctorEvaluationClientDTO) ){
                logger.info("CommentFloorServiceFassImpl#buildBottomButton->已经线下评价过患者");
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(doctorId);
                NhpClientInfo nhpClientInfo = new NhpClientInfo();
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
                String professionTypeName = doctorBaseInfoClientDTO.getProfessionTypeName();
                extendData.put("bottomButtonText","向"+doctorBaseInfoClientDTO.getDocName()+professionTypeName+"咨询");
                //是否已经写过线下评价
                extendData.put("isOffLineEvaluation",true);
                return ;
            }
            extendData.put("isOffLineEvaluation",false);
            extendData.put("bottomButtonText","给医生写就诊评价");
            DoctorSortScoreQueryClientParam scoreParam = new DoctorSortScoreQueryClientParam();
            scoreParam.setDoctorIdSet(Sets.newLinkedHashSet(doctorId));
            scoreParam.setScoreType(21);
            scoreParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            // 根据医生ID列表查询医生评分信息
            List<DoctorScoreInfoClientDTO> doctorScoreInfos = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(scoreParam);
            if (CollectionUtil.isNotEmpty(doctorScoreInfos)) {
                DoctorScoreInfoClientDTO doctorScoreInfoClientDTO = doctorScoreInfos.get(0);
                //针对3-7级医生，诊后评价入口显示活动气泡
                if (doctorScoreInfoClientDTO.getScore() >= 4 && doctorScoreInfoClientDTO.getScore() <= 7){
                    extendData.put("activityIcon","https://img14.360buyimg.com/imagetools/jfs/t1/179775/3/53597/10647/674eb9b3Fb02b6d74/e14774a45ad92d09.png");
                    extendData.put("activityName","送京豆");
                    extendData.put("isShowActivity",false);
                }
            }
            return;
        }
        QueryDoctorPatientDiagParam queryDoctorPatientDiagParam = new QueryDoctorPatientDiagParam();
        queryDoctorPatientDiagParam.setDoctorId(doctorId);
        queryDoctorPatientDiagParam.setUserPin(pin);
        queryDoctorPatientDiagParam.setType(1);
        //查询医患是否有待评价的问诊单
        List<QueryDiagListDTO> list = diagInfoQueryExportRpc.queryDiagInfoList(queryDoctorPatientDiagParam);
        if (CollectionUtil.isNotEmpty(list)){
            extendData.put("isOnLineEvaluation",false);
            extendData.put("bottomButtonText","给医生写线上评价");
        }else {
            extendData.put("isOnLineEvaluation",true);
        }
    }

    /**
     * 移除文本中的链接 比如患者主诉  评论等
     * @param text
     * @return
     */
    private  String replaceLinks(String text) {
        String regex = "(https?|ftp|file)://[-A-Za-z0-9+&@#/%?=~_|!:,.;]+[-A-Za-z0-9+&@#/%=~_|]";
        Pattern pattern = Pattern.compile(regex);
        return pattern.matcher(text).replaceAll("");
    }

    /**
     * 计算分页
     * "{"pageNo":2,"pageSize":10}
     */
    private  void countPage(DoctorEvaluationDTO doctorEvaluationDTO,Map queryParam){
        logger.info("CommentFloorServiceFassImpl#countPage，queryParam={}",JsonUtil.toJSONString(queryParam));
        if (queryParam != null && !queryParam.isEmpty()){
            //评价总数
            def count = doctorEvaluationDTO.getCount()
            if (count == null ){
               return;
            }
            //默认好评数
            def defaultPositive = doctorEvaluationDTO.getDefaultPositiveCount();
            Long totalCount = count;
            if (defaultPositive != null){
                // 患者手动好评数
                 totalCount = count - defaultPositive;
            }
            // 当前页
            Integer pageNo = queryParam.get("pageNo");
            if (pageNo == null){
                pageNo = 1;
            }
            //没页显示都少条
            Integer pageSize = queryParam.get("pageSize");
            if (pageSize == null){
                pageSize = 10;
            }
            Integer pageCount = totalCount % pageSize == 0 ? totalCount / pageSize : totalCount / pageSize + 1;
            Boolean hasNextPage = pageNo  < pageCount;
            doctorEvaluationDTO.setHasNextPage(hasNextPage);
            logger.info("CommentFloorServiceFassImpl#countPage，pageCount={},pageNo={},hasNextPage={}",pageCount,pageNo,hasNextPage);
        }
    }

    /**
     * 脱敏处理
     * @param evaluationDTOList
     */
    private void sensitiveDiseaseDesc(List<EvaluationDTO> evaluationDTOList){
        String source = "nethp-mancenter";
        List<Map> iterms = Lists.newArrayList();
        for (EvaluationDTO  evaluationDTO: evaluationDTOList) {
            String diseaseDescription = evaluationDTO.getDiseaseDescription();
            if (StringUtil.isEmpty(diseaseDescription)){
                continue;
            }
            diseaseDescription = replaceLinks(diseaseDescription);
            Map map =  new HashMap<>();
            map.put("diag_id",evaluationDTO.getEvaluationId().toString());
            map.put("message_id",evaluationDTO.getDiagOrderId().toString()+"_messageId");
            map.put("content",diseaseDescription);
            map.put("key",evaluationDTO.getDiagOrderId()+"_key");
            iterms.add(map);
        }
        if (CollectionUtil.isEmpty(iterms)){
            logger.info("CommentFloorServiceFassImpl#sensitiveDiseaseDesc -> iterms is null return");
            return;
        }
        Map<String, Object> param = Maps.newLinkedHashMap();
        param.put("source", source);
        param.put("data", iterms);
        logger.info("CommentFloorServiceFassImpl#sensitiveDiseaseDesc -> 脱敏前,param={}",JsonUtil.toJSONString(param));
        //脱敏
        String result = SimpleHttpClient.simplePost(geturl, null, JSON.toJSONString(param, SerializerFeature.DisableCircularReferenceDetect));
        logger.info("CommentFloorServiceFassImpl#sensitiveDiseaseDesc -> 脱敏后,result={}",JsonUtil.toJSONString(result));
        Map resultMap = JSON.parseObject(result, Map.class);
        if(Objects.equals(resultMap.get("code"), "1")){
            var data = resultMap.get("data");
            List<Map<String, String>> dataList = JSON.parseObject(data.toString(), new TypeReference<List<Map<String, String>>>(){});

            //替换为脱敏后的数据
            for (int i = 0; i < dataList.size(); i++) {
                Map<String, String> jsonObject = dataList.get(i);
                String diagOrderId = jsonObject.get("diag_id").toString();
                String content = jsonObject.get("content").toString();
                evaluationDTOList.stream().filter (e -> Objects.equals(e.getEvaluationId().toString(),diagOrderId)).
                        findFirst().orElse(null) .setDiseaseDescription(content);
            }
            logger.info("CommentFloorServiceFassImpl#sensitiveDiseaseDesc -> 脱敏后,evaluationDTOList={}",JsonUtil.toJSONString(evaluationDTOList));
        }
    }
    private void sensitiveContent(List<EvaluationDTO> evaluationDTOList,Map<Long, Map<String, Object>> diagInfoListMap){
        // 手机号正则
        String telephoneRegex = "[1]\\d{10}";
        // 微信正则
        String wechatRegex = "[a-zA-Z]{1}[-_a-zA-Z0-9]{5,19}";
        String replacement = "***";
        for (EvaluationDTO  evaluationDTO: evaluationDTOList) {
            String content = evaluationDTO.getContent();
            content = replaceLinks(content);
            // 使用String的replaceAll方法来查找和替换，同时使用正则表达式的分组功能  保留最后一位
            // 替换手机号
            content = replaceSensitiveInfo(content, telephoneRegex);
            // 替换微信号
            content = replaceSensitiveInfo(content, wechatRegex);
            if (MapUtils.isNotEmpty(diagInfoListMap)) {
                Map<String, Object> diagInfo = diagInfoListMap.get(evaluationDTO.getDiagOrderId());
                if (MapUtils.isEmpty(diagInfo)) {
                    continue;
                }
                // 替换医生姓名
                String doctorName = StringUtils.isNotBlank(diagInfo.get("receptionDoctorName")) ? diagInfo.get("receptionDoctorName") : diagInfo.get("doctorName");
                content = content.replace(doctorName, replacement + doctorName.substring(doctorName.length() - 1));
                // 替换患者姓名
                String patientName = diagInfo.get("patientName");
                content = content.replace(patientName, replacement + patientName.substring(patientName.length() - 1));
            }
            evaluationDTO.setContent(content);
            // 去掉用户pin
            evaluationDTO.setUserPin(null);
            // 去掉主诉
            evaluationDTO.setDiseaseDescription(null);
            // 不知道是什么号，也去掉
            evaluationDTO.setBusinessId(null);
            // 去掉问诊单号
            evaluationDTO.setDiagOrderId(null);
        }
    }

    private static String replaceSensitiveInfo(String text, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String matchedString = matcher.group();
            matcher.appendReplacement(sb, "***"+matchedString.substring(matchedString.length() - 1));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private Map<Long, Map<String, Object>> fillExtendedInformationMap(Integer professionType, List<EvaluationDTO> evaluationDTOList) {
        Map<Long, Map<String, Object>> diagInfoListMap = getDiagInfoListMapByOrderIdList(evaluationDTOList);
        if (MapUtils.isEmpty(diagInfoListMap)) {
            return;
        }
        for (EvaluationDTO item : evaluationDTOList) {
            Map<String, Object> diagInfo = diagInfoListMap.get(item.getDiagOrderId());
            if (MapUtils.isEmpty(diagInfo)) {
                continue;
            }
            String diseaseDesc = diagInfo.get("diseaseDesc");
            //logger.info("CommentFloorServiceFassImpl#fillExtendedInformationMap,orderId={},diseaseDesc={}",item.getDiagOrderId(),diseaseDesc);
            if (StringUtils.isNotEmpty(diseaseDesc) && StringUtil.isEmpty(item.getDiseaseDescription())){
                item.setDiseaseDescription(diseaseDesc);
            }
            Integer diagType = (Integer) diagInfo.get("diagType");
            if (Objects.isNull(diagType)) {
                continue;
            }
            String innerBusinessDataStr = diagInfo.get("innerBusinessData");
            if (StringUtil.isEmpty(innerBusinessDataStr)) {
                continue;
            }
            JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessDataStr);
            if (Objects.isNull(innerBusinessDataJson)) {
                continue;
            }
            Integer businessScene = innerBusinessDataJson.getInteger("businessScene");
            if (Objects.isNull(businessScene)) {
                continue;
            }
            // 私人医生
            if (Objects.equals(diagType, DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId())) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生" : "会员服务");
            }
            // 权益私人医生
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生" : "会员服务");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-图文问诊" : "会员服务-图文咨询");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-电话问诊" : "会员服务-电话咨询");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-视频问诊" : "会员服务-视频咨询");
            }
            if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
                item.setServiceTypeName(Objects.equals(1, professionType) ? "私人医生-视频问诊" : "会员服务-视频咨询");
            }
        }
        return diagInfoListMap;
    }

    private Map<Long, Map<String, Object>> getDiagInfoListMapByOrderIdList(List<EvaluationDTO> evaluationDTOList) {
        if (CollectionUtil.isEmpty(evaluationDTOList)) {
            return null;
        }
        List<Long> orderIdList = new ArrayList<>();
        for (EvaluationDTO item : evaluationDTOList) {
            if (item.getDiagOrderId() != null){
                orderIdList.add(item.getDiagOrderId());
            }
        }
        if (CollectionUtil.isEmpty(orderIdList)) {
            return null;
        }
        List<Map<String, Object>> diagInfoList = null;
        try {
            diagInfoList = diagDetailInfoRpc.queryDiagInfoListByOrderIds(orderIdList);
        } catch (Exception e) {
            logger.error("CommentFloorServiceFassImpl#getDiagInfoListMapByOrderIdList -> has error");
        }
        if (CollectionUtil.isEmpty(diagInfoList)) {
            return null;
        }
        Map<Long, Map<String, Object>> result = new HashMap<>();
        for (Map<String, Object> item : diagInfoList) {
            result.put((Long) item.get("orderId"), item);
        }
        return result;
    }

}