package dev.kyloware.config;

import com.google.gson.JsonElement;

public interface ConfigCodec {
    void fromJson(JsonElement json);

    JsonElement toJson();

    default String getConfigName() {
        return "";
    }
}