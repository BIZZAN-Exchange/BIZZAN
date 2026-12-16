package com.bizzan.bitrade.controller.exchange;

import com.bizzan.bitrade.controller.common.BaseAdminController;
import com.bizzan.bitrade.entity.ExchangeCoin;
import com.bizzan.bitrade.service.ExchangeCoinService;
import com.bizzan.bitrade.util.MessageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/***
 * 交易挖矿明细
 * @auther: Hou RuiPeng
 * @Date: 2019/8/30
 */
@RestController
@RequestMapping("/exchange/exchange-order-Mine-Detail")
@Slf4j
public class ExchangeOrderMineDetailController extends BaseAdminController{

    @Autowired
    private ExchangeCoinService coinService;

    /**
     * 获取支持的交易币种
     * @return
     */
    @RequestMapping(value = "/symbol",method = RequestMethod.GET)
    public MessageResult findAllSymbol(){
        List<ExchangeCoin> coins = coinService.findAllEnabled();
        return success(coins);
    }

}
