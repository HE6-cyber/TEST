package com.jd.newnethp.diag.front.center.service.script.pagedisplay;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.ConfigCardDetail;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveNewUserRightsParam;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

/**
 * 检验便捷复诊服务展示规则
 * @author pengdeman
 */
public class TwoInOneAbScript extends SingletonScript {


    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 优惠券接口
     */
    @Autowired
    private CouponInfoService couponInfoService;

    /**
     * 用于处理用户权益相关业务逻辑
     */
    @Autowired
    private RightsService rightsService;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private RobotOrderStatusService robotOrderStatusService;

    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Override
    public Object run(Binding binding) {

        Map variables = binding.getVariables();
        if(variables == null || variables.isEmpty()){
            return null;
        }
        ConfigCardDetail configCardDetail = (ConfigCardDetail) variables.get("configCardDetail");
        PageDisplayContext pageDisplayContext = (PageDisplayContext) variables.get("pageDisplayContext");
        AdviceAssociateDTO adviceAssociateDTO = (AdviceAssociateDTO) variables.get("adviceAssociateDTO");
        AdviceCardDTO adviceCardDTO = (AdviceCardDTO) variables.get("adviceCardDTO");
        //只有二合一场景下做试金石切量
        if(!Objects.equals(adviceAssociateDTO.getConfigLocation(), 3)){
            return null;
        }
        List<Integer> configType = new ArrayList<>();
        configType.add(4);
        if(configType.contains(adviceAssociateDTO.getConfigType())){
            // 如果是疾病词-搜索金刚
            Object pageFromObj = variables.get("pageFrom");
            List<String> PAGE_FROM_SET = Lists.newArrayList("AppSearch_Guidefloat","InternetHospital_List_InquiryRecord");
            if (Objects.nonNull(pageFromObj) && PAGE_FROM_SET.contains(pageFromObj.toString())){
                //https://ab.jd.com/#/exp-manage/exp-detail/detail-auth?expId=JDHNethpPatient_96125
                //base/old桶：人工药师
                //new桶：智能药师
                PageABTestDTO pageABTestDTOTwoInOne = new PageABTestDTO();
                pageABTestDTOTwoInOne.setPin(pageDisplayContext.getUserPin());
                pageABTestDTOTwoInOne.setPageName("floatQueryAbTest");
                //试金石判断走新老页面
                PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTOTwoInOne);
                Boolean abResult = result.getGrayscaleResultBool();
                // 如果是new桶，在把非医卡片替换为AI卡片
                if (abResult){
                    Map<String, Object> contextParam = pageDisplayContext.getContextParam();
                    logger.info("TwoInOneAbScript->run|contextParam={}",contextParam);
                    Object queryWord = contextParam.get("queryWord");
                    String aiUrl = "https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=170&page_sourceid=JDZSSSXFQ&hy_entry=ChatBot_Medlib&showTab=1&biz=enterquery&query="+queryWord;
                    Integer cardType = configCardDetail.getCardType();
                    if (AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType().equals(cardType)) {
                        configCardDetail.setCardType(11);
                        this.buildDetail(configCardDetail,"问智能药师", "方便快捷*24小时在线解答用药咨询", "专业可靠*收录海量药品说明书", "0元立即咨询",aiUrl,
                                "https://img20.360buyimg.com/img/jfs/t1/233717/9/33614/38796/67ceb8caF97238d6d/05b763ce7900d8be.png","#fff8f2");

                    }
                }
            }
            return null;
        }

