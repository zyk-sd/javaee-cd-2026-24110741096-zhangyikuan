package cn.edu.zyk.gamepal.common;

import java.util.List;

/** 分页结果封装。JSP 只读 rows / total / page / totalPages 四个属性。 */
public class PageResult<T> {
    private final List<T> rows;
    private final int total;
    private final int page;
    private final int size;

    public PageResult(List<T> rows, int total, int page, int size) {
        this.rows = rows;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getRows() { return rows; }
    public int getTotal() { return total; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public int getTotalPages() {
        return total == 0 ? 1 : (total + size - 1) / size;
    }
}
