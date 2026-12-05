package com.careerforge.shared.json;

import java.sql.SQLException;
import org.postgresql.util.PGobject;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Converts between Java objects and PostgreSQL jsonb parameters. */
@Component
public class Jsonb {
    private final JsonMapper mapper;

    public Jsonb(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public PGobject of(Object value) {
        try {
            PGobject o = new PGobject();
            o.setType("jsonb");
            o.setValue(value == null ? null : mapper.writeValueAsString(value));
            return o;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    public <T> T read(String json, Class<T> type) {
        return json == null ? null : mapper.readValue(json, type);
    }

    public JsonMapper mapper() {
        return mapper;
    }
}
