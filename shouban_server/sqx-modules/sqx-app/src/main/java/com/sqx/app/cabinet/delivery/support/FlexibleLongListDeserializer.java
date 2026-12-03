package com.sqx.app.cabinet.delivery.support;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 兼容前端/调试工具传入单个数字或字符串，统一反序列化为 List&lt;Long&gt;。
 */
public class FlexibleLongListDeserializer extends JsonDeserializer<List<Long>> {

    @Override
    public List<Long> deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        if (token == JsonToken.START_ARRAY) {
            List<Long> result = new ArrayList<>();
            while (parser.nextToken() != JsonToken.END_ARRAY) {
                Long value = parseElement(parser, ctxt);
                if (value != null) {
                    result.add(value);
                }
            }
            return result;
        }
        Long single = parseElement(parser, ctxt);
        return single == null ? Collections.emptyList() : Collections.singletonList(single);
    }

    private Long parseElement(JsonParser parser, DeserializationContext ctxt) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT) {
            return parser.getLongValue();
        }
        if (token == JsonToken.VALUE_STRING) {
            String text = StringUtils.trimToNull(parser.getText());
            if (text == null) {
                return null;
            }
            try {
                return Long.valueOf(text);
            } catch (NumberFormatException e) {
                throw ctxt.weirdStringException(text, Long.class, "无法解析为 Long");
            }
        }
        return (Long) ctxt.handleUnexpectedToken(Long.class, parser);
    }
}
