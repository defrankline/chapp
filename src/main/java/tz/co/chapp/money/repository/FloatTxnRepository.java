package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.FloatTxn;
import tz.co.chapp.money.entity.User;

import java.util.List;

public interface FloatTxnRepository extends JpaRepository<FloatTxn, Long> {
    List<FloatTxn> findByAgentOrderByTimestampDesc(User agent);
}

