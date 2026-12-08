
package com.fitsync.fitsync;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface ProgressRepository
        extends JpaRepository<ProgressRecord, Long> {

    Optional<ProgressRecord> findByUserIdAndTrackingDate(
            Long userId, LocalDate trackingDate);
}
