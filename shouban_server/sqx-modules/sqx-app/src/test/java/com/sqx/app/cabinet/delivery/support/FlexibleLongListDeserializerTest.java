package com.sqx.app.cabinet.delivery.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyBo;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class FlexibleLongListDeserializerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void should_parseArrayItemIds() throws Exception {
        DeliveryApplyBo bo = objectMapper.readValue("{\"itemIds\":[1078,1079],\"addressId\":30}", DeliveryApplyBo.class);
        Assert.assertEquals(Arrays.asList(1078L, 1079L), bo.getItemIds());
        Assert.assertEquals(Long.valueOf(30L), bo.getAddressId());
    }

    @Test
    public void should_parseSingleNumberItemIds() throws Exception {
        DeliveryApplyBo bo = objectMapper.readValue("{\"itemIds\":1078,\"addressId\":30}", DeliveryApplyBo.class);
        Assert.assertEquals(Collections.singletonList(1078L), bo.getItemIds());
    }

    @Test
    public void should_parseSingleStringItemIds() throws Exception {
        DeliveryApplyBo bo = objectMapper.readValue("{\"itemIds\":\"1078\",\"addressId\":30}", DeliveryApplyBo.class);
        Assert.assertEquals(Collections.singletonList(1078L), bo.getItemIds());
    }
}
