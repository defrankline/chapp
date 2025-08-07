package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.BillPayment;
import tz.co.chapp.money.entity.User;

import java.util.List;

public interface BillPaymentRepository extends JpaRepository<BillPayment, String> {
    List<BillPayment> findByUserOrderByTimestampDesc(User user);
}

