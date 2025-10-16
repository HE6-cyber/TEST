package com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PatientDiagInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.DelInquiryHisParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.pop.patient.client.util.DateUtils;

import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Description:
 * @Author liliting1
 * @Date 2022/10/24 11:31 下午
 */
@Service
public class PatientDiagInfoServiceImpl implements PatientDiagInfoService {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PatientDiagInfoServiceImpl.class);

    @Resource
    private PatientExportRpc patientExportRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Resource
    private DuccUtil duccUtil;

    public Result queryDiagDiseaseDescListFallback(){
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode(AppBusinessErrorCode.SERVICE_LIMIT.getCode());
        jsfResult.setMsg("limit");
        logger.warn("PatientDiagInfoServiceImpl-->queryDiagDiseaseDescListFallback limit");
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDIAGDISEASEDESCLIST_FALLBACK, System.currentTimeMillis(), "PatientDiagInfoServiceImpl.queryDiagDiseaseDescListFallback(获取历史问诊列表触发限流");
        return jsfResult;
    }


    @Override
    @SentinelResource(value = "queryDiagDiseaseDescList", defaultFallback = "queryDiagDiseaseDescListFallback", exceptionsToIgnore = {Throwable.class})
    public List<DiagDiseaseDescDTO> queryDiagDiseaseDescList(QueryPatientDiagParam queryPatientDiagParam) {
        Boolean querySwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_PATIENT_HISTORY_DIAG_DESEASE_DESC_LIST_SWITCH,false);
        if (querySwitch){
            logger.warn("PatientDiagInfoServiceImpl-->queryDiagDiseaseDescList降级,返回空集合！");
            return Lists.newArrayList();
        }
        final List<Map<String, Object>> list = patientExportRpc.queryDiagInfoList(queryPatientDiagParam);
        String json = JsonUtil.toJSONString(list);
        Boolean res = userPrivacyExportRpc.getUserPrivacy(queryPatientDiagParam.getUserPin());
        JSONArray jsonArray  = JSONArray.parseArray(json);
        List<DiagDiseaseDescDTO> resultList = new ArrayList<>();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            DiagDiseaseDescDTO diagDiseaseDescDTO = new DiagDiseaseDescDTO();
            //根据患者隐私状态转换患者姓名
            if (!res){
                diagDiseaseDescDTO.setPatientName(MaskUtil.maskPrivacyName(jsonObject.getString("patientName")));
            }else {
                diagDiseaseDescDTO.setPatientName(jsonObject.getString("patientName"));
            }
            diagDiseaseDescDTO.setDiseaseDesc(jsonObject.getString("diseaseDesc"));
            diagDiseaseDescDTO.setPatientId(jsonObject.getLong("patientId"));
            diagDiseaseDescDTO.setPlatformDiagId(jsonObject.getString("platformDiagId"));
            //前端需要的字段
            diagDiseaseDescDTO.setAge(DateUtils.birthdayToAge(jsonObject.getDate("patientBirthday"),new Date()));
            diagDiseaseDescDTO.setSex(jsonObject.getString("patientSex"));
            //性别处理  性别 1-男 2-女
            diagDiseaseDescDTO.setPatientSex(Objects.equals(jsonObject.getString("patientSex"),"1")?"男":"女");
                //订单时间处理，只需要年-月-日
            diagDiseaseDescDTO.setPayDate(DateUtil.formatDate(jsonObject.getDate("orderTime"),"yyyy-MM-dd"));
            diagDiseaseDescDTO.setOrderTime(jsonObject.getDate("orderTime"));
            resultList.add(diagDiseaseDescDTO);
        }
        //只保留 100条
        if (CollectionUtil.isNotEmpty(resultList) && resultList.size() > 100){
            resultList = resultList.subList(0,100);
        }
        return resultList ;
    }

   @Override
    public Boolean deleteHistoryDiagDiseaseDesc(DelInquiryHisParam param) {
        return patientExportRpc.deleteInquiryHistory(param);
    }

}