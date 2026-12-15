package com.grash.configuration;

import com.grash.model.Schedule;
import com.grash.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Synergia: reprograma en Quartz todos los PMs activos al arrancar, SOLO si RESCHEDULE_ALL_ON_STARTUP=true.
 * Se usa una vez, después de migrar las frecuencias a meses/años y las fechas de inicio (migrar_calendario.py).
 * No dejar activado: si startsOn ya ha pasado, los PMs mensuales/anuales se dispararían al arrancar.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RescheduleOnStartup {

    private final ScheduleService scheduleService;

    @Value("${RESCHEDULE_ALL_ON_STARTUP:false}")
    private boolean enabled;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void rescheduleAll() {
        if (!enabled) return;
        int ok = 0, skipped = 0, errors = 0;
        for (Schedule schedule : scheduleService.getAll()) {
            if (schedule.isDisabled()) {
                skipped++;
                continue;
            }
            try {
                scheduleService.reScheduleWorkOrder(schedule);
                ok++;
            } catch (Exception e) {
                errors++;
                log.error("RESCHEDULE_ALL: error en schedule {}", schedule.getId(), e);
            }
        }
        log.warn("RESCHEDULE_ALL: {} reprogramados, {} desactivados sin tocar, {} con error", ok, skipped, errors);
    }
}
