package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.DoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorDiagParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * 私人医生服务信息
 * newPrivateDoctorServiceFass
 * {就诊人姓名：王**}{时间}前使用了私人医生服务
 * author zhangshaodi
 *
 * @date 2023/5/16 11:42
 */
public class DynamicNewPrivateDoctorServiceFass extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    private final Long HOUR = 60L;
    private final Long DAY = 1440L;
    private final Long SEVEN_DAY = 10080L;
    @Resource
    private DoctorExportRpc doctorExportRpc;
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    public Object run(Binding binding) {

        logger.info("DynamicNewPrivateDoctorServiceFass param:{}", JsonUtil.toJSONString(binding.getVariable("param")));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("DynamicNewPrivateDoctorServiceFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> param = (Map<String, Object>)paramObj;

        Object pageComponentV3DTOObj = param.get("pageComponentV3DTO");
        if(Objects.isNull(pageComponentV3DTOObj)){
            logger.error("DynamicNewPrivateDoctorServiceFass pageComponentV3DTOObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        PageComponentV3DTO pageComponentV3DTO = (PageComponentV3DTO)pageComponentV3DTOObj;

        Object dynamicInformationConfigV3DTOObj = param.get("dynamicInformationConfigV3DTO");
        if(Objects.isNull(pageComponentV3DTOObj)){
            logger.error("DynamicNewPrivateDoctorServiceFass dynamicInformationConfigV3DTOObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = (DynamicInformationConfigV3DTO)dynamicInformationConfigV3DTOObj;

        Object dynamicInformationParamObj = param.get("dynamicInformationParam");
        if(Objects.isNull(dynamicInformationParamObj)){
            logger.error("DynamicNewPrivateDoctorServiceFass dynamicInformationParamObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DynamicInformationParam dynamicInformationParam = (DynamicInformationParam)dynamicInformationParamObj;

        return buildNewPrivateDoctorService(pageComponentV3DTO,dynamicInformationConfigV3DTO,dynamicInformationParam);
    }


    private List<String> buildNewPrivateDoctorService(PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam){
        logger.info("BuildNewPrivateDoctorServiceImpl 进入");
        List<String> newPrivateDoctorServiceList = new ArrayList<>();
        try{
            Long doctorIdParam = (Long)dynamicInformationParam.getParam().get("doctorId");
            if(doctorIdParam == null){
                logger.info("BuildNewPrivateDoctorServiceImpl doctorIdParam is null");
                return newPrivateDoctorServiceList;
            }

            QueryDoctorDiagParam queryDoctorDiagParam = new QueryDoctorDiagParam();
            List diagTypeList = new ArrayList();
            diagTypeList.add(10030);
            diagTypeList.add(10008);
            // 查询类型，1：获取最近12小时问诊单信息,2:批量查询
            queryDoctorDiagParam.setType(2);
            Map<String, Object> extraParams = new HashMap<>();
            extraParams.put("diagTypeList", diagTypeList);

            List<Long> doctorIdList = new ArrayList();
            doctorIdList.add(doctorIdParam);
            extraParams.put("doctorIdList", doctorIdList);
            //180天 传的是小时
            extraParams.put("latestHourAmount", 4320);
            queryDoctorDiagParam.setExtraParams(extraParams);
            Map<Long, List<CriticalDiagInfo>> longListMap = doctorExportRpc.queryDiagInfoList(queryDoctorDiagParam);
            if(MapUtils.isEmpty(longListMap)){
                logger.info("BuildNewPrivateDoctorServiceImpl longListMap is null");
                return newPrivateDoctorServiceList;
            }

            List<String> userPinList = new ArrayList<>();
            Collection<List<CriticalDiagInfo>> values = longListMap.values();
            values.forEach(item -> item.forEach(item1 -> {
                String userPin = item1.getUserPin();
                userPinList.add(userPin);
            }));
            Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPinsV2(userPinList,dynamicInformationConfigV3DTO);


            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setDoctorId(doctorIdParam);
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());

            String privateDoctorDesc = "使用了"+(doctorBaseInfoClientDTO.getProfessionType() == 1 ? "私人医生":"会员服务");
            for(Long doctorId : doctorIdList){
                List<CriticalDiagInfo> list = longListMap.get(doctorId);
                //医生名下的私人医生问诊数据在5个及以上才展示
                if(CollectionUtil.isEmpty(list) || list.size() < 5){
                    continue;
                }

                List<CriticalDiagInfo> subList = list.subList(0, 5);
                subList.forEach(item -> {
                    String userPin = item.getUserPin();
                    String nickName = userInfoByPins.get(userPin);
                    //对昵称掩码
                    String maskNickName = DynamicInformationUtil.getMask(nickName,pageComponentV3DTO.getMaskMap().get("commonMask"));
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
        return newPrivateDoctorServiceList;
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

}