        PageABTestDTO pageABTestDTOTwoInOne = new PageABTestDTO();
        pageABTestDTOTwoInOne.setPin(pageDisplayContext.getUserPin());
        pageABTestDTOTwoInOne.setPageName("twoInOneRevisedVersion");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTOTwoInOne);
        String grayscaleResultString = result.getGrayscaleResultString();
        JSONObject abSwitchJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.TWO_IN_ONE_QUERYQUESTION_AB_SWITCH, JSONObject.class, new JSONObject());
        Boolean abSwitch = abSwitchJson.getBoolean(grayscaleResultString);
        Integer queryQuestion = abSwitch ? 1 : 0;
        boolean isDoctorCard = Objects.equals(adviceCardDTO.getCardType(), 1);
        //医生和非医是否免费  price字段已经包含了是否是plus的逻辑，在bean pageDisplayConfigBusinessAggregationInit中执行了  ducc: page_display_supplement_noDoctor  中的脚本设置的该字段
        Boolean isZeroDoctor = configCardDetail.getPrice() == null || BigDecimal.ZERO.compareTo(configCardDetail.getPrice()) == 0;
        // https://joyspace.jd.com/pages/Yau406sRrg8Ok2pCiIQO 判断用户是否是新人或者普通用户
        Map<String, Object> objectMap = pageDisplayContext.getContextParam();
        // 判断是否是参与过新人活动且有有效的优惠券
        boolean newUserFlag = (Boolean) objectMap.get("isNewUser");
        // 判断是否参与过新人活动
        boolean isJoinNewUserActivity = (Boolean) objectMap.get("isJoinNewUserActivity");
        // 判断是否是非plus&非新人活动的&是参与新人活动的  执行灌券
        boolean normalFlag = false;
        UserBeneficialDTO userBeneficialDTO = (UserBeneficialDTO) objectMap.get("plusBeneficial");
        if(!UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO) && !newUserFlag && isJoinNewUserActivity){
            normalFlag=true;
        }
        //运营端配置默认旧版H5，不做试金石切量
        if(Objects.nonNull(adviceAssociateDTO.getHasOldPage()) && adviceAssociateDTO.getHasOldPage()){
            logger.info("TwoInOneAbScript,run->运营端配置默认旧版H5");
            grayscaleResultString = "base";
        }

        // Plus2期实验
        PageTouchstoneResult plus2AbResult = plus2ab(pageABTestDTOTwoInOne.getPin());
        String grayRes = plus2AbResult.getGrayscaleResultString();

        // B、D桶的灌券白名单
