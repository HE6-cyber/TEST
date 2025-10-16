package com.jd.newnethp.diag.front.center.service.vega.script

import cn.hutool.core.collection.CollectionUtil
import com.alibaba.csp.sentinel.util.StringUtil
import com.google.common.collect.Lists
import com.jd.fastjson.JSONArray
import com.jd.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value

/**
 * 订单详情根据问诊单类型-选择性下发【服务推荐】标识
 * @author wangjunren1
 * @since 2023/5/9
 */
class OrderRecommendDoctorScript extends SingletonScript {

    private String OrderRecommendDoctor

    @JsfActuator(export = "com.jdh.nethp.trade.client.core.service.DiagInfoQueryExport", isDynamicAlias = true, alias = '${com.jd.newnethp.trade.center.export.alias}', isDynamicToken = true, token = '${com.jd.newnethp.trade.center.export.token}')
    private JsfActuatorProxy jsfResourceActuatorForDiag;

    @JsfActuator(export = "com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService", isDynamicAlias = true, alias = '${rx.doctor.rxCenterDoctorExportService.alias}', isDynamicToken = true, token = '${rx.doctor.rxCenterDoctorExportService.token}')
    private JsfActuatorProxy jsfResourceActuatorForRx;

    //com.jd.newnethp.diag.front.center.script.QueryMyAfterDiagDoctorListScript
    @JsfActuator(export = "查询接诊医生详情的接口", isDynamicAlias = true, alias = '${}', isDynamicToken = true, token = '${}')
    private JsfActuatorProxy jsfResourceActuatorForDoctor;

    //
    @JsfActuator(export = "医生搜索接口", isDynamicAlias = true, alias = '${}', isDynamicToken = true, token = '${}')
    private JsfActuatorProxy jsfResourceActuatorForSearchDoctor;

    /**
     * 日志
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 问诊单类型
     * 10004，10005、10010、10003
     */
    private List<Integer> diagTypeList = Lists.newArrayList(
            DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId(),
            DiagTypeEnum.IMAGE_TEXT_SHOP_RX_DIAG.getId(),
            DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId(),
            DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());

    /**
     * 问诊单状态
     */
    private List<Integer> diagnoseStatusList = Lists.newArrayList();

    /**
     * 支付状态
     */
    private List<Integer> payStatusList = Lists.newArrayList(PayStatusEnum.WAIT_PAY.getPayStatus());

    /**
     * 取消状态
     */
    private List<Integer> cancelStatusList = Lists.newArrayList(CancelStatusEnum.CANCELED.getCancelStatus());

