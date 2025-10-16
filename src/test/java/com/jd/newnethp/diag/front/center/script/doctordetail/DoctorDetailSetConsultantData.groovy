package com.jd.newnethp.diag.front.center.script.doctordetail

import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.ButtonDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.ConsultantSpecificDataDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.ContentDataDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorAuthenticationDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO

import javax.annotation.Resource
import java.util.stream.Collectors
/**
 * 咨询师特有数据处理
 * author liliting1
 * DoctorDetailSetConsultantData
 * @date 2024/4/10 11:27
 */
class DoctorDetailSetConsultantData extends SingletonScript {

    public static final Integer CONSULTANT_FIRST_LEVEL_TAG = 10629;

    @Resource
    private ImQueryExportRpc imQueryExportRpc;

    private   Set serviceSets = new HashSet<>();
    {
        serviceSets.add("1-0");
        //1-0-sessionRound 限次图文
       // serviceSets.add("1-0-sessionRound");
        //1-8/1-30 私人医生
        serviceSets.add("1-8");
        serviceSets.add("1-30");
        //专家团队
        serviceSets.add("1-13");
        //1-0-examineMinutely 便捷复诊
        //serviceSets.add("1-0-examineMinutely","去复诊");
        //电话
        serviceSets.add("3-0");
        //视频
        serviceSets.add("2-0");
    }

    private  final String  PHONE_SERVICE = "3-0";
    private  final String  VIDEO_SERVICE = "2-0";

    @Override
    Object run(Binding binding) {
        logger.info("DoctorDetailSetConsultantData script run->");
        if (Objects.isNull(binding.getVariable("doctorDetailConfigDTO"))) {
            logger.info("DoctorDetailSetConsultantData script doctorDetailConfigDTO is null");
            return null;
        }
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
        if (binding.hasVariable("doctorInfoDetailClientDTO")) {
            doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("doctorInfoDetailClientDTO");
        }
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailConfigDTO");
        logger.info("DoctorDetailSetConsultantData script doctorId={},response={}", doctorDetailResponse.getDoctorId(), JsonUtil.toJSONString(doctorDetailResponse));
        ConsultantSpecificDataDTO consultantSpecificDataDTO = doctorDetailResponse.getConsultantSpecificDTO();
        if (Objects.isNull(consultantSpecificDataDTO)) {
            return null;
        }
        QueryDoctorDetailParam param = null;
        if (binding.hasVariable("queryDoctorDetailParam")) {
            param = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");
        }
        //如果医院id是，15810936808，隐藏医院名称
        hideHospitalName(doctorDetailResponse);
        //替换咨询师的资格证书的icon--替换资格认证的icon
        List<DoctorAuthenticationDTO> doctorAuthenticationList = doctorDetailResponse.getDoctorAuthenticationList();
        replaceAuthenticationIcon(doctorAuthenticationList);
        //构建咨询师的标签
        buildTag(doctorInfoDetailClientDTO,consultantSpecificDataDTO,doctorDetailResponse);
         //构建底部浮层按钮
        buildButtonAndPrice(doctorDetailResponse,param.getPin(),consultantSpecificDataDTO,doctorInfoDetailClientDTO);

    }


    private void buildTag(DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, ConsultantSpecificDataDTO consultantSpecificDTO, DoctorDetailConfigDTO doctorDetailResponse){
        //处理医生标签
        Map<Integer, List<DoctorTagClientDTO>> tagType = doctorInfoDetailClientDTO.getDoctorTagDTOMap();
        if (tagType != null && !tagType.isEmpty() && tagType.containsKey(CONSULTANT_FIRST_LEVEL_TAG)){
            List<DoctorTagDTO> doctorTagDTOS = new ArrayList<>();
            List<DoctorTagClientDTO> doctorTagClientDTOS = tagType.get(CONSULTANT_FIRST_LEVEL_TAG);
            logger.info("DoctorDetailSetConsultantData->buildTag=doctorTagClientDTOS={}",JsonUtil.toJSONString(doctorTagClientDTOS));
            if (doctorTagClientDTOS.size() == 1){
                DoctorTagClientDTO doctorTagClientDTO = doctorTagClientDTOS.get(0);
                //只有一个二级标签
                //{"dictionaryDesc":"资深咨询师","dictionaryId":10630,"dictionaryType":10629}
                doctorTagDTOS.add(new DoctorTagDTO(doctorTagClientDTO.getDictionaryId().toString(),8,doctorTagClientDTO.getDictionaryDesc(),0,true));
            }else if (doctorTagClientDTOS.size() > 1){
                //一级标签下有多个二级标签
                //按照资深咨询师（标签ID：10630）>中级咨询师（标签ID：10631）>初级咨询师（标签ID：10632）优先级进行取值
                //降序排序
                List<DoctorTagClientDTO> newTagList = doctorTagClientDTOS.stream().sorted(Comparator.comparing(DoctorTagClientDTO::getDictionaryId).reversed()).collect(Collectors.toList());
                //取第一个元素
                DoctorTagClientDTO doctorTagClientDTO = newTagList.get(0);
                doctorTagDTOS.add(new DoctorTagDTO(doctorTagClientDTO.getDictionaryId().toString(),8,doctorTagClientDTO.getDictionaryDesc(),0,true));
            }
            List<String> tagIdList = doctorTagDTOS.stream().map(e -> e.getTagField()).collect(Collectors.toList());
            consultantSpecificDTO.setDoctorTagDTOS(doctorTagDTOS);
            DoctorLabelDTO doctorLabel = doctorDetailResponse.getDoctorLabel();
            //处理两个位置标签重复问题
            if (doctorLabel != null && doctorLabel.getDoctorLabel() != null){
                List<Map<String,Object>> doctorLabelList = doctorLabel.getDoctorLabel();
                Iterator<Map<String,Object>> it = doctorLabelList.iterator();
                while (it.hasNext()) {
                    Map<String,Object> map = it.next();
                    Object tagIdObj = map.get("tagId");
                    if (tagIdList.contains(tagIdObj.toString())){
                        //如果标签重复，在通用标签展示位置移除这个标签
                        it.remove();
                    }
                }
                logger.info("DoctorDetailSetConsultantData->buildTag=doctorDetailResponse={}",JsonUtil.toJSONString(doctorDetailResponse));
            }
        }
    }


