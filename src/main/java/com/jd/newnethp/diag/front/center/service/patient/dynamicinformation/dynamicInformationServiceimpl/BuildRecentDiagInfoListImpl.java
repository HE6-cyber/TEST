package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicInformationServiceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DcotorDiagInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.InformationDTO;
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
 * @date 2022/9/20 10:42
 */
@Service("recentDiagInfoInformation")
public class BuildRecentDiagInfoListImpl implements DynamicInformationBuildService {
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
    public void dynamicInformationBuild(String information,DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO, DynamicInformationDTO dynamicInformation) {
        logger.info("BuildRecentDiagInfoListImpl-->dynamicInformationBuild dynamicInformationParam={}",JsonUtil.toJSONString(dynamicInformationParam));
        Map<String, Object> param = dynamicInformationParam.getParam();

        if(param == null){
            logger.info("BuildRecentDiagInfoListImpl-->dynamicInformationBuild param is null");
            return;
        }

        if(Objects.isNull(param.get("doctorId"))){
            logger.info("BuildRecentDiagInfoListImpl-->dynamicInformationBuild doctorId is null");
            return;
        }

        Long doctorId = (Long)param.get("doctorId");
        List<CriticalDiagInfo> criticalDiagInfos = diagInfoQueryExportRpc.getDoctorDiagList(doctorId);

        List<String> doctorRecentDiagInformation = buildDoctorRecentDiagInformationList(information, criticalDiagInfos, dynamicInformationParam, dynamicInformationConfigDTO);
        if(CollectionUtils.isEmpty(dynamicInformation.getDoctorRecentDiagInformation())){
            dynamicInformation.setDoctorRecentDiagInformation(doctorRecentDiagInformation);
        }else {
            dynamicInformation.getDoctorRecentDiagInformation().addAll(doctorRecentDiagInformation);
        }

        //原数据顺序返回
        if(CollectionUtils.isEmpty(dynamicInformation.getTotalInformation())){
            dynamicInformation.setTotalInformation(doctorRecentDiagInformation);
        }else {
            dynamicInformation.getTotalInformation().addAll(doctorRecentDiagInformation);
        }
    }

    /**
     * 设置问诊单时间属性
     * @param criticalDiagInfos
     */
    private List<String> buildDoctorRecentDiagInformationList(String information,List<CriticalDiagInfo> criticalDiagInfos,DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO) {
        logger.info("BuildRecentDiagInfoListImpl.buildDoctorRecentDiagInformationList->criticalDiagInfos:{}", JsonUtil.toJSONString(criticalDiagInfos));
        InformationDTO informationDTO = dynamicInformationConfigDTO.getInformationMap().get(information);
        if(informationDTO == null){
            return new ArrayList<String>();
        }

        Integer startShowNum = 2;
        if(informationDTO.getStartShowNum() == null){
            startShowNum = informationDTO.getStartShowNum();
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
        return setIntervalDesc(information,dcotorDiagInfoDTOS,dynamicInformationParam,dynamicInformationConfigDTO);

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
    private List<String> setIntervalDesc(String information,List<DcotorDiagInfoDTO> dcotorDiagInfos,DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO) {

        List doctorRecentDiagInformation = new ArrayList<String>();
        if (CollectionUtils.isEmpty(dcotorDiagInfos)){
            return doctorRecentDiagInformation;
        }

        InformationDTO informationDTO = dynamicInformationConfigDTO.getInformationMap().get(information);
        if(informationDTO == null){
            return doctorRecentDiagInformation;
        }
        List<String> userPinTotal = dcotorDiagInfos.stream().map(diagInfo -> diagInfo.getUserPin()).collect(Collectors.toList());
        //打乱顺序
        Collections.shuffle(userPinTotal);
        //截取指定条数
        if(userPinTotal.size() > informationDTO.getInformationSize()){
            userPinTotal =userPinTotal.subList(0,informationDTO.getInformationSize());
        }

        //获取昵称
        Map<String, String> allUserInfos = userInfoSDKService.getUserInfoByPins(userPinTotal, dynamicInformationConfigDTO);
        if (allUserInfos.isEmpty()) {
            logger.info("BuildRecentDiagInfoListImpl.setIntervalDesc|查询到的userMsmInfoByPins为空");
            return doctorRecentDiagInformation;
        }

        String informationConf = informationDTO.getInformation();
        dcotorDiagInfos.forEach(diag->{
            String nick = allUserInfos.get(diag.getUserPin());
            if (StringUtils.isNotBlank(nick) && Objects.nonNull(diag.getIntervalTime()) && Objects.nonNull(diag.getTimeType())){
                String time= (diag.getTimeType()==1) ? diag.getIntervalTime()+"分钟" : diag.getIntervalTime()+"小时";
                String maskNickname = getMask(nick,informationDTO.getMaskDTO());
                String recentDiagInformation = informationConf.replace("{time}",time).replace("{nickName}",maskNickname);
                if(!doctorRecentDiagInformation.contains(recentDiagInformation)){
                    doctorRecentDiagInformation.add(recentDiagInformation);
                }
            }
        });
        return doctorRecentDiagInformation;
    }
    /**
     * 获取掩码信息
     * @param sourceData
     * @param maskDTO
     * @return
     */
    public String getMask(String sourceData, MaskDTO maskDTO){
        if(maskDTO == null){
            maskDTO = new MaskDTO();
            maskDTO.setMaskStart(1);
            maskDTO.setMaskEnd(1);
            maskDTO.setStartNum(3);
        }
        return MaskUtil.maskWithStartNum(maskDTO.getMaskStart(), maskDTO.getMaskEnd(), sourceData,maskDTO.getStartNum());
    }

    public static void main(String[] args) {

        String sourceData ="fdfd";
        String aaa = sourceData.substring(0,1)+"**";
        System.out.println(aaa);
        MaskDTO maskDTO = new MaskDTO();
        maskDTO.setMaskStart(1);
        maskDTO.setMaskEnd(0);
        maskDTO.setStartNum(2);
        String bb = MaskUtil.maskWithStartNum(maskDTO.getMaskStart(), maskDTO.getMaskEnd(), sourceData,maskDTO.getStartNum());
        System.out.println(bb);

        Integer aaaaa = 1;
        Integer bbbbb = 2;
        if(aaaaa <= bbbbb){
            System.out.println("&&&&");
        }
    }


}
