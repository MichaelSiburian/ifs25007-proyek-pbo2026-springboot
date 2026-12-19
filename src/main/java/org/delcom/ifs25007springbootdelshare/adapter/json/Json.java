package org.delcom.ifs25007springbootdelshare.adapter.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Pembaca/penulis JSON berbasis Jackson 3.
 *
 * <p>Hasil {@link #parse(String)} dijaga sama dengan implementasi lama: Map (urutan field dipertahankan), List,
 * String, Double (semua angka), Boolean, atau null. Galat parse selalu berupa {@link IllegalArgumentException}.
 */
public final class Json {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    private Json() {}

    /** Mem-parse JSON menjadi Map, List, String, Double, Boolean, atau null. */
    public static Object parse(String json) {
        if (json == null) {
            throw new IllegalArgumentException("JSON tidak boleh null");
        }
        try {
            return normalize(MAPPER.readValue(json, Object.class));
        } catch (JacksonException e) {
            throw new IllegalArgumentException("JSON tidak valid", e);
        }
    }

    /** Menulis string sebagai literal JSON (dengan tanda kutip dan escape). */
    public static String quote(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Teks JSON tidak boleh null");
        }
        return MAPPER.writeValueAsString(s);
    }

    /** Semua angka menjadi Double dan semua Map menjadi LinkedHashMap, seperti pembaca lama. */
    private static Object normalize(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> out = new LinkedHashMap<>();
            map.forEach((k, v) -> out.put(String.valueOf(k), normalize(v)));
            return out;
        }
        if (value instanceof List<?> list) {
            List<Object> out = new ArrayList<>(list.size());
            for (Object item : list) {
                out.add(normalize(item));
            }
            return out;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return value;
    }
}