//        String whitePinList = "plus韦德,hyonline109,hyonline183,hyonline119";
        //经过产品沟通，按钮文案写死：
        //我们做实验的BCD写死是ok的 我后面计划让业务自己配死文案
        //以前sku+文案 扩展性不行 而且容易出问题
        //极速问诊里面每年一改  sku价格变来变去
        if(Objects.equals(grayscaleResultString, "B")){
            if(isDoctorCard){
                //B桶   问医生按钮文案调整为：普通用户：9.9元起立即咨询        ，plus用户：0元立即咨询
                // 如果是新人且优惠券没过期的
                //B：新人& 普通用户的文案都改--9.9元起立即咨询
                //2024-08-05产品要求改: B桶新人：立即咨询  普通：立即咨询PLUS：0元立即咨询
                if(newUserFlag ){
                    // 有新人券走这个逻辑
                    this.buildDetail(configCardDetail, queryQuestion, 3, 0, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元立即咨询" : "立即咨询", 1, "https://image.healthjd.com/nethpim/jfs/t1/246585/34/15722/4893/66b5e33cF1ade27aa/5ad612f77f909ea5.png");
                    // 如果是需要灌券的
                }else if(normalFlag){
                    // 是新人，但没有新人券走这个逻辑
                    //  灌券开关 全量后可以下掉这个判断
//                    if(whitePinList.contains(pageDisplayContext.getUserPin())){
                        ReceiveNewUserRightsParam receiveNewUserRightsParam = new ReceiveNewUserRightsParam();
                        receiveNewUserRightsParam.setUserPin(pageDisplayContext.getUserPin());
                        receiveNewUserRightsParam.setIp((String) variables.get("ip"));
                        ReceiveNewUserRightDTO receiveNewUserRight = rightsService.homeReceiveNewUserCoupon(receiveNewUserRightsParam,false);
                        logger.info("TwoInOneAbScript -> receiveNewUserRight={}", JSONObject.toJSONString(receiveNewUserRight));
                        // 灌完完成，查询优惠券过期时间 判断是否灌券成功
                        Long expriedTime = couponInfoService.getNewUserCouponMaxUsableTime(pageDisplayContext.getUserPin());
                        logger.info("PageDisplayIsNewUserInit->getNewUserCouponMaxUsableTime->expriedTime={}", expriedTime);
                        if(expriedTime!=0 && expriedTime>System.currentTimeMillis()){
                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "立即咨询", 1, "https://image.healthjd.com/nethpim/jfs/t1/246585/34/15722/4893/66b5e33cF1ade27aa/5ad612f77f909ea5.png");
                        }
//                        else{
//                            // 展示9.9元起气泡 ToDo 8.27关闭 默认展示下面这个
//                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "立即咨询", null, "https://image.healthjd.com/nethpim/jfs/t1/2396/32/23161/2621/66b5dd3fF1fda9f4c/ef90a4f5769ccecf.png");
//                        }
                        // todo 上面的放开时候这个关闭
                        else{
                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "立即咨询", 1, null);
                        }
//                    }
                    // 非新人非plus的 展示9.9元起气泡
                }
//                else if(!isJoinNewUserActivity && !UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO)){
//                    this.buildDetail(configCardDetail, queryQuestion, 3, 0, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元立即咨询" : "9.9元起立即咨询", 2, "https://image.healthjd.com/nethpim/jfs/t1/2396/32/23161/2621/66b5dd3fF1fda9f4c/ef90a4f5769ccecf.png");
//                }
                else{
                    // 既不是新人，又没有新人券，走这段逻辑
                    // plus用户，再走plus2.0实验，重置按钮文案和气泡文案
                    boolean plusAndAb = UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO) && (Objects.equals("B", grayRes) || Objects.equals("C", grayRes) || Objects.equals("D", grayRes));
                    if (plusAndAb) {
                        this.buildDetail(configCardDetail, queryQuestion, 3, 0, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, "立即咨询", 1, null, 111, null);
                    } else {
                        this.buildDetail(configCardDetail, queryQuestion, 3, 0, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元立即咨询" : "立即咨询", 1, null);
                    }
                }
            } else {
                this.buildDetail(configCardDetail, 1, 3, 0, 1, "问药师", "药品药效·用法用量·用药指导", null, isZeroDoctor ? "0元问药师" : "问药师", 2, null);
            }
        }
        if(Objects.equals(grayscaleResultString, "C")){
            if(isDoctorCard){
                this.buildDetail(configCardDetail, queryQuestion, 2, 1, 2, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元问医生" : "9.9元起问诊", 2,null);
            } else {
                this.buildDetail(configCardDetail, 1, 2, 0, 2, "问药师", "药品药效·用法用量·用药指导", null, isZeroDoctor ? "0元问药师" : "问药师", 1,null);
            }
        } else if (Objects.equals(grayscaleResultString, "D")) {
            //D桶 问医生按钮文案调整为 普通用户：立即咨询     plus用户：0元咨询
            // D桶 普通用户和新人：9.9元咨询
            if(isDoctorCard){
                // 如果是新人且优惠券没过期的
                if(newUserFlag ){
                    this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "9.9元咨询", 2, "https://image.healthjd.com/nethpim/jfs/t1/246585/34/15722/4893/66b5e33cF1ade27aa/5ad612f77f909ea5.png");
                    // 如果是需要灌券的
                }else if(normalFlag){
                    //  灌券开关 全量后可以下掉这个判断
//                    if(whitePinList.contains(pageDisplayContext.getUserPin())){
                        ReceiveNewUserRightsParam receiveNewUserRightsParam = new ReceiveNewUserRightsParam();
                        receiveNewUserRightsParam.setUserPin(pageDisplayContext.getUserPin());
                        receiveNewUserRightsParam.setIp((String) variables.get("ip"));
                        ReceiveNewUserRightDTO receiveNewUserRight = rightsService.homeReceiveNewUserCoupon(receiveNewUserRightsParam,false);
                        logger.info("TwoInOneAbScript -> receiveNewUserRight={}", JSONObject.toJSONString(receiveNewUserRight));
                        // 灌完完成，查询优惠券过期时间 判断是否灌券成功
                        Long expriedTime = couponInfoService.getNewUserCouponMaxUsableTime(pageDisplayContext.getUserPin());
                        logger.info("PageDisplayIsNewUserInit->getNewUserCouponMaxUsableTime->expriedTime={}", expriedTime);
                        if(expriedTime!=0 && expriedTime>System.currentTimeMillis()){
                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "9.9元咨询", 2, "https://image.healthjd.com/nethpim/jfs/t1/246585/34/15722/4893/66b5e33cF1ade27aa/5ad612f77f909ea5.png");
                        }
//                        else{
//                            // 展示9.9元起气泡 ToDo 8.27关闭 默认展示下面这个
//                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "立即咨询", 2, "https://image.healthjd.com/nethpim/jfs/t1/2396/32/23161/2621/66b5dd3fF1fda9f4c/ef90a4f5769ccecf.png");
//                        }
                        // todo 上面的放开时候这个关闭
                        else{
                            this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "9.9元咨询", 2, null);
                        }
//                    }
                    // 非新人非plus的 展示9.9元起气泡 ToDo 8.27关闭
                }
