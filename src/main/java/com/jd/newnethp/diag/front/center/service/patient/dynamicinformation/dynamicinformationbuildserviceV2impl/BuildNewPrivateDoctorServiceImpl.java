package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.DoctorExportRpc;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorDiagParam;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;

/**
 * 构建私人医生服务信息
 * author zhangshaodi
 *
 * @date 2023/5/12 20:47
 */

public class BuildNewPrivateDoctorServiceImpl implements DynamicInformationBuildServiceV2 {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    private final Long HOUR = 60L;
    private final Long DAY = 1440L;
    private final Long SEVEN_DAY = 10080L;
    @Resource
    private DoctorExportRpc doctorExportRpc;
    @Override
    public List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO, PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {

        logger.info("BuildNewPrivateDoctorServiceImpl 进入");
        List<String> newPrivateDoctorServiceList = new ArrayList<>();
        try{
            List<Long> doctorIdList = (List<Long>)dynamicInformationParam.getParam().get("doctorIdList");
            if(CollectionUtil.isEmpty(doctorIdList)){
                logger.info("BuildNewPrivateDoctorServiceImpl doctorIdList is null");
                return getFadeDesc();
            }

            QueryDoctorDiagParam queryDoctorDiagParam = new QueryDoctorDiagParam();
            List diagTypeList = new ArrayList();
            diagTypeList.add(10030);
            diagTypeList.add(10008);
            // 查询类型，1：获取最近12小时问诊单信息,2:批量查询
            queryDoctorDiagParam.setType(2);
            Map<String, Object> extraParams = new HashMap<>();
            extraParams.put("diagTypeList", diagTypeList);
            extraParams.put("doctorIdList", doctorIdList);
            queryDoctorDiagParam.setExtraParams(extraParams);
            Map<Long, List<CriticalDiagInfo>> longListMap = doctorExportRpc.queryDiagInfoList(queryDoctorDiagParam);
            if(MapUtils.isEmpty(longListMap)){
                logger.info("BuildNewPrivateDoctorServiceImpl longListMap is null");
                return getFadeDesc();
            }

            String privateDoctorDesc = "使用了私人医生服务";
            for(Long doctorId : doctorIdList){
                List<CriticalDiagInfo> list = longListMap.get(doctorId);
                //医生名下的私人医生问诊数据在5个及以上才展示
                if(CollectionUtil.isEmpty(list) || list.size() < 5){
                    continue;
                }

                List<CriticalDiagInfo> subList = list.subList(0, 5);
                subList.forEach(item -> {
                    String userPin = item.getUserPin();
                    //对昵称掩码
                    String maskNickName = DynamicInformationUtil.getMask(userPin,pageComponentV3DTO.getMaskMap().get("commonMask"));
                    Long orderTime = item.getOrderTime();
                    /**
                     * {就诊人姓名：王**}{时间}前使用了私人医生服务
                     * 1小时内：{王**}{刚刚}使用了私人医生服务
                     * 24小时内：{王**}{*小时}前使用了私人医生服务
                     * 1～7天内：{王**}{*天}前使用了私人医生服务
                     * 7天以外：{王**}{7天}前使用了私人医生服务
                     *
                     */
                    Long dateDifferce = getDateDifferce(orderTime);
                    String dateDesc = getDateDesc(dateDifferce);
                    StringBuilder desc = new StringBuilder();
                    desc.append(maskNickName).append(dateDesc).append(privateDoctorDesc);
                    newPrivateDoctorServiceList.add(desc+"");
                });
            }
            return newPrivateDoctorServiceList;
        }catch (Exception e){
            logger.error("BuildNewPrivateDoctorServiceImpl#dynamicInformationBuild error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_BUILDNEWPRIVATEDOCTORSERVICE_ERROR, String.format("BuildNewPrivateDoctorServiceImpl#dynamicInformationBuild error，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("BuildNewPrivateDoctorServiceImpl return default data");
        return getFadeDesc();
    }

    /**
     * 获取时间查
     * @param orderTime
     * @return
     */
    private Long getDateDifferce(Long orderTime){
        Long dateDifferce = 0L;
        try {
            Date orderDate = new Date(orderTime);
            dateDifferce = TimeUtil.getDateDifferce(orderDate, new Date());
        }catch (Exception e){

        }
        return dateDifferce;
    }

    private String getDateDesc(Long dateDifferce){
        /**
         * 一小时  60
         * 24小时  1440
         * 7天  10080
         */
        if(dateDifferce < HOUR){
           return "刚刚";
        }
        if(HOUR <= dateDifferce && dateDifferce< DAY){
            return dateDifferce/HOUR +"小时前";
        }
        if(DAY <= dateDifferce && dateDifferce < SEVEN_DAY ){
            return dateDifferce/DAY +"天前";
        }
        return "7天前";
    }

    private List<String> getFadeDesc (){
        List<String> newPrivateDoctorServiceList = new ArrayList<>();
        newPrivateDoctorServiceList.add("王**刚刚使用了私人医生服务");
        newPrivateDoctorServiceList.add("li**3小时前使用了私人医生服务");
        newPrivateDoctorServiceList.add("张**12小时前使用了私人医生服务");
        newPrivateDoctorServiceList.add("艾**4天前使用了私人医生服务");
        newPrivateDoctorServiceList.add("常**7天前使用了私人医生服务");
        return newPrivateDoctorServiceList;
    }

    public static void main(String[] args) {
        Long a= 5L;
        Long b = 3L;
        System.out.println(a/b);
    }


}
