package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Iterables
import com.google.common.collect.Lists
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagProcessConfigQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.CancelReasonConfig
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 订单取消原因采集页
 * @author zhangyafeng1
 * @date 2023-11-09 10:55
 */
class FrontFassOrderCancelReasonPageScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassOrderCancelReasonPageScript.class);

    // 平台相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> platformReasonCodeList = Lists.newArrayList(117, 118);
    // 接诊人相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> receptorReasonCodeList = Lists.newArrayList(119);
    // 用户相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> userReasonCodeList = Lists.newArrayList(120, 121);


    // 加号--平台相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> plusPlatformReasonCodeList= Lists.newArrayList(118);
    // 加号--接诊人相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> plusReceptorReasonCodeList = Lists.newArrayList(119);
    // 加号--用户相关取消原因的code码集合，该code对应的原因文案可以在运营端字典表进行修改
    private List<Integer> plusUserReasonCodeList = Lists.newArrayList(120,137,138,121,139);
    @Autowired
    private DiagDetailExportRpc detailExportRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DiagProcessConfigQueryExportRpc diagProcessConfigQueryExportRpc;

    @Override
    Object run(Binding binding) {
        String userPin = binding.getVariable("pin") as String;
        Long orderId = binding.getVariable("orderId") as Long;
        logger.info("FrontFassOrderCancelReasonPageScript->run|userPin:{}, orderId:{}", userPin, orderId);

        Map<Integer, String> allReasonMap = getReasonFromCodeTable();
        if (MapUtils.isEmpty(allReasonMap)) {
            logger.error("FrontFassOrderCancelReasonPageScript->run|从运营端字典获取不到取消原因文案,userPin:{}, orderId:{}", userPin, orderId);
            return null;
        }
        List<Map<String, Object>> resultReasonList = new ArrayList<>();

        // 先查问诊单信息
        DiagDetailDTO dto = detailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        if (Objects.isNull(dto) || Objects.isNull(dto.getDiagInfoDTO())) {
            logger.error("GetPageTextsScript->getCancelReasonPage|获取不到问诊单,userPin:{}, orderId:{}", userPin, orderId);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.FIND_NOT_DIAG_ORDER);
        }

        if (Objects.equals(40019, dto.getDiagInfoDTO().getDiagType())) {
            // 处理平台原因
            if (CollectionUtil.isNotEmpty(plusPlatformReasonCodeList)) {
                buildReasonMap(resultReasonList, allReasonMap, plusPlatformReasonCodeList, "平台原因");
            }

            // 处理接诊人原因
            if (CollectionUtil.isNotEmpty(plusReceptorReasonCodeList)) {
                // code=119需要特殊处理，该文案需要拼接接诊人职业，所以需要先查问诊单，在用问诊单上的doctorId查其职业
                if (allReasonMap.containsKey(119)) {
                    ProfessionInfoClientDTO professionInfoClientDTO = getReceptorProfessionInfo(dto);
                    // 能查到职业才继续
                    if (Objects.nonNull(professionInfoClientDTO)) {
                        // 拼接该取消原因分类的文案
                        String title = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append("原因").toString();
                        // 拼接code=119取消原因的文案
                        String reason = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append(allReasonMap.get(119)).toString();
                        // code=119的完整文案放回map中
                        allReasonMap.put(119, reason);
                        buildReasonMap(resultReasonList, allReasonMap, plusReceptorReasonCodeList, title);
                    }
                } else {
                    buildReasonMap(resultReasonList, allReasonMap, plusReceptorReasonCodeList, "平台原因");
                }
            }

            // 处理用户原因
            if (CollectionUtil.isNotEmpty(plusUserReasonCodeList)) {
                buildReasonMap(resultReasonList, allReasonMap, plusUserReasonCodeList, "用户原因");
            }
        } else {

            // 处理平台原因
            if (CollectionUtil.isNotEmpty(platformReasonCodeList)) {
                buildReasonMap(resultReasonList, allReasonMap, platformReasonCodeList, "平台原因");
            }

            // 处理接诊人原因
            if (CollectionUtil.isNotEmpty(receptorReasonCodeList)) {
                // code=119需要特殊处理，该文案需要拼接接诊人职业，所以需要先查问诊单，在用问诊单上的doctorId查其职业
                if (allReasonMap.containsKey(119)) {
                    ProfessionInfoClientDTO professionInfoClientDTO = getReceptorProfessionInfo(dto);
                    // 能查到职业才继续
                    if (Objects.nonNull(professionInfoClientDTO)) {
                        // 拼接该取消原因分类的文案
                        String title = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append("原因").toString();
                        // 拼接code=119取消原因的文案
                        String reason = new StringBuilder().append(professionInfoClientDTO.getProfessionName()).append(allReasonMap.get(119)).toString();
                        // code=119的完整文案放回map中
                        allReasonMap.put(119, reason);
                        buildReasonMap(resultReasonList, allReasonMap, receptorReasonCodeList, title);
                    }
                } else {
                    buildReasonMap(resultReasonList, allReasonMap, receptorReasonCodeList, "平台原因");
                }
            }

            // 处理用户原因
            if (CollectionUtil.isNotEmpty(userReasonCodeList)) {
                buildReasonMap(resultReasonList, allReasonMap, userReasonCodeList, "用户原因");
            }
        }

        // 构造出参
        if (CollectionUtil.isNotEmpty(resultReasonList)) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("title", "订单取消成功");
            resultMap.put("titleIconUrl", "https://jkimg10.360buyimg.com");
            resultMap.put("subtitle", "您为什么要取消本次服务呢");
            resultMap.put("reasonList", resultReasonList);
            resultMap.put("orderId", dto.getDiagInfoDTO().getOrderId());
            resultMap.put("diagId", dto.getDiagInfoDTO().getPlatformDiagId());
            String innerBusinessData = dto.getDiagInfoDTO().getInnerBusinessData();
            if (StringUtil.isNotBlank(innerBusinessData)) {
                JSONObject innerJson = JsonUtil.parseObject(innerBusinessData);
                resultMap.put("businessScene", innerJson.getInteger("businessScene"));
            }
            return resultMap;
        } else {
            return null;
        }

    }

    /**
     * 从运营端的字典表数据中获取code对应的文案
     * @return
     */
    private Map<Integer, String> getReasonFromCodeTable() {
        // 先整理所有code值
        List<Integer> codeList = Lists.newArrayList(Iterables.concat(platformReasonCodeList, receptorReasonCodeList, userReasonCodeList, plusPlatformReasonCodeList,plusReceptorReasonCodeList,plusUserReasonCodeList));
        // rpc调用，获取code对应的原因
        List<CancelReasonConfig> codeReasonList =  diagProcessConfigQueryExportRpc.queryCancelReasonConfig(codeList);
        Map <Integer, String> reasonMap = new HashMap<>();
        // 转换为map给出去
        for(CancelReasonConfig code : codeReasonList) {
            reasonMap.put(code.getCancelReasonCode(), code.getCancelReason());
        }
        return reasonMap;
    }

    /**
     * 构造取消原因map
     * @param resultReasonList 出参中的取消原因
     * @param allReasonMap 所有code对应的原因
     * @param codeList 某个分类下的原因codeList，比如平台原因这个分类下的所有code
     * @param title
     */
    private void buildReasonMap(List<Map<String, Object>> resultReasonList, Map<Integer, String> allReasonMap, List<Integer> codeList, String title) {
        // 分类的取消原因，如平台原因、用户原因等
        Map<String, Object> reasonMap = null;
        List reasonItemList = new ArrayList();
        // 循环该分类下的所有code，找到对应的原因文案
        for (Integer code : codeList) {
            // 如果allReasonMap中不存在，说明这个code配错了，是个非法code
            if (allReasonMap.containsKey(code)) {
                Map<String, Object> reasonItemMap = new HashMap<>();
                reasonItemList.add(reasonItemMap);
                reasonItemMap.put("code", code);
                reasonItemMap.put("desc", allReasonMap.get(code));
            } else {
                // 需要自定义报警，这个code非法，需要到运营端字段信息管理创建取消原因
                String msg = new StringBuilder().append("code:").append(code).append(",查不到对应的原因,code配置可能错误，请到脚本FrontFassOrderCancelReasonPageScript进行检查").toString()
                Profiler.businessAlarm("FrontFassOrderCancelReasonPageScript", msg);
            }
        }
        // 有结果才构造map
        if (CollectionUtil.isNotEmpty(reasonItemList)) {
            reasonMap = new HashMap<>();
            reasonMap.put("title", title);
            reasonMap.put("reasonItemList", reasonItemList);
        }
        // 有结果才放入出参中
        if (MapUtils.isNotEmpty(reasonMap)) {
            resultReasonList.add(reasonMap);
        }
    }

    /**
     * 获取接诊人职业
     * @param userPin
     * @param orderId
     * @return
     */
    private ProfessionInfoClientDTO getReceptorProfessionInfo(DiagDetailDTO dto) {
        String tenantId = dto.getDiagInfoDTO().getTenantType();
        Long doctorId = Objects.nonNull(dto.getDiagInfoDTO().getReceptionDoctorId()) ? dto.getDiagInfoDTO().getReceptionDoctorId() : dto.getDiagInfoDTO().getDoctorId();
        // 查询医生信息，获取身份
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        doctorDetailClientParam.setTenantId(tenantId);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            logger.error("GetPageTextsScript->getCancelReasonPage|获取不到医生信息,userPin:{}, orderId:{}, doctorId:{}, tenantId:{}", dto.getDiagInfoDTO().getUserPin(), dto.getDiagInfoDTO().getOrderId(), doctorId, tenantId);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.FIND_DOCTOR_NULL);
        }
        ProfessionInfoClientDTO professionInfoClientDTO = doctorInfoDetailClientDTO.getProfessionInfoList().get(0);
        return professionInfoClientDTO;
    }
}
