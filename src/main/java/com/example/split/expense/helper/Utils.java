package com.example.split.expense.helper;

import jakarta.transaction.Transactional;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;

import java.util.*;
import java.util.stream.Collectors;

public class Utils {

    @Transactional
    public static <T> Slice<T> toSlice(Collection<T> collection, Pageable pageable) {

        List<T> list = new ArrayList<>(collection); // Already loaded
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        boolean hasNext = end < list.size();

        return new SliceImpl<>(List.copyOf(list).subList(start, end), pageable, hasNext);
    }


    @Transactional
    @SuppressWarnings("unchecked")
    public static <T> T unproxy(T entity) {
        if (entity instanceof HibernateProxy) {
            return (T) ((HibernateProxy) entity).getHibernateLazyInitializer().getImplementation();
        }
        return entity;
    }

    public static <T> Set<T> unproxies(Set<T> entities) {
        return entities.stream()
                .map(Utils::unproxy)
                .collect(Collectors.toSet());
    }

}