//                else if(!isJoinNewUserActivity && !UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO)){
//                    this.buildDetail(configCardDetail, queryQuestion, 3, 0, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "立即咨询", 2, "https://image.healthjd.com/nethpim/jfs/t1/2396/32/23161/2621/66b5dd3fF1fda9f4c/ef90a4f5769ccecf.png");
//                }
                else{
                    this.buildDetail(configCardDetail, queryQuestion, 3, 2, 1, "问医生", "专业医生·症状咨询·诊断治疗", null, isZeroDoctor ? "0元咨询" : "9.9元咨询", 2, null);
                }
            } else {
                this.buildDetail(configCardDetail, 1, 3, 0, 1, "问药师", "药品药效·用法用量·用药指导", null, isZeroDoctor ? "0元问药师" : "问药师", 1, null);
            }
        } else {
            // 二合一实验的Base和A桶内做plus2期实验，按plus二期调整按钮文案和气泡[是问医生卡片 && 无新人券 && 不是新人 && 有plus权益 && 落入B/C/D桶]
            boolean plusAndAb = isDoctorCard&& !newUserFlag && !isJoinNewUserActivity && UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO) && (Objects.equals("B", grayRes) || Objects.equals("C", grayRes) || Objects.equals("D", grayRes));
            if (plusAndAb) {
                // 只改按钮文案和气泡，以及增加inquiryGuideScene，其他的保持不变，其他字段不是plus2实验的范畴
                this.buildDetail(configCardDetail, configCardDetail.getQueryQuestion(), configCardDetail.getQueryQuestionNum(),
                        configCardDetail.getRecommendDoctorModel(), configCardDetail.getRecommendDoctorModelNum(), configCardDetail.getTitle(),
                        configCardDetail.getSubTitle(), configCardDetail.getSubTitle2(), "立即咨询", configCardDetail.getSort(), null, 111, null);
            }
        }
        Long drugskuId = (Long) objectMap.get("drugskuId");
        //是否购后判断 1:还是之前的购前 真人 2:还是之前的购后 智能 3:新增的：购前走智能
        Integer isBuyAfter = 1;
        try {
            if(Objects.nonNull(objectMap.get("drugskuId"))){
                RobotOrderStatusParam param = new RobotOrderStatusParam();
                param.setPin(pageDisplayContext.getUserPin());
                param.setSkuId((Long) objectMap.get("drugskuId"));
                logger.info("TwoInOneAbScript -> param={}", JSONObject.toJSONString(param));
                RobotOrderStatusDTO robotOrderStatus = robotOrderStatusService.showInPreInquiryNewPage(param);
                isBuyAfter = robotOrderStatus.getCode();
            }
            //isBuyAfter = 3;
            logger.info("TwoInOneAbScript -> isPharmacistBot={}，pin={}", JSONObject.toJSONString(isBuyAfter), pageDisplayContext.getUserPin());
        }catch (Exception e){
            logger.error("TwoInOneAbScript -> error,查购后接口错误！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERY_BUY_AFTER_ERROR,
                    String.format("处理二合一卡片时，查购后接口错误！ logId=%s, traceId=%s", MDC.get(SystemConstant.RX_LOGID), MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        //购后的情况下，看是否出智能营养师卡片
        if(isBuyAfter == 2 || isBuyAfter == 3){
            //购后人工药师
            configCardDetail.setTypeId(2);
            logger.info("TwoInOneAbScript -> adviceAssociateDTO={}, drugskuId={}", JsonUtil.toJSONString(adviceAssociateDTO), drugskuId);
            if("aiPharmacistCategory".equals(adviceAssociateDTO.getSpecialCardTag()) && drugskuId != null){
                String url = adviceAssociateDTO.getCardJumpUrl();
                if(StringUtil.isNotBlank(url)){
                    // 场景3替换链接上的page_sourceid属性值
                    if (isBuyAfter == 3) {
                        url = url.replace("JDSXY", "JDSXY2");
                    }
                    //购后智能药师
                    configCardDetail.setTypeId(1);
                    if(!isDoctorCard){
                        configCardDetail.setCardType(11);
                        if(Objects.equals(grayscaleResultString, "base") || (Objects.equals(grayscaleResultString, "A"))){
                            this.buildDetail(configCardDetail,"问智能药师", "方便快捷*24小时在线解答用药咨询", "专业可靠*收录海量药品说明书", "0元立即咨询",url,"https://img20.360buyimg.com/img/jfs/t1/233717/9/33614/38796/67ceb8caF97238d6d/05b763ce7900d8be.png","#fff8f2");
                        }else{
                            this.buildDetail(configCardDetail,"问智能药师", "药品药效·用法用量·用药指导", "专业可靠 - 收录海量药品说明书", "0元立即咨询",url,"https://img20.360buyimg.com/img/jfs/t1/233717/9/33614/38796/67ceb8caF97238d6d/05b763ce7900d8be.png","#fff8f2");
                        }
//                        if (MapUtils.isNotEmpty(configCardDetail.getExtParam())) {
//                            //configCardDetail.getExtParam().put("aiTagImg", "https://img11.360buyimg.com/img/jfs/t1/265139/17/27800/2360/67c6924dF70336a24/7bca56c317ecff00.png");
//                        } else {
//                            Map<String, Object> extParam = new HashMap<>();
//                            //extParam.put("aiTagImg", "https://img11.360buyimg.com/img/jfs/t1/265139/17/27800/2360/67c6924dF70336a24/7bca56c317ecff00.png");
//                            configCardDetail.setExtParam(extParam);
//                        }
                        // 设置实时咨询人数角标
                        RobotBaseParam param = new RobotBaseParam();
                        param.setScreenItemId(147L);
                        Long screenRecordCount = robotScreenRecordInfoService.getScreenRecordCount(param);
                        logger.info("TwoInOneAbScript -> screenRecordCount={}", screenRecordCount);
                        screenRecordCount = screenRecordCount / 8;
                        if (screenRecordCount > 50) {
                            screenRecordCount = screenRecordCount * 5 + RandomUtils.nextInt(10);
                            String labelText = "";
                            if (screenRecordCount > 10000) {
                                labelText = "1w+人在咨询";
                            } else {
                                labelText = screenRecordCount+"人在咨询";
                            }
                            if (MapUtils.isNotEmpty(configCardDetail.getExtParam())) {
                                configCardDetail.getExtParam().put("labelText", labelText);
                            } else {
                                Map<String, Object> extParam = new HashMap<>();
                                extParam.put("labelText", labelText);
                                configCardDetail.setExtParam(extParam);
                            }
                        }
                    }
                }
            }
        }else {
            //非购后
            configCardDetail.setTypeId(0);
        }
        logger.info("PageDisplayIsNewUserInit->getNewUserCouponMaxUsableTime->configCardDetail={}", JsonUtil.toJSONString(configCardDetail));
        // 实验结果
        if (MapUtils.isNotEmpty(configCardDetail.getExtParam())){
            configCardDetail.getExtParam().put("abResult", plus2AbResult);
        }
        return result;
    }

    private void buildDetail(ConfigCardDetail configCardDetail, Integer queryQuestion, Integer queryQuestionNum
            , Integer recommendDoctorModel, Integer recommendDoctorModelNum
            , String title, String subTitle, String subTitle2, String buttonText, Integer sort,String bubbleIcon){
        configCardDetail.setQueryQuestion(queryQuestion);
        configCardDetail.setQueryQuestionNum(queryQuestionNum);
        configCardDetail.setTitle(title);
        configCardDetail.setSubTitle(subTitle);
        configCardDetail.setSubTitle2(subTitle2);
        configCardDetail.setRecommendDoctorModel(recommendDoctorModel);
        configCardDetail.setRecommendDoctorModelNum(recommendDoctorModelNum);
        configCardDetail.setButtonText(buttonText);
        if(sort != null) {
            configCardDetail.setSort(sort);
        }
        configCardDetail.setBubbleIcon(bubbleIcon);
    }

    private void buildDetail(ConfigCardDetail configCardDetail, Integer queryQuestion, Integer queryQuestionNum
            , Integer recommendDoctorModel, Integer recommendDoctorModelNum
            , String title, String subTitle, String subTitle2, String buttonText, Integer sort,String bubbleIcon, Integer inquiryGuideSceneTemp, String buttonStrikethroughText){
        buildDetail(configCardDetail, queryQuestion, queryQuestionNum, recommendDoctorModel, recommendDoctorModelNum, title, subTitle, subTitle2, buttonText, sort, bubbleIcon);
        configCardDetail.setInquiryGuideSceneTemp(inquiryGuideSceneTemp);
        configCardDetail.setButtonStrikethroughText(buttonStrikethroughText);
    }

    private void buildDetail(ConfigCardDetail configCardDetail, String title, String subTitle, String subTitle2, String buttonText, String buttonJumpUrl,String backGroundImgUrl,String backGroundColor){
        configCardDetail.setTitle(title);
        configCardDetail.setSubTitle(subTitle);
        configCardDetail.setSubTitle2(subTitle2);
        configCardDetail.setButtonText(buttonText);
        try {
            configCardDetail.setBackGroundImgUrl(backGroundImgUrl);
            configCardDetail.setButtonJumpUrl(buttonJumpUrl);
            configCardDetail.setBackGroundColor(backGroundColor);
            configCardDetail.setBoolAiPharmacist(true);
        }catch (Exception e){

        }
    }

    /**
     * plus2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult plus2ab(String userPin) {
        PageABTestDTO pageABTestDTOTwoInOne = new PageABTestDTO();
        pageABTestDTOTwoInOne.setPin(userPin);
        pageABTestDTOTwoInOne.setPageName("plus2");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTOTwoInOne);
        return result;
    }
}
