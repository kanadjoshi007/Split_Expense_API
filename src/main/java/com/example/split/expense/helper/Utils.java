package com.example.split.expense.helper;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Utils {

    public static <T> Slice<T> toSlice(Collection<T> collection, Pageable pageable) {

        List<T> list = new ArrayList<>(collection); // Already loaded
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        boolean hasNext = end < list.size();

        return new SliceImpl<>(List.copyOf(list).subList(start, end), pageable, hasNext);
    }
}