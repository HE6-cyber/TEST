package com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.PageIndexUserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjDiagRpc;
import com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.OldPersonVideoService;
import com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.rpc.CampaignManagementExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.man.center.export.dto.StopServiceDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.jd.medicine.settlement.purse.export.enums.BeneficialDiagTypeEnum ;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 老人机权益相关操作
 *
 * @author wangyongpeng11
 * @date 2019-12-28 18:14
 */
@Service
public class OldPersonVideoServiceImpl implements OldPersonVideoService {
    /** 用户权益*/
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    /** 获取停诊时间 */
    @Autowired
    private CampaignManagementExportRpc campaignManagementExportRpc;

    /**
     * lrjDiagRpc
     */
    @Autowired
    private LrjDiagRpc lrjDiagRpc;


    /**
     * service 调用 rpc 层
     */
    @Override
    public List<PageIndexUserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin) {
        // 实现改造
        List<PageIndexUserBeneficialDTO> userBeneficialDTOList = new ArrayList<>(); // 自定义的DTO

        List<UserBeneficialDTO> beneficialDTOList = userAccountForAppExportServiceRpc.queryUsableOldPeopleBeneficial(userPin);  // 一次返回所有的数据，包括图文 视频
        if (CollectionUtil.isEmpty(beneficialDTOList)){  // 防止空指针异常
            return null;
        }

        // list 2 list 拷贝
        for (int i = 0; i<beneficialDTOList.size(); i++){
            PageIndexUserBeneficialDTO mDto = userBeneficialDTO2PageIndexUserBeneficialDTO(beneficialDTOList.get(i));
            userBeneficialDTOList.add(mDto);
        }
        boolean hasVideo = false;
        for (PageIndexUserBeneficialDTO dto : userBeneficialDTOList) {
            if (dto.getDiagTypes().get(0).equals("极速问诊") || BeneficialDiagTypeEnum.TEXT_FAST.getCode().equals(dto.getDiagTypes().get(0))){ // TEXT_FAST("13", "图文极速问诊"),
                // 图文问诊
                List<Integer> diagTypes = new ArrayList<>();
                diagTypes.add(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());                  // 图文问诊-极速问诊
                // 以下抽取到公共方法
                fillNullProperties(userPin, diagTypes, dto);

            }else if (BeneficialDiagTypeEnum.VIDEO_COMMON.getCode().equals(dto.getDiagTypes().get(0))){  // VIDEO_COMMON("23", "极速视频问诊"
                hasVideo = true;
                // 视频问诊
                List<Integer> diagTypes_video = new ArrayList<>();
                diagTypes_video.add(DiagTypeEnum.VIDEO_FAST_DIAG.getId());
                // 填补空闲参数固定写法
                fillNullProperties(userPin, diagTypes_video, dto);
            }
        }
        // 临时逻辑 开始
        if(!hasVideo) {
            PageIndexUserBeneficialDTO dto = new PageIndexUserBeneficialDTO();
            // 属性赋值
            dto.setBeneficialId(12345L);
            dto.setResidueCount(0);
            dto.setTotalCount(12);
            List<String> adv = new ArrayList<>();
            adv.add("极速应答 全科问诊");
            dto.setAdvantageDescriptions(adv);
            dto.setBeneficialName("视频问诊");
            List<String> types = new ArrayList<>();
            types.add("23");
            dto.setDiagTypes(types);
            List<Integer> diagTypes_video = new ArrayList<>();
            diagTypes_video.add(DiagTypeEnum.VIDEO_FAST_DIAG.getId());
            fillNullProperties(userPin, diagTypes_video,dto);
            userBeneficialDTOList.add(dto);
        }
        // 临时逻辑 结束
        return userBeneficialDTOList;
    }

    /**
     * 填补自己的相关固定参数
     * @param userPin
     * @param diagTypes
     */
    private void fillNullProperties(String userPin, List<Integer> diagTypes, PageIndexUserBeneficialDTO dto) {
        List<DiagInfoDTO> diagInfoUnFinishedByUserPin = lrjDiagRpc.getDiagInfoUnFinishedByUserPin(userPin, diagTypes);
        dto.setHasUnfinalDiag(false);
        if(CollectionUtil.isNotEmpty(diagInfoUnFinishedByUserPin)){
            for(DiagInfoDTO diagInfoDTO : diagInfoUnFinishedByUserPin){
                if(DiagChannelEnum.LRJ.getChannel().equals(diagInfoDTO.getChannel())){
                    dto.setHasUnfinalDiag(true);
                    dto.setUnfinalDiagId(diagInfoDTO.getPlatformDiagId());
                    dto.setJoinImType(1);
                    if(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
                        dto.setUnfinalDiagId(diagInfoDTO.getPlatformDiagId());
                        dto.setJoinImType(2);
                        break;
                    }
                }
            }
        }
    }

    /**
     * list 2 list 拷贝
     * @param userBeneficialDTO
     * @return
     */
    private PageIndexUserBeneficialDTO userBeneficialDTO2PageIndexUserBeneficialDTO(UserBeneficialDTO userBeneficialDTO) {
        PageIndexUserBeneficialDTO mDto = new PageIndexUserBeneficialDTO();
        BeanUtils.copyProperties(userBeneficialDTO, mDto);
        return mDto;
    }

    /**
     * 获取停诊时间
     * @return
     */
    @Override
    public StopServiceDTO getStopDiagStatus() {
        return campaignManagementExportRpc.getStopDiagStatus();
    }
}
