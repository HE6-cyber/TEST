package com.jd.newnethp.diag.front.center.script.prediag

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONObject
import com.jd.medicine.b2c.base.export.util.JsfResultUtil
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.diag.man.center.export.enums.DiagStatusEnum
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO
import com.jd.newnethp.order.center.query.export.model.DiagInfoDTO
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam
import com.jd.newnethp.trade.center.export.core.enums.DiagChangeNumEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.ArrayUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 补充资料初始化
 * https://cf.jd.com/pages/viewpage.action?pageId=1312030788
 */
public class FrontFassSupplementaryInformationInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    /**
     * 中医二级科室code
     */
    private static final long[] CHINESEMEDICINE_DEPARTMENT = [7300037, 7300038, 7300039, 7300040, 7300041, 7300042, 7300043, 7300044, 7300045
                                                              , 7300103, 7300105, 7300107, 7300108, 7300112, 7300113, 7300114, 7300123, 7300124
                                                              , 7300125, 7300126, 7300127, 7300128, 7300129, 7300130, 7300131, 7300132, 7300133
                                                              , 7300134, 7300135, 7300136, 7300137, 7300224];

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        result.put("exceedTimes", false);
        Map param = binding.getVariables();
        logger.info("FrontFassSupplementaryInformationInit->run|:body:{}", JSON.toJSONString(param));
        if (Objects.isNull(param) || Objects.isNull(param.get("diagId")) || Objects.isNull(param.get("pin"))) {
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        def userPin = binding.getVariable("pin") as String;
        def diagId = binding.getVariable("diagId") as Long;
        //设置弹出页面addDiseaseType;
        //1为原有弹出电话以及视频的场景补充病情；
        //2为弹出到病情资料补充，包含肝，肾，过敏，既往等信息页面
        int addDiseaseType = 1;
        QueryDiagDetailByDiagIdParam diagQueryParam = new QueryDiagDetailByDiagIdParam();
        diagQueryParam.setUserPin(userPin);
        diagQueryParam.setDiagId(diagId);
        DiagDetailDTO diagDetail = diagDetailInfoRpc.queryDiagDetailByDiagId(diagQueryParam);
        if (Objects.isNull(diagDetail)) {
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        //状态判断，返回不支持修改资料
        if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagDetail.getDiagInfo().getDiagnoseStatus())) {
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_FINISH_MODIFY_DATA_ERROR);
        }
        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagDetail.getDiagInfo().getCancelStatus())) {
            throw new BusinessException(AppBusinessErrorCode.DIAG_STATUS_CANCELED_MODIFY_DATA_ERROR);
        }
        //判断剩余修改次数
        if (queryResidueTimesResult(userPin, diagId) <= 0) {
            result.put("toastText", "修改次数过多，暂不支持再次修改了~");
            result.put("exceedTimes", true);
            return result;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagDetail.getDiagInfo().getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSSUPPLEMENTARYINFORMATIONINIT_ERROR, String.format("弹出病情资料补充异常, pin=%s, diagId=%s, logId=%s", param.get("pin"), param.get("diagId"), MDC.get(SystemConstant.RX_LOGID)));
            throw new BusinessException(AppBusinessErrorCode.DATA_ERROR);
        }
        //（定向图文10000/支持的场景：67/定向普通图文问诊科室：一级科室为中医科（13）/二级科室为:CHINESEMEDICINE_DEPARTMENT)
//        if (DiagTypeEnum.IMAGE_TEXT_COMMON.getId().intValue() == diagDetail.getDiagInfo().getDiagType() && chineseMedicineDepartment(diagDetail.getDiagInfo())) {
//            if (innerBusinessData != null && 67 == innerBusinessData.getBusinessScene()) {
//                addDiseaseType = 2;
//            }
//        }
        //定向预问诊二期中要求和科室没关系，只要是这些场景值就直接返回2
        List<Integer> businessSceneTypeList = new ArrayList<>();
        businessSceneTypeList.add(65);
        businessSceneTypeList.add(67);
        businessSceneTypeList.add(127);
        businessSceneTypeList.add(128);
        businessSceneTypeList.add(318);
        if(businessSceneTypeList.contains(innerBusinessData.getBusinessScene())){
            addDiseaseType = 2;
        }
        result.put("addDiseaseType", addDiseaseType);
        return result;
    }

    /*
     * 是否中医科
     */

    private boolean chineseMedicineDepartment(DiagInfoDTO diagInfo) {
        if (13 != diagInfo.getFirstDepartmentCode()) {
            return false;
        }
        if (!ArrayUtils.contains(CHINESEMEDICINE_DEPARTMENT, diagInfo.getSecondDepartmentCode().longValue())) {
            return false;
        }
        return true;
    }

    /*
     * 查询主诉修改次数
     */

    private Integer queryResidueTimesResult(String userPin, Long platformDiagId) {
        try {
            Map param = new HashMap();
            param.put("diagId", platformDiagId);
            param.put("pin", userPin);
            param.put("type", DiagChangeNumEnum.DISEASE_DESC_SUPPLEMENT.getType());
            // 获取可以补充主诉次数
            Object executeScript = vegaService.executeScript("FrontFassQueryResidueTimes", param);
            JSONObject queryResidueTimesResult = JsonUtil.parseObject(JsonUtil.toJSONString(executeScript));
            return queryResidueTimesResult.getInteger("residueTimes");
        } catch (Exception e) {
            logger.error("FrontFassSupplementaryInformationInit queryResidueTimesResult error", e);
        }
        return 1;
    }
}
