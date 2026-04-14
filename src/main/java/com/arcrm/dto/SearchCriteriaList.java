package com.arcrm.dto;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchCriteriaList {
        private List<SearchCriteria> criteriaList;
        private List<String> operations;
}
