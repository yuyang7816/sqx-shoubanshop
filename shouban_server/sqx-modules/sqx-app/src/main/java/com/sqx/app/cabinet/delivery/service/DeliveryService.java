package com.sqx.app.cabinet.delivery.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyAdminPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyInfoBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyShipBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryPayFreightBo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyVo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryPayFreightVo;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;

public interface DeliveryService {

    DeliveryApplyVo apply(Long userId, DeliveryApplyBo bo);

    IPage<DeliveryApplyVo> page(Long userId, DeliveryApplyPageBo bo);

    DeliveryApplyVo info(Long userId, DeliveryApplyInfoBo bo);

    DeliveryPayFreightVo freightPreview(Long userId, DeliveryPayFreightBo bo);

    DeliveryPayFreightVo payFreight(Long userId, DeliveryPayFreightBo bo);

    MallOrderLogisticsVo logistics(Long userId, DeliveryApplyInfoBo bo);

    MallOrderLogisticsVo adminLogistics(DeliveryApplyInfoBo bo);

    IPage<DeliveryApplyVo> adminPage(DeliveryApplyAdminPageBo bo);

    DeliveryApplyVo adminInfo(DeliveryApplyInfoBo bo);

    void ship(DeliveryApplyShipBo bo);

    void cancel(Long userId, DeliveryApplyInfoBo bo);
}
