package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicInformationServiceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.DynamicInformationBuildService;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.InformationDTO;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 构建实物信息
 * author zhangshaodi
 *
 * @date 2022/9/20 16:36
 */
@Service("physicalPurchaseInformation")
public class BuildPhysicalPurchaseInformationImpl implements DynamicInformationBuildService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    /**
     * 用户信息查询接口
     */
    @Autowired
    private UserInfoSDKService userInfoSDKService;
    @Override
    public void dynamicInformationBuild(String information, DynamicInformationParam dynamicInformationParam, DynamicInformationConfigDTO dynamicInformationConfigDTO, DynamicInformationDTO dynamicInformation) {

        List<String> physicalPurchaseInformation = getPhysicalPurchaseInformation(information,dynamicInformationConfigDTO);

        if(CollectionUtils.isEmpty(dynamicInformation.getPhysicalPurchaseInformation())){
            dynamicInformation.setPhysicalPurchaseInformation(physicalPurchaseInformation);
        }else {
            dynamicInformation.getPhysicalPurchaseInformation().addAll(physicalPurchaseInformation);
        }

        if(CollectionUtils.isEmpty(dynamicInformation.getHybridInformation())){
            Set<String> informationSet = new HashSet<String>();
            informationSet.addAll(physicalPurchaseInformation);
            dynamicInformation.setHybridInformation(informationSet);
        }else {
            dynamicInformation.getHybridInformation().addAll(physicalPurchaseInformation);
        }
    }

    private List<String> getPhysicalPurchaseInformation(String information,DynamicInformationConfigDTO dynamicInformationConfigDTO) {
        List<String> physicalPurchaseInformationList = new ArrayList<>();

        Map<String, InformationDTO> informationMap = dynamicInformationConfigDTO.getInformationMap();
        InformationDTO informationDTO = informationMap.get(information);
        //实物数据条数
        Integer physicalPurchaseInformationSize = informationDTO.getInformationSize();

        //配置的userPin
        List<String> userPins = dynamicInformationConfigDTO.getUserPins();
        //把数量限制前置，避免不必要的查询
        Collections.shuffle(userPins);
        List<String> shufflePins = userPins.subList(0,Math.min(physicalPurchaseInformationSize,userPins.size()));

        //查询userPin对应昵称
        Map<String, String> userInfoByPins = userInfoSDKService.getUserInfoByPins(shufflePins,dynamicInformationConfigDTO);
        if (Objects.isNull(userInfoByPins) || CollectionUtil.isEmpty(userInfoByPins.values())) {
            logger.info("DynamicInformationServiceImpl.buildDynamicInformationDTO|查询到的userMsmInfoByPins为空");
            return null;
        }
        List<String> nickNames = userInfoByPins.values().stream().collect(Collectors.toList());
        //配置的实物信息
        List<String> physicalPurchaseData = dynamicInformationConfigDTO.getPhysicalPurchaseData();

        Random random = new Random();
        for (int i = 0; i < physicalPurchaseInformationSize; i++) {
            if (nickNames.size() == 0) {
                break;
            }
            int nickNameIndex = random.nextInt(nickNames.size());
            String nickName = nickNames.get(nickNameIndex);
            nickNames.remove(nickName);
            //对用户昵称 进行掩码
            String maskNickName = getMask(nickName, dynamicInformationConfigDTO.getUserNickNameMaskIndex());

            int physicalPurchaseInformationIndex = random.nextInt(physicalPurchaseData.size());
            String physicalPurchaseInfo = physicalPurchaseData.get(physicalPurchaseInformationIndex);

            //{用户昵称} + {实物信息}
            String physicalPurchaseInformation = informationDTO.getInformation();
            //避免昵称为空导致的替换时空指针异常
            if (StringUtil.isBlank(maskNickName) || StringUtil.isBlank(physicalPurchaseInfo)) continue;
            physicalPurchaseInformationList.add(physicalPurchaseInformation.replace("{nickName}", maskNickName).replace("{physicalPurchaseInformation}", physicalPurchaseInfo));
        }

        return physicalPurchaseInformationList;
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
}
