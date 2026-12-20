package com.example.produtivoBackend.infra.repository;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.TaskNotExistOrInvalidException;
import com.example.produtivoBackend.domain.tasks.DTOs.TaskFilter;
import com.example.produtivoBackend.domain.tasks.enums.CategoryTask;
import com.example.produtivoBackend.domain.tasks.enums.StatusTask;
import com.example.produtivoBackend.domain.tasks.entity.Task;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Array;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;



@Slf4j
public class SpecificationTaskRepository {

    public static Specification<Task> hasFilterTask(TaskFilter filter){
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            LocalDate date = LocalDate.now();

            if(filter.title() != null){
                predicates.add(cb.like(root.get("title"), "%"+filter.title()+"%"));
            }

            if(filter.statusTask() != null){
                predicates.add(cb.equal(root.get("statusTask"), filter.statusTask()));
            }

            if(filter.recurrent() != null){
                predicates.add(cb.equal(root.get("recurrent"), filter.recurrent()));
            }

            if(filter.startDate() != null && filter.endDate() == null){
                LocalDateTime startDay = filter.startDate().atStartOfDay();
                log.warn("{}", startDay);
                LocalDateTime endDay = filter.startDate().plusDays(1).atStartOfDay();

                predicates.add(cb.and(cb.greaterThanOrEqualTo(root.get("createdIn"), startDay),
                        cb.lessThan(root.get("createdIn"), endDay)));

            }

            if(filter.startDate() != null && filter.endDate() != null){
                LocalDateTime dateTimeStart = filter.startDate().atStartOfDay();
                log.warn("{}", dateTimeStart);
                LocalDateTime dateTimeEnd = date.plusDays(1).atStartOfDay();
                predicates.add(cb.and(
                        cb.greaterThanOrEqualTo(root.get("expirationDate"), dateTimeStart),
                        cb.lessThan(root.get("expirationDate"), dateTimeEnd)
                ));
            }

            if(predicates.isEmpty()){
                throw new TaskNotExistOrInvalidException("Nenhuma tarefa com os filtros definidos foi encontrada.");
            }

            return cb.and(predicates.toArray(new Predicate[0]));

        };
    }



}



