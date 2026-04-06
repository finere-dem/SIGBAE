package ml.dgabe.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PagedResponseDTO<T> {
    private List<T> data;
    private PaginationMeta pagination;

    @Data
    @AllArgsConstructor
    public static class PaginationMeta {
        private long total;
        private int page;
        private int limit;
    }
}
