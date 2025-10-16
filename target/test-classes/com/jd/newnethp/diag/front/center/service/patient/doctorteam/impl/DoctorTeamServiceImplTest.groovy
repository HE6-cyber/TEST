package com.jd.newnethp.diag.front.center.service.patient.doctorteam.impl

import com.alibaba.fastjson.TypeReference
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc
import com.jd.pop.nethp.base.export.JsfResult
import com.jd.pop.nethp.base.export.common.JSFClientInfo
import com.jd.pop.nethp.base.export.common.Pagination
import com.jd.pop.nethp.base.export.dto.*
import com.jd.pop.nethp.base.export.enums.AssistantStatusEnum
import com.jd.pop.nethp.base.export.param.DoctorAssistantRelationParam
import com.jd.pop.nethp.base.export.param.DoctorTeamListParam
import com.jd.pop.nethp.base.export.service.DoctorAssistantRelationExportService
import com.jd.pop.nethp.base.export.service.DoctorTeamExportService
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamMemberDTO
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamQueryParam
import groovy.transform.CompileStatic
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

import java.util.concurrent.TimeUnit

import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

@RunWith(MockitoJUnitRunner.class)
@CompileStatic
class DoctorTeamServiceImplTest {

    @Mock
    private DoctorTeamExportService mockDoctorTeamExportRpc
    @Mock
    private DoctorAssistantRelationExportService mockDoctorAssistantRelationExportService
    @Mock
    private DuccUtil mockDuccUtil
    @Mock
    private JimRedisService mockJimRedisService
    @Mock
    private NethpTeamQueryClientRpc mockNethpTeamQueryClientRpc

    @InjectMocks
    private DoctorTeamServiceImpl doctorTeamServiceImplUnderTest

    com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPageSize0 = new com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO>();
    com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage = new com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO>();
    com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage2 = new com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO>();

