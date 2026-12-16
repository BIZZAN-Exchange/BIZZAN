package com.bizzan.bitrade.controller.promotion;

import com.bizzan.bitrade.entity.RewardRecord;
import com.bizzan.bitrade.service.MemberService;
import com.bizzan.bitrade.service.RewardRecordService;
import com.bizzan.bitrade.util.MessageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 奖励记录
 * @author Hevin  E-mail:bizzanhevin@gmail.com
 *
 */
@RestController
@RequestMapping("promotion/reward-record")
public class RewardRecordController {

    @Autowired
    private RewardRecordService rewardRecordService ;
    
    @Autowired
    private MemberService memberService;

    @PostMapping("page-query")
    public MessageResult page(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "memberId", required = false) Long memberId) {
        
        // 如果指定了memberId，则查询该用户的奖励记录
        if (memberId != null) {
            Page<RewardRecord> pageList = rewardRecordService.queryRewardPromotionPage(
                pageNo, 
                pageSize, 
                memberService.findOne(memberId)
            );
            
            MessageResult result = MessageResult.success();
            result.setData(pageList.getContent());
            result.setTotalPage(String.valueOf(pageList.getTotalPages()));
            result.setTotalElement(String.valueOf(pageList.getTotalElements()));
            return result;
        }
        
        // TODO: 实现所有奖励记录的分页查询功能（需要新增Service方法）
        return MessageResult.error(500, "请指定memberId参数");
    }
}