    private void hideHospitalName(DoctorDetailConfigDTO doctorInfoDetailClientDTO) {
        Long hospitalId = doctorInfoDetailClientDTO.getHospitalId();
        //医院为京东健康心理咨询团队时，隐藏医院名称
        if (Objects.equals(15810936808l,hospitalId)){
            doctorInfoDetailClientDTO.setHospitalName(null);
        }
    }


    /**
     * 替换资格认证的icon
     * @param doctorAuthenticationList
     */
    private void replaceAuthenticationIcon(List<DoctorAuthenticationDTO> doctorAuthenticationList) {
        for (DoctorAuthenticationDTO doctorAuthenticationDTO : doctorAuthenticationList) {
            //资格证书
            if (Objects.equals(doctorAuthenticationDTO.getType(),"1")){
                doctorAuthenticationDTO.setIcon("https://img10.360buyimg.com/imagetools/jfs/t1/242110/23/7151/3087/6612ad92F36af5b1f/82fae66187c299be.png");
            }
            //执业证书
            if (Objects.equals(doctorAuthenticationDTO.getType(),"2")){
                doctorAuthenticationDTO.setIcon("https://img14.360buyimg.com/imagetools/jfs/t1/92424/40/41176/3152/6612ad8fF4c63e2fb/b09216571dd966f7.png");
            }
            //人脸识别
            if (Objects.equals(doctorAuthenticationDTO.getType(),"3")){
                doctorAuthenticationDTO.setIcon("https://img10.360buyimg.com/imagetools/jfs/t1/91508/12/46412/3425/6612ad92F61d72748/8c8c22f2ab3e8778.png");
            }
        }
    }


