package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.param.PopAskWindowParam;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 描述 下单是否弹询问框
 * author zhangshaodi
 *
 * @date 2022/4/6 15:31
 */
@Service("pageSupportOrderAskWindowInit")
public class PageSupportOrderAskWindowInitServiceImpl implements PageSupportInitData {
    private static Logger logger = LogUtil.getLogger(PageSupportOrderAskWindowInitServiceImpl.class);
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private PatientHealthFileService patientHealthFileService;
    @Resource
    private GrayscaleService grayscaleService;
    @Autowired
    private DuccUtil duccUtil;
    private static final List<Integer> DIAG_TYPES = Lists.newArrayList(10000,10001,10010,20000,30000,30003);
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        logger.info("PageSupportOrderAskWindowInitServiceImpl userPin={}",pageSupportContext.getUserPin());
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        String doctorPin = paramMap.get("doctorPin")+"";
        String doctorId = paramMap.get("doctorId")+"";
        String channel = paramMap.get("channel")+"";
        String tenantId = null;
        if (null != paramMap.get("tenantId")) {
            tenantId = paramMap.get("tenantId") + "";
        }


//        String diagType = paramMap.get("diagType")+"";
        String askConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ASK_WINDOW_CHECK_CONFIG, "");
        List<Integer> diagTypeList = Lists.newArrayList();
        if(StringUtil.isNotBlank(askConfig)){
            diagTypeList = JsonUtil.parseObject(askConfig,new TypeReference<List<Integer>>(){});
        }
        if(CollectionUtils.isEmpty(diagTypeList)){
            diagTypeList = DIAG_TYPES;
        }
//        if(!diagTypeList.contains(diagType)){
//            return;
//        }
        PopAskWindowParam popAskWindowParam = new PopAskWindowParam();
        popAskWindowParam.setCanPop("0");
        String userPin = pageSupportContext.getUserPin();
        boolean getQuickSkuSwitch = grayscaleService.simpleGrayscale(GrayscaleConstants.ORDER_ASK_WINDOW, userPin, false);
        if (!getQuickSkuSwitch) {
            logger.info("PageSupportOrderAskWindowInitServiceImpl simpleGrayscale is false userPin={}",pageSupportContext.getUserPin());
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
            return;
        }

        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setUserPin(pageSupportContext.getUserPin());
        if(StringUtil.isNotBlank(doctorPin) && !doctorPin.equals("null")){
            queryEsListParam.setDoctorPin(doctorPin);
        }
        queryEsListParam.setDoctorId(Long.parseLong(doctorId));
        queryEsListParam.setDiagTypeList(diagTypeList);

        if(StringUtil.isNotBlank(channel) && !channel.equals("null")){
            List<Integer> channels = new ArrayList<>();
            channels.add(Integer.parseInt(channel));
            queryEsListParam.setChannel(channels);
        }
        queryEsListParam.setPageSize(1);
        queryEsListParam.setPageIndex(1);
        queryEsListParam.setWithoutDiagTypes(Lists.newArrayList(40001));
        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        List<QueryDiagListDTO> data = queryDiagListDTOPagination.getData();

        if(CollectionUtils.isEmpty(data)){
            logger.info("PageSupportOrderAskWindowInitServiceImpl data is null userPin={}",pageSupportContext.getUserPin());
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
            return;
        }

        QueryDiagListDTO queryDiagListDTO = data.get(0);
        if(Objects.isNull(queryDiagListDTO) ||
                Objects.isNull(queryDiagListDTO.getPatientId()) ||
                !diagTypeList.contains(queryDiagListDTO.getDiagType())){
            logger.info("PageSupportOrderAskWindowInitServiceImpl patientId is null userPin={}",pageSupportContext.getUserPin());
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
            return;
        }
        popAskWindowParam.setSkuLinkUrl("https://m.healthjd.com/s/preInquiryNew?doctorId="+queryDiagListDTO.getDoctorId()+"&inquiryGuideScene=68&serviceTypeId=1&skuId="+queryDiagListDTO.getSkuId()+"&sourceId=1");
        PatientInfoDetailDTO patientInfoDetailDTO = patientHealthFileService.queryPatientInfo(queryDiagListDTO.getPatientId(), queryDiagListDTO.getUserPin(), queryDiagListDTO.getTenantType());
        if(patientInfoDetailDTO == null){
            logger.info("PageSupportOrderAskWindowInitServiceImpl patientInfoDetailDTO is null userPin={},popAskWindowParam={}",pageSupportContext.getUserPin(),JSONObject.toJSONString(popAskWindowParam));
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
            return;
        }
        popAskWindowParam.setCanPop("1");
        popAskWindowParam.setDiagId(queryDiagListDTO.getPlatformDiagId());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
        logger.info("PageSupportOrderAskWindowInitServiceImpl-userPin={},pageSupportContext={}",pageSupportContext.getUserPin(),JSONObject.toJSONString(pageSupportContext));

        // 支持卫材医生主页
        boolean  doctorDetailSwitchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_detail_tenant_switch_flag",false);
        if (!doctorDetailSwitchFlag) {
            return;
        }
        //租户定制
        try {
            if (StringUtils.isBlank(tenantId)) {
                return;
            }
            String askConfigTenantType = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ASK_WINDOW_CONFIG_BY_TENANT_TYPE, "");
            logger.info("PageSupportOrderAskWindowInitServiceImpl askConfigTenantType={}", askConfigTenantType);
            if (StringUtils.isBlank(askConfigTenantType)) {
               return;
            }
            JSONObject jsonObject = JSONObject.parseObject(askConfigTenantType);
            JSONObject configTenantType = jsonObject.getJSONObject(tenantId);
            if (null == configTenantType) {
                return;
            }
            String canPop = configTenantType.getString("askWindowCanPop");
            if (StringUtils.isBlank(canPop)) {
                return;
            }
            popAskWindowParam.setCanPop(canPop);
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_POP_ORDER_ASK_WINDOW, popAskWindowParam);
        } catch (Exception e) {
            logger.warn("PageSupportOrderAskWindowInitServiceImpl-askConfigTenantType error, pageSupportContext={}",JSONObject.toJSONString(pageSupportContext),e);
        }
    }
}
