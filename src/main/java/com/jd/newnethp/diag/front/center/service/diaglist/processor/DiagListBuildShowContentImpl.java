package com.jd.newnethp.diag.front.center.service.diaglist.processor;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListRedisConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ShowContentKeyEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 问诊单列表数据加工-构建展示内容  迁移至DiagListBuildShowContentFass
 * @author chenweixu3
 * @date 2023/3/10 2:19 PM
 **/
@Slf4j
@Service("diagListBuildShowContent")
@Deprecated
public class DiagListBuildShowContentImpl implements ListDataProcess {

    @Autowired
    private ListDuccConfigManager listDuccConfigManager;

    /**
     * doctorServiceRpc
     */
    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    @JProfiler(jKey = "ListDataProcess.diagList.DiagListBuildShowContentImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception {
        log.debug("DiagListBuildShowContentImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
        List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
        if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
            return;
        }

        for (DiagOrderListItemResult item : processDataList) {
            List<String> keys = new ArrayList<>();
            List<String> values = new ArrayList<>();
            List<JSONObject> showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), Objects.nonNull(item.getBusinessScene()) ? item.getBusinessScene() + "" : "default");

            if (CollectionUtil.isEmpty(showContentConfByBusinessScene)) {
                showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), "default");
                if (Objects.isNull(showContentConfByBusinessScene)) {
                    log.info("DiagListBuildShowContentImpl#process -> showContentConfByBusinessScene is null, diagId={}", item.getDiagId());
                    continue;
                }
            }

            QueryDiagListDTO queryDiagListDTO = queryDataMap.get(item.getDiagId() + "");
            JSONObject paramJsonObj = new JSONObject();
            paramJsonObj.put("diagInfo", item);
            paramJsonObj.put("businessData", JsonUtil.parseObject(queryDiagListDTO.getBusinessData()));
            paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData()));
            // 查询并赋值医生职业
            queryProfessionType(paramJsonObj,queryDiagListDTO);
            for (JSONObject config : showContentConfByBusinessScene) {
                String value = ContentReplaceUtil.getReplaceCompletedContent(config.getString("value"), paramJsonObj.toJSONString());
                // key也可解析采用表达式的方式
                if(config.getString("key").contains("TernaryExpression")){
                    String key = ContentReplaceUtil.getReplaceCompletedContent(config.getString("key"), paramJsonObj.toJSONString());
                    keys.add(key);
                }else{
                    keys.add(config.getString("key"));
                    if (StringUtil.isBlank(value)) {
                        keys.clear();
                        values.clear();
                        showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_LIST.getPageSource(), "default");
                        for (JSONObject jsonObject : showContentConfByBusinessScene) {
                            keys.add(jsonObject.getString("key"));
                            values.add(ContentReplaceUtil.getReplaceCompletedContent(jsonObject.getString("value"), paramJsonObj.toJSONString()));
                        }
                        break;
                    }
                }
                values.add(value);
            }

            item.setKeys(keys);
            item.setValues(values);
        }
        log.debug("DiagListBuildShowContentImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
    }

    /**
     * 查询医生职业信息
     * @param paramJsonObj
     * @param queryDiagListDTO
     */
    private void queryProfessionType(JSONObject paramJsonObj, QueryDiagListDTO queryDiagListDTO) {
        try {
            Long doctorId = queryDiagListDTO.getReceptionDoctorId() != null ? queryDiagListDTO.getReceptionDoctorId() : queryDiagListDTO.getDoctorId();
            // 先从缓存中获取医生职业
            String doctorProfessionType = jimRedisService.get(ListRedisConstants.DIAG_LIST_DOCTOR_PROFESSION_PORTRAIT_CACHE_KEY + queryDiagListDTO.getVenderId() + doctorId);
            if (StringUtil.isNotBlank(doctorProfessionType)) {
                paramJsonObj.put("professionType", doctorProfessionType);
                log.debug("DiagListBuildShowContentImpl#process -> professionType1={}", doctorProfessionType);
            } else {
                //根据doctorId获取医生信息
                DoctorBaseDTO doctorDetail = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);

                if (doctorDetail == null) {
                    log.warn("DiagListBuildShowContentImpl-->process|doctorDiagDTO is null, throw {}", AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
                    throw new BusinessException(AppBusinessErrorCode.RPC_DOCOTOR_INFO_ERROR);
                }
                if (Objects.nonNull(doctorDetail.getProfessionInfoList()) && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0))
                        && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0).getProfessionType())) {
                    Integer professionType = doctorDetail.getProfessionInfoList().get(0).getProfessionType();
                    paramJsonObj.put("professionType", professionType);
                    log.debug("DiagListBuildShowContentImpl#process -> professionType2={}", professionType);
                    jimRedisService.setEx(ListRedisConstants.DIAG_LIST_DOCTOR_PROFESSION_PORTRAIT_CACHE_KEY + queryDiagListDTO.getVenderId() + doctorId, professionType.toString(), ListRedisConstants.DIAG_LIST_DOCTOR_HEAD_PORTRAIT_CACHE_TIMEOUT, TimeUnit.MINUTES);
                }
            }
        }catch(Exception e){
            // 发生异常默认为医生
            log.error("DiagListBuildShowContentImpl#process -> professionType e.error", e);
            paramJsonObj.put("professionType", 1);
        }
    }

}