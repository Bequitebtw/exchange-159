package ru.orders.exchange.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.orders.exchange.exchange.model.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

}