    private void buildButtonAndPrice(DoctorDetailConfigDTO doctorDetailConfigDTO,String pin,ConsultantSpecificDataDTO consultantSpecificDTO,DoctorInfoDetailClientDTO detailClientDTO) {
        List<Services> serviceList = doctorDetailConfigDTO.getServiceList();
        logger.info("DoctorDetailSetConsultantData->buildButtonAndPrice,serviceList={}", JsonUtil.toJSONString(serviceList));
        ButtonDTO buttonDTO = new ButtonDTO();
        buttonDTO.setShowButton(false);
        buttonDTO.setTipText("咨询师暂无服务可供选择");
        buttonDTO.setButtonText("咨询师暂无服务可供选择");
        if (CollectionUtil.isEmpty(serviceList)){
            consultantSpecificDTO.setButtonDTO(buttonDTO);
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        //最低价
        Long lowestSku = doctorDetailConfigDTO.getLowestSku()
        //去掉预咨询服务
        serviceList = serviceList.stream().filter (e -> !SubmitOrderBusinessSceneEnum.JING_PRE_DIAG.getCode().equals(e.getSceneCode())).collect(Collectors.toList());
        Services first = serviceList.stream().filter(e -> Objects.equals(e.getSkuId(), lowestSku)).findFirst().orElse(null);
        BigDecimal lowestJdPrice = null;
        Set<String> businessTypeAndServiceTypeSet = serviceList.stream().map(e ->
                e.getServiceTypeId() + "-" + e.getBusinessTypeId() + "-" + e.getSceneCode()).collect(Collectors.toList());
        //限次图文（限次图文与图文都开通，取限次图文的价格，图文的价格不参与排序）
        if (businessTypeAndServiceTypeSet.contains("1-0-basic") && businessTypeAndServiceTypeSet.contains("1-0-sessionRound")){
            serviceList = serviceList.stream().filter (e -> !"1-0-basic".equals(e.getServiceTypeId() + "-" + e.getBusinessTypeId() + "-" + e.getSceneCode()) ).collect(Collectors.toList());
        }
        serviceList = serviceList.stream().filter(e -> serviceSets.contains(e.getServiceTypeId() + "-" + e.getBusinessTypeId())).collect(Collectors.toList());
        Set<Long> skuList = serviceList.stream().map(e -> e.getSkuId()).collect(Collectors.toSet());
        logger.info("DoctorDetailSetConsultantData->buildButtonAndPrice,doctorId={},skuList={}",doctorDetailConfigDTO.getDoctorId(), JsonUtil.toJSONString(skuList));

        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = detailClientDTO.getDoctorServiceInfoClientDTO();
        logger.info("DoctorDetailSetConsultantData->buildButtonAndPrice,doctorId={},doctorServiceInfoClientDTO={}",doctorDetailConfigDTO.getDoctorId(), JsonUtil.toJSONString(doctorServiceInfoClientDTO));

//        lowestJdPrice = doctorServiceInfoClientDTO.stream()
//                .filter (e -> skuList.contains(e.getSkuId()))
//                .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice)).
//                map(DoctorServiceInfoClientDTO::getJdPrice)
//                .orElse(BigDecimal.ZERO);
        lowestJdPrice = serviceList.stream()
                .filter { e -> skuList.contains(e.skuId) }
                .map { it.jdPrice?.isNumber() ? new BigDecimal(it.jdPrice) : null }
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null)
        logger.info("DoctorDetailSetConsultantData->buildButtonAndPrice,doctorId={},serviceList={},lowestJdPrice={}",doctorDetailConfigDTO.getDoctorId(), JsonUtil.toJSONString(serviceList),lowestJdPrice);

        if (lowestJdPrice != null){
            ContentDataDTO dataDTO = null;
            String price = "";
            //整数 不展示小数
            if (lowestJdPrice.stripTrailingZeros().scale()<=0){
                price = lowestJdPrice.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
            }else {
                //浮点数保留数
                price = lowestJdPrice.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
            }
            if (CollectionUtil.isNotEmpty(serviceList) && serviceList.size() == 1){
                dataDTO = new ContentDataDTO("¥",price,"/次");
            }else if (serviceList.size() > 1){
                dataDTO = new ContentDataDTO("¥",price,"/次起");
            }
            consultantSpecificDTO.setLowestJdPrice(dataDTO);
        }else{
            consultantSpecificDTO.setLowestJdPrice(null);
        }
        serviceList = doctorDetailConfigDTO.getServiceList();
        //预咨询处理
        ButtonDTO prePsyCounsel = null;
        for (Services service : serviceList) {
            if (SubmitOrderBusinessSceneEnum.JING_PRE_DIAG.getCode().equals(service.getSceneCode())){
                PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelation(pin, doctorDetailConfigDTO.getDoctorPin());
                //没有医患会话或者 患者没登录都展示预咨询
                if (Objects.isNull(patientDoctorRelationPinDTO) || StringUtil.isEmpty(pin)){
                    prePsyCounsel= new ButtonDTO();
                    prePsyCounsel.setShowButton(true);
                    String jdPrice = service.getJdPrice()
                    //整数 不展示小数
                    String priceStr = "";
                    BigDecimal bigDecimal = new BigDecimal(jdPrice);
                    if (bigDecimal.stripTrailingZeros().scale() <= 0){
                        priceStr = bigDecimal.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
                    }else {
                        //浮点数保留数
                        priceStr = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
                    }
                    prePsyCounsel.setButtonText("新用户享" + priceStr + "元预咨询");
                }
            }else {
                String serviceAndBusinessType = service.getServiceTypeId() + "-" + service.getBusinessTypeId();
                if (Objects.equals(PHONE_SERVICE, serviceAndBusinessType)) {
                    stringBuilder.append("电话咨询");
                }
                if (Objects.equals(VIDEO_SERVICE, serviceAndBusinessType)) {
                    stringBuilder.append("视频咨询");
                }
                buttonDTO = new ButtonDTO();
                buttonDTO.setShowButton(true);
                buttonDTO.setButtonText("立即咨询");
            }
        }
        if (prePsyCounsel != null ){
            consultantSpecificDTO.setButtonDTO(prePsyCounsel);
        }else{
            consultantSpecificDTO.setButtonDTO(buttonDTO);
        }
        consultantSpecificDTO.setConsultServiceTypeText(stringBuilder.toString());
        if (stringBuilder.indexOf("电话") > -1 && stringBuilder.indexOf("视频") > -1){
            consultantSpecificDTO.setConsultServiceTypeText("电话/视频咨询");
        }
        logger.info("DoctorDetailSetConsultantData->buildButtonAndPrice=,consultantSpecificDTO={}",JsonUtil.toJSONString(consultantSpecificDTO));

    }


}
