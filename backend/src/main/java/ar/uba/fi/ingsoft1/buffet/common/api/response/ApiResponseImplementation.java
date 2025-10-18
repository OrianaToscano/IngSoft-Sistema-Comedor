package ar.uba.fi.ingsoft1.buffet.common.api.response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiResponseImplementation {
    private final List<Field> json;

    public ApiResponseImplementation() {
        json = new ArrayList<>();
    }

    public ApiResponseImplementation(List<Field> startingFields) {
        json = new ArrayList<>();

        for (Field field : startingFields) {
            addNewField(field);
        }
    }

    public void addNewField(Field field) {
        json.add(field);
    }

    public JsonResponse getResponse() {
        Map<String, Object> response = new HashMap<>();
        fillResponseWithFields(response);

        return (JsonResponse) response;
    }

    private void fillResponseWithFields(Map<String, Object> response) {
        for (Field field : json) {
            response.put(field.name(), field.value());
        }
    }

    public static ApiResponseImplementation createSuccessfulResponse(String message) {
        List<Field> responseFields = List.of(
                new Field("message", message),
                new Field("success", true)
        );

        return new ApiResponseImplementation(responseFields);
    }

    public static ApiResponseImplementation createSuccessfulResponseWithResults(Object results) {
        List<Field> responseFields = List.of(
                new Field("results", results),
                new Field("success", true)
        );

        return new ApiResponseImplementation(responseFields);
    }

    public static ApiResponseImplementation createUnsuccessfulResponse(String message) {
        List<Field> responseFields = List.of(
                new Field("message", message),
                new Field("success", false)
        );

        return new ApiResponseImplementation(responseFields);
    }
}
