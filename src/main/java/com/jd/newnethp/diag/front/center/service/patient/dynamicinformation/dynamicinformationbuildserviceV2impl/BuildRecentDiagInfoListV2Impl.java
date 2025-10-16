package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DcotorDiagInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildServiceV2;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.utils.DynamicInformationUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 查医生最近的问诊单
 * author zhangshaodi
 *
 * @date 2023/1/18 17:24
 */
@Service("recentDiagInfoInformationV2")
public class BuildRecentDiagInfoListV2Impl implements DynamicInformationBuildServiceV2 {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private static DuccUtil duccUtil;
    /**
     * 用户信息查询接口
     */
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Override
    public List<String> dynamicInformationBuild(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO, DynamicInformationParam dynamicInformationParam) {
        Map<String, Object> param = dynamicInformationParam.getParam();

        if(param == null){
            logger.info("BuildRecentDiagInfoListV2Impl-->dynamicInformationBuild param is null");
            return null;
        }

        if(Objects.isNull(param.get("doctorId"))){
            logger.info("BuildRecentDiagInfoListV2Impl-->dynamicInformationBuild doctorId is null");
            return null;
        }

        Long doctorId = (Long)param.get("doctorId");
        List<CriticalDiagInfo> criticalDiagInfos = diagInfoQueryExportRpc.getDoctorDiagList(doctorId);

        List<String> doctorRecentDiagInformation = buildDoctorRecentDiagInformationList(dynamicInformationDTO,pageComponentV3DTO,dynamicInformationConfigV3DTO, criticalDiagInfos);

        return doctorRecentDiagInformation;
    }
    /**
     * 设置问诊单时间属性
     * @param criticalDiagInfos
     */
    private List<String> buildDoctorRecentDiagInformationList(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO,DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO,List<CriticalDiagInfo> criticalDiagInfos) {
        logger.info("BuildRecentDiagInfoListV2Impl.buildDoctorRecentDiagInformationList->criticalDiagInfos:{}", JsonUtil.toJSONString(criticalDiagInfos));


        Integer startShowNum = 2;
        if(pageComponentV3DTO.getStartShowNum() == null){
            startShowNum = pageComponentV3DTO.getStartShowNum();
        }

        //2个及以下用户下单则不展示
        if (CollectionUtils.isEmpty(criticalDiagInfos)|| criticalDiagInfos.size() <= startShowNum){
            return new ArrayList<String>();
        }

        List<DcotorDiagInfoDTO> dcotorDiagInfoDTOS =  new ArrayList<DcotorDiagInfoDTO>();
        criticalDiagInfos.forEach(diag->{
            DcotorDiagInfoDTO dcotorDiagInfoDTO = new DcotorDiagInfoDTO();
            BeanUtils.copyProperties(diag,dcotorDiagInfoDTO);
            setTime(dcotorDiagInfoDTO);
            dcotorDiagInfoDTOS.add(dcotorDiagInfoDTO);
        });
        //设置描述信息
        return setIntervalDesc(dynamicInformationDTO,pageComponentV3DTO,dynamicInformationConfigV3DTO,dcotorDiagInfoDTOS);

    }

    private void setTime(DcotorDiagInfoDTO dcotorDiagInfoDTO) {
        if (Objects.isNull(dcotorDiagInfoDTO.getOrderTime())) {
            return;
        }
        long nowTime = new Date().getTime();
        Long orderTime = dcotorDiagInfoDTO.getOrderTime();
        if (nowTime <= orderTime) {
            return;
        }
        long diff = nowTime - orderTime;
        //day = (int)Math.floor(diff / (24 * 60 * 60 * 1000));
        int hour = (int) Math.floor(diff / (60 * 60 * 1000));
        int min = (int) Math.floor((diff / (60 * 1000)));
        if (hour >= 1) {
            dcotorDiagInfoDTO.setIntervalTime(hour);
            dcotorDiagInfoDTO.setTimeType(2);
        } else {
            dcotorDiagInfoDTO.setIntervalTime(min);
            dcotorDiagInfoDTO.setTimeType(1);
        }
    }

    /**
     * 设置文案信息
     * @param dynamicInformationDTO
     * @param pageComponentV3DTO
     * @param dynamicInformationConfigV3DTO
     * @param dcotorDiagInfos
     * @return
     */
    private List<String> setIntervalDesc(DynamicInformationDTO dynamicInformationDTO,PageComponentV3DTO pageComponentV3DTO, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO,List<DcotorDiagInfoDTO> dcotorDiagInfos) {

        List doctorRecentDiagInformation = new ArrayList<String>();
        try {
            if (CollectionUtils.isEmpty(dcotorDiagInfos)){
                return doctorRecentDiagInformation;
            }

            List<String> userPinTotal = dcotorDiagInfos.stream().map(diagInfo -> diagInfo.getUserPin()).collect(Collectors.toList());
            //打乱顺序
            Collections.shuffle(userPinTotal);
            //截取指定条数
            if(userPinTotal.size() > pageComponentV3DTO.getInformationSize()){
                userPinTotal =userPinTotal.subList(0,pageComponentV3DTO.getInformationSize());
            }

            //获取昵称
            Map<String, String> allUserInfos = userInfoSDKService.getUserInfoByPinsV2(userPinTotal, dynamicInformationConfigV3DTO);
            logger.info("recentDiagInfoInformationV2 userInfoByPins:{}",JsonUtil.toJSONString(allUserInfos));
            if (allUserInfos.isEmpty()) {
                logger.info("BuildRecentDiagInfoListV2Impl.setIntervalDesc|查询到的userMsmInfoByPins为空");
                return doctorRecentDiagInformation;
            }

            dcotorDiagInfos.forEach(diag->{
                String nick = allUserInfos.get(diag.getUserPin());
                if (StringUtils.isNotBlank(nick) && Objects.nonNull(diag.getIntervalTime()) && Objects.nonNull(diag.getTimeType())){
                    String time= (diag.getTimeType()==1) ? diag.getIntervalTime()+"分钟" : diag.getIntervalTime()+"小时";
                    String maskNickName = DynamicInformationUtil.getMask(nick,pageComponentV3DTO.getMaskMap().get("commonMask"));
                    String recentDiagInformation = pageComponentV3DTO.getInformation().replace("{time}",time).replace("{nickName}",maskNickName);
                    String dealResult = DynamicInformationUtil.paramDeal(pageComponentV3DTO,dynamicInformationConfigV3DTO,recentDiagInformation, diag);
                    if(StringUtils.isNotBlank(dealResult) && !dealResult.contains("{")){
                        doctorRecentDiagInformation.add(dealResult);
                    }
                }
            });
            //给医生近期问诊情况设值（兼容已用此字段的业务）
            dynamicInformationDTO.setDoctorRecentDiagInformation(doctorRecentDiagInformation);

        }catch (Exception e){
            logger.error("recentDiagInfoInformationV2#setIntervalDesc error",e);
        }
        return doctorRecentDiagInformation;
    }
}




