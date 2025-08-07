package tz.co.chapp.money.service;

import tz.co.chapp.money.entity.User;

public interface FraudRule {
    void evaluate(User user);
}
