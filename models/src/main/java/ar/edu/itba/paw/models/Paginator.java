package ar.edu.itba.paw.models;

import java.util.List;

public class Paginator<T> {

    private final List<T> list;
    private final Integer page, pageSize, lastPage;

    public Paginator(final List<T> list, final Integer page, final Integer pageSize, final Integer lastPage) {
        this.list = list;
        this.page = page;
        this.pageSize = pageSize;
        this.lastPage = lastPage;
    }

    public List<T> getList() {
        return list;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getLastPage() {
        return lastPage;
    }

}
