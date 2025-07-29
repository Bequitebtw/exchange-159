package ru.orders.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.orders.exchange.model.User;
import ru.orders.exchange.transactional.UserTransactionalService;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.items WHERE u.id = :id")
    User findByIdWithItems(@Param("id") Long id);
}
