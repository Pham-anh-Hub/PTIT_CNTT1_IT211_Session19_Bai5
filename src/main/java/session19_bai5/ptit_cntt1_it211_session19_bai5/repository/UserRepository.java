package session19_bai5.ptit_cntt1_it211_session19_bai5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}