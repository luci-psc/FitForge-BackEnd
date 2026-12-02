package com.fitforge.persistence.interfaces;

import com.fitforge.persistence.readmodel.AssignmentSummary;

import java.time.LocalDate;
import java.util.List;

public interface AssignmentQuery {

    List<AssignmentSummary> findOverdue(LocalDate asOf);
}
