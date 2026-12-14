package com.codurance.training.tasks.infrastructure.time;

import com.codurance.training.tasks.domain.Calendar;
import java.time.LocalDate;

public final class SystemCalendar implements Calendar {
    @Override
    public LocalDate today() {
        return LocalDate.now();
    }
}
