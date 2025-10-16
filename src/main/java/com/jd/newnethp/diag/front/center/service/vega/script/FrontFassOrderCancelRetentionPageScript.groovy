package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 订单取消挽留页面
 * @author zhangyafeng1
 * @date 2023-11-09 10:55
 */
class FrontFassOrderCancelRetentionPageScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassOrderCancelRetentionPageScript.class);

    @Autowired
    private DiagDetailExportRpc detailExportRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    Object run(Binding binding) {
        String userPin = binding.getVariable("pin") as String;
        Long orderId = binding.getVariable("orderId") as Long;
        logger.info("FrontFassOrderCancelRetentionPageScript->run|userPin:{}, orderId:{}", userPin, orderId);
        // 查询问诊单详情
        DiagDetailDTO dto = detailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        if (Objects.isNull(dto) || Objects.isNull(dto.getDiagInfoDTO())) {
            logger.error("FrontFassOrderCancelRetentionPageScript->run|获取不到问诊单,userPin:{}, orderId:{}", userPin, orderId);
            return null;
        }

        // 判定问诊单状态
        Integer diagnoseStatus = dto.getDiagInfoDTO().getDiagnoseStatus();
        Integer cancelStatus = dto.getDiagInfoDTO().getCancelStatus();
        String tenantId = dto.getDiagInfoDTO().getTenantType();
        Long doctorId = Objects.nonNull(dto.getDiagInfoDTO().getReceptionDoctorId()) ? dto.getDiagInfoDTO().getReceptionDoctorId() : dto.getDiagInfoDTO().getDoctorId();

        logger.info("FrontFassOrderCancelRetentionPageScript->run|userPin:{}, orderId:{}, diagnoseStatus:{}, cancelStatus:{}", userPin, orderId, diagnoseStatus, cancelStatus);
        boolean checked = checkDiagStatus(diagnoseStatus, cancelStatus);
        if (!checked) {
            logger.info("FrontFassOrderCancelRetentionPageScript->run|当前问诊单状态不需要挽留,userPin:{}, orderId:{}", userPin, orderId);
            return null;
        }

        // 查询医生信息，获取身份
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        doctorDetailClientParam.setTenantId(tenantId);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            if (Objects.isNull(dto) || Objects.isNull(dto.getDiagInfoDTO())) {
                logger.error("FrontFassOrderCancelRetentionPageScript->run|获取不到医生信息,userPin:{}, orderId:{}, doctorId:{}, tenantId:{}", userPin, orderId, doctorId, tenantId);
                return null;
            }
        }
        ProfessionInfoClientDTO professionInfoClientDTO = doctorInfoDetailClientDTO.getProfessionInfoList().get(0);

        // 出参
        Map result = new HashMap();

        // 构造title
        List<List<Map>> titleList = buildTitleList(diagnoseStatus, cancelStatus, doctorInfoDetailClientDTO,dto);
        // 取消规则
        Map cancelRuleMap = new HashMap();
        // 构造取消规则-标题
        buildCancelRuleTitleMap(cancelRuleMap, diagnoseStatus, cancelStatus, professionInfoClientDTO, dto);
        // 构造取消规则-规则细则
        List<String> cancelRuleList = buildCancelRuleList(professionInfoClientDTO,dto);
        cancelRuleMap.put("cancelRuleList", cancelRuleList)
        // 构造按钮
        Integer diagType = dto.getDiagInfoDTO().getDiagType();
        List<Map> buttonList = null;
        if (Objects.equals(40019, diagType)) {
            buttonList = buildAddNumButtonList(diagnoseStatus, cancelStatus);
        } else {
            buttonList = buildButtonList(diagnoseStatus, cancelStatus);
        }
        logger.info("FrontFassOrderCancelRetentionPageScript-buttonList",JsonUtil.toJSONString(buttonList));

        result.put("diagId", dto.getDiagInfoDTO().getPlatformDiagId());
        result.put("titleList", titleList);
        result.put("cancelRule", cancelRuleMap);
        result.put("buttonList", buttonList);
        result.put("orderId", dto.getDiagInfoDTO().getOrderId());
        String innerBusinessData = dto.getDiagInfoDTO().getInnerBusinessData();
        if (StringUtil.isNotBlank(innerBusinessData)) {
            JSONObject innerJson = JsonUtil.parseObject(innerBusinessData);
            result.put("businessScene", innerJson.getInteger("businessScene"));
        }
        logger.info("FrontFassOrderCancelRetentionPageScript->run|当前问诊单状态不需要挽留,userPin:{}, orderId:{}, result:{}", userPin, orderId, JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 构造标题
     * @param diagnoseStatus
     * @param cancelStatus
     * @param doctorInfoDetailClientDTO
     * @return
     */
    private List<List<Map>> buildTitleList(Integer diagnoseStatus, Integer cancelStatus, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, DiagDetailDTO dto) {
        List<List<Map>> titleList = new ArrayList<>();
        ProfessionInfoClientDTO professionInfoClientDTO = doctorInfoDetailClientDTO.getProfessionInfoList().get(0);
        Integer diagType = dto.getDiagInfoDTO().getDiagType();
        if (Objects.equals(40019, diagType)) {
            if (DiagCheckUtil.checkStandardDiagStatusIsWaitReply(diagnoseStatus, cancelStatus)) {
                // 待接诊
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                String titleOne = new StringBuilder().append("已为您催促").append(professionInfoClientDTO.getProfessionName()).append("，").toString();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", titleOne);
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwo1Map = new HashMap();
                // 20231215 业务张峻峰找来去掉接诊时长，第二行改为建议您再耐心等等~
                titleTwo1Map.put("copywriting", "建议您再耐心等等~");
                titleTwo1Map.put("color", "black");
                titleTwoList.add(titleTwo1Map);

                titleList.add(titleTwoList);
            } else if (DiagCheckUtil.checkStandardDiagStatusInDiag(diagnoseStatus, cancelStatus)) {
                // 已接诊
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", "加号申请已被通过，");
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "待去医院就诊哦");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            } else if (DiagCheckUtil.checkStandardDiagStatusFinish(diagnoseStatus, cancelStatus)) {
                // 已取消 状态
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", "您的订单已完成");
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "如有疑问请联系客服");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            } else if (DiagCheckUtil.checkStandardDiagStatusCancel(cancelStatus)) {
                // 已取消 状态
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", "您的订单已取消");
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "如有疑问请联系客服");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            }
        } else {
            if (DiagCheckUtil.checkDiagStatusIsWaitReply(diagnoseStatus, cancelStatus)) {
                // 待接诊 状态
                // 接单/接诊文案
//            String receptionCopywriting = getReceptionCopywriting(professionInfoClientDTO);
                // 处理接诊时长文案
//            StringBuilder retainCopywrite = new StringBuilder();
                /*
                    - 0~15min，向上取整，展示为“15分钟内”
                    - 15~30min，向上取整，展示为“30分钟内”
                    - 30~60min，向上取整，展示为“1小时内”
                    - 60~120min，向上取整，展示为“2小时内”
                    - 2小时以上，都向上取整，展示为“x小时内”
                 */
//            if (doctorInfoDetailClientDTO.getAverageResponseTime() <= 900) {
//                retainCopywrite.append("15分钟内");
//            } else if (doctorInfoDetailClientDTO.getAverageResponseTime() <= 1800) {
//                retainCopywrite.append("30分钟内");
//            } else {
//                retainCopywrite.append(Double.valueOf(Math.ceil(doctorInfoDetailClientDTO.getAverageResponseTime()/3600)).intValue()).append("小时内");
//            }
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                String titleOne = new StringBuilder().append("已为您催促").append(professionInfoClientDTO.getProfessionName()).append("，").toString();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", titleOne);
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwo1Map = new HashMap();
                // 20231215 业务张峻峰找来去掉接诊时长，第二行改为建议您再耐心等等~
                titleTwo1Map.put("copywriting", "建议您再耐心等等~");
                titleTwo1Map.put("color", "black");
                titleTwoList.add(titleTwo1Map);

                titleList.add(titleTwoList);
            } else if (DiagCheckUtil.checkDiagStatusInDiag(diagnoseStatus, cancelStatus)) {
                // 已接诊 状态
                // 接单/接诊文案
                String receptionCopywriting = getReceptionCopywriting(professionInfoClientDTO);
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                String titleOne = new StringBuilder().append("您的订单已被").append(receptionCopywriting).toString();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", titleOne);
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "可直接进行沟通啦~");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)) {
                // 已取消 状态
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", "您的订单已完成");
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "如有疑问请联系客服");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            } else if (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)) {
                // 已取消 状态
                // 标题第一句
                List<Map> titleOneList = new ArrayList<>();
                Map titleOneMap = new HashMap();
                titleOneMap.put("copywriting", "您的订单已取消");
                titleOneMap.put("color", "black");
                titleOneList.add(titleOneMap);
                titleList.add(titleOneList);

                // 标题第二句
                List<Map> titleTwoList = new ArrayList<>();
                Map titleTwoMap = new HashMap();
                titleTwoMap.put("copywriting", "如有疑问请联系客服");
                titleTwoMap.put("color", "black");
                titleTwoList.add(titleTwoMap);
                titleList.add(titleTwoList);
            }
        }
        return titleList;
    }

    /**
     * 构建取消规则标题
     * @param cancelRuleMap
     * @param diagnoseStatus
     * @param cancelStatus
     * @param professionInfoClientDTO
     */
    private void buildCancelRuleTitleMap(Map cancelRuleMap, Integer diagnoseStatus, Integer cancelStatus, ProfessionInfoClientDTO professionInfoClientDTO, DiagDetailDTO dto) {
        // 规则上的副标题
        cancelRuleMap.put("subTitle", "取消规则");
        Integer diagType = dto.getDiagInfoDTO().getDiagType();
        if (Objects.equals(40019, diagType)) {
            if (DiagCheckUtil.checkStandardDiagStatusIsWaitReply(diagnoseStatus,cancelStatus)) {
                String cancelRuleTitle = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append("审核前，加号可免责取消");
                cancelRuleMap.put("cancelRuleTitle", cancelRuleTitle);
                cancelRuleMap.put("cancelRuleTitleIconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/237704/19/2950/5815/6555ceefF4aca26e9/74852ae9b081f2f0.png");
                cancelRuleMap.put("floatingIcon4Dog", "https://img10.360buyimg.com/imagetools/jfs/t1/231965/4/3181/18077/655578ffF3a17543f/7d5be559ff3471d2.png");
            } else if (DiagCheckUtil.checkStandardDiagStatusInDiag(diagnoseStatus, cancelStatus) || DiagCheckUtil.checkStandardDiagStatusFinish(diagnoseStatus, cancelStatus) ||
                    DiagCheckUtil.checkStandardDiagStatusCancel(cancelStatus) ) {
                // 已接诊
                cancelRuleMap.put("cancelRuleTitle", "如有疑问，请与人工客服沟通。");
                cancelRuleMap.put("cancelRuleTitleIconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/162954/6/37333/7480/65557900F3dd6455b/1959acbdbd80d75f.png");
                cancelRuleMap.put("floatingIcon4Dog", "https://img14.360buyimg.com/imagetools/jfs/t1/183499/39/41005/18233/65557906F48b94306/79c52d65a0486164.png");
            }
            // 其他状态，不向map放数据

        } else {
            // 待接诊
            if (DiagCheckUtil.checkDiagStatusIsWaitReply(diagnoseStatus, cancelStatus)) {
                String receptionCopywriting = getReceptionCopywriting(professionInfoClientDTO);
                String cancelRuleTitle = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append(receptionCopywriting).append("前，该订单可免责取消");
                cancelRuleMap.put("cancelRuleTitle", cancelRuleTitle);
                cancelRuleMap.put("cancelRuleTitleIconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/237704/19/2950/5815/6555ceefF4aca26e9/74852ae9b081f2f0.png");
                cancelRuleMap.put("floatingIcon4Dog", "https://img10.360buyimg.com/imagetools/jfs/t1/231965/4/3181/18077/655578ffF3a17543f/7d5be559ff3471d2.png");
            } else if (DiagCheckUtil.checkDiagStatusInDiag(diagnoseStatus, cancelStatus)) {
                // 已接诊
                cancelRuleMap.put("cancelRuleTitle", "如需退款，请与人工客服沟通。");
                cancelRuleMap.put("cancelRuleTitleIconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/162954/6/37333/7480/65557900F3dd6455b/1959acbdbd80d75f.png");
                cancelRuleMap.put("floatingIcon4Dog", "https://img14.360buyimg.com/imagetools/jfs/t1/183499/39/41005/18233/65557906F48b94306/79c52d65a0486164.png");
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus) || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)) {
                // 已完成或已取消
                cancelRuleMap.put("cancelRuleTitle", "如有疑问，请与人工客服沟通。");
                cancelRuleMap.put("cancelRuleTitleIconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/162954/6/37333/7480/65557900F3dd6455b/1959acbdbd80d75f.png");
                cancelRuleMap.put("floatingIcon4Dog", "https://img14.360buyimg.com/imagetools/jfs/t1/183499/39/41005/18233/65557906F48b94306/79c52d65a0486164.png");
            }
            // 其他状态，不向map放数据
        }
    }

    /**
     * 构造取消原因规则条目
     * @param professionInfoClientDTO
     * @return
     */
    private List<String> buildCancelRuleList(ProfessionInfoClientDTO professionInfoClientDTO, DiagDetailDTO dto) {
        List<String> cancelRuleList = new ArrayList<>();
        Integer diagnoseStatus = dto.getDiagInfoDTO().getDiagnoseStatus();
        Integer cancelStatus = dto.getDiagInfoDTO().getCancelStatus();
        Integer diagType = dto.getDiagInfoDTO().getDiagType();
        if (Objects.equals(40019, diagType)) {
            // 加号场景-待接诊、已接诊
            if (DiagCheckUtil.checkStandardDiagStatusIsWaitReply(diagnoseStatus, cancelStatus) || DiagCheckUtil.checkStandardDiagStatusInDiag(diagnoseStatus, cancelStatus)
                    || DiagCheckUtil.checkStandardDiagStatusFinish(diagnoseStatus, cancelStatus) || DiagCheckUtil.checkStandardDiagStatusCancel(cancelStatus)) {
                String firstRule = new StringBuilder("1、").append(professionInfoClientDTO.getProfessionName())
                        .append("审核通过前，您可以随时取消加号。");
                cancelRuleList.add(firstRule);
                String secondRule = new StringBuilder("2、").append(professionInfoClientDTO.getProfessionName())
                        .append("审核通过后，若多次取消加号/线下违约，可能会被平台记录违约，影响您再次预约加号。");
                cancelRuleList.add(secondRule);
                cancelRuleList.add("3、加号一旦取消，无法恢复。");
            }
        } else {
            String receptionCopywriting = getReceptionCopywriting(professionInfoClientDTO);
            String firstRule = new StringBuilder("1、").append(professionInfoClientDTO.getProfessionName())
                    .append(receptionCopywriting).append("前，你可随时取消订单。")
                    .append(professionInfoClientDTO.getProfessionName())
                    .append(receptionCopywriting).append("后，如需退款，您需要与人工客服沟通申请。").toString();
            cancelRuleList.add(firstRule);
            cancelRuleList.add("2、订单成功取消后，您支付的款项将在15个工作日内返还至原账户。");
            cancelRuleList.add("3、如本次问诊使用PLUS加价购权益，订单成功取消后，权益次数也将返还。");
            cancelRuleList.add("4、支付券不予返还；支付优惠将一并取消。");
            cancelRuleList.add("5、订单一旦取消，无法恢复。");
        }
        return cancelRuleList;
    }

    /**
     * 根据职业获取接单文案
     * @param professionInfoClientDTO
     * @return
     */
    private String getReceptionCopywriting(ProfessionInfoClientDTO professionInfoClientDTO) {
        // 医生职业返回 "接诊"，其他职业返回 "接单"
        if (Objects.equals(professionInfoClientDTO.getProfessionType(), Integer.valueOf(1))) {
            return "接诊";
        } else {
            return "接单";
        }
    }

    /**
     * 构造按钮
     * @param diagnoseStatus
     * @param cancelStatus
     * @return
     */
    private List<Map> buildButtonList(Integer diagnoseStatus, Integer cancelStatus) {
        List<Map> buttonList = new ArrayList<>()
        if (DiagCheckUtil.checkDiagStatusIsWaitReply(diagnoseStatus, cancelStatus)) {
            // 待接诊 状态
            // 我要取消按钮
            DiagButtonDTO cancelButton = new DiagButtonDTO();
            cancelButton.setButtonId("cancelButton");
            cancelButton.setButtonString("我要取消");
            cancelButton.setButtonType(2);
            buttonList.add(cancelButton);
            // 我再想想按钮
            DiagButtonDTO thinkButton = new DiagButtonDTO();
            thinkButton.setButtonId("thinkBtn");
            thinkButton.setButtonString("我再想想");
            thinkButton.setButtonType(2);
            buttonList.add(thinkButton);

        } else if (DiagCheckUtil.checkDiagStatusInDiag(diagnoseStatus, cancelStatus)) {
            // 已接诊 状态
            // 找人工客服按钮
            DiagButtonDTO findHumanCustomerServiceButton = new DiagButtonDTO();
            findHumanCustomerServiceButton.setButtonId("findHumanCustomerServiceButton");
            findHumanCustomerServiceButton.setButtonString("找人工客服");
            findHumanCustomerServiceButton.setButtonType(2);
            buttonList.add(findHumanCustomerServiceButton);
            // 继续问诊按钮
            DiagButtonDTO continueConsultationButton = new DiagButtonDTO();
            continueConsultationButton.setButtonId("continueConsultationButton");
            continueConsultationButton.setButtonString("继续问诊");
            continueConsultationButton.setButtonType(2);
            buttonList.add(continueConsultationButton);
        } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus) || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)) {
            // 已取消 或 已完成 状态
            // 找人工客服按钮
            DiagButtonDTO findHumanCustomerServiceButton = new DiagButtonDTO();
            findHumanCustomerServiceButton.setButtonId("findHumanCustomerServiceButton");
            findHumanCustomerServiceButton.setButtonString("找人工客服");
            findHumanCustomerServiceButton.setButtonType(2);
            buttonList.add(findHumanCustomerServiceButton);

        }

        return buttonList;
    }

    /**
     * 构造加号单按钮
     * @param diagnoseStatus
     * @param cancelStatus
     * @return
     */
    private List<Map> buildAddNumButtonList(Integer diagnoseStatus, Integer cancelStatus) {
        List<Map> buttonList = new ArrayList<>()
        if (DiagCheckUtil.checkStandardDiagStatusIsWaitReply(diagnoseStatus, cancelStatus) ||
                DiagCheckUtil.checkStandardDiagStatusInDiag(diagnoseStatus, cancelStatus)) {
            // 待接诊 状态
            // 我要取消按钮
            DiagButtonDTO cancelButton = new DiagButtonDTO();
            cancelButton.setButtonId("cancelButton");
            cancelButton.setButtonString("我要取消");
            cancelButton.setButtonType(2);
            buttonList.add(cancelButton);
            // 我再想想按钮
            DiagButtonDTO thinkButton = new DiagButtonDTO();
            thinkButton.setButtonId("thinkBtn");
            thinkButton.setButtonString("我再想想");
            thinkButton.setButtonType(2);
            buttonList.add(thinkButton);
        } else if (DiagCheckUtil.checkStandardDiagStatusFinish(diagnoseStatus, cancelStatus)  || DiagCheckUtil.checkStandardDiagStatusCancel(cancelStatus)) {
            // 已取消 或 已完成 状态
            // 找人工客服按钮
            DiagButtonDTO findHumanCustomerServiceButton = new DiagButtonDTO();
            findHumanCustomerServiceButton.setButtonId("findHumanCustomerServiceButton");
            findHumanCustomerServiceButton.setButtonString("找人工客服");
            findHumanCustomerServiceButton.setButtonType(2);
            buttonList.add(findHumanCustomerServiceButton);

        }

        return buttonList;
    }

    /**
     * 检查问诊单状态
     * @param diagnoseStatus
     * @param cancelStatus
     * @return
     */
    private boolean checkDiagStatus(Integer diagnoseStatus, Integer cancelStatus) {
        return DiagCheckUtil.checkDiagStatusIsWaitReply(diagnoseStatus, cancelStatus)
                || DiagCheckUtil.checkDiagStatusInDiag(diagnoseStatus, cancelStatus)
                || DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)
                || CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus);
    }
}