    @Override
    Object run(Binding binding) {
        logger.info("OrderRecommendDoctorScript -> run(); env={}", env)
        // 1、获取上下文
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("OrderRecommendDoctorScript paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("OrderRecommendDoctorScript run(); orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();

        // 2、获取上下文的pin和问诊单ID
        String userPin = nethpDiagInfo.getUserPin();
        String diagId = nethpDiagInfo.getPlatformDiagId();
        //判断用户Pin或者问诊单号是否有一个为空
        if (StringUtil.isEmpty(userPin) || StringUtil.isEmpty(diagId)) {
            //如果用户Pin或者DiagId为空
        }

        // 3、用pin和单号查询问诊单信息(防止越权查询)
        JSONObject jsonObject = callRpcQueryUserAfterDiag(userPin, diagId);
        if (Objects.nonNull(jsonObject)) {
            Long platformDiagId = jsonObject.getLong("platformDiagId");
            // 如果问诊单ID不为空
            if (Objects.nonNull(platformDiagId)) {
                //TODO 获取第一个审核通过的处方(入参问诊单号、审核通过标识、开放时间正序)
                Objects firstPrescription = null;
                if (Objects.nonNull(firstPrescription)) {
                    String firstDisease = "第一个诊断";
                    //TODO 设置文案展示为 在线咨询[第一个诊断]相关问题
                    contextMap.put("展示文案", firstDisease);
                } else {
                    //当该问诊单未开出处方，则取接诊医生所属科室（如果医生未接诊被取消，则取该订单被分诊的科室），文案展示为：在线咨询 xxx 相关问题（x为接诊医生科室）
                    Long receptionDoctorId = 1L;
                    //TODO 根据接诊医生ID 查询医生信息
                }
            }

        }
        // 根据是否已开出处方准备文案：已开发则查出第一张审核通过的处方，并取得第一条诊断结果(接口找@马文杰要一下)；未开方取问诊单上的接诊医生科室名称
        // 组装极速问诊的图标、标题、文案、链接
        // 2、调用医生列表查询医生列表，入参固定为三甲+诊断疾病或科室(就是1中的文案作为搜索关键词)(可以在医生列表抓包看一下入参)
        // 2、取前四个医生

        // 订单详情文案
        Integer payStatus = 10;
        Integer cancelStatus = 10;
        //判断是否为 "未支付且已取消的状态"
        if (payStatusList.contains(payStatus) && cancelStatusList.contains(cancelStatus)) {
            //TODO 设置状态下的文案"未支付取消订单，已取消"
            String statusAuxDes
        }

        //根据接诊医生的职业类型，选择性下发标题相关
        Long receptionDoctorId = 1L;
        String sceneCode = "场景值";
        //判断接诊医生的三方ID是否为空
        if (Objects.nonNull(receptionDoctorId)) {
            //TODO 医生ID不为空，查询医生职业信息
            Boolean notDoctor = Boolean.TRUE;
            if (notDoctor) {
                String patientTitle = "咨询人信息";
                String diseaseDes = "咨询人信息";
                String diagRecord = "查看咨询记录";
                String diagType = "服务类型";
                if (sceneCodeList.contains(sceneCode)) {
                    diagType = "预咨询";
                }
                String servicePromise = "如遇不回复、态度差、直接结束等不满意的情况，您可以联系客服申诉处理";
                String followUpButton = "再次咨询";
            }
        }
        return null;
    }

    /**
     * 场景值
     */
    private List<String> sceneCodeList = Lists.newArrayList(SceneCodeEnum.basic.getCode());


    /**
     * 环境
     */
    @Value('${ducc-env}')
    private String env;

    private RxInfoDTO findRxInfoListByDiagId(Long diagId, String doctorPin) {

    }

    /**
     * 根据Pin和问诊单号获取问诊单
     */
    private JSONObject callRpcQueryUserAfterDiag(String pin, String tenantTypeSource) {
        // 参数类型
        String[] parameterTypes = new String[]{"com.jd.medicine.b2c.base.export.domain.NhpClientInfo", "com.jd.newnethp.trade.center.export.core.param.QueryEsListParam"};
        // 参数对象
        Map param = new HashMap();
        param.put("userPin", pin);
        param.put("orderId", tenantTypeSource);
        param.put("pageSize", 1);
        param.put("pageIndex", 1);
        Map nhpClientInfo = new HashMap();
        nhpClientInfo.put("appCode", FrontConstant.APP_ID);
        nhpClientInfo.put("appToken", "GetYinfatongIndexScript");
        nhpClientInfo.put("clientIp", IpUtil.getInet4AddressNoException());
        Object[] args = new Object[]{nhpClientInfo, param};
        //泛化调用
        Object jsfResultObj = jsfResourceActuatorForDiag.generalizationInvoke("queryNethpDiagInfoList", parameterTypes, args);
        logger.info("QueryMyAfterDiagDoctorListScript->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject pagination = jsonObject.getJSONObject("data");
        if (Objects.nonNull(pagination)) {
            JSONArray data = pagination.getJSONArray("data")
            if (CollectionUtil.isNotEmpty(data)) {
                // 从pagination中取出data
                return pagination.getJSONArray("data").get(0);
            }
        }
        return null;
    }
}