    @Before
    void prepareDataSize0() {
        List<NethpTeamDTO> list = new ArrayList<>();
        doctorPageListPageSize0.setPageNo(1);
        doctorPageListPageSize0.setPageSize(50);
        doctorPageListPageSize0.setData(list);
    }
    @Before
    void prepareData2() {
        List<NethpTeamDTO> list = new ArrayList<>();
        String json = "[{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":2,\"currentIsCreate\":0,\"memberSize\":2,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100049825794,\"skuPrice\":0.1,\"teamGoodat\":\"测试测试测试测试测试测试测试测试测试测试测试测试\",\"teamId\":1146039738119298,\"teamIntro\":\"测试测试测试测试测试测试测试测试测试测试测试测试\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png,jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"teamName\":\"测试团队\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681475351000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681475351000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1146039738119298},{\"acceptTime\":1681478258000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681478207000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1146039738119298}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":2,\"currentIsCreate\":0,\"memberSize\":2,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100049656048,\"skuPrice\":0.5,\"teamGoodat\":\"的奋斗奋斗奋斗奋斗奋斗奋斗\",\"teamId\":1145206944269954,\"teamIntro\":\"发的奋斗奋斗奋斗奋斗奋斗奋斗分\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png,jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"teamName\":\"测试没有比例情况\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681373691000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681373691000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1145206944269954},{\"acceptTime\":1681474713000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681472957000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1145206944269954}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":1,\"currentIsCreate\":0,\"memberSize\":1,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100056764271,\"skuPrice\":100,\"teamGoodat\":\"这样才可以！你是什么\",\"teamId\":1143852809627650,\"teamIntro\":\"好像都不适合做的时候也不会\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"teamName\":\"测试全流程\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681208392000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681208392000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1143852809627650},{\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":1,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681437107000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1143852809627650},{\"departmentId\":13,\"departmentName\":\"中医科\",\"doctorHeadPic\":\"jfs/t1/19702/4/16443/116597/629f8429E5249be1b/c4f86da8fa3dd6f2.jpg\",\"doctorId\":302111980023,\"doctorName\":\"测试wanglixin29-1\",\"doctorPin\":\"18001107812_p\",\"doctorSex\":2,\"doctorState\":1,\"doctorTitleId\":1,\"hospitalId\":15110079629,\"hospitalName\":\"首都医科大学附属北京同仁医院\",\"inviteTime\":1681437408000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"teamId\":1143852809627650}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":1,\"currentIsCreate\":0,\"memberSize\":1,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100049316272,\"skuPrice\":1,\"teamGoodat\":\"啊啊啊啊啊噢噢噢噢噢噢\",\"teamId\":1143217590563203,\"teamIntro\":\"嗷嗷哦嗷嗷嗷嗷嗷哦嗷嗷嗷\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"teamName\":\"测试哈哈哈哈提测\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681130850000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681130850000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1143217590563203},{\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":1,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681132084000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1143217590563203}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":2,\"currentIsCreate\":0,\"memberSize\":2,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100049176344,\"skuPrice\":1,\"teamGoodat\":\"357213292016测试\",\"teamId\":1142950292488064,\"teamIntro\":\"357213292016测试\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png,jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"teamName\":\"测试价格的\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681123010000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681098221000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1142950292488064},{\"acceptTime\":1681098221000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681098221000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1142950292488064}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":357213292016,\"createDoctorName\":\"测试视频\",\"createDoctorPin\":\"jd_5caea9a0592ce\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":2,\"currentIsCreate\":0,\"memberSize\":2,\"onSellStatus\":8,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"skuId\":100049166826,\"skuPrice\":100,\"teamGoodat\":\"一次都不会错过这么精彩\",\"teamId\":1142931093162112,\"teamIntro\":\"好吧ｕ好好吃吃吃吃吃买买的吧\",\"teamLogoPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png,jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"teamName\":\"是的时候是\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1681095877000,\"departmentId\":69,\"departmentName\":\"精神心理科\",\"doctorHeadPic\":\"jfs/t1/134688/34/35107/96152/64018de4F9037f681/2eacd431d7cc2a08.png\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":15010082839,\"hospitalName\":\"北京水利医院\",\"inviteTime\":1681095877000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300087,\"secondDepartName\":\"精神科\",\"teamId\":1142931093162112},{\"acceptTime\":1681096236000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681096052000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1142931093162112}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":302111980023,\"createDoctorName\":\"测试wanglixin29-1\",\"createDoctorPin\":\"18001107812_p\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":2,\"currentIsCreate\":0,\"memberSize\":3,\"onSellStatus\":8,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"skuId\":100056536205,\"skuPrice\":100,\"teamGoodat\":\"记得你发那个那你干嘛v快高考咪咕咪咕漫画\",\"teamId\":1141014857902214,\"teamIntro\":\"放酵母粉女款v看看v看v看门狗\",\"teamLogoPic\":\"jfs/t1/19702/4/16443/116597/629f8429E5249be1b/c4f86da8fa3dd6f2.jpg,jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg,jfs/t1/180188/16/11741/62226/60dad270Ede9805a0/c22010113d879903.jpg\",\"teamName\":\"APP分佣提测演示耶耶耶\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1680861962000,\"departmentId\":13,\"departmentName\":\"中医科\",\"doctorHeadPic\":\"jfs/t1/19702/4/16443/116597/629f8429E5249be1b/c4f86da8fa3dd6f2.jpg\",\"doctorId\":302111980023,\"doctorName\":\"测试wanglixin29-1\",\"doctorPin\":\"18001107812_p\",\"doctorSex\":2,\"doctorState\":2,\"doctorTitleId\":1,\"hospitalId\":15110079629,\"hospitalName\":\"首都医科大学附属北京同仁医院\",\"inviteTime\":1680861962000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"teamId\":1141014857902214},{\"acceptTime\":1681306321000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681306308000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1141014857902214},{\"acceptTime\":1681370977000,\"departmentId\":13,\"departmentName\":\"中医科\",\"doctorHeadPic\":\"jfs/t1/180188/16/11741/62226/60dad270Ede9805a0/c22010113d879903.jpg\",\"doctorId\":280211423326,\"doctorName\":\"测试wanglixin29-2\",\"doctorPin\":\"jd_ubCdlIjgAEAL\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":1,\"hospitalId\":15110079629,\"hospitalName\":\"首都医科大学附属北京同仁医院\",\"inviteTime\":1681370968000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"teamId\":1141014857902214}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":358713322401,\"createDoctorName\":\"测试结果\",\"createDoctorPin\":\"jd_PxQhHgOxrSas\",\"currentDoctorIsLeading\":1,\"currentDoctorState\":2,\"currentIsCreate\":1,\"memberSize\":2,\"onSellStatus\":8,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"skuId\":100049079140,\"skuPrice\":100,\"teamGoodat\":\"sh j s j s j d j d j j d h h s\",\"teamId\":1141014009972872,\"teamIntro\":\"舒舒服服简单\",\"teamLogoPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg,jfs/t1/41412/28/21144/17595/64015d13F7f45c255/cfe3640bbce981ef.jpg\",\"teamName\":\"好舒服舒服\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1680861858000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1680861858000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1141014009972872},{\"acceptTime\":1681389345000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/41412/28/21144/17595/64015d13F7f45c255/cfe3640bbce981ef.jpg\",\"doctorId\":357213292016,\"doctorName\":\"测试视频\",\"doctorPin\":\"jd_5caea9a0592ce\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":4,\"hospitalId\":16710022007,\"hospitalName\":\"北京经济技术开发区荣华社区卫生服务中心\",\"inviteTime\":1681389333000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1141014009972872}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":358713322401,\"createDoctorName\":\"测试结果\",\"createDoctorPin\":\"jd_PxQhHgOxrSas\",\"currentDoctorIsLeading\":1,\"currentDoctorState\":2,\"currentIsCreate\":1,\"memberSize\":1,\"onSellStatus\":8,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"skuId\":100056275183,\"skuPrice\":100,\"teamGoodat\":\"这样才可以让人感觉不\",\"teamId\":1138333935617796,\"teamIntro\":\"这种东西我觉得是什么的\",\"teamLogoPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"teamName\":\"吃点\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1680534701000,\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":2,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1680534701000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1138333935617796}]},{\"nethpTeamInfoDTO\":{\"createDoctorId\":302111980023,\"createDoctorName\":\"测试wanglixin29-1\",\"createDoctorPin\":\"18001107812_p\",\"currentDoctorIsLeading\":0,\"currentDoctorState\":1,\"currentIsCreate\":0,\"memberSize\":1,\"onSellStatus\":8,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"skuId\":100048688416,\"skuPrice\":0.01,\"teamGoodat\":\"胡歌v沉沉浮浮太空棉那你呢吃出vv吃给哥哥哥哥\",\"teamId\":1138331979254793,\"teamIntro\":\"给哥哥哥哥哥哥v姐姐你那边出c休闲鞋好好过\",\"teamLogoPic\":\"jfs/t1/19702/4/16443/116597/629f8429E5249be1b/c4f86da8fa3dd6f2.jpg\",\"teamName\":\"线上回归01\",\"teamState\":1,\"teamType\":1},\"teamMemberDTOS\":[{\"acceptTime\":1680534462000,\"departmentId\":13,\"departmentName\":\"中医科\",\"doctorHeadPic\":\"jfs/t1/19702/4/16443/116597/629f8429E5249be1b/c4f86da8fa3dd6f2.jpg\",\"doctorId\":302111980023,\"doctorName\":\"测试wanglixin29-1\",\"doctorPin\":\"18001107812_p\",\"doctorSex\":2,\"doctorState\":2,\"doctorTitleId\":1,\"hospitalId\":15110079629,\"hospitalName\":\"首都医科大学附属北京同仁医院\",\"inviteTime\":1680534462000,\"isCreater\":1,\"isLeadingExpert\":1,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"teamId\":1138331979254793},{\"departmentId\":87,\"departmentName\":\"医学影像科\",\"doctorHeadPic\":\"jfs/t1/160824/23/34936/115056/63d88514F37b42daa/2a5ef325c3aaad86.jpg\",\"doctorId\":358713322401,\"doctorName\":\"测试结果\",\"doctorPin\":\"jd_PxQhHgOxrSas\",\"doctorSex\":1,\"doctorState\":1,\"doctorTitleId\":2,\"hospitalId\":15010071608,\"hospitalName\":\"北京医院\",\"inviteTime\":1681117270000,\"isCreater\":0,\"isLeadingExpert\":0,\"secondDepartId\":7300232,\"secondDepartName\":\"放射科\",\"teamId\":1138331979254793}]}]";
        List<NethpTeamDTO> doctorPageListPage = JsonUtil.parseArray(json, NethpTeamDTO.class);
        doctorPageListPage2.setData(doctorPageListPage);
        doctorPageListPage2.setPageSize(10);
    }

    @Before
    void prepareData() {
        List<NethpTeamDTO> list = new ArrayList<>();
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(1l);
            nethpTeamInfoDTO.setTeamName("我加入的团队1");
            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(1l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(2l);
            nethpTeamInfoDTO.setTeamName("我创建的团队2");
            nethpTeamInfoDTO.setCurrentIsCreate(1);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(2l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(3l);
            nethpTeamInfoDTO.setTeamName("我加入的团队3");
//            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(3l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(4l);
            nethpTeamInfoDTO.setTeamName("我加入的团队4");
            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(4l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(5l);
            nethpTeamInfoDTO.setTeamName("我创建的团队5");
//            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(5l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(6l);
            nethpTeamInfoDTO.setTeamName("我创建的团队6");
//            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(6l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(7l);
            nethpTeamInfoDTO.setTeamName("我创建的团队7");
            nethpTeamInfoDTO.setCurrentIsCreate(1);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(7l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(8l);
            nethpTeamInfoDTO.setTeamName("我创建的团队8");
            nethpTeamInfoDTO.setCurrentIsCreate(1);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(8l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(9l);
            nethpTeamInfoDTO.setTeamName("我创建的团队9");
            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(9l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(10l);
            nethpTeamInfoDTO.setTeamName("我创建的团队10");
            nethpTeamInfoDTO.setCurrentIsCreate(0);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(10l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(11l);
            nethpTeamInfoDTO.setTeamName("我创建的团队11");
            nethpTeamInfoDTO.setCurrentIsCreate(1);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(11l);
            list.add(dto);
        }
        {
            NethpTeamDTO dto = new NethpTeamDTO();
            NethpTeamInfoDTO nethpTeamInfoDTO = new NethpTeamInfoDTO();
            nethpTeamInfoDTO.setTeamId(12l);
            nethpTeamInfoDTO.setTeamName("我创建的团队12");
            nethpTeamInfoDTO.setCurrentIsCreate(1);
            dto.setNethpTeamInfoDTO(nethpTeamInfoDTO);
            List<NethpTeamMemberDTO> teamMemberDTOS = new ArrayList<>();
            NethpTeamMemberDTO NethpTeamMemberDTO = new NethpTeamMemberDTO();
            NethpTeamMemberDTO.setTeamId(12l);
            list.add(dto);
        }

        doctorPageListPage.setPageNo(1);
        doctorPageListPage.setPageSize(50);
        doctorPageListPage.setData(list);
    }

    @Test
    void testGetDoctorPageListSize0() {
        // Setup
        def queryParam = new NethpTeamListQueryParam()
        queryParam.setDoctorId(0L)
        def sortParam = new SortParam()

        when(mockNethpTeamQueryClientRpc.getDoctorPageList(any(NethpTeamListQueryParam.class)))
                .thenReturn(doctorPageListPageSize0)
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_team_list_sorted_switch",
                false)).thenReturn(false)

        // Run the test
        def result1 = doctorTeamServiceImplUnderTest.getDoctorPageList(queryParam)

        when(mockNethpTeamQueryClientRpc.getDoctorPageList(any(NethpTeamListQueryParam.class)))
                .thenReturn(doctorPageListPageSize0)
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_team_list_sorted_switch",
                false)).thenReturn(true)

        // Run the test
        def result2 = doctorTeamServiceImplUnderTest.getDoctorPageList(queryParam)

        println JsonUtil.toJSONString(result1);
        println JsonUtil.toJSONString(result2);
        Assert.assertTrue(Objects.equals(JsonUtil.toJSONString(result1), JsonUtil.toJSONString(result2)));
        // Verify the results
    }

    @Test
    void testGetDoctorPageList() {
        // Setup
        def queryParam = new NethpTeamListQueryParam()
        def sortParam = new SortParam()


        when(mockNethpTeamQueryClientRpc.getDoctorPageList(any(NethpTeamListQueryParam.class)))
                .thenReturn(doctorPageListPage2)
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_team_list_sorted_switch",
                false)).thenReturn(false)

        // Run the test
        def result1 = doctorTeamServiceImplUnderTest.getDoctorPageList(queryParam)

        when(mockNethpTeamQueryClientRpc.getDoctorPageList(any(NethpTeamListQueryParam.class)))
                .thenReturn(doctorPageListPage2)
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_team_list_sorted_switch",
                false)).thenReturn(true)

        // Run the test
        def result2 = doctorTeamServiceImplUnderTest.getDoctorPageList(queryParam)

        when(mockNethpTeamQueryClientRpc.getDoctorPageList(any(NethpTeamListQueryParam.class)))
                .thenReturn(doctorPageListPage2)
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "doctor_team_list_sorted_switch",
                false)).thenReturn(true)

        // Run the test
        def result3 = doctorTeamServiceImplUnderTest.getDoctorPageList(queryParam)

        println JsonUtil.toJSONString(result1);
        println JsonUtil.toJSONString(result2);
        println JsonUtil.toJSONString(result3);
        Assert.assertTrue(Objects.equals(JsonUtil.toJSONString(result2), JsonUtil.toJSONString(result3)));
        Assert.assertTrue(Objects.equals(JsonUtil.toJSONString(result1), JsonUtil.toJSONString(result2)));
        // Verify the results
    }

}
