
package com.fitsync.fitsync;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByEmailIgnoreCaseOrderByIdDesc(String email);
    boolean existsByEmailIgnoreCase(String email);

}
