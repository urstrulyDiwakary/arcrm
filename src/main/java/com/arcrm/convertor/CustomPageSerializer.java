package com.arcrm.convertor;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.data.domain.Page;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CustomPageSerializer extends JsonSerializer<Page<?>> {

    @Override
    public void serialize(Page<?> page, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        Map<String, Object> pageMap = new HashMap<>();
        pageMap.put("content", page.getContent());
        pageMap.put("totalPages", page.getTotalPages());
        pageMap.put("totalElements", page.getTotalElements());
        pageMap.put("number", page.getNumber());
        pageMap.put("size", page.getSize());
        pageMap.put("numberOfElements", page.getNumberOfElements());
        pageMap.put("hasNext", page.hasNext());
        pageMap.put("hasPrevious", page.hasPrevious());
        pageMap.put("isFirst", page.isFirst());
        pageMap.put("isLast", page.isLast());

        gen.writeObject(pageMap);
    }
}
