package com.translink.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private T data;
    // Serialized as "meta" per the API envelope contract: { data, meta, error }.
    @JsonProperty("meta")
    private Pagination pagination;
    private ErrorDetail error;

    public ApiResponse() {}

    public ApiResponse(T data) {
        this.data = data;
    }

    public ApiResponse(T data, Pagination pagination) {
        this.data = data;
        this.pagination = pagination;
    }

    public ApiResponse(ErrorDetail error) {
        this.error = error;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(data);
    }

    public static <T> ApiResponse<List<T>> paginated(List<T> data, int page, int size, long total) {
        return new ApiResponse<>(data, new Pagination(page, size, total));
    }

    public static <T> ApiResponse<T> error(String message, String code, Object details) {
        return new ApiResponse<>(new ErrorDetail(message, code, details));
    }

    public static <T> ApiResponse<T> error(String message, String code) {
        return new ApiResponse<>(new ErrorDetail(message, code, null));
    }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    @JsonProperty("meta")
    public Pagination getPagination() { return pagination; }

    @JsonProperty("meta")
    public void setPagination(Pagination pagination) { this.pagination = pagination; }

    public ErrorDetail getError() { return error; }
    public void setError(ErrorDetail error) { this.error = error; }

    public static class Pagination {
        private int page;
        private int size;
        private long total;
        private int totalPages;

        public Pagination() {}

        public Pagination(int page, int size, long total) {
            this.page = page;
            this.size = size;
            this.total = total;
            this.totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        }

        public int getPage() { return page; }
        public void setPage(int page) { this.page = page; }

        public int getSize() { return size; }
        public void setSize(int size) { this.size = size; }

        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }

        public int getTotalPages() { return totalPages; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetail {
        private String message;
        private String code;
        private Object details;

        public ErrorDetail() {}

        public ErrorDetail(String message, String code, Object details) {
            this.message = message;
            this.code = code;
            this.details = details;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public Object getDetails() { return details; }
        public void setDetails(Object details) { this.details = details; }
    }
}
