package ar.uba.fi.ingsoft1.buffet.common.api.response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiResponse {
    private final List<Field> json;

    public ApiResponse() {
        json = new ArrayList<>();
    }

    public ApiResponse(List<Field> startingFields) {
        json = new ArrayList<>();

        for (Field field : startingFields) {
            addNewField(field);
        }
    }

    public void addNewField(Field field) {
        json.add(field);
    }

    public Map<String, Object> getResponse() {
        Map<String, Object> response = new HashMap<>();
        fillResponseWithFields(response);

        return response;
    }

    private void fillResponseWithFields(Map<String, Object> response) {
        for (Field field : json) {
            response.put(field.name(), field.value());
        }
    }

    public static ApiResponse createSuccessfulResponse(String message) {
        List<Field> responseFields = List.of(
                new Field("message", message),
                new Field("success", true)
        );

        return new ApiResponse(responseFields);
    }

    public static ApiResponse createSuccessfulResponseWithResults(Object results) {
        List<Field> responseFields = List.of(
                new Field("results", results),
                new Field("success", true)
        );

        return new ApiResponse(responseFields);
    }

    public static ApiResponse createUnsuccessfulResponse(String message) {
        List<Field> responseFields = List.of(
                new Field("message", message),
                new Field("success", false)
        );

        return new ApiResponse(responseFields);
    }
}
