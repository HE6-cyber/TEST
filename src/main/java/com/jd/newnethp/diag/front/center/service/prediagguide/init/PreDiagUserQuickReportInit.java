package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthReportRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jdh.health.record.data.jsf.bean.report.dto.ReportDetailDTO;
import com.jdh.health.record.data.jsf.bean.report.par.ReportUserParam;
import com.jdh.health.record.data.jsf.common.RecordPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting2
 * @Date 2024/9/10 16:47
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: PreDiagUserQuickReportInit
 * @Description: 查询患者快检报告
 * @Version 1.0
 */
@Component("preDiagUserQuickReportInit")
public class PreDiagUserQuickReportInit extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagUserQuickReportInit.class);

    @Resource
    private PatientHealthReportRpc patientHealthReportRpc;


    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        String userPin = preDiagGuideBaseParam.getUserPin();
        ReportUserParam param = new ReportUserParam();
        param.setUserPin(userPin);
        param.setReportEndTime(new Date());
        param.setReportStartTime(DateUtil.addDays(new Date(), -7));
        Set<Integer> reportCategories = new HashSet<>();
        //体检报告
        reportCategories.add(1);
        //快检报告
        reportCategories.add(10);
        param.setReportCategories(reportCategories);
        RecordPage<ReportDetailDTO> recordPage = patientHealthReportRpc.pageReportByUserInfo(param);
        if(Objects.isNull(recordPage)){
            return context;
        }
        //报告数量
        Integer reportNum = recordPage.getTotalCount() == null ? 0 : recordPage.getTotalCount().intValue();
        List<ReportDetailDTO> data = recordPage.getData();
        if (CollectionUtil.isNotEmpty(data)) {
            if (data.size() == 1) {
                context.put(PreDiagGuideConstant.PATIENT_LAST_SEVEN_REPORTS_NUMS,1);
                ReportDetailDTO detailDTO = data.get(0);
                context.put(PreDiagGuideConstant.PATIENT_LAST_SEVEN_REPORTS_TYPE, detailDTO.getReportCategoryName());
                return context;
            }
            context.put(PreDiagGuideConstant.PATIENT_LAST_SEVEN_REPORTS_NUMS,reportNum);
            return context;
        }
        return context;

    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.QUICK_REPROT_INIT;
    }


}
