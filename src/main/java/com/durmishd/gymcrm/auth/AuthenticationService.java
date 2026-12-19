package com.durmishd.gymcrm.auth;

public interface AuthenticationService {
    void authenticateTrainee(Credentials credentials);
    void authenticateTrainer(Credentials credentials);
}